package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.core.validation.search.ContainsSearchValidator
import com.nmichail.meridian.features.search.domain.entity.SearchMessage
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import javax.inject.Inject

class FilterSearchMessagesUseCase @Inject constructor() {

	operator fun invoke(
		chats: List<Chat>,
		query: String,
	): List<SearchMessage> = chats.filter { chat ->
		val text = chat.preview
		text.isNotEmpty() && text != chat.fileName && ContainsSearchValidator.contains(query, text)
	}.map { chat ->
		SearchMessage(
			chatId = chat.id,
			title = chat.title,
			text = chat.preview,
			sentAt = chat.sentAt,
			personId = chat.personId.orEmpty(),
			corporate = chat.corporate,
			direct = chat.type == ChatType.DIRECT,
		)
	}
}