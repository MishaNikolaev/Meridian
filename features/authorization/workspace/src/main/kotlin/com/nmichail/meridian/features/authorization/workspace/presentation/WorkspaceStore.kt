package com.nmichail.meridian.features.authorization.workspace.presentation

import com.arkivanov.mvikotlin.core.store.Store

interface WorkspaceStore : Store<WorkspaceStore.Intent, WorkspaceStore.State, WorkspaceStore.Label> {

	sealed interface Intent {
		data class ChangeHost(
			val value: String,
		) : Intent

		data class ChangeEmail(
			val value: String,
		) : Intent

		data class ChangePassword(
			val value: String,
		) : Intent

		data object Submit : Intent

		data object OpenExternalSignIn : Intent

		data object NavigateBack : Intent

		data object OpenNetworkSelection : Intent

		data object DismissError : Intent
	}

	sealed interface State {
		data class Initial(
			val devEnabled: Boolean,
		) : State

		data class Loading(
			val host: String,
			val email: String,
			val password: String,
			val devEnabled: Boolean,
		) : State

		data class Content(
			val host: String,
			val email: String,
			val password: String,
			val devEnabled: Boolean,
			val submitting: Boolean,
		) : State

		data class Error(
			val host: String,
			val email: String,
			val password: String,
			val devEnabled: Boolean,
			val message: Int,
		) : State
	}

	sealed interface Label {
		data object NavigateToHome : Label

		data object NavigateToSignIn : Label

		data object NavigateToNetworkSelection : Label

		data object NavigateBack : Label
	}
}