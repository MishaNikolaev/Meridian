package com.nmichail.meridian.features.groups.presentation

import com.arkivanov.mvikotlin.core.store.Store
import com.nmichail.meridian.core.validation.displayName.DisplayNameValidationItem
import com.nmichail.meridian.core.validation.username.UsernameValidationItem
import com.nmichail.meridian.shared.chat.domain.entity.ChatPerson

interface GroupStore : Store<GroupStore.Intent, GroupStore.State, GroupStore.Label> {

	sealed interface Intent {
		data object Load : Intent

		data class Open(
			val chatId: String,
			val title: String,
			val description: String,
		) : Intent

		data class ChangeTitle(
			val title: String,
		) : Intent

		data class ChangeDescription(
			val description: String,
		) : Intent

		data class ChangeLogin(
			val login: String,
		) : Intent

		data object OpenMembers : Intent

		data object AddMember : Intent

		data class RemoveMember(
			val userId: String,
		) : Intent

		data object Submit : Intent

		class InstallPhoto(
			val bytes: ByteArray,
			val type: String,
		) : Intent

		data object NavigateBack : Intent
	}

	sealed interface State {
		data object Initial : State

		data class Loading(
			val content: Content,
		) : State

		data class Content(
			val title: DisplayNameValidationItem,
			val description: String,
			val login: UsernameValidationItem,
			val adding: Boolean,
			val members: List<ChatPerson>,
			val photo: String,
			val editing: Boolean,
			val chatId: String,
			val uploading: Boolean,
		) : State

		data class Error(
			val content: Content,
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

		data class Saved(
			val title: String,
			val description: String,
		) : Label
	}
}