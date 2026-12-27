package com.nmichail.meridian.features.calls.catalog.presentation

import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.NoteFacesUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.UploadPhotoUseCase
import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRecord
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallsDestination
import com.nmichail.meridian.features.calls.catalog.domain.entity.ConferencePerson
import com.nmichail.meridian.features.calls.catalog.domain.usecase.LoadCallsUseCase
import com.nmichail.meridian.shared.contacts.domain.entity.Contact
import com.nmichail.meridian.shared.contacts.domain.usecase.FilterContactsUseCase
import com.nmichail.meridian.shared.contacts.domain.usecase.LoadContactsUseCase
import com.nmichail.meridian.shared.contacts.domain.usecase.MatchContactsUseCase
import com.nmichail.meridian.shared.calls.domain.entity.PlannedConference
import com.nmichail.meridian.shared.calls.domain.entity.PlannedGuest
import com.nmichail.meridian.shared.organization.domain.usecase.ReadOrganizationMembersUseCase
import com.nmichail.meridian.features.calls.catalog.domain.usecase.ReadFinishedConferencesUseCase
import com.nmichail.meridian.features.calls.catalog.domain.usecase.ReadPlannedConferencesUseCase
import com.nmichail.meridian.features.calls.catalog.domain.usecase.SaveFinishedConferencesUseCase
import com.nmichail.meridian.features.calls.catalog.domain.usecase.SavePlannedConferencesUseCase
import com.nmichail.meridian.shared.calls.domain.entity.FinishedConference
import com.nmichail.meridian.shared.busy.domain.entity.BusyPerson
import com.nmichail.meridian.shared.busy.domain.usecase.LoadBusyPeopleUseCase
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class CallsViewModelTest {

	private val loadBusyPeopleUseCase: LoadBusyPeopleUseCase = mock()
	private val loadCallsUseCase: LoadCallsUseCase = mock()
	private val getUserIdUseCase: GetUserIdUseCase = mock()
	private val noteFacesUseCase: NoteFacesUseCase = mock()
	private val loadPhotoUseCase: LoadPhotoUseCase = mock()
	private val errorDelegate: ErrorDelegate = mock()
	private val networkConfig: NetworkConfig = mock()
	private val router: CallsRouter = mock()
	private val readFinishedConferencesUseCase: ReadFinishedConferencesUseCase = mock()
	private val saveFinishedConferencesUseCase: SaveFinishedConferencesUseCase = mock()
	private val readPlannedConferencesUseCase: ReadPlannedConferencesUseCase = mock()
	private val savePlannedConferencesUseCase: SavePlannedConferencesUseCase = mock()
	private val uploadPhotoUseCase: UploadPhotoUseCase = mock()
	private val loadContactsUseCase: LoadContactsUseCase = mock()
	private val readOrganizationMembersUseCase: ReadOrganizationMembersUseCase = mock()
	private val matchContactsUseCase: MatchContactsUseCase = mock()
	private val filterContactsUseCase = FilterContactsUseCase()
	private val user = Contact(
		id = "user",
		name = "user",
		company = "",
		title = "",
		userId = "user",
		subtitle = "",
		corporate = true,
		photo = "",
		phone = "",
	)
	private val person = Contact(
		id = "person",
		name = "person",
		company = "",
		title = "",
		userId = "",
		subtitle = "",
		corporate = false,
		photo = "",
		phone = "",
	)

	private val records = listOf(
		CallRecord(
			chatId = "chat-1",
			title = "Алиса",
			personId = "peer-1",
			photoId = "",
			outgoing = true,
			chatType = ChatType.DIRECT,
			phase = CallPhase.ENDED,
			startedAt = "",
			endedAt = null,
		),
		
		CallRecord(
			chatId = "chat-2",
			title = "Боб",
			personId = "peer-2",
			photoId = "cached-photo",
			outgoing = false,
			chatType = ChatType.DIRECT,
			phase = CallPhase.MISSED,
			startedAt = "",
			endedAt = null,
		),

		CallRecord(
			chatId = "chat-1",
			title = "Алиса",
			personId = "peer-1",
			photoId = "",
			outgoing = false,
			chatType = ChatType.DIRECT,
			phase = CallPhase.ACCEPTED,
			startedAt = "",
			endedAt = null,
		),
	)

	init {
		runBlocking {
			whenever(readPlannedConferencesUseCase(any())).doReturn(emptyList())
			whenever(savePlannedConferencesUseCase(any(), any())).doReturn(Unit)
		}
	}

	private val viewModel = CallsViewModel(
		loadBusyPeopleUseCase = loadBusyPeopleUseCase,
		loadCallsUseCase = loadCallsUseCase,
		getUserIdUseCase = getUserIdUseCase,
		noteFacesUseCase = noteFacesUseCase,
		loadPhotoUseCase = loadPhotoUseCase,
		errorDelegate = errorDelegate,
		networkConfig = networkConfig,
		router = router,
		readFinishedConferencesUseCase = readFinishedConferencesUseCase,
		saveFinishedConferencesUseCase = saveFinishedConferencesUseCase,
		readPlannedConferencesUseCase = readPlannedConferencesUseCase,
		savePlannedConferencesUseCase = savePlannedConferencesUseCase,
		uploadPhotoUseCase = uploadPhotoUseCase,
		loadContactsUseCase = loadContactsUseCase,
		readOrganizationMembersUseCase = readOrganizationMembersUseCase,
		matchContactsUseCase = matchContactsUseCase,
		filterContactsUseCase = filterContactsUseCase,
	)

	@Test
	fun `finished EXPECT conferences`() = runTest {
		val finished = listOf(
			FinishedConference(
				code = "",
				title = "План",
				participants = 2,
				startedAt = 1,
				endedAt = 2,
				photoId = "",
				faces = emptyList(),
			),
		)
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(readFinishedConferencesUseCase("self")).doReturn(finished)

		viewModel.applyIntent(CallsIntent.LoadInitialData)

		assertEquals(finished, (viewModel.state.value as CallsState.Content).finished)
	}

	@Test
	fun `add finished EXPECT conference saved`() = runTest {
		val finished = FinishedConference(
			code = "code-1",
			title = "Планёрка",
			participants = 2,
			startedAt = 1,
			endedAt = 2,
			photoId = "",
			faces = emptyList(),
		)
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(readFinishedConferencesUseCase("self")).doReturn(emptyList())
		viewModel.applyIntent(CallsIntent.LoadInitialData)

		viewModel.applyIntent(CallsIntent.AddFinished(finished))

		assertEquals(listOf(finished), (viewModel.state.value as CallsState.Content).finished)
	}

	@Test
	fun `start EXPECT conference form`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(networkConfig.conferenceLink(any())).thenAnswer { invocation ->
			"https://meridian.mtc.ru/c/${invocation.getArgument<String>(0)}"
		}
		viewModel.applyIntent(CallsIntent.LoadInitialData)

		viewModel.applyIntent(CallsIntent.OpenStart)

		val content = viewModel.state.value as CallsState.Content
		assertEquals(CallsDestination.Start, content.screen)
	}

	@Test
	fun `back EXPECT list`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(networkConfig.conferenceLink(any())).thenAnswer { invocation ->
			"https://meridian.mtc.ru/c/${invocation.getArgument<String>(0)}"
		}
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(CallsIntent.OpenStart)

		viewModel.applyIntent(CallsIntent.Back)

		val content = viewModel.state.value as CallsState.Content
		assertEquals(CallsDestination.List, content.screen)
	}

	@Test
	fun `find time EXPECT plan`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(CallsIntent.OpenPlan)
		viewModel.applyIntent(CallsIntent.OpenFind)

		viewModel.applyIntent(CallsIntent.Back)

		val content = viewModel.state.value as CallsState.Content
		assertEquals(CallsDestination.Plan, content.screen)
	}

	@Test
	fun `history EXPECT loaded and cached photos`() = runTest {
		whenever(getUserIdUseCase()) doReturn "self"
		whenever(loadCallsUseCase()) doReturn records
		whenever(noteFacesUseCase(listOf("peer-1"))) doReturn mapOf("peer-1" to "loaded-photo")

		viewModel.applyIntent(CallsIntent.LoadInitialData)

		val content = viewModel.state.value as CallsState.Content
		assertEquals(listOf("loaded-photo", "cached-photo", "loaded-photo"), content.calls.map { it.photoId })
	}

	@Test
	fun `calls tab EXPECT history`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		viewModel.applyIntent(CallsIntent.LoadInitialData)

		viewModel.applyIntent(CallsIntent.OpenPage(CallPage.History))

		assertEquals(
			CallsState.Content(
				page = CallPage.History,
				calls = records,
				screen = CallsDestination.List,
				conferenceCode = null,
				day = 0,
				slot = null,
				busyPersons = null,
				freeSlots = emptyList(),
				finished = emptyList(),
				planned = emptyList(),
				conferenceLink = null,
				conferencePhoto = "",
				draftTitle = "",
				lobbyTitle = "",
				lobbyOrganizer = "",
				lobbyHost = true,
				lobbyOpened = false,
				guests = emptyList(),
				candidates = emptyList(),
				guestQuery = "",
				openedTitle = "",
				selfId = "self",
				destination = CallsDestination.Start,
				contactList = emptyList(),
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `plan EXPECT list`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		viewModel.applyIntent(CallsIntent.LoadInitialData)

		viewModel.applyIntent(
			CallsIntent.SavePlan(
				title = "Демо спринта",
				details = "Среда, 8 октября, 16:00",
				startsAt = 0,
				endsAt = Long.MAX_VALUE,
				record = false,
			),
		)

		assertEquals(CallsDestination.List, (viewModel.state.value as CallsState.Content).screen)
	}

	@Test
	fun `plan EXPECT title`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		viewModel.applyIntent(CallsIntent.LoadInitialData)

		viewModel.applyIntent(
			CallsIntent.SavePlan(
				title = "Демо спринта",
				details = "Среда, 8 октября, 16:00",
				startsAt = 0,
				endsAt = Long.MAX_VALUE,
				record = false,
			),
		)

		assertEquals("Демо спринта", (viewModel.state.value as CallsState.Content).planned.single().title)
	}

	@Test
	fun `plan record EXPECT saved flag`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		viewModel.applyIntent(CallsIntent.LoadInitialData)

		viewModel.applyIntent(
			CallsIntent.SavePlan(
				title = "Демо спринта",
				details = "Среда, 8 октября, 16:00",
				startsAt = 0,
				endsAt = Long.MAX_VALUE,
				record = true,
			),
		)

		assertEquals(true, (viewModel.state.value as CallsState.Content).planned.single().record)
	}

	@Test
	fun `plan EXPECT details`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		viewModel.applyIntent(CallsIntent.LoadInitialData)

		viewModel.applyIntent(
			CallsIntent.SavePlan(
				title = "Демо спринта",
				details = "Среда, 8 октября, 16:00",
				startsAt = 0,
				endsAt = Long.MAX_VALUE,
				record = false,
			),
		)

		assertEquals("Среда, 8 октября, 16:00", (viewModel.state.value as CallsState.Content).planned.single().details)
	}

	@Test
	fun `plan EXPECT save`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		viewModel.applyIntent(CallsIntent.LoadInitialData)

		viewModel.applyIntent(
			CallsIntent.SavePlan(
				title = "Демо спринта",
				details = "Среда, 8 октября, 16:00",
				startsAt = 0,
				endsAt = Long.MAX_VALUE,
				record = false,
			),
		)

		verify(savePlannedConferencesUseCase).invoke(
			eq("self"),
			eq((viewModel.state.value as CallsState.Content).planned),
		)
	}

	@Test
	fun `join EXPECT meeting`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(
			CallsIntent.SavePlan(
				title = "Демо спринта",
				details = "Среда, 8 октября, 16:00",
				startsAt = 0,
				endsAt = Long.MAX_VALUE,
				record = false,
			),
		)
		val code = (viewModel.state.value as CallsState.Content).planned.single().code

		viewModel.applyIntent(CallsIntent.OpenLobby(code))

		assertEquals(CallsDestination.Meeting, (viewModel.state.value as CallsState.Content).screen)
	}

	@Test
	fun `join EXPECT title`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(
			CallsIntent.SavePlan(
				title = "Демо спринта",
				details = "Среда, 8 октября, 16:00",
				startsAt = 0,
				endsAt = Long.MAX_VALUE,
				record = false,
			),
		)
		val code = (viewModel.state.value as CallsState.Content).planned.single().code

		viewModel.applyIntent(CallsIntent.OpenLobby(code))

		assertEquals("Демо спринта", (viewModel.state.value as CallsState.Content).lobbyTitle)
	}

	@Test
	fun `join EXPECT empty organizer`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(
			CallsIntent.SavePlan(
				title = "Демо спринта",
				details = "Среда, 8 октября, 16:00",
				startsAt = 0,
				endsAt = Long.MAX_VALUE,
				record = false,
			),
		)
		val code = (viewModel.state.value as CallsState.Content).planned.single().code

		viewModel.applyIntent(CallsIntent.OpenLobby(code))

		assertEquals("", (viewModel.state.value as CallsState.Content).lobbyOrganizer)
	}

	@Test
	fun `history call EXPECT redial`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		viewModel.applyIntent(CallsIntent.LoadInitialData)

		viewModel.applyIntent(CallsIntent.OpenCall(records.first()))

		verify(router).navigateToCall(
			chatId = "chat-1",
			title = "Алиса",
			personId = "peer-1",
			video = false,
		)
	}

	@Test
	fun `missed tab EXPECT missed page`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		viewModel.applyIntent(CallsIntent.LoadInitialData)

		viewModel.applyIntent(CallsIntent.OpenPage(CallPage.Missed))

		assertEquals(
			CallsState.Content(
				page = CallPage.Missed,
				calls = records,
				screen = CallsDestination.List,
				conferenceCode = null,
				day = 0,
				slot = null,
				busyPersons = null,
				freeSlots = emptyList(),
				finished = emptyList(),
				planned = emptyList(),
				conferenceLink = null,
				conferencePhoto = "",
				draftTitle = "",
				lobbyTitle = "",
				lobbyOrganizer = "",
				lobbyHost = true,
				lobbyOpened = false,
				guests = emptyList(),
				candidates = emptyList(),
				guestQuery = "",
				openedTitle = "",
				selfId = "self",
				destination = CallsDestination.Start,
				contactList = emptyList(),
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `people EXPECT corporate contact`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(loadContactsUseCase()).doReturn(listOf(user, person))
		whenever(readOrganizationMembersUseCase()).doReturn(emptyList())
		whenever(matchContactsUseCase(any(), any())).doReturn(listOf(user, person))
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(CallsIntent.OpenStart)

		viewModel.applyIntent(CallsIntent.OpenPeople)

		assertEquals(
			listOf(ConferencePerson(userId = "user", name = "user", photo = "", photoId = "")),
			(viewModel.state.value as CallsState.Content).candidates,
		)
	}

	@Test
	fun `pick EXPECT guest`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(loadContactsUseCase()).doReturn(listOf(user))
		whenever(readOrganizationMembersUseCase()).doReturn(emptyList())
		whenever(matchContactsUseCase(any(), any())).doReturn(listOf(user))
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(CallsIntent.OpenStart)
		viewModel.applyIntent(CallsIntent.OpenPeople)

		viewModel.applyIntent(CallsIntent.PickGuest(userId = "user"))

		assertEquals(
			listOf(PlannedGuest(userId = "user", name = "user")),
			(viewModel.state.value as CallsState.Content).guests,
		)
	}

	@Test
	fun `pick again EXPECT guest removed`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(loadContactsUseCase()).doReturn(listOf(user))
		whenever(readOrganizationMembersUseCase()).doReturn(emptyList())
		whenever(matchContactsUseCase(any(), any())).doReturn(listOf(user))
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(CallsIntent.OpenStart)
		viewModel.applyIntent(CallsIntent.OpenPeople)
		viewModel.applyIntent(CallsIntent.PickGuest(userId = "user"))

		viewModel.applyIntent(CallsIntent.PickGuest(userId = "user"))

		assertEquals(emptyList<PlannedGuest>(), (viewModel.state.value as CallsState.Content).guests)
	}

	@Test
	fun `people back EXPECT start`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(loadContactsUseCase()).doReturn(listOf(user))
		whenever(readOrganizationMembersUseCase()).doReturn(emptyList())
		whenever(matchContactsUseCase(any(), any())).doReturn(listOf(user))
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(CallsIntent.OpenStart)
		viewModel.applyIntent(CallsIntent.OpenPeople)

		viewModel.applyIntent(CallsIntent.Back)

		assertEquals(CallsDestination.Start, (viewModel.state.value as CallsState.Content).screen)
	}

	@Test
	fun `plan EXPECT guests`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(loadContactsUseCase()).doReturn(listOf(user))
		whenever(readOrganizationMembersUseCase()).doReturn(emptyList())
		whenever(matchContactsUseCase(any(), any())).doReturn(listOf(user))
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(CallsIntent.OpenPlan)
		viewModel.applyIntent(CallsIntent.OpenPeople)
		viewModel.applyIntent(CallsIntent.PickGuest(userId = "user"))
		viewModel.applyIntent(CallsIntent.Back)

		viewModel.applyIntent(CallsIntent.SavePlan(title = "Демо спринта", details = "16:00", startsAt = 0, endsAt = Long.MAX_VALUE, record = false))

		assertEquals(
			listOf(PlannedGuest(userId = "user", name = "user")),
			(viewModel.state.value as CallsState.Content).planned.single().guests,
		)
	}

	@Test
	fun `pick slot EXPECT plan`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(loadBusyPeopleUseCase(any())).doReturn(emptyList())
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(CallsIntent.OpenPlan)
		viewModel.applyIntent(CallsIntent.OpenFind)
		viewModel.applyIntent(CallsIntent.PickDay(1))

		viewModel.applyIntent(CallsIntent.PickSlot(1))

		assertEquals(CallsDestination.Plan, (viewModel.state.value as CallsState.Content).screen)
	}

	@Test
	fun `pick slot EXPECT slot`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(loadBusyPeopleUseCase(any())).doReturn(emptyList())
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(CallsIntent.OpenPlan)
		viewModel.applyIntent(CallsIntent.OpenFind)
		viewModel.applyIntent(CallsIntent.PickDay(1))

		viewModel.applyIntent(CallsIntent.PickSlot(1))

		assertEquals(1, (viewModel.state.value as CallsState.Content).slot)
	}

	@Test
	fun `find EXPECT added guest`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(loadBusyPeopleUseCase(any())).doReturn(
			listOf(BusyPerson(userId = "self", name = "self", slots = emptySet())),
		)
		whenever(loadContactsUseCase()).doReturn(listOf(user))
		whenever(readOrganizationMembersUseCase()).doReturn(emptyList())
		whenever(matchContactsUseCase(any(), any())).doReturn(listOf(user))
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(CallsIntent.OpenPlan)
		viewModel.applyIntent(CallsIntent.OpenPeople)
		viewModel.applyIntent(CallsIntent.PickGuest(userId = "user"))
		viewModel.applyIntent(CallsIntent.Back)

		viewModel.applyIntent(CallsIntent.OpenFind)

		assertEquals(
			listOf(
				BusyPerson(userId = "self", name = "self", slots = emptySet()),
				BusyPerson(userId = "user", name = "user", slots = emptySet()),
			),
			(viewModel.state.value as CallsState.Content).busyPersons,
		)
	}

	@Test
	fun `plan EXPECT same code`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(networkConfig.conferenceLink(any())).thenAnswer { invocation ->
			"https://meridian.mtc.ru/c/${invocation.getArgument<String>(0)}"
		}
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(CallsIntent.OpenPlan)
		val code = (viewModel.state.value as CallsState.Content).conferenceCode

		viewModel.applyIntent(CallsIntent.SavePlan(title = "Демо спринта", details = "16:00", startsAt = 0, endsAt = Long.MAX_VALUE, record = false))

		assertEquals(code, (viewModel.state.value as CallsState.Content).planned.single().code)
	}

	@Test
	fun `lobby EXPECT same link`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(networkConfig.conferenceLink(any())).thenAnswer { invocation ->
			"https://meridian.mtc.ru/c/${invocation.getArgument<String>(0)}"
		}
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(CallsIntent.OpenPlan)
		val link = requireNotNull((viewModel.state.value as CallsState.Content).conferenceLink)
		viewModel.applyIntent(CallsIntent.SavePlan(title = "Демо спринта", details = "16:00", startsAt = 0, endsAt = Long.MAX_VALUE, record = false))
		val code = (viewModel.state.value as CallsState.Content).planned.single().code

		viewModel.applyIntent(CallsIntent.OpenLobby(code))

		assertEquals(link, (viewModel.state.value as CallsState.Content).conferenceLink)
	}

	@Test
	fun `lobby back EXPECT empty link`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(networkConfig.conferenceLink(any())).thenAnswer { invocation ->
			"https://meridian.mtc.ru/c/${invocation.getArgument<String>(0)}"
		}
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(CallsIntent.OpenPlan)
		viewModel.applyIntent(CallsIntent.SavePlan(title = "Демо спринта", details = "16:00", startsAt = 0, endsAt = Long.MAX_VALUE, record = false))
		val code = (viewModel.state.value as CallsState.Content).planned.single().code
		viewModel.applyIntent(CallsIntent.OpenLobby(code))

		viewModel.applyIntent(CallsIntent.Back)

		assertEquals(null, (viewModel.state.value as CallsState.Content).conferenceLink)
	}

	@Test
	fun `closed conference EXPECT gone from planned`() = runTest {
		val conference = PlannedConference(
			code = "room",
			title = "Демо",
			details = "",
			photoId = "",
			organizerId = "self",
			guests = emptyList(),
			startsAt = 1,
			endsAt = Long.MAX_VALUE,
			record = false,
			opened = false,
		)
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(readPlannedConferencesUseCase("self")).doReturn(listOf(conference), emptyList())
		viewModel.applyIntent(CallsIntent.LoadInitialData)

		viewModel.applyIntent(CallsIntent.LoadInitialData)

		assertEquals(emptyList<PlannedConference>(), (viewModel.state.value as CallsState.Content).planned)
	}
}