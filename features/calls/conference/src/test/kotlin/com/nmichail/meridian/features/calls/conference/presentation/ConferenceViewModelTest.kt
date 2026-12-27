package com.nmichail.meridian.features.calls.conference.presentation

import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.core.network.error.ForbiddenException
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.features.calls.conference.R
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceMedia
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceRecording
import com.nmichail.meridian.features.calls.conference.domain.repository.ConferenceRepository
import com.nmichail.meridian.features.calls.conference.domain.usecase.ReadConferenceRecordUseCase
import com.nmichail.meridian.features.calls.conference.domain.usecase.ReadPlannedRecordUseCase
import com.nmichail.meridian.features.calls.conference.domain.usecase.StartConferenceRecordUseCase
import com.nmichail.meridian.features.calls.conference.domain.usecase.StopConferenceRecordUseCase
import com.nmichail.meridian.features.calls.conference.presentation.compose.media.ConferenceBinding
import com.nmichail.meridian.features.calls.conference.presentation.compose.media.ConferenceSession
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import com.nmichail.meridian.testutils.InstantExecutorExtension
import com.nmichail.meridian.testutils.TestCoroutineExtension
import com.nmichail.meridian.testutils.doThrowSafe
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class, InstantExecutorExtension::class)
class ConferenceViewModelTest {

	private val conferenceSession: ConferenceSession = mock()
	private val conferenceBinding: ConferenceBinding = mock()
	private val conferenceRepository: ConferenceRepository = mock()
	private val getUserIdUseCase: GetUserIdUseCase = mock()
	private val loadPhotoUseCase: LoadPhotoUseCase = mock()
	private val errorDelegate: ErrorDelegate = mock()
	private val router: ConferenceRouter = mock()

	private val media = ConferenceMedia(
		connectedAt = 1L,
		localVideo = null,
		microphone = true,
		camera = true,
		speaking = false,
		participants = emptyList(),
		title = "",
		photo = "",
	)

	private val viewModel = ConferenceViewModel(
		conferenceBinding = conferenceBinding,
		readConferenceRecordUseCase = ReadConferenceRecordUseCase(conferenceRepository),
		startConferenceRecordUseCase = StartConferenceRecordUseCase(conferenceRepository),
		stopConferenceRecordUseCase = StopConferenceRecordUseCase(conferenceRepository),
		readPlannedRecordUseCase = ReadPlannedRecordUseCase(conferenceRepository),
		getUserIdUseCase = getUserIdUseCase,
		loadPhotoUseCase = loadPhotoUseCase,
		errorDelegate = errorDelegate,
		router = router,
	)

	@Test
	fun `open meeting EXPECT active conference`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")

		viewModel.applyIntent(ConferenceIntent.OpenMeeting(title = "Планёрка", code = "code-1"))

