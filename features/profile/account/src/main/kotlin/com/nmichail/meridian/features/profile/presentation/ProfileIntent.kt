package com.nmichail.meridian.features.profile.presentation

sealed interface ProfileIntent {
	data object LoadInitialData : ProfileIntent

	data object OpenAbout : ProfileIntent

	data object Logout : ProfileIntent

	data object StartStatus : ProfileIntent

	data class ChangeStatus(val value: String) : ProfileIntent

	data object SaveStatus : ProfileIntent

	class InstallPhoto(
		val bytes: ByteArray,
		val type: String,
	) : ProfileIntent

	data object DismissPhotoSaved : ProfileIntent

	data object OpenPlan : ProfileIntent

	data object OpenManager : ProfileIntent

	data class TogglePushSetting(
		val id: Int,
		val enabled: Boolean,
	) : ProfileIntent

	data object OpenNetworkSelection : ProfileIntent
}
