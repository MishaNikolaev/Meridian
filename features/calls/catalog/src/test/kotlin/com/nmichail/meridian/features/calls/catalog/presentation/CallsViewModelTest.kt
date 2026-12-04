package com.nmichail.meridian.features.calls.catalog.presentation

import com.nmichail.meridian.component.photopicker.domain.entity.PersonPhoto
import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.NoteFacesUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.UploadPhotoUseCase
import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRecord
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallsDestination
import com.nmichail.meridian.features.calls.catalog.domain.usecase.LoadCallsUseCase
import com.nmichail.meridian.features.calls.catalog.domain.usecase.ReadFinishedConferencesUseCase
import com.nmichail.meridian.features.calls.catalog.domain.usecase.ReadPlannedConferencesUseCase
import com.nmichail.meridian.features.calls.catalog.domain.usecase.SaveFinishedConferencesUseCase
import com.nmichail.meridian.features.calls.catalog.domain.usecase.SavePlannedConferencesUseCase
import com.nmichail.meridian.shared.calls.domain.entity.FinishedConference
import com.nmichail.meridian.shared.busy.domain.usecase.LoadBusyPeopleUseCase
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import com.nmichail.meridian.testutils.TestCoroutineExtension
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
	private val errorDelegate: ErrorDelegate = mock()
	private val networkConfig: NetworkConfig = mock()
	private val router: CallsRouter = mock()
	private val readFinishedConferencesUseCase: ReadFinishedConferencesUseCase = mock()
	private val saveFinishedConferencesUseCase: SaveFinishedConferencesUseCase = mock()
	private val readPlannedConferencesUseCase: ReadPlannedConferencesUseCase = mock()
	private val savePlannedConferencesUseCase: SavePlannedConferencesUseCase = mock()
	private val loadPhotoUseCase: LoadPhotoUseCase = mock()
	private val uploadPhotoUseCase: UploadPhotoUseCase = mock()

	private val records = listOf(
		CallRecord(
			chatId = "chat-1",
			title = "Алиса",
			personId = "peer-1",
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
			outgoing = false,
			chatType = ChatType.DIRECT,
			phase = CallPhase.ACCEPTED,
			startedAt = "",
			endedAt = null,
		),
	)

	private val viewModel = CallsViewModel(
		loadBusyPeopleUseCase = loadBusyPeopleUseCase,
		loadCallsUseCase = loadCallsUseCase,
		getUserIdUseCase = getUserIdUseCase,
		noteFacesUseCase = noteFacesUseCase,
		errorDelegate = errorDelegate,
		networkConfig = networkConfig,
		router = router,
		readFinishedConferencesUseCase = readFinishedConferencesUseCase,
		saveFinishedConferencesUseCase = saveFinishedConferencesUseCase,
		readPlannedConferencesUseCase = readPlannedConferencesUseCase,
		savePlannedConferencesUseCase = savePlannedConferencesUseCase,
		loadPhotoUseCase = loadPhotoUseCase,
		uploadPhotoUseCase = uploadPhotoUseCase,
	)

	@Test
	fun `finished EXPECT conferences`() = runTest {
		val finished = listOf(
			FinishedConference(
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
	fun `start EXPECT conference form`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(networkConfig.conferenceLink(any())).thenAnswer { invocation ->
			"https://meridian.ftc.ru/c/${invocation.getArgument<String>(0)}"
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
			"https://meridian.ftc.ru/c/${invocation.getArgument<String>(0)}"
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
				people = null,
				finished = emptyList(),
				planned = emptyList(),
				conferenceLink = null,
				conferencePhoto = "",
				lobbyTitle = "",
				lobbyOrganizer = "",
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `plan EXPECT list`() = runTest {
		assertEquals(CallsDestination.List, planned().screen)
	}

	@Test
	fun `plan EXPECT title`() = runTest {
		assertEquals("Демо спринта", planned().planned.single().title)
	}

	@Test
	fun `plan EXPECT details`() = runTest {
		assertEquals("Среда, 8 октября, 16:00", planned().planned.single().details)
	}

	@Test
	fun `plan EXPECT save`() = runTest {
		val content = planned()

		verify(savePlannedConferencesUseCase).invoke(eq("self"), eq(content.planned))
	}

	@Test
	fun `join EXPECT meeting`() = runTest {
		assertEquals(CallsDestination.Meeting, lobby().screen)
	}

	@Test
	fun `join EXPECT title`() = runTest {
		assertEquals("Демо спринта", lobby().lobbyTitle)
	}

	@Test
	fun `join EXPECT organizer`() = runTest {
		assertEquals("Соколова Анна", lobby().lobbyOrganizer)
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
				people = null,
				finished = emptyList(),
				planned = emptyList(),
				conferenceLink = null,
				conferencePhoto = "",
				lobbyTitle = "",
				lobbyOrganizer = "",
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `plan and lobby EXPECT same conference link`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		whenever(networkConfig.conferenceLink(any())).thenAnswer { invocation ->
			"https://meridian.ftc.ru/c/${invocation.getArgument<String>(0)}"
		}
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(CallsIntent.OpenPlan)
		val draft = viewModel.state.value as CallsState.Content
		val link = requireNotNull(draft.conferenceLink)

		viewModel.applyIntent(CallsIntent.SavePlan(title = "Демо спринта", details = "16:00"))
		val saved = (viewModel.state.value as CallsState.Content).planned.single()
		viewModel.applyIntent(CallsIntent.OpenLobby(saved.code))
		val lobby = viewModel.state.value as CallsState.Content

		assertEquals(draft.conferenceCode, saved.code)
		assertEquals(link, lobby.conferenceLink)
		viewModel.applyIntent(CallsIntent.Back)
		assertEquals(null, (viewModel.state.value as CallsState.Content).conferenceLink)
	}

	private suspend fun planned(): CallsState.Content {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(loadCallsUseCase()).doReturn(records)
		viewModel.applyIntent(CallsIntent.LoadInitialData)
		viewModel.applyIntent(CallsIntent.SavePlan(title = "Демо спринта", details = "Среда, 8 октября, 16:00"))
		return viewModel.state.value as CallsState.Content
	}

	private suspend fun lobby(): CallsState.Content {
		whenever(loadPhotoUseCase("self")).doReturn(PersonPhoto(name = "Соколова Анна", photoId = ""))
		val code = planned().planned.single().code
		viewModel.applyIntent(CallsIntent.OpenLobby(code))
		return viewModel.state.value as CallsState.Content
	}
}