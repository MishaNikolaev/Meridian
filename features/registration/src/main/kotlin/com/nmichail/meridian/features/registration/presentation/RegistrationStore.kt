package com.nmichail.meridian.features.registration.presentation

import com.arkivanov.mvikotlin.core.store.Store
import com.nmichail.meridian.core.validation.displayName.DisplayNameValidationItem
import com.nmichail.meridian.core.validation.password.PasswordValidationItem
import com.nmichail.meridian.core.validation.username.UsernameValidationItem

interface RegistrationStore : Store<RegistrationStore.Intent, RegistrationStore.State, RegistrationStore.Label> {

	sealed interface Intent {
		data class ChangeUsername(
			val value: String,
		) : Intent

		data class ChangeDisplayName(
			val value: String,
		) : Intent

		data class ChangePassword(
			val value: String,
		) : Intent

		data object Submit : Intent

		data object OpenSignIn : Intent

		data object OpenWorkspace : Intent

		data object NavigateBack : Intent
	}

	sealed interface State {
		data object Initial : State

		data class Loading(
			val username: UsernameValidationItem,
			val displayName: DisplayNameValidationItem,
			val password: PasswordValidationItem,
		) : State

		data class Content(
			val username: UsernameValidationItem,
			val displayName: DisplayNameValidationItem,
			val password: PasswordValidationItem,
		) : State

		data class Error(
			val username: UsernameValidationItem,
			val displayName: DisplayNameValidationItem,
			val password: PasswordValidationItem,
			val message: Int,
		) : State
	}

	sealed interface Label {
		data object NavigateToHome : Label

		data object NavigateToSignIn : Label

		data object NavigateToWorkspace : Label

		data object NavigateBack : Label
	}
}