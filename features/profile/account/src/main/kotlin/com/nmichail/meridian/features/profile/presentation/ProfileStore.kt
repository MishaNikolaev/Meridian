package com.nmichail.meridian.features.profile.presentation

import com.arkivanov.mvikotlin.core.store.Store
import com.nmichail.meridian.shared.push.domain.entity.PushSettings

interface ProfileStore : Store<ProfileStore.Intent, ProfileStore.State, ProfileStore.Label> {

	sealed interface Intent {
		data object LoadInitialData : Intent

		data object OpenAbout : Intent

		data object Logout : Intent

		data object StartStatus : Intent

		data class ChangeStatus(val value: String) : Intent

		data object SaveStatus : Intent

		class InstallPhoto(
			val bytes: ByteArray,
			val type: String,
		) : Intent

		data object DismissPhotoSaved : Intent

		data object OpenPlan : Intent

		data object OpenManager : Intent

		data class TogglePushSetting(
			val id: Int,
			val enabled: Boolean,
		) : Intent

		data object OpenNetworkSelection : Intent
	}

	sealed interface State {
		data class Initial(
			val loggingOut: Boolean,
		) : State

		data class Loading(
			val loggingOut: Boolean,
		) : State

		data class Content(
			val name: String,
			val email: String,
			val status: String,
			val vacationUntil: String,
			val statusDraft: String?,
			val position: String,
			val department: String,
			val division: String,
			val manager: String,
			val managerId: String,
			val host: String,
			val photo: String,
			val userId: String,
			val online: Boolean,
			val lastSeenAt: String,
			val installing: Boolean,
			val savingStatus: Boolean,
			val photoSaved: Boolean,
			val loggingOut: Boolean,
			val pushSettings: List<PushSettings>,
			val updatingPushId: Int?,
		) : State

		data class Error(
			val message: Int,
			val loggingOut: Boolean,
		) : State
	}

	sealed interface Label {
		data object NavigateToAbout : Label

		data object NavigateToBusy : Label

		data object NavigateToNetworkSelection : Label

		data class NavigateToPerson(val userId: String) : Label

		data object NavigateToWorkspace : Label
	}
}