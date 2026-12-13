package com.nmichail.meridian.component.playback

data class MediaPhase(
	val id: String,
	val playing: Boolean,
	val position: Int,
	val listenedId: Set<String>,
)