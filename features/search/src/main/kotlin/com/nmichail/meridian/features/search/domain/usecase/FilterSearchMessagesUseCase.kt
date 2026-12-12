package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.core.validation.search.ContainsSearchValidator
import com.nmichail.meridian.features.search.domain.entity.SearchChat
import com.nmichail.meridian.features.search.domain.entity.SearchMessage
import javax.inject.Inject

class FilterSearchMessagesUseCase @Inject constructor() {

	operator fun invoke(
		chats: List<SearchChat>,
		query: String,
	): List<SearchMessage> = chats.filter { chat ->
		val text = chat.lastMessage
		text.isNotEmpty() && text != chat.fileName && ContainsSearchValidator.contains(query, text)
	}.map { chat ->
		SearchMessage(
			chatId = chat.id,
			title = chat.title,
			text = chat.lastMessage,
			sentAt = chat.sentAt,
			personId = chat.personId,
			corporate = chat.corporate,
			direct = chat.direct,
		)
	}
}