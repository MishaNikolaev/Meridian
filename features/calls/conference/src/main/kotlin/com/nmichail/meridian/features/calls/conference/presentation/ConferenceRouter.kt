package com.nmichail.meridian.features.calls.conference.presentation

interface ConferenceRouter {
	fun openConference(code: String)

	fun closeConference()
}