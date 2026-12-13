package com.nmichail.meridian.features.search.presentation

import com.nmichail.meridian.features.search.domain.entity.SearchChat
import com.nmichail.meridian.features.search.domain.entity.SearchFile
import com.nmichail.meridian.features.search.domain.entity.SearchMessage
import com.nmichail.meridian.features.search.domain.entity.SearchPerson

enum class SearchSection {
	ALL,
	CHATS,
	PEOPLE,
	TEXT,
	FILES,
}

sealed interface SearchState {

	data object Initial : SearchState

	data object Loading : SearchState

	data class Content(
		val query: String,
		val section: SearchSection,
		val recent: List<String>,
		val persons: List<SearchPerson>,
		val searchChats: List<SearchChat>,
		val people: List<SearchPerson>,
		val chats: List<SearchChat>,
		val messages: List<SearchMessage>,
		val files: List<SearchFile>,
		val photoId: Map<String, String>,
	) : SearchState

	data class Error(
		val message: Int,
	) : SearchState
}