package com.nmichail.meridian.features.calls.signal.presentation

import com.nmichail.meridian.core.network.R
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.features.calls.signal.domain.entity.SignalCall
import com.nmichail.meridian.features.calls.signal.domain.usecase.LoadSignalsUseCase
import com.nmichail.meridian.features.calls.signal.domain.usecase.SendSignalUseCase
import com.nmichail.meridian.shared.calls.domain.entity.CallMedia
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.shared.calls.domain.entity.PlacedCall
import com.nmichail.meridian.shared.calls.domain.usecase.StartCallUseCase
import com.nmichail.meridian.shared.calls.domain.usecase.UpdateCallUseCase
import com.nmichail.meridian.testutils.TestCoroutineExtension
import com.nmichail.meridian.testutils.doThrowSafe
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class CallSignalViewModelTest {

	private val startCallUseCase: StartCallUseCase = mock()
	private val updateCallUseCase: UpdateCallUseCase = mock()
	private val sendSignalUseCase: SendSignalUseCase = mock()
	private val loadSignalsUseCase: LoadSignalsUseCase = mock()
	private val errorDelegate: ErrorDelegate = mock()
	private val viewModel = CallSignalViewModel(
		startCallUseCase,
		updateCallUseCase,
		sendSignalUseCase,
		loadSignalsUseCase,
		errorDelegate,
	)
	private val call = PlacedCall(
		callId = "call-1",
		chatId = "chat-1",
		initiatorUserId = "self",
		state = CallPhase.RINGING,
	)
	private val ioException = IOException()

	@Test
	fun `init EXPECT initial`() {
		assertEquals(CallSignalState.Initial, viewModel.state.value)
	}

	@Test
	fun `place EXPECT placed call`() = runTest {
		whenever(startCallUseCase.invoke("chat-1", CallMedia.AUDIO)) doReturn call

		viewModel.applyIntent(CallSignalIntent.Place(chatId = "chat-1", media = CallMedia.AUDIO))

		assertEquals(
			CallSignalState.Content(
				callId = call.callId,
				chatId = call.chatId,
				phase = CallPhase.RINGING,
				signals = emptyList(),
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `place while loading EXPECT one start`() = runTest {
		whenever(startCallUseCase.invoke(any(), any())) doReturn call

		viewModel.applyIntent(CallSignalIntent.Place(chatId = "chat-1", media = CallMedia.AUDIO))
		viewModel.applyIntent(CallSignalIntent.Place(chatId = "chat-1", media = CallMedia.VIDEO))

		verify(
			startCallUseCase,
			times(1),
		).invoke(
			any(),
			any(),
		)
	}

	@Test
	fun `update before place EXPECT published phase`() = runTest {
		whenever(startCallUseCase.invoke("chat-1", CallMedia.AUDIO)) doReturn call
		whenever(updateCallUseCase.invoke(call.callId, CallPhase.ENDED)) doReturn call
		viewModel.applyIntent(CallSignalIntent.Update(callId = "", phase = CallPhase.ENDED))

		viewModel.applyIntent(CallSignalIntent.Place(chatId = "chat-1", media = CallMedia.AUDIO))

		assertEquals(CallPhase.RINGING, (viewModel.state.value as CallSignalState.Content).phase)
	}

	@Test
	fun `place failure EXPECT error`() = runTest {
		whenever(startCallUseCase.invoke("chat-1", CallMedia.AUDIO)).doThrowSafe(ioException)

		viewModel.applyIntent(CallSignalIntent.Place(chatId = "chat-1", media = CallMedia.AUDIO))

		assertEquals(CallSignalState.Error(message = R.string.error_no_connection), viewModel.state.value)
	}

	@Test
	fun `update after failed place EXPECT error`() = runTest {
		whenever(startCallUseCase.invoke("chat-1", CallMedia.AUDIO)).doThrowSafe(ioException)
		viewModel.applyIntent(CallSignalIntent.Place(chatId = "chat-1", media = CallMedia.AUDIO))

		viewModel.applyIntent(CallSignalIntent.Update(callId = "", phase = CallPhase.MISSED))

		assertEquals(CallSignalState.Error(message = R.string.error_no_connection), viewModel.state.value)
	}

	@Test
	fun `update EXPECT published phase`() = runTest {
		whenever(updateCallUseCase.invoke("call-1", CallPhase.ACCEPTED)) doReturn call

		viewModel.applyIntent(CallSignalIntent.Update(callId = "call-1", phase = CallPhase.ACCEPTED))

		assertEquals(CallPhase.ACCEPTED, (viewModel.state.value as CallSignalState.Content).phase)
	}

	@Test
	fun `empty start EXPECT initial`() = runTest {
		viewModel.applyIntent(CallSignalIntent.Start(callId = "", chatId = "chat-1"))

		assertEquals(CallSignalState.Initial, viewModel.state.value)
	}

	@Test
	fun `start EXPECT signals in order`() = runTest {
		val incoming = listOf("offer", "ice")
		whenever(loadSignalsUseCase.invoke(SignalCall("call-1", "chat-1"))) doReturn incoming

		viewModel.applyIntent(CallSignalIntent.Start(callId = "call-1", chatId = "chat-1"))

		assertEquals(incoming, (viewModel.state.value as CallSignalState.Content).signals)
	}

	@Test
	fun `empty outgoing EXPECT nothing sent`() = runTest {
		viewModel.applyIntent(CallSignalIntent.Outgoing(callId = "", chatId = "chat-1", body = "offer"))

		verify(sendSignalUseCase, never()).invoke(any(), any())
	}

	@Test
	fun `outgoing EXPECT sent signal`() = runTest {
		viewModel.applyIntent(
			CallSignalIntent.Outgoing(callId = "call-1", chatId = "chat-1", body = "offer"),
		)

		verify(sendSignalUseCase).invoke(SignalCall("call-1", "chat-1"), "offer")
	}
}