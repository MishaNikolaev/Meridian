package com.nmichail.meridian.features.person.presentation

import com.arkivanov.mvikotlin.core.store.Store

interface PersonStore : Store<PersonStore.Intent, PersonStore.State, PersonStore.Label> {

	sealed interface Intent {
		data class Load(
			val userId: String,
			val corporate: Boolean,
		) : Intent

		data object Back : Intent

		data object Write : Intent

		data object Call : Intent

		data object Video : Intent

		data object OpenManager : Intent

		data object DismissCannotOpenSelf : Intent
	}

	sealed interface State {
		val userId: String

		val corporate: Boolean

		val cannotOpenSelf: CannotOpenSelf?
			get() = null

		data class Initial(
			override val userId: String,
			override val corporate: Boolean,
		) : State

		data class Loading(
			override val userId: String,
			override val corporate: Boolean,
		) : State

		data class Content(
			override val userId: String,
			val name: String,
			val position: String,
			val department: String,
			val division: String,
			val office: String,
			val server: String,
			val status: String,
			val vacationUntil: String,
			val manager: String,
			val managerId: String,
			val email: String,
			val phone: String,
			val photo: String,
			val online: Boolean,
			val lastSeenAt: String,
			override val corporate: Boolean,
			override val cannotOpenSelf: CannotOpenSelf?,
		) : State

		data class Error(
			override val userId: String,
			override val corporate: Boolean,
			val message: Int,
		) : State
	}

	sealed interface CannotOpenSelf {
		data object Call : CannotOpenSelf

		data object Write : CannotOpenSelf
	}

	sealed interface Label {
		data object NavigateBack : Label

		data class NavigateToPerson(
			val userId: String,
			val corporate: Boolean,
		) : Label

		data class NavigateToConversation(
			val chatId: String,
			val title: String,
			val corporate: Boolean,
			val personId: String,
		) : Label

		data class NavigateToCall(
			val chatId: String,
			val title: String,
			val personId: String,
			val video: Boolean,
		) : Label
	}
}