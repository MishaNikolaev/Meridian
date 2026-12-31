package com.nmichail.meridian.features.groups.info.presentation.file

import com.nmichail.meridian.shared.chat.domain.entity.ChatLine

data class GroupFile(
	val id: String,
	val name: String,
	val type: String,
	val sentAt: String? = null,
)

internal fun savedFile(line: ChatLine): GroupFile? {
	if (line.deleted || line.fileId.isEmpty()) {
		return null
	}

	return GroupFile(id = line.fileId, name = line.fileName, type = line.fileType, sentAt = line.sentAt)
}
