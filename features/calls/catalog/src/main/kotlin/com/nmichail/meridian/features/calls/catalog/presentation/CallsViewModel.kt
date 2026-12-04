package com.nmichail.meridian.features.calls.catalog.presentation

import android.os.SystemClock
import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.NoteFacesUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.UploadPhotoUseCase
import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallsDestination
import com.nmichail.meridian.shared.calls.domain.entity.PlannedConference
import com.nmichail.meridian.features.calls.catalog.domain.usecase.LoadCallsUseCase
import com.nmichail.meridian.features.calls.catalog.domain.usecase.ReadFinishedConferencesUseCase
import com.nmichail.meridian.features.calls.catalog.domain.usecase.ReadPlannedConferencesUseCase
import com.nmichail.meridian.features.calls.catalog.domain.usecase.SaveFinishedConferencesUseCase
import com.nmichail.meridian.features.calls.catalog.domain.usecase.SavePlannedConferencesUseCase
import com.nmichail.meridian.shared.calls.domain.entity.FinishedConference
import com.nmichail.meridian.features.calls.conference.di.ConferenceComponentHolder
import com.nmichail.meridian.features.calls.conference.presentation.ConferenceIntent
import com.nmichail.meridian.features.calls.conference.presentation.ConferenceState
import com.nmichail.meridian.shared.busy.domain.usecase.LoadBusyPeopleUseCase
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.Job

