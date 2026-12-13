package com.nmichail.meridian.features.conversation.presentation.file

import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.chat.presentation.asFile
import com.nmichail.meridian.shared.chat.presentation.mediaType

internal fun ChatLine.photoOnly(): Boolean = photo() && (text.isEmpty() || text == fileName)

internal fun ChatLine.photoWithText(): Boolean = photo() && text.isNotEmpty() && text != fileName

private fun ChatLine.photo(): Boolean {
	val image = fileType.mediaType().startsWith("image/") && !fileType.asFile()
	return image && fileId.isNotEmpty() && !deleted
}