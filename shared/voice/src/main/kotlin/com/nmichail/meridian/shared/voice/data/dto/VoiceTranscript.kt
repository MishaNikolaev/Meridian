package com.nmichail.meridian.shared.voice.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class VoiceTranscript(
	val text: String,
)
