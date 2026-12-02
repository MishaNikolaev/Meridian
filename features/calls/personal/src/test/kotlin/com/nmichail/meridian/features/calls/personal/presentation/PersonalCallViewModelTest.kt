package com.nmichail.meridian.features.calls.personal.presentation

import com.nmichail.meridian.core.network.R as NetworkR
import com.nmichail.meridian.core.network.device.DeviceIdentityRepository
import com.nmichail.meridian.core.network.error.GatewayCode
import com.nmichail.meridian.core.network.error.GatewayException
import com.nmichail.meridian.core.network.error.presentation.DefaultErrorEventConverter
import com.nmichail.meridian.core.network.error.presentation.DefaultErrorReactionConverter
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.presentation.ErrorLogger
import com.nmichail.meridian.core.network.error.presentation.ErrorRouter
import com.nmichail.meridian.core.network.session.SessionRepository
import com.nmichail.meridian.component.photopicker.domain.usecase.NoteFacesUseCase
import com.nmichail.meridian.features.calls.personal.presentation.compose.call.media.CallBinding
import com.nmichail.meridian.features.calls.ring.OutgoingRing
import com.nmichail.meridian.features.calls.catalog.domain.usecase.LoadCallIceUseCase
import com.nmichail.meridian.features.calls.catalog.presentation.CallsRouter
import com.nmichail.meridian.features.calls.signal.domain.usecase.LoadSignalsUseCase
import com.nmichail.meridian.features.calls.signal.domain.usecase.SendSignalUseCase
import com.nmichail.meridian.shared.calls.domain.entity.CallMedia
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.shared.calls.domain.entity.PlacedCall
import com.nmichail.meridian.shared.calls.domain.entity.RingStage
import com.nmichail.meridian.shared.calls.domain.usecase.StartCallUseCase
import com.nmichail.meridian.shared.calls.domain.usecase.UpdateCallUseCase
import com.nmichail.meridian.shared.chat.domain.realtime.ChatRealtime
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class PersonalCallViewModelTest {

	private val open = PersonalCallIntent.Open(
		chatId = "chat-1",
		callId = "",
		incoming = false,
		video = true,
		accepted = false,
	)

	private val realtime: ChatRealtime = mock()

	private val loadSignalsUseCase: LoadSignalsUseCase = mock()
	private val sendSignalUseCase: SendSignalUseCase = mock()

	private val placed = PlacedCall(
		callId = "call-1",
		chatId = "chat-1",
		initiatorUserId = "user-1",
		state = CallPhase.RINGING,
	)

	private val startCallUseCase: StartCallUseCase = mock()

	private val router = object : CallsRouter {
		override fun openConference(code: String) = Unit

		override fun closeConference() = Unit

		override fun navigateBack() = Unit
	}

	private val viewModel = PersonalCallViewModel(
		realtime = realtime,
		loadSignalsUseCase = loadSignalsUseCase,
		sendSignalUseCase = sendSignalUseCase,
		startCallUseCase = startCallUseCase,
		updateCallUseCase = mock<UpdateCallUseCase>(),
		loadCallIceUseCase = mock<LoadCallIceUseCase>(),
		noteFacesUseCase = mock<NoteFacesUseCase>(),
		outgoingRing = mock<OutgoingRing>(),
		callBinding = mock<CallBinding>(),
		router = router,
		errorDelegate = ErrorDelegate(
			errorLogger = ErrorLogger(),
			defaultErrorReactionConverter = DefaultErrorReactionConverter(),
			defaultErrorEventConverter = DefaultErrorEventConverter(),
			errorRouter = mock<ErrorRouter>(),
			sessionRepository = mock<SessionRepository>(),
			deviceIdentityRepository = mock<DeviceIdentityRepository>(),
		),
	)

	@Test
	fun `open EXPECT outgoing content`() = runTest {
		whenever(realtime.calls) doReturn MutableSharedFlow()
		whenever(startCallUseCase.invoke("chat-1", CallMedia.VIDEO)) doReturn placed

		viewModel.applyIntent(open)

		assertEquals(
			PersonalCallState.Content(
				callId = "call-1",
				stage = RingStage.OUTGOING,
				connectedAt = null,
				remoteVideo = false,
				muted = false,
				chatId = "chat-1",
				incoming = false,
				video = true,
				invited = false,
				connection = null,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `place call EXPECT outgoing content`() = runTest {
		whenever(realtime.calls) doReturn MutableSharedFlow()
		whenever(startCallUseCase.invoke("chat-1", CallMedia.VIDEO)) doReturn placed
		viewModel.applyIntent(open)

		viewModel.applyIntent(
			PersonalCallIntent.UpdateCall(
				callId = "call-1",
				phase = CallPhase.RINGING,
			),
		)

		assertEquals(
			PersonalCallState.Content(
				callId = "call-1",
				stage = RingStage.OUTGOING,
				connectedAt = null,
				remoteVideo = false,
				muted = false,
				chatId = "chat-1",
				incoming = false,
				video = true,
				invited = false,
				connection = null,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `open again EXPECT outgoing content stays`() = runTest {
		whenever(realtime.calls) doReturn MutableSharedFlow()
		whenever(startCallUseCase.invoke("chat-1", CallMedia.VIDEO)) doReturn placed
		viewModel.applyIntent(open)

		viewModel.applyIntent(open)

		assertEquals(
			PersonalCallState.Content(
				callId = "call-1",
				stage = RingStage.OUTGOING,
				connectedAt = null,
				remoteVideo = false,
				muted = false,
				chatId = "chat-1",
				incoming = false,
				video = true,
				invited = false,
				connection = null,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `show no connection EXPECT error`() = runTest {
		whenever(realtime.calls) doReturn MutableSharedFlow()
		whenever(startCallUseCase.invoke("chat-1", CallMedia.VIDEO)) doReturn placed
		viewModel.applyIntent(open)

		viewModel.applyIntent(PersonalCallIntent.ShowError(message = NetworkR.string.error_no_connection))

		assertEquals(
			PersonalCallState.Error(message = NetworkR.string.error_no_connection),
			viewModel.state.value,
		)
	}

	@Test
	fun `session ended EXPECT outgoing content stays`() = runTest {
		whenever(realtime.calls) doReturn MutableSharedFlow()
		whenever(startCallUseCase.invoke("chat-1", CallMedia.VIDEO)) doReturn placed
		viewModel.applyIntent(open)

		viewModel.applyIntent(PersonalCallIntent.Failed(GatewayException(code = GatewayCode.UNAUTHORIZED)))

		assertEquals(
			PersonalCallState.Content(
				callId = "call-1",
				stage = RingStage.OUTGOING,
				connectedAt = null,
				remoteVideo = false,
				muted = false,
				chatId = "chat-1",
				incoming = false,
				video = true,
				invited = false,
				connection = null,
			),
			viewModel.state.value,
		)
	}
}