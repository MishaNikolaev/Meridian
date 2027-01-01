package com.nmichail.meridian.features.authorization.signin.presentation

import com.arkivanov.mvikotlin.core.store.Store
import com.nmichail.meridian.core.validation.password.PasswordValidationItem
import com.nmichail.meridian.core.validation.username.UsernameValidationItem

interface SignInStore : Store<SignInStore.Intent, SignInStore.State, SignInStore.Label> {

	sealed interface Intent {
		data class ChangeUsername(
			val value: String,
		) : Intent

		data class ChangePassword(
			val value: String,
		) : Intent

		data object Submit : Intent

		data object OpenRegistration : Intent

		data object OpenWorkspace : Intent

		data object NavigateBack : Intent
	}

	sealed interface State {
		data object Initial : State

		sealed interface Form : State {
			val username: UsernameValidationItem
			val password: PasswordValidationItem
		}

		data class Loading(
			override val username: UsernameValidationItem,
			override val password: PasswordValidationItem,
		) : Form

		data class Content(
			override val username: UsernameValidationItem,
			override val password: PasswordValidationItem,
		) : Form

		data class Error(
			override val username: UsernameValidationItem,
			override val password: PasswordValidationItem,
			val message: Int,
		) : Form
	}

	sealed interface Label {
		data object NavigateToHome : Label

		data object NavigateToRegistration : Label

		data object NavigateToWorkspace : Label

		data object NavigateBack : Label
	}
}