class CallsViewModel @Inject constructor(
	private val loadBusyPeopleUseCase: LoadBusyPeopleUseCase,
	private val loadCallsUseCase: LoadCallsUseCase,
	private val getUserIdUseCase: GetUserIdUseCase,
	private val noteFacesUseCase: NoteFacesUseCase,
	private val errorDelegate: ErrorDelegate,
	private val networkConfig: NetworkConfig,
	private val router: CallsRouter,
	private val readFinishedConferencesUseCase: ReadFinishedConferencesUseCase,
	private val saveFinishedConferencesUseCase: SaveFinishedConferencesUseCase,
	private val readPlannedConferencesUseCase: ReadPlannedConferencesUseCase,
	private val savePlannedConferencesUseCase: SavePlannedConferencesUseCase,
	private val loadPhotoUseCase: LoadPhotoUseCase,
	private val uploadPhotoUseCase: UploadPhotoUseCase,
) : BaseViewModel<CallsState, CallsIntent, Nothing>() {

	private var historyJob: Job? = null
	private var openedTitle = ""

	override fun initState(): CallsState = CallsState.Initial

	override fun applyIntent(intent: CallsIntent) {
		when (intent) {
			is CallsIntent.LoadInitialData -> handleLoadInitialData()
			is CallsIntent.OpenPage        -> handlePage(intent.page)
			is CallsIntent.OpenStart       -> handleScreen(CallsDestination.Start)
			is CallsIntent.OpenPlan        -> handleScreen(CallsDestination.Plan)
			is CallsIntent.OpenFind        -> handleFind()
			is CallsIntent.OpenMeeting     -> handleStartMeeting(intent.title)
			is CallsIntent.SavePlan        -> handlePlan(intent.title, intent.details)
			is CallsIntent.OpenLobby       -> handleLobby(intent.code)
			is CallsIntent.InstallPhoto    -> handleInstall(intent.bytes, intent.type)
			is CallsIntent.PickDay         -> handleLoad(intent.index)
			is CallsIntent.Back            -> handleBack()
			is CallsIntent.AddFinished     -> handleFinished()
		}
	}

	private fun handleLoadInitialData() {
		if (historyJob?.isActive == true) {
			return
		}
		if (state.value !is CallsState.Content) {
			setState(CallsState.Loading)
		}
		historyJob = launchTry {
			val userId = getUserIdUseCase().orEmpty()
			val calls = loadCallsUseCase()
			val finished = readFinishedConferencesUseCase(userId)
			val planned = readPlannedConferencesUseCase(userId)
			when (val current = state.value) {
				is CallsState.Content -> setState(
					current.copy(
						calls = calls,
						finished = current.finished.ifEmpty { finished },
						planned = current.planned.ifEmpty { planned },
					),
				)

				else                  -> setState(
					CallsState.Content(
						page = CallPage.Conferences,
						calls = calls,
						screen = CallsDestination.List,
						conferenceCode = null,
						day = 0,
						people = null,
						finished = finished,
						planned = planned,
						conferenceLink = null,
						conferencePhoto = "",
						lobbyTitle = "",
						lobbyOrganizer = "",
					),
				)
			}
			noteFacesUseCase(calls.map { call -> call.personId })
		} catch { error ->
			if (state.value is CallsState.Content) {
				errorDelegate.processNonBlockingError(error)
				return@catch
			}
			setState(CallsState.Error(message = error.userMessage()))
		}
	}

	private fun handlePage(next: CallPage) {
		val current = state.value as? CallsState.Content ?: return
		if (current.page == next) {
			return
		}
		setState(current.copy(page = next))
	}

	private fun handleScreen(screen: CallsDestination) {
		val current = state.value as? CallsState.Content ?: return
		val code = UUID.randomUUID().toString()
		setState(
			current.copy(
				screen = screen,
				conferenceCode = code,
				conferenceLink = networkConfig.conferenceLink(code),
				conferencePhoto = "",
			),
		)
		router.openForm()
	}

	private fun handleFind() {
		val current = state.value as? CallsState.Content ?: return
		setState(
			current.copy(
				screen = CallsDestination.Find,
				people = null,
			),
		)
		handleLoad(current.day)
	}

	private fun handleStartMeeting(title: String) {
		val current = state.value as? CallsState.Content
		val draft = current?.conferenceCode
		val code = draft ?: UUID.randomUUID().toString()

		openedTitle = title.trim()
		val photo = current?.conferencePhoto.orEmpty()
		ConferenceComponentHolder.conferenceViewModel().applyIntent(
			ConferenceIntent.OpenMeeting(title = openedTitle, code = code, photoId = photo),
		)
		if (current != null) {
			setState(
				current.copy(
					screen = CallsDestination.List,
					conferenceCode = null,
					conferenceLink = null,
					conferencePhoto = "",
				),
			)
		}
		router.openConference(code, openedTitle, photo)
	}

	private fun handlePlan(title: String, details: String) {
		val current = state.value as? CallsState.Content ?: return
		val item = PlannedConference(
			code = current.conferenceCode ?: UUID.randomUUID().toString(),
			title = title.trim(),
			details = details,
			photoId = current.conferencePhoto,
		)

		val next = listOf(item) + current.planned
		savePlannedConferencesUseCase(getUserIdUseCase().orEmpty(), next)
		setState(
			current.copy(
				screen = CallsDestination.List,
				planned = next,
				conferenceCode = null,
				conferenceLink = null,
				conferencePhoto = "",
			),
		)
		router.navigateBack()
	}

	private fun handleLobby(code: String) {
		val current = state.value as? CallsState.Content ?: return
		val item = current.planned.find { conference -> conference.code == code } ?: return
		setState(
			current.copy(
				screen = CallsDestination.Meeting,
				conferenceCode = item.code,
				conferenceLink = networkConfig.conferenceLink(item.code),
				lobbyTitle = item.title,
				lobbyOrganizer = "",
			),
		)
		router.openForm()
		launchTry {
			val name = loadPhotoUseCase(getUserIdUseCase().orEmpty())?.name.orEmpty()
			val content = state.value as? CallsState.Content ?: return@launchTry
			if (content.screen != CallsDestination.Meeting || content.conferenceCode != item.code) {
				return@launchTry
			}

			setState(content.copy(lobbyOrganizer = name))
		} catch { error ->
			errorDelegate.processNonBlockingError(error)
		}
	}

	private fun handleInstall(bytes: ByteArray, type: String) {
		if (state.value !is CallsState.Content) {
			return
		}
		launchTry {
			val photoId = uploadPhotoUseCase(bytes, type)
			val content = state.value as? CallsState.Content ?: return@launchTry
			setState(content.copy(conferencePhoto = photoId))
		} catch { error ->
			errorDelegate.processNonBlockingError(error)
		}
	}

	private fun handleLoad(day: Int) {
		if (day !in 0 until PLAN_DAYS) {
			return
		}
		val current = state.value as? CallsState.Content ?: return
		setState(current.copy(day = day, people = null))

		launchTry {
			val people = loadBusyPeopleUseCase(planDate(day))
			val content = state.value as? CallsState.Content ?: return@launchTry
			if (content.day != day) {
				return@launchTry
			}

			setState(content.copy(people = people))
		} catch { error ->
			val content = state.value as? CallsState.Content ?: return@catch
			if (content.day != day) {
				return@catch
			}

			errorDelegate.processNonBlockingError(error)
		}
	}

	private fun handleBack() {
		val current = state.value as? CallsState.Content ?: return
		if (current.screen == CallsDestination.Find) {
			setState(current.copy(screen = CallsDestination.Plan))
			return
		}
		if (current.screen == CallsDestination.Meeting) {
			setState(
				current.copy(
					screen = CallsDestination.List,
					conferenceCode = null,
					conferenceLink = null,
					lobbyTitle = "",
					lobbyOrganizer = "",
				),
			)

			router.navigateBack()
			return
		}
		val form = current.screen == CallsDestination.Start || current.screen == CallsDestination.Plan
		setState(current.copy(screen = CallsDestination.List, conferenceCode = null, conferenceLink = null))
		if (form) {
			router.navigateBack()
		}
	}

	private fun handleFinished() {
		val conference = ConferenceComponentHolder.conferenceViewModel().state.value as? ConferenceState.Content
			?: return
		val content = state.value as? CallsState.Content
		val endedAt = System.currentTimeMillis()
		val duration = (SystemClock.elapsedRealtime() - conference.media.connectedAt).coerceAtLeast(0)
		val userId = getUserIdUseCase().orEmpty()
		val next = listOf(
			FinishedConference(
				title = conference.title.ifBlank { openedTitle },
				participants = conference.media.participants.size + 1,
				startedAt = endedAt - duration,
				endedAt = endedAt,
				photoId = conference.photoId,
				faces = listOfNotNull(conference.profile?.photoId?.ifBlank { null }) +
					conference.media.participants.mapNotNull { participant ->
						conference.participantProfiles[participant.userId]?.photoId?.ifBlank { null }
					},
			),
		) + (content?.finished ?: readFinishedConferencesUseCase(userId))
		saveFinishedConferencesUseCase(userId, next)
		if (content != null) {
			setState(content.copy(finished = next))
		}
	}
}