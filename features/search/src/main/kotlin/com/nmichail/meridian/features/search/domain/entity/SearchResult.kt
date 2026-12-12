package com.nmichail.meridian.features.search.domain.entity

data class SearchResult(
	val people: List<SearchPerson>,
	val chats: List<SearchChat>,
	val messages: List<SearchMessage>,
	val files: List<SearchFile>,
)