package com.nmichail.meridian.features.profile.presentation

import com.nmichail.meridian.shared.push.domain.entity.PushSettings

sealed interface ProfileState {
	data class Initial(
		val loggingOut: Boolean,
	) : ProfileState

	data class Loading(
		val loggingOut: Boolean,
	) : ProfileState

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
	) : ProfileState

	data class Error(
		val message: Int,
		val loggingOut: Boolean,
	) : ProfileState
}
