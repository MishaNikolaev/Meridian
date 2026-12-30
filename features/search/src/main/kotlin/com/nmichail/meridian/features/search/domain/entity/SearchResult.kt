package com.nmichail.meridian.features.search.domain.entity

import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.contacts.domain.entity.Contact

data class SearchResult(
	val people: List<Contact>,
	val chats: List<Chat>,
	val messages: List<SearchMessage>,
	val files: List<SearchFile>,
)
