package com.nmichail.meridian.features.bots.presentation

internal data class RecordingLink(
	val id: String,
	val format: String,
)

internal fun recordingLink(url: String): RecordingLink? {
	val marker = "/api/gateway/recordings/"
	val index = url.indexOf(marker, ignoreCase = true)
	if (index < 0) {
		return null
	}
	val tail = url.substring(index + marker.length).substringBefore('?').substringBefore('#')
	val id = tail.substringBefore('/')
	val format = tail.substringAfter('/', "")
	if (id.isBlank() || format != "audio" && format != "video") {
		return null
	}
	return RecordingLink(id = id, format = format)
}
