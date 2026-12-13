package com.nmichail.meridian.shared.voice.presentation

import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import java.io.File
import java.io.FileInputStream
import java.nio.ByteOrder
import kotlin.math.abs

private const val BARS = 100
private const val BOOST = 1.8f
private const val FLOOR = 2500
private const val STEPS = 31

fun ByteArray.loudness(): FloatArray {
	if (isEmpty()) {
		return FloatArray(0)
	}
	val file = File.createTempFile("loudness", ".m4a")
	return try {
		file.writeBytes(this)
		val samples = file.pcm()
		if (samples.isEmpty()) FloatArray(0) else samples.bars()
	} catch (_: Exception) {
		FloatArray(0)
	} finally {
		file.delete()
	}
}

private fun File.pcm(): ShortArray {
	val extractor = MediaExtractor()
	var codec: MediaCodec? = null
	return FileInputStream(this).use { input ->
		try {
			extractor.setDataSource(input.fd)
			val track = extractor.audioTrack() ?: return ShortArray(0)
			extractor.selectTrack(track)
			val format = extractor.getTrackFormat(track)
			val mime = format.getString(MediaFormat.KEY_MIME) ?: return ShortArray(0)
			val decoder = MediaCodec.createDecoderByType(mime)
			codec = decoder
			decoder.configure(format, null, null, 0)
			decoder.start()
			decoder.readPcm(extractor)
		} catch (_: Exception) {
			ShortArray(0)
		} finally {
			codec?.release()
			extractor.release()
		}
	}
}

private fun MediaCodec.readPcm(extractor: MediaExtractor): ShortArray {
	val info = MediaCodec.BufferInfo()
	val samples = ArrayList<Short>()
	var inputDone = false
	var outputDone = false
	var waits = 0
	while (!outputDone && waits.compareTo(other = 100) < 0) {
		if (!inputDone) {
			inputDone = queueSample(extractor)
		}
		val index = outputBuffer(info, timeoutUs = 10_000L)
		val waiting = index == MediaCodec.INFO_TRY_AGAIN_LATER
		waits = if (waiting && inputDone) waits + 1 else 0
		if (!waiting) {
			outputDone = takePcm(index, info, samples)
		}
	}
	return samples.toShortArray()
}

private fun MediaCodec.takePcm(
	index: Int,
	info: MediaCodec.BufferInfo,
	samples: MutableList<Short>,
): Boolean {
	if (index < 0) {
		return false
	}
	copyPcm(index, info, samples)
	val ended = info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0
	releaseOutputBuffer(index, false)
	return ended
}

private fun MediaCodec.copyPcm(index: Int, info: MediaCodec.BufferInfo, samples: MutableList<Short>) {
	if (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0 || info.size < 2) {
		return
	}
	val buffer = getOutputBuffer(index) ?: return
	buffer.order(ByteOrder.LITTLE_ENDIAN)
	buffer.position(info.offset)
	buffer.limit(info.offset + info.size)
	val floats = outputFormat.containsKey(MediaFormat.KEY_PCM_ENCODING) &&
		outputFormat.getInteger(MediaFormat.KEY_PCM_ENCODING) == AudioFormat.ENCODING_PCM_FLOAT
	if (floats) {
		while (buffer.remaining() >= Float.SIZE_BYTES) {
			val heard = (buffer.float * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
			samples.add(heard.toShort())
		}
		return
	}
	while (buffer.remaining() >= 2) {
		samples.add(buffer.short)
	}
}

private fun ShortArray.bars(): FloatArray {
	val window = (size / BARS).coerceAtLeast(1)
	val peaks = IntArray(BARS)
	for (index in indices) {
		val bar = (index / window).coerceAtMost(BARS - 1)
		val heard = abs(this[index].toInt())
		if (heard > peaks[bar]) {
			peaks[bar] = heard
		}
	}
	val sum = peaks.sumOf { value -> value.toLong() }
	var ceiling = (sum * BOOST / BARS).toInt()
	if (ceiling < FLOOR) {
		ceiling = FLOOR
	}
	return FloatArray(BARS) { bar ->
		val sample = peaks[bar].coerceAtMost(ceiling)
		sample * STEPS / ceiling / STEPS.toFloat()
	}
}

private fun MediaExtractor.audioTrack(): Int? {
	for (index in 0 until trackCount) {
		val mime = getTrackFormat(index).getString(MediaFormat.KEY_MIME)
		if (mime != null && mime.startsWith("audio/")) {
			return index
		}
	}
	return null
}

private fun MediaCodec.outputBuffer(info: MediaCodec.BufferInfo, timeoutUs: Long): Int =
	dequeueOutputBuffer(info, timeoutUs)

private fun MediaCodec.inputBuffer(timeoutUs: Long): Int =
	dequeueInputBuffer(timeoutUs)

private fun MediaCodec.queueSample(extractor: MediaExtractor): Boolean {
	val index = inputBuffer(timeoutUs = 10_000L)
	if (index < 0) {
		return false
	}
	val buffer = getInputBuffer(index) ?: return false
	buffer.clear()
	val size = extractor.readSampleData(buffer, 0)
	if (size < 0) {
		queueInputBuffer(index, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
		return true
	}
	queueInputBuffer(index, 0, size, extractor.sampleTime, 0)
	extractor.advance()
	return false
}