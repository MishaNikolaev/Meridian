package com.nmichail.meridian.features.search.presentation

import com.arkivanov.mvikotlin.core.store.Store
import com.nmichail.meridian.features.search.domain.entity.SearchFile
import com.nmichail.meridian.features.search.domain.entity.SearchMessage
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.contacts.domain.entity.Contact

enum class SearchSection {
	ALL,
	CHATS,
	PEOPLE,
	TEXT,
	FILES,
}

interface SearchStore : Store<SearchStore.Intent, SearchStore.State, SearchStore.Label> {

	sealed interface Intent {
		data object Load : Intent

		data class LoadPhoto(val userId: String) : Intent

		data class ChangeQuery(
			val query: String,
		) : Intent

		data class ChangeSection(
			val section: SearchSection,
		) : Intent

		data object Submit : Intent

		data class OpenRecent(
			val query: String,
		) : Intent

		data class RemoveRecent(
			val query: String,
		) : Intent

		data class OpenChat(
			val chatId: String,
			val title: String,
			val corporate: Boolean,
			val personId: String,
		) : Intent

		data class OpenPerson(
			val id: String,
			val userId: String,
			val name: String,
			val phone: String,
			val photo: String,
			val corporate: Boolean,
		) : Intent

		data object NavigateBack : Intent
	}

	sealed interface State {
		data object Initial : State

		data object Loading : State

		data class Content(
			val query: String,
			val section: SearchSection,
			val recent: List<String>,
			val persons: List<Contact>,
			val searchChats: List<Chat>,
			val people: List<Contact>,
			val chats: List<Chat>,
			val messages: List<SearchMessage>,
			val files: List<SearchFile>,
			val photoId: Map<String, String>,
		) : State

		data class Error(
			val message: Int,
		) : State
	}

	sealed interface Label {
		data object NavigateBack : Label

		data class NavigateToConversation(
			val chatId: String,
			val title: String,
			val corporate: Boolean,
			val personId: String,
		) : Label

		data class NavigateToPerson(
			val userId: String,
			val corporate: Boolean,
		) : Label

		data class NavigateToAccount(
			val id: String,
			val name: String,
			val phone: String,
			val photo: String,
		) : Label
	}
}