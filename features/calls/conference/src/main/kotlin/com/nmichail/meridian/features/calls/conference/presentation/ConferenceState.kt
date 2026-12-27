package com.nmichail.meridian.features.calls.conference.presentation

import com.nmichail.meridian.component.photopicker.domain.entity.PersonPhoto
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceMedia

sealed interface ConferenceState {

	data object Initial : ConferenceState

	data class Loading(
		val title: String,
		val code: String,
		val profile: PersonPhoto?,
		val participantProfiles: Map<String, PersonPhoto?>,
		val minimized: Boolean,
		val photoId: String,
	) : ConferenceState

	data class Content(
		val title: String,
		val code: String,
		val profile: PersonPhoto?,
		val participantProfiles: Map<String, PersonPhoto?>,
		val media: ConferenceMedia,
		val minimized: Boolean,
		val photoId: String,
		val recording: Boolean,
	) : ConferenceState

	data class Error(
		val message: Int,
	) : ConferenceState
}