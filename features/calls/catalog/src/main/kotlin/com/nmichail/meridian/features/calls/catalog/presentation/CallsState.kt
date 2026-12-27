package com.nmichail.meridian.features.calls.catalog.presentation

import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRecord
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallsDestination
import com.nmichail.meridian.features.contacts.domain.entity.Contact
import com.nmichail.meridian.shared.calls.domain.entity.FinishedConference
import com.nmichail.meridian.features.calls.catalog.domain.entity.ConferencePerson
import com.nmichail.meridian.shared.calls.domain.entity.PlannedConference
import com.nmichail.meridian.shared.calls.domain.entity.PlannedGuest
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
		val slot: Int?,
		val busyPersons: List<BusyPerson>?,
		val freeSlots: List<Int>,
		val finished: List<FinishedConference>,
		val planned: List<PlannedConference>,
		val conferenceLink: String?,
		val conferencePhoto: String,
		val draftTitle: String,
		val lobbyTitle: String,
		val lobbyOrganizer: String,
		val lobbyHost: Boolean,
		val lobbyOpened: Boolean,
		val guests: List<PlannedGuest>,
		val candidates: List<ConferencePerson>,
		val guestQuery: String,
		val openedTitle: String,
		val selfId: String,
		val destination: CallsDestination,
		val contactList: List<Contact>,
	) : CallsState

	data class Error(
		val message: Int,
	) : CallsState
}