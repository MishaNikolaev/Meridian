package com.nmichail.meridian.shared.bots.recordings.domain.entity

data class RecordingFile(
	val name: String,
	val type: String,
	val bytes: ByteArray,
)