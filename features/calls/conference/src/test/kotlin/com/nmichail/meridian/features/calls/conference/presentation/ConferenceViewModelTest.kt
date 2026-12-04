package com.nmichail.meridian.features.calls.conference.presentation

import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceMedia
import com.nmichail.meridian.features.calls.conference.presentation.compose.media.ConferenceBinding
import com.nmichail.meridian.features.calls.conference.presentation.compose.media.ConferenceSession
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import com.nmichail.meridian.testutils.InstantExecutorExtension
import com.nmichail.meridian.testutils.TestCoroutineExtension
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
	private val getUserIdUseCase: GetUserIdUseCase = mock()
	private val loadPhotoUseCase: LoadPhotoUseCase = mock()
	private val errorDelegate: ErrorDelegate = mock()
	private val router: ConferenceRouter = mock()

	private val media = ConferenceMedia(
		connectedAt = 1L,
		localVideo = null,
		microphone = true,
		camera = true,
		participants = emptyList(),
		title = "",
		photo = "",
	)

	private val viewModel = ConferenceViewModel(
		conferenceBinding = conferenceBinding,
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
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `minimize EXPECT minimized conference`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(conferenceBinding.open(microphone = true, camera = true)) doReturn conferenceSession
		whenever(conferenceSession.connect("code-1", microphone = true, camera = true)) doReturn flowOf(media)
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
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `minimize EXPECT close conference`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(conferenceBinding.open(microphone = true, camera = true)) doReturn conferenceSession
		whenever(conferenceSession.connect("code-1", microphone = true, camera = true)) doReturn flowOf(media)
		viewModel.applyIntent(ConferenceIntent.OpenMeeting(title = "", code = "code-1"))
		viewModel.applyIntent(ConferenceIntent.Connect(microphone = true, camera = true))

		viewModel.applyIntent(ConferenceIntent.Minimize)

		verify(router).closeConference()
	}

	@Test
	fun `restore EXPECT shown conference`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(conferenceBinding.open(microphone = true, camera = true)) doReturn conferenceSession
		whenever(conferenceSession.connect("code-1", microphone = true, camera = true)) doReturn flowOf(media)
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
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `restore EXPECT open conference`() = runTest {
		whenever(getUserIdUseCase()).doReturn("self")
		whenever(conferenceBinding.open(microphone = true, camera = true)) doReturn conferenceSession
		whenever(conferenceSession.connect("code-1", microphone = true, camera = true)) doReturn flowOf(media)
		viewModel.applyIntent(ConferenceIntent.OpenMeeting(title = "", code = "code-1"))
		viewModel.applyIntent(ConferenceIntent.Connect(microphone = true, camera = true))
		viewModel.applyIntent(ConferenceIntent.Minimize)

		viewModel.applyIntent(ConferenceIntent.Restore)

		verify(router).openConference("code-1")
	}
}