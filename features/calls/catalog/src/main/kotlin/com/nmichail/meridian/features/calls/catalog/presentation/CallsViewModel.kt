package com.nmichail.meridian.features.calls.catalog.presentation

import android.os.SystemClock
import com.nmichail.meridian.features.calls.catalog.domain.entity.ConferencePerson
import com.nmichail.meridian.features.contacts.domain.usecase.FilterContactsUseCase
import com.nmichail.meridian.features.contacts.domain.usecase.LoadContactsUseCase
import com.nmichail.meridian.features.contacts.domain.usecase.MatchContactsUseCase
import com.nmichail.meridian.shared.calls.domain.entity.PlannedGuest
import com.nmichail.meridian.shared.organization.domain.usecase.ReadOrganizationMembersUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.NoteFacesUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.UploadPhotoUseCase
import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRecord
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
import com.nmichail.meridian.shared.busy.domain.entity.BusyPerson
import com.nmichail.meridian.shared.busy.domain.usecase.LoadBusyPeopleUseCase
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.Job

@Suppress("MagicNumber", "LargeClass")
class CallsViewModel @Inject constructor(
	private val loadBusyPeopleUseCase: LoadBusyPeopleUseCase,
	private val loadCallsUseCase: LoadCallsUseCase,
	private val getUserIdUseCase: GetUserIdUseCase,
	private val noteFacesUseCase: NoteFacesUseCase,
	private val loadPhotoUseCase: LoadPhotoUseCase,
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
	private companion object {
		const val LIVE_SPAN = 6 * 60 * 60 * 1000L
	}

	private var historyJob: Job? = null
	private var listedCodes = emptySet<String>()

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
			is CallsIntent.SavePlan         -> handlePlan(intent.title, intent.details, intent.startsAt, intent.endsAt, intent.record)
			is CallsIntent.ArchivePassed    -> handleArchive()
			is CallsIntent.OpenLobby        -> handleLobby(intent.code)
			is CallsIntent.InstallPhoto     -> handleInstall(intent.bytes, intent.type)
			is CallsIntent.ChangeDraftTitle -> handleDraftTitle(intent.title)
			is CallsIntent.PickDay          -> handleLoad(intent.index)
			is CallsIntent.PickSlot         -> handlePickSlot(intent.index)
			is CallsIntent.Back             -> handleBack()
			is CallsIntent.AddFinished      -> handleFinished()
			is CallsIntent.OpenCall         -> handleOpenCall(intent.call)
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
			val codes = planned.map { conference -> conference.code }.toSet()
			when (val current = state.value) {
				is CallsState.Content -> {
					val pending = current.planned.filter { conference ->
						conference.code !in codes && conference.code !in listedCodes
					}
					listedCodes = codes
					val merged = planned + pending
					val (finished, planned) = handleHistory(userId, current.finished.ifEmpty { finished }, merged)
					val live = planned.find { conference -> conference.code == current.conferenceCode }
					setState(
						current.copy(
							calls = calls,
							finished = finished,
							planned = planned,
							lobbyOpened = live?.opened ?: current.lobbyOpened,
						),
					)
				}

				else -> {
					listedCodes = codes
					val (finished, planned) = handleHistory(userId, finished, planned)
					handleOpened(userId = userId, calls = calls, finished = finished, planned = planned)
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

	private suspend fun handleHistory(
		userId: String,
		finished: List<FinishedConference>,
		planned: List<PlannedConference>,
	): Pair<List<FinishedConference>, List<PlannedConference>> {
		val now = System.currentTimeMillis()
		val nextPlanned = planned.filter { conference -> handleFinishAt(conference) > now }
		val passed = planned.filter { conference ->
			handleFinishAt(conference) in 1L..now
		}
		val nextFinished = passed
			.filter { conference ->
				conference.code.isNotEmpty() && finished.none { item -> item.code == conference.code }
			}
			.map { conference ->
				val finishAt = handleFinishAt(conference)
				FinishedConference(
					code = conference.code,
					title = conference.title,
					participants = conference.guests.size + 1,
					startedAt = conference.startsAt.takeIf { start -> start in 1L until finishAt } ?: finishAt,
					endedAt = finishAt,
					photoId = conference.photoId,
					faces = emptyList(),
				)
			} + finished
		if (nextFinished.size != finished.size) {
			saveFinishedConferencesUseCase(userId, nextFinished)
		}
		if (nextPlanned.size != planned.size) {
			savePlannedConferencesUseCase(userId, nextPlanned)
		}

		return nextFinished to nextPlanned
	}

	private fun handleOpened(
		userId: String,
		calls: List<CallRecord>,
		finished: List<FinishedConference>,
		planned: List<PlannedConference>,
	) {
		setState(
			CallsState.Content(
				page = CallPage.Conferences,
				calls = calls,
				screen = CallsDestination.List,
				conferenceCode = null,
				day = 0,
				slot = null,
				busyPersons = null,
				freeSlots = emptyList(),
				finished = finished,
				planned = planned,
				conferenceLink = null, conferencePhoto = "", draftTitle = "",
				lobbyTitle = "", lobbyOrganizer = "", lobbyHost = true, lobbyOpened = false,
				guests = emptyList(), candidates = emptyList(), guestQuery = "",
				openedTitle = "", selfId = userId, destination = CallsDestination.Start, contactList = emptyList(),
			),
		)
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

	private fun handleOpenCall(call: CallRecord) {
		if (call.chatId.isEmpty()) {
			return
		}
		if (call.phase == CallPhase.RINGING || call.phase == CallPhase.ACCEPTED) {
			return
		}

		val userId = getUserIdUseCase().orEmpty()
		if (call.personId.isNotEmpty() && call.personId == userId) {
			return
		}

		router.navigateToCall(
			chatId = call.chatId,
			title = call.title,
			personId = call.personId,
			video = false,
		)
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
				freeSlots = emptyList(),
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
				freeSlots = emptyList(),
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
		val guests = current?.guests.orEmpty()
		val record = planned?.record ?: false
		if (planned == null && current != null) {
			handleLiveConference(
				code = code,
				title = openedTitle,
				photoId = photo,
				guests = guests,
				record = record,
				onSaved = { enterMeeting(code, openedTitle, photo) },
			)
			return
		}
		enterMeeting(code, openedTitle, photo)
	}

	private fun enterMeeting(code: String, title: String, photoId: String) {
		val current = state.value as? CallsState.Content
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
					openedTitle = title,
				),
			)
		}
		openMeeting(code, title, photoId)
	}

	private fun openMeeting(code: String, title: String, photoId: String) {
		ConferenceComponentHolder.conferenceViewModel().applyIntent(
			ConferenceIntent.OpenMeeting(title = title, code = code, photoId = photoId),
		)
		router.openConference(code, title, photoId)
	}

	private fun handleLiveConference(
		code: String,
		title: String,
		photoId: String,
		guests: List<PlannedGuest>,
		record: Boolean,
		onSaved: () -> Unit,
	) {
		val userId = getUserIdUseCase().orEmpty()
		val now = System.currentTimeMillis()
		val item = PlannedConference(
			code = code,
			title = title,
			details = "",
			photoId = photoId,
			organizerId = userId,
			guests = guests,
			startsAt = now,
			endsAt = now + LIVE_SPAN,
			record = record,
			opened = false,
		)
		val content = state.value as? CallsState.Content ?: return
		val next = listOf(item) + content.planned.filter { conference -> conference.code != code }
		setState(content.copy(planned = next))
		launchTry {
			savePlannedConferencesUseCase(userId, next)
			onSaved()
		} catch { error ->
			errorDelegate.processNonBlockingError(error)
		}
	}

	private fun handlePlan(title: String, details: String, startsAt: Long, endsAt: Long, record: Boolean) {
		val current = state.value as? CallsState.Content ?: return
		val slot = current.slot
		if (slot != null && slot in handlePassedSlots(current.day)) {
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
			record = record,
			opened = false,
		)

		val now = System.currentTimeMillis()
		val next = (listOf(item) + current.planned).filter { conference ->
			handleFinishAt(conference) > now
		}
		launchTry {
			savePlannedConferencesUseCase(userId, next)
			val content = state.value as? CallsState.Content ?: return@launchTry
			setState(
				content.copy(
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
				lobbyOpened = item.opened,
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
		if (day !in 0 until 7) {
			return
		}
		val current = state.value as? CallsState.Content ?: return
		setState(current.copy(day = day, busyPersons = null, freeSlots = emptyList()))

		launchTry {
			val busyPersons = loadBusyPeopleUseCase(LocalDate.now().plusDays(day.toLong()).toString())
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

			val busyPersonId = organizer.map { person -> person.userId } + guests.map { person -> person.userId }
			val people = organizer + guests + busyPersons.filter { person -> person.userId !in busyPersonId }
			setState(
				content.copy(
					busyPersons = people,
					freeSlots = handleFreeSlots(people),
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
		if (index !in 0 until 10 || index in handlePassedSlots(current.day)) {
			return
		}

		setState(
			current.copy(
				screen = CallsDestination.Plan,
				slot = index
			)
		)
	}

	private fun handleFinishAt(conference: PlannedConference): Long =
		if (conference.endsAt > 0L) conference.endsAt else conference.startsAt

	private fun handlePassedSlots(day: Int): Set<Int> {
		if (day != 0) {
			return emptySet()
		}
		
		val now = LocalTime.now()
		return (0 until 10).filter { index ->
			!now.isBefore(LocalTime.of(9 + index, 0))
		}.toSet()
	}

	private fun handleFreeSlots(busyPersons: List<BusyPerson>): List<Int> =
		(0 until 10).filter { index ->
			busyPersons.none { person -> index in person.slots }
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
								photoId = "",
							)
						},
				),
			)
			loadCandidatePhotos()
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
						val previous = current.candidates.find { person -> person.userId == contact.userId }
						ConferencePerson(
							userId = contact.userId,
							name = contact.name,
							photo = contact.photo,
							photoId = previous?.photoId.orEmpty(),
						)
					},
			),
		)
	}

	private fun loadCandidatePhotos() {
		val current = state.value as? CallsState.Content ?: return
		launchTry {
			val photos = current.candidates.associate { person ->
				person.userId to if (person.photo.isNotEmpty()) {
					""
				} else {
					loadPhotoUseCase(person.userId)?.photoId.orEmpty()
				}
			}
			val content = state.value as? CallsState.Content ?: return@launchTry

			if (content.screen != CallsDestination.People) {
				return@launchTry
			}

			setState(
				content.copy(
					candidates = content.candidates.map { person ->
						person.copy(photoId = photos[person.userId].orEmpty())
					},
				),
			)
		} catch { error ->
			errorDelegate.processNonBlockingError(error)
		}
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
		val userId = getUserIdUseCase().orEmpty()
		launchTry {
			val (finished, planned) = handleHistory(userId, current.finished, current.planned)
			if (planned.size == current.planned.size && finished.size == current.finished.size) {
				return@launchTry
			}

			val content = state.value as? CallsState.Content ?: return@launchTry

			setState(content.copy(finished = finished, planned = planned))
		} catch { error ->
			errorDelegate.processNonBlockingError(error)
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
