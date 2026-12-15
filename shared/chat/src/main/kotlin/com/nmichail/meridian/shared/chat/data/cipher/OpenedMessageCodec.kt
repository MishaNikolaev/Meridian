package com.nmichail.meridian.shared.chat.data.cipher

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

private val openedJson = Json { ignoreUnknownKeys = true }

internal fun encodeOpenedMessage(
	text: String,
	replyAuthor: String,
	replyText: String,
	fileId: String,
	fileName: String,
	fileType: String,
	forwardFrom: String,
	forwardPhotoId: String,
): String {
	val plain = replyAuthor.isEmpty() && replyText.isEmpty() && fileId.isEmpty()
	if (plain && forwardFrom.isEmpty()) {
		return text
	}

	return openedJson.encodeToString(
		OpenedMessage(
			text = text,
			replyAuthor = replyAuthor,
			replyText = replyText,
			fileId = fileId,
			fileName = fileName,
			fileType = fileType,
			forwardFrom = forwardFrom,
			forwardPhotoId = forwardPhotoId,
		),
	)
}

internal fun decodeOpenedMessage(decrypted: String): OpenedMessage {
	val root = try {
		openedJson.parseToJsonElement(decrypted)
	} catch (_: SerializationException) {
		return openedText(decrypted)
	}

	val saved = root as? JsonObject ?: return openedText(decrypted)
	val text = saved.string("text") ?: return openedText(decrypted)

	return OpenedMessage(
		text = text,
		replyAuthor = saved.string("replyAuthor").orEmpty(),
		replyText = saved.string("replyText").orEmpty(),
		fileId = saved.string("fileId").orEmpty(),
		fileName = saved.string("fileName").orEmpty(),
		fileType = saved.string("fileType").orEmpty(),
		forwardFrom = saved.string("forwardFrom").orEmpty(),
		forwardPhotoId = saved.string("forwardPhotoId").orEmpty(),
	)
}

private fun JsonObject.string(key: String): String? {
	val value = this[key] as? JsonPrimitive ?: return null

	return value.contentOrNull
}

private fun openedText(value: String) = OpenedMessage(
	text = value,
	replyAuthor = "",
	replyText = "",
	fileId = "",
	fileName = "",
	fileType = "",
	forwardFrom = "",
	forwardPhotoId = "",
)
