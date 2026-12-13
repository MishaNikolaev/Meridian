package com.nmichail.meridian.features.groups.info.presentation

sealed interface GroupInfoEvent {
	data class Opened(
		val name: String,
		val type: String,
		val bytes: ByteArray,
	) : GroupInfoEvent

	data class VoiceReady(
		val fileId: String,
		val bytes: ByteArray
	) : GroupInfoEvent
}