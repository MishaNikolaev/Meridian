package com.nmichail.meridian.features.search.presentation

sealed interface SearchIntent {

	data object Load : SearchIntent

	data class LoadPhoto(val userId: String) : SearchIntent

	data class ChangeQuery(
		val query: String,
	) : SearchIntent

	data class ChangeSection(
		val section: SearchSection,
	) : SearchIntent

	data object Submit : SearchIntent

	data class OpenRecent(
		val query: String,
	) : SearchIntent

	data class RemoveRecent(
		val query: String,
	) : SearchIntent

	data class OpenChat(
		val chatId: String,
		val title: String,
		val corporate: Boolean,
		val personId: String,
	) : SearchIntent

	data class OpenPerson(
		val id: String,
		val userId: String,
		val name: String,
		val phone: String,
		val photo: String,
		val corporate: Boolean,
	) : SearchIntent

	data object NavigateBack : SearchIntent
}