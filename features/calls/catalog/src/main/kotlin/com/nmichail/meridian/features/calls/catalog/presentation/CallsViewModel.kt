package com.nmichail.meridian.features.calls.catalog.presentation

import android.os.SystemClock
import com.nmichail.meridian.features.calls.catalog.domain.entity.ConferencePerson
import com.nmichail.meridian.features.contacts.domain.usecase.FilterContactsUseCase
import com.nmichail.meridian.features.contacts.domain.usecase.LoadContactsUseCase
import com.nmichail.meridian.features.contacts.domain.usecase.MatchContactsUseCase
import com.nmichail.meridian.shared.calls.domain.entity.PlannedGuest
import com.nmichail.meridian.shared.organization.domain.usecase.ReadOrganizationMembersUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.NoteFacesUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.UploadPhotoUseCase
import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRecord
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallsDestination
import com.nmichail.meridian.shared.calls.domain.entity.PlannedConference
import com.nmichail.meridian.shared.calls.domain.entity.passed
import com.nmichail.meridian.shared.calls.domain.entity.plusPassed
import com.nmichail.meridian.shared.calls.domain.entity.upcoming
import com.nmichail.meridian.features.calls.catalog.domain.usecase.LoadCallsUseCase
import com.nmichail.meridian.features.calls.catalog.domain.usecase.ReadFinishedConferencesUseCase
import com.nmichail.meridian.features.calls.catalog.domain.usecase.ReadPlannedConferencesUseCase
import com.nmichail.meridian.features.calls.catalog.domain.usecase.SaveFinishedConferencesUseCase
import com.nmichail.meridian.features.calls.catalog.domain.usecase.SavePlannedConferencesUseCase
import com.nmichail.meridian.shared.calls.domain.entity.FinishedConference
import com.nmichail.meridian.features.calls.conference.di.ConferenceComponentHolder
import com.nmichail.meridian.features.calls.conference.presentation.ConferenceIntent
import com.nmichail.meridian.features.calls.conference.presentation.ConferenceState
import com.nmichail.meridian.shared.busy.domain.entity.BusyPerson
import com.nmichail.meridian.shared.busy.domain.usecase.LoadBusyPeopleUseCase
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import java.time.LocalTime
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
	private val uploadPhotoUseCase: UploadPhotoUseCase,
	private val loadContactsUseCase: LoadContactsUseCase,
	private val readOrganizationMembersUseCase: ReadOrganizationMembersUseCase,
	private val matchContactsUseCase: MatchContactsUseCase,
	private val filterContactsUseCase: FilterContactsUseCase,
) : BaseViewModel<CallsState, CallsIntent, Nothing>() {

	private var historyJob: Job? = null

	override fun initState(): CallsState = CallsState.Initial

	override fun applyIntent(intent: CallsIntent) {
		when (intent) {
			is CallsIntent.LoadInitialData  -> handleLoadInitialData()
			is CallsIntent.OpenPage         -> handlePage(intent.page)
			is CallsIntent.OpenStart        -> handleScreen(CallsDestination.Start)
			is CallsIntent.OpenPlan         -> handleScreen(CallsDestination.Plan)
			is CallsIntent.OpenFind         -> handleFind()
			is CallsIntent.OpenPeople       -> handleOpenPeople()
			is CallsIntent.ChangeGuestQuery -> handleGuestQuery(intent.query)
			is CallsIntent.PickGuest        -> handlePickGuest(intent.userId)
			is CallsIntent.OpenMeeting      -> handleStartMeeting(intent.title)
			is CallsIntent.SavePlan         -> handlePlan(intent.title, intent.details, intent.startsAt, intent.endsAt)
			is CallsIntent.ArchivePassed    -> handleArchive()
			is CallsIntent.OpenLobby        -> handleLobby(intent.code)
			is CallsIntent.InstallPhoto     -> handleInstall(intent.bytes, intent.type)
			is CallsIntent.ChangeDraftTitle -> handleDraftTitle(intent.title)
			is CallsIntent.PickDay          -> handleLoad(intent.index)
			is CallsIntent.PickSlot         -> handlePickSlot(intent.index)
			is CallsIntent.Back             -> handleBack()
			is CallsIntent.AddFinished      -> handleFinished()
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
				is CallsState.Content -> {
					val codes = planned.map { conference -> conference.code }.toSet()
					val merged = planned + current.planned.filter { conference -> conference.code !in codes }
					val now = System.currentTimeMillis()
					val currentFinished = current.finished.ifEmpty { finished }
					val done = currentFinished.plusPassed(merged.passed(now))
					if (done.size != currentFinished.size) {
						saveFinishedConferencesUseCase(userId, done)
					}
					setState(current.copy(calls = calls, finished = done, planned = merged.upcoming(now)))
				}

				else                  -> {
					val now = System.currentTimeMillis()
					val done = finished.plusPassed(planned.passed(now))
					if (done.size != finished.size) {
						saveFinishedConferencesUseCase(userId, done)
					}
					setState(
						CallsState.Content(
							page = CallPage.Conferences,
							calls = calls,
							screen = CallsDestination.List,
							conferenceCode = null,
							day = 0,
							slot = null,
							busyPersons = null,
							finished = done,
							planned = planned.upcoming(now),
							conferenceLink = null, conferencePhoto = "", draftTitle = "",
							lobbyTitle = "", lobbyOrganizer = "", lobbyHost = true,
							guests = emptyList(), candidates = emptyList(), guestQuery = "",
							openedTitle = "", destination = CallsDestination.Start, contactList = emptyList(),
						),
					)
				}
			}
			loadCallPhotos(calls)
		} catch { error ->
			if (state.value is CallsState.Content) {
				errorDelegate.processNonBlockingError(error)
				return@catch
			}
			setState(CallsState.Error(message = error.userMessage()))
		}
	}

	private suspend fun loadCallPhotos(calls: List<CallRecord>) {
		val personId = calls.mapNotNull { call ->
			call.personId.takeIf { it.isNotEmpty() && call.chatType == ChatType.DIRECT && call.photoId.isEmpty() }
		}.distinct()

		if (personId.isEmpty()) {
			return
		}

		val photoId = noteFacesUseCase(personId)
		val current = state.value as? CallsState.Content ?: return
		val updated = current.calls.map { call ->
			val photoId = photoId[call.personId].orEmpty()
			if (call.chatType == ChatType.DIRECT && call.photoId.isEmpty() && photoId.isNotEmpty()) {
				call.copy(photoId = photoId)
			} else {
				call
			}
		}
		setState(current.copy(calls = updated))
	}

	private fun handlePage(next: CallPage) {
		val current = state.value as? CallsState.Content ?: return
		if (current.page == next) {
			return
		}
		setState(current.copy(page = next))
		if (next == CallPage.Missed) {
			handleLoadInitialData()
		}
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
				draftTitle = "",
				day = 0,
				slot = null,
				busyPersons = null,
				guests = emptyList(),
				candidates = emptyList(),
				guestQuery = "",
			),
		)
		router.openForm()
	}

	private fun handleFind() {
		val current = state.value as? CallsState.Content ?: return
		setState(
			current.copy(
				screen = CallsDestination.Find,
				busyPersons = null,
			),
		)
		handleLoad(current.day)
	}

	private fun handleStartMeeting(title: String) {
		val current = state.value as? CallsState.Content
		val draft = current?.conferenceCode
		val code = draft ?: UUID.randomUUID().toString()

		val planned = current?.planned?.find { conference -> conference.code == current.conferenceCode }
		val openedTitle = title.trim().ifBlank { planned?.title.orEmpty() }
		val photo = current?.conferencePhoto?.ifBlank { null } ?: planned?.photoId.orEmpty()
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
					guests = emptyList(),
					candidates = emptyList(),
					guestQuery = "",
					openedTitle = openedTitle,
				),
			)
		}
		router.openConference(code, openedTitle, photo)
	}

	private fun handlePlan(title: String, details: String, startsAt: Long, endsAt: Long) {
		val current = state.value as? CallsState.Content ?: return
		val slot = current.slot
		if (slot != null && slot in passedSlots(current.day, LocalTime.now())) {
			return
		}
		val userId = getUserIdUseCase().orEmpty()
		val item = PlannedConference(
			code = current.conferenceCode ?: UUID.randomUUID().toString(),
			title = title.trim(),
			details = details,
			photoId = current.conferencePhoto,
			organizerId = userId,
			guests = current.guests,
			startsAt = startsAt,
			endsAt = endsAt,
		)

		val next = (listOf(item) + current.planned).upcoming(System.currentTimeMillis())
		launchTry {
			savePlannedConferencesUseCase(userId, next)
			val latest = state.value as? CallsState.Content ?: return@launchTry
			setState(
				latest.copy(
					screen = CallsDestination.List,
					planned = next,
					conferenceCode = null,
					conferenceLink = null,
					conferencePhoto = "",
					guests = emptyList(),
					candidates = emptyList(),
					guestQuery = "",
				),
			)
			router.navigateBack()
		} catch { error ->
			errorDelegate.processNonBlockingError(error)
		}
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
				lobbyHost = item.organizerId.isBlank() || item.organizerId == getUserIdUseCase().orEmpty(),
			),
		)
		router.openForm()
	}

	private fun handleDraftTitle(title: String) {
		val current = state.value as? CallsState.Content ?: return
		setState(current.copy(draftTitle = title))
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
		setState(current.copy(day = day, busyPersons = null))

		launchTry {
			val busyPersons = loadBusyPeopleUseCase(planDate(day))
			val content = state.value as? CallsState.Content ?: return@launchTry
			if (content.day != day) {
				return@launchTry
			}

			val user = getUserIdUseCase().orEmpty()
			val busyPersonsById = busyPersons.associateBy { person -> person.userId }
			val organizer = listOfNotNull(busyPersonsById[user])
			val guests = content.guests.filter { guest -> guest.userId != user }.map { guest ->
				busyPersonsById[guest.userId] ?: BusyPerson(userId = guest.userId, name = guest.name, slots = emptySet())
			}
			val busyPersonIds = organizer.map { person -> person.userId } + guests.map { person -> person.userId }
			setState(
				content.copy(
					busyPersons = organizer + guests + busyPersons.filter { person -> person.userId !in busyPersonIds },
				),
			)
		} catch { error ->
			val content = state.value as? CallsState.Content ?: return@catch
			if (content.day != day) {
				return@catch
			}

			errorDelegate.processNonBlockingError(error)
		}
	}

	private fun handlePickSlot(index: Int) {
		val current = state.value as? CallsState.Content ?: return
		if (index !in planSlotLabels.indices || index in passedSlots(current.day, LocalTime.now())) {
			return
		}

		setState(
			current.copy(
				screen = CallsDestination.Plan,
				slot = index
			)
		)
	}

	private fun handleOpenPeople() {
		val current = state.value as? CallsState.Content ?: return
		if (current.screen != CallsDestination.Start && current.screen != CallsDestination.Plan) {
			return
		}

		setState(
			current.copy(
				screen = CallsDestination.People,
				destination = current.screen,
				guestQuery = "",
			),
		)

		launchTry {
			val matched = matchContactsUseCase(
				contacts = loadContactsUseCase(),
				members = readOrganizationMembersUseCase(),
			)

			val content = state.value as? CallsState.Content ?: return@launchTry
			if (content.screen != CallsDestination.People) {
				return@launchTry
			}

			val next = content.copy(
				contactList = matched.filter { contact -> contact.corporate && contact.userId.isNotEmpty() },
			)

			val userId = getUserIdUseCase().orEmpty()
			setState(
				next.copy(
					candidates = filterContactsUseCase(next.contactList, next.guestQuery)
						.filter { contact -> contact.userId != userId }
						.map { contact ->
							ConferencePerson(
								userId = contact.userId,
								name = contact.name,
								photo = contact.photo,
							)
						},
				),
			)
		} catch { error ->
			errorDelegate.processNonBlockingError(error)
		}
	}

	private fun handleGuestQuery(value: String) {
		val current = state.value as? CallsState.Content ?: return
		if (current.screen != CallsDestination.People) {
			return
		}

		val next = current.copy(guestQuery = value)
		val userId = getUserIdUseCase().orEmpty()
		setState(
			next.copy(
				candidates = filterContactsUseCase(next.contactList, next.guestQuery)
					.filter { contact -> contact.userId != userId }
					.map { contact ->
						ConferencePerson(
							userId = contact.userId,
							name = contact.name,
							photo = contact.photo,
						)
					},
			),
		)
	}

	private fun handlePickGuest(userId: String) {
		val current = state.value as? CallsState.Content ?: return
		val person = current.contactList.find { contact -> contact.userId == userId } ?: return
		val guests = if (current.guests.any { guest -> guest.userId == userId }) {
			current.guests.filter { guest -> guest.userId != userId }
		} else {
			current.guests + PlannedGuest(userId = person.userId, name = person.name)
		}

		setState(current.copy(guests = guests))
	}

	private fun handleBack() {
		val current = state.value as? CallsState.Content ?: return
		if (current.screen == CallsDestination.People) {
			setState(
				current.copy(
					screen = current.destination,
					guestQuery = "",
					candidates = emptyList(),
				),
			)
			return
		}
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
		val closing = current.screen == CallsDestination.Start || current.screen == CallsDestination.Plan
		setState(
			current.copy(
				screen = CallsDestination.List,
				conferenceCode = null,
				conferenceLink = null,
				guests = emptyList(),
				candidates = emptyList(),
				guestQuery = "",
			),
		)
		if (closing) {
			router.navigateBack()
		}
	}

	private fun handleArchive() {
		val current = state.value as? CallsState.Content ?: return
		val now = System.currentTimeMillis()
		val done = current.finished.plusPassed(current.planned.passed(now))
		if (done.size != current.finished.size) {
			saveFinishedConferencesUseCase(getUserIdUseCase().orEmpty(), done)
		}
		val open = current.planned.upcoming(now)
		if (open.size == current.planned.size && done.size == current.finished.size) {
			return
		}
		setState(current.copy(finished = done, planned = open))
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
				code = conference.code,
				title = conference.title.ifBlank { content?.openedTitle.orEmpty() },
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
