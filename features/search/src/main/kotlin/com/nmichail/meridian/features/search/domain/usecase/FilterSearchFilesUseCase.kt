package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.core.validation.search.ContainsSearchValidator
import com.nmichail.meridian.features.search.domain.entity.SearchFile
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import javax.inject.Inject

class FilterSearchFilesUseCase @Inject constructor() {

	operator fun invoke(
		chats: List<Chat>,
		query: String,
	): List<SearchFile> = chats.filter { chat ->
		chat.fileName.isNotEmpty() && ContainsSearchValidator.contains(query, chat.fileName)
	}.map { chat ->
		SearchFile(
			chatId = chat.id,
			title = chat.title,
			fileName = chat.fileName,
			sentAt = chat.sentAt,
			personId = chat.personId.orEmpty(),
			corporate = chat.corporate,
			direct = chat.type == ChatType.DIRECT,
		)
	}
}