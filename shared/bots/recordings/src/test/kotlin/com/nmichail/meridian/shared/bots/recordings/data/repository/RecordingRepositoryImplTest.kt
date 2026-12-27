package com.nmichail.meridian.shared.bots.recordings.data.repository

import com.nmichail.meridian.shared.bots.recordings.data.api.RecordingApi
import com.nmichail.meridian.shared.bots.recordings.domain.entity.RecordingFile
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class RecordingRepositoryImplTest {

	private val api: RecordingApi = mock()
	private val repository = RecordingRepositoryImpl(api)
	private val bytes = byteArrayOf(1, 2, 3)
	private val ogg = byteArrayOf('O'.code.toByte(), 'g'.code.toByte(), 'g'.code.toByte(), 'S'.code.toByte())

	@Test
	fun `download audio EXPECT m4a file`() = runTest {
		whenever(api.downloadRecord("rec-1", "audio")) doReturn bytes

		val actual = repository.downloadRecord("rec-1", "audio")

		assertEquals(
			RecordingFile(
				name = "rec-1-audio.m4a",
				type = "audio/mp4",
				bytes = bytes,
			),
			actual,
		)
	}

	@Test
	fun `download ogg audio EXPECT ogg file`() = runTest {
		whenever(api.downloadRecord("rec-1", "audio")) doReturn ogg

		val actual = repository.downloadRecord("rec-1", "audio")

		assertEquals(
			RecordingFile(
				name = "rec-1-audio.ogg",
				type = "audio/ogg",
				bytes = ogg,
			),
			actual,
		)
	}

	@Test
	fun `download video EXPECT mp4 file`() = runTest {
		whenever(api.downloadRecord("rec-1", "video")) doReturn bytes

		val actual = repository.downloadRecord("rec-1", "video")

		assertEquals(
			RecordingFile(
				name = "rec-1-video.mp4",
				type = "video/mp4",
				bytes = bytes,
			),
			actual,
		)
	}
}