		assertEquals(
			ConferenceState.Loading(
				title = "Планёрка",
				code = "code-1",
				profile = null,
				participantProfiles = emptyMap(),
				minimized = false,
				photoId = "",
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `connect EXPECT media`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(conferenceBinding.open(microphone = true, camera = true)) doReturn conferenceSession
		whenever(conferenceSession.connect("code-1", microphone = true, camera = true)) doReturn flowOf(media)
		whenever(conferenceRepository.recordStatus("code-1")) doReturn ConferenceRecording(recording = false, id = "")
		viewModel.applyIntent(ConferenceIntent.OpenMeeting(title = "", code = "code-1"))

		viewModel.applyIntent(ConferenceIntent.Connect(microphone = true, camera = true))

		assertEquals(
			ConferenceState.Content(
				title = "",
				code = "code-1",
				profile = null,
				participantProfiles = emptyMap(),
				media = media,
				minimized = false,
				photoId = "",
				recording = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `minimize EXPECT minimized conference`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(conferenceBinding.open(microphone = true, camera = true)) doReturn conferenceSession
		whenever(conferenceSession.connect("code-1", microphone = true, camera = true)) doReturn flowOf(media)
		whenever(conferenceRepository.recordStatus("code-1")) doReturn ConferenceRecording(recording = false, id = "")
		viewModel.applyIntent(ConferenceIntent.OpenMeeting(title = "", code = "code-1"))
		viewModel.applyIntent(ConferenceIntent.Connect(microphone = true, camera = true))

		viewModel.applyIntent(ConferenceIntent.Minimize)

		assertEquals(
			ConferenceState.Content(
				title = "",
				code = "code-1",
				profile = null,
				participantProfiles = emptyMap(),
				media = media,
				minimized = true,
				photoId = "",
				recording = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `minimize EXPECT close conference`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(conferenceBinding.open(microphone = true, camera = true)) doReturn conferenceSession
		whenever(conferenceSession.connect("code-1", microphone = true, camera = true)) doReturn flowOf(media)
		whenever(conferenceRepository.recordStatus("code-1")) doReturn ConferenceRecording(recording = false, id = "")
		viewModel.applyIntent(ConferenceIntent.OpenMeeting(title = "", code = "code-1"))
		viewModel.applyIntent(ConferenceIntent.Connect(microphone = true, camera = true))

		viewModel.applyIntent(ConferenceIntent.Minimize)

		verify(router).closeConference()
	}

	@Test
	fun `restore EXPECT conference`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(conferenceBinding.open(microphone = true, camera = true)) doReturn conferenceSession
		whenever(conferenceSession.connect("code-1", microphone = true, camera = true)) doReturn flowOf(media)
		whenever(conferenceRepository.recordStatus("code-1")) doReturn ConferenceRecording(recording = false, id = "")
		viewModel.applyIntent(ConferenceIntent.OpenMeeting(title = "", code = "code-1"))
		viewModel.applyIntent(ConferenceIntent.Connect(microphone = true, camera = true))
		viewModel.applyIntent(ConferenceIntent.Minimize)

		viewModel.applyIntent(ConferenceIntent.Restore)

		assertEquals(
			ConferenceState.Content(
				title = "",
				code = "code-1",
				profile = null,
				participantProfiles = emptyMap(),
				media = media,
				minimized = false,
				photoId = "",
				recording = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `restore EXPECT open conference`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(conferenceBinding.open(microphone = true, camera = true)) doReturn conferenceSession
		whenever(conferenceSession.connect("code-1", microphone = true, camera = true)) doReturn flowOf(media)
		whenever(conferenceRepository.recordStatus("code-1")) doReturn ConferenceRecording(recording = false, id = "")
		viewModel.applyIntent(ConferenceIntent.OpenMeeting(title = "", code = "code-1"))
		viewModel.applyIntent(ConferenceIntent.Connect(microphone = true, camera = true))
		viewModel.applyIntent(ConferenceIntent.Minimize)

		viewModel.applyIntent(ConferenceIntent.Restore)

		verify(router).openConference("code-1")
	}

	@Test
	fun `start record EXPECT recording`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(conferenceBinding.open(microphone = true, camera = true)) doReturn conferenceSession
		whenever(conferenceSession.connect("code-1", microphone = true, camera = true)) doReturn flowOf(media)
		whenever(conferenceRepository.recordStatus("code-1")) doReturn ConferenceRecording(recording = false, id = "")
		whenever(conferenceRepository.startRecord("code-1", "")) doReturn ConferenceRecording(recording = true, id = "rec-1")
		viewModel.applyIntent(ConferenceIntent.OpenMeeting(title = "", code = "code-1"))
		viewModel.applyIntent(ConferenceIntent.Connect(microphone = true, camera = true))

		viewModel.applyIntent(ConferenceIntent.ToggleRecord)

		assertEquals(true, (viewModel.state.value as ConferenceState.Content).recording)
	}

	@Test
	fun `planned record EXPECT recording`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(conferenceBinding.open(microphone = true, camera = true)) doReturn conferenceSession
		whenever(conferenceSession.connect("code-1", microphone = true, camera = true)) doReturn flowOf(media)
		whenever(conferenceRepository.recordStatus("code-1")) doReturn ConferenceRecording(recording = false, id = "")
		whenever(conferenceRepository.plannedRecord("code-1")) doReturn true
		whenever(conferenceRepository.startRecord("code-1", "")) doReturn ConferenceRecording(recording = true, id = "rec-1")
		viewModel.applyIntent(ConferenceIntent.OpenMeeting(title = "", code = "code-1"))

		viewModel.applyIntent(ConferenceIntent.Connect(microphone = true, camera = true))

		assertEquals(true, (viewModel.state.value as ConferenceState.Content).recording)
	}

	@Test
	fun `join before start EXPECT wait for organizer`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(conferenceBinding.open(microphone = true, camera = true)) doReturn conferenceSession
		whenever(
			conferenceSession.connect(
				code = "code-1",
				microphone = true,
				camera = true,
				title = "",
				photo = "",
			),
		) doThrowSafe ForbiddenException(httpStatus = 403)
		viewModel.applyIntent(ConferenceIntent.OpenMeeting(title = "", code = "code-1"))

		viewModel.applyIntent(ConferenceIntent.Connect(microphone = true, camera = true))

		assertEquals(
			ConferenceState.Error(message = R.string.calls_conference_wait),
			viewModel.state.value,
		)
	}

	@Test
	fun `open same meeting EXPECT loading`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		viewModel.applyIntent(ConferenceIntent.OpenMeeting(title = "Планёрка", code = "code-1"))

		viewModel.applyIntent(ConferenceIntent.OpenMeeting(title = "Планёрка", code = "code-1"))

		assertEquals(
			ConferenceState.Loading(
				title = "Планёрка",
				code = "code-1",
				profile = null,
				participantProfiles = emptyMap(),
				minimized = false,
				photoId = "",
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `end EXPECT initial`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(conferenceBinding.open(microphone = true, camera = true)) doReturn conferenceSession
		whenever(conferenceSession.connect("code-1", microphone = true, camera = true)) doReturn flowOf(media)
		whenever(conferenceRepository.recordStatus("code-1")) doReturn ConferenceRecording(recording = false, id = "")
		viewModel.applyIntent(ConferenceIntent.OpenMeeting(title = "", code = "code-1"))
		viewModel.applyIntent(ConferenceIntent.Connect(microphone = true, camera = true))

		viewModel.applyIntent(ConferenceIntent.End)

		assertEquals(ConferenceState.Initial, viewModel.state.value)
	}
}