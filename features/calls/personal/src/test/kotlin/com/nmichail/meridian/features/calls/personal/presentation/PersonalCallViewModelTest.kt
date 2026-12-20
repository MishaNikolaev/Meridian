package com.nmichail.meridian.features.calls.personal.presentation

import com.nmichail.meridian.core.network.R as NetworkR
import com.nmichail.meridian.core.network.error.GatewayCode
import com.nmichail.meridian.core.network.error.GatewayException
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.presentation.NonBlockingErrorProcessResult
import com.nmichail.meridian.component.photopicker.domain.usecase.NoteFacesUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.ReadChatPhotoUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatUseCase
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
import com.nmichail.meridian.shared.calls.domain.usecase.LoadCallUseCase
import com.nmichail.meridian.shared.calls.domain.usecase.StartCallUseCase
import com.nmichail.meridian.shared.calls.domain.usecase.UpdateCallUseCase
import com.nmichail.meridian.shared.chat.domain.realtime.ChatRealtime
import com.nmichail.meridian.testutils.TestCoroutineExtension
import com.nmichail.meridian.testutils.doThrowSafe
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.any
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
	private val loadCallUseCase: LoadCallUseCase = mock()
	private val updateCallUseCase: UpdateCallUseCase = mock()

	private val router: CallsRouter = mock()
	private val readChatPhotoUseCase: ReadChatPhotoUseCase = mock()
	private val noteFacesUseCase: NoteFacesUseCase = mock()

	private val errorDelegate: ErrorDelegate = mock()
	private val viewModel = PersonalCallViewModel(
		realtime = realtime,
		loadSignalsUseCase = loadSignalsUseCase,
		sendSignalUseCase = sendSignalUseCase,
		startCallUseCase = startCallUseCase,
		loadCallUseCase = loadCallUseCase,
		updateCallUseCase = updateCallUseCase,
		loadCallIceUseCase = mock<LoadCallIceUseCase>(),
		noteFacesUseCase = noteFacesUseCase,
		readChatPhotoUseCase = readChatPhotoUseCase,
		readChatUseCase = mock<ReadChatUseCase>(),
		outgoingRing = mock<OutgoingRing>(),
		callBinding = mock<CallBinding>(),
		router = router,
		errorDelegate = errorDelegate,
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
				camera = true,
				chatId = "chat-1",
				incoming = false,
				video = true,
				invited = false,
				connection = null,
				photoId = "",
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `load group call photo EXPECT cached group photo`() = runTest {
		whenever(realtime.calls) doReturn MutableSharedFlow()
		whenever(startCallUseCase.invoke("chat-1", CallMedia.VIDEO)) doReturn placed
		whenever(readChatPhotoUseCase.invoke("chat-1")) doReturn "group-photo"
		viewModel.applyIntent(open)

		viewModel.applyIntent(PersonalCallIntent.LoadFace(personId = ""))

		val current = viewModel.state.value as PersonalCallState.Content
		assertEquals("group-photo", current.photoId)
	}

	@Test
	fun `load personal video call photo EXPECT person photo`() = runTest {
		whenever(realtime.calls) doReturn MutableSharedFlow()
		whenever(startCallUseCase.invoke("chat-1", CallMedia.VIDEO)) doReturn placed
		whenever(noteFacesUseCase.invoke(listOf("peer"))) doReturn mapOf("peer" to "person-photo")
		viewModel.applyIntent(open)

		viewModel.applyIntent(PersonalCallIntent.LoadFace(personId = "peer"))

		val current = viewModel.state.value as PersonalCallState.Content
		assertEquals("person-photo", current.photoId)
	}

	@Test
	fun `load personal audio call photo EXPECT person photo`() = runTest {
		whenever(realtime.calls) doReturn MutableSharedFlow()
		whenever(startCallUseCase.invoke("chat-1", CallMedia.AUDIO)) doReturn placed
		whenever(noteFacesUseCase.invoke(listOf("peer"))) doReturn mapOf("peer" to "person-photo")
		viewModel.applyIntent(open.copy(video = false))

		viewModel.applyIntent(PersonalCallIntent.LoadFace(personId = "peer"))

		val current = viewModel.state.value as PersonalCallState.Content
		assertEquals("person-photo", current.photoId)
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
				camera = true,
				chatId = "chat-1",
				incoming = false,
				video = true,
				invited = false,
				connection = null,
				photoId = "",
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
				camera = true,
				chatId = "chat-1",
				incoming = false,
				video = true,
				invited = false,
				connection = null,
				photoId = "",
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
	fun `incoming ringing EXPECT incoming content`() = runTest {
		whenever(realtime.calls) doReturn MutableSharedFlow()
		whenever(loadCallUseCase.invoke("call-1")) doReturn placed

		viewModel.applyIntent(open.copy(callId = "call-1", incoming = true, video = false))

		assertEquals(
			PersonalCallState.Content(
				callId = "call-1",
				stage = RingStage.INCOMING,
				connectedAt = null,
				remoteVideo = false,
				muted = false,
				camera = false,
				chatId = "chat-1",
				incoming = true,
				video = false,
				invited = false,
				connection = null,
				photoId = "",
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `incoming missed EXPECT call closed`() = runTest {
		whenever(realtime.calls) doReturn MutableSharedFlow()
		whenever(loadCallUseCase.invoke("call-1")) doReturn placed.copy(state = CallPhase.MISSED)

		viewModel.applyIntent(open.copy(callId = "call-1", incoming = true, video = false))

		assertEquals(RingStage.ENDED, (viewModel.state.value as PersonalCallState.Content).stage)
	}

	@Test
	fun `decline finished call EXPECT call closed`() = runTest {
		whenever(realtime.calls) doReturn MutableSharedFlow()
		whenever(loadCallUseCase.invoke("call-1")) doReturn placed
		whenever(updateCallUseCase.invoke("call-1", CallPhase.DECLINED))
			.doThrowSafe(GatewayException(code = GatewayCode.CALL_FINISHED))
		viewModel.applyIntent(open.copy(callId = "call-1", incoming = true, video = false))

		viewModel.applyIntent(PersonalCallIntent.Phase(CallPhase.DECLINED))

		assertEquals(RingStage.ENDED, (viewModel.state.value as PersonalCallState.Content).stage)
	}

	@Test
	fun `session ended EXPECT outgoing content stays`() = runTest {
		whenever(realtime.calls) doReturn MutableSharedFlow()
		whenever(startCallUseCase.invoke("chat-1", CallMedia.VIDEO)) doReturn placed
		viewModel.applyIntent(open)

		whenever(errorDelegate.processNonBlockingError(any())) doReturn NonBlockingErrorProcessResult.Handled
		viewModel.applyIntent(PersonalCallIntent.Failed(GatewayException(code = GatewayCode.UNAUTHORIZED)))

		assertEquals(
			PersonalCallState.Content(
				callId = "call-1",
				stage = RingStage.OUTGOING,
				connectedAt = null,
				remoteVideo = false,
				muted = false,
				camera = true,
				chatId = "chat-1",
				incoming = false,
				video = true,
				invited = false,
				connection = null,
				photoId = "",
			),
			viewModel.state.value,
		)
	}
}