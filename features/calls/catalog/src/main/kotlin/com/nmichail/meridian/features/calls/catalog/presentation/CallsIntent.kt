package com.nmichail.meridian.features.calls.catalog.presentation

import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRecord
import com.nmichail.meridian.shared.calls.domain.entity.FinishedConference

sealed interface CallsIntent {
	data object LoadInitialData : CallsIntent

	data class OpenPage(val page: CallPage) : CallsIntent

	data object OpenStart : CallsIntent

	data object OpenPlan : CallsIntent

	data object OpenFind : CallsIntent

	data object OpenPeople : CallsIntent

	data class ChangeGuestQuery(val query: String) : CallsIntent

	data class PickGuest(val userId: String) : CallsIntent

	data class OpenMeeting(val title: String) : CallsIntent

	data class SavePlan(
		val title: String,
		val details: String,
		val startsAt: Long,
		val endsAt: Long,
		val record: Boolean,
	) : CallsIntent

	data object ArchivePassed : CallsIntent

	data class OpenLobby(val code: String) : CallsIntent

	data class InstallPhoto(val bytes: ByteArray, val type: String) : CallsIntent

	data class ChangeDraftTitle(val title: String) : CallsIntent

	data object Back : CallsIntent

	data class PickDay(val index: Int) : CallsIntent

	data class PickSlot(val index: Int) : CallsIntent

	data class AddFinished(val item: FinishedConference) : CallsIntent

	data class OpenCall(val call: CallRecord) : CallsIntent
}