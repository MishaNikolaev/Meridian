package com.nmichail.meridian.features.calls.catalog.presentation

import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRecord
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallsDestination
import com.nmichail.meridian.shared.calls.domain.entity.FinishedConference
import com.nmichail.meridian.shared.calls.domain.entity.PlannedConference
import com.nmichail.meridian.shared.busy.domain.entity.BusyPerson

sealed interface CallsState {
	data object Initial : CallsState

	data object Loading : CallsState

	data class Content(
		val page: CallPage,
		val calls: List<CallRecord>,
		val screen: CallsDestination,
		val conferenceCode: String?,
		val day: Int,
		val people: List<BusyPerson>?,
		val finished: List<FinishedConference>,
		val planned: List<PlannedConference>,
		val conferenceLink: String?,
		val conferencePhoto: String,
		val lobbyTitle: String,
		val lobbyOrganizer: String,
	) : CallsState

	data class Error(
		val message: Int,
	) : CallsState
}