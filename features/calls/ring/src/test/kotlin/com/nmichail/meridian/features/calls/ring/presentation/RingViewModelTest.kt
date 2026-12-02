package com.nmichail.meridian.features.calls.ring.presentation

import androidx.lifecycle.Observer
import com.nmichail.meridian.core.network.R
import com.nmichail.meridian.core.network.device.DeviceIdentityRepository
import com.nmichail.meridian.core.network.error.GatewayCode
import com.nmichail.meridian.core.network.error.GatewayException
import com.nmichail.meridian.core.network.error.presentation.DefaultErrorEventConverter
import com.nmichail.meridian.core.network.error.presentation.DefaultErrorReactionConverter
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.presentation.ErrorLogger
import com.nmichail.meridian.core.network.error.presentation.ErrorRouter
import com.nmichail.meridian.core.network.session.SessionRepository
import com.nmichail.meridian.features.calls.ring.RingRouter
import com.nmichail.meridian.shared.calls.domain.entity.CallMedia
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.shared.calls.domain.usecase.UpdateCallUseCase
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatUseCase
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import com.nmichail.meridian.testutils.InstantExecutorExtension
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
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class, InstantExecutorExtension::class)
class RingViewModelTest {

	private val router: RingRouter = mock()
	private val eventObserver: Observer<RingEvent> = mock()
	private val chat = Chat(
		id = "chat-1",
		type = ChatType.DIRECT,
		title = "Михаил Макбук",
		preview = "",
		fileId = "",
		fileName = "",
		fileType = "",
		sentAt = null,
		unread = 0,
		corporate = false,
		mentioned = false,
		personId = "person-1",
		discussionRoot = null,
		discussionText = null,
		discussionComment = null,
		discussionSentAt = null,
	)
	private val readChatUseCase: ReadChatUseCase = mock()
	private val updateCallUseCase: UpdateCallUseCase = mock()
	private val getUserIdUseCase: GetUserIdUseCase = mock()
	private val viewModel = RingViewModel(
		router,
		readChatUseCase,
		updateCallUseCase,
		getUserIdUseCase,
		ErrorDelegate(
			errorLogger = ErrorLogger(),
			defaultErrorReactionConverter = DefaultErrorReactionConverter(),
			defaultErrorEventConverter = DefaultErrorEventConverter(),
			errorRouter = mock<ErrorRouter>(),
			sessionRepository = mock<SessionRepository>(),
			deviceIdentityRepository = mock<DeviceIdentityRepository>(),
		),
	)

	@Test
	fun `init EXPECT initial`() {
		assertEquals(RingState.Initial, viewModel.state.value)
	}

	@Test
	fun `ignore own ring EXPECT initial`() = runTest {
		whenever(getUserIdUseCase.invoke()) doReturn "me"

		viewModel.applyIntent(
			RingIntent.Update(
				callId = "call-1",
				chatId = "chat-1",
				phase = CallPhase.RINGING,
				actorUserId = "me",
				media = CallMedia.AUDIO,
			),
		)

		assertEquals(RingState.Initial, viewModel.state.value)
	}

	@Test
	fun `ringing EXPECT content`() = runTest {
		whenever(readChatUseCase.invoke(any())) doReturn chat

		viewModel.applyIntent(
			RingIntent.Update(
				callId = "call-1",
				chatId = "chat-1",
				phase = CallPhase.RINGING,
				actorUserId = "other",
				media = CallMedia.AUDIO,
			),
		)

		assertEquals(
			RingState.Content(
				callId = "call-1",
				chatId = "chat-1",
				title = "Михаил Макбук",
				personId = "person-1",
				video = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `empty person EXPECT actor`() = runTest {
		whenever(readChatUseCase.invoke(any())) doReturn chat.copy(personId = "")

		viewModel.applyIntent(
			RingIntent.Update(
				callId = "call-1",
				chatId = "chat-1",
				phase = CallPhase.RINGING,
				actorUserId = "other",
				media = CallMedia.AUDIO,
			),
		)

		assertEquals(
			RingState.Content(
				callId = "call-1",
				chatId = "chat-1",
				title = "Михаил Макбук",
				personId = "other",
				video = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `video ringing EXPECT video content`() = runTest {
		whenever(readChatUseCase.invoke(any())) doReturn chat

		viewModel.applyIntent(
			RingIntent.Update(
				callId = "call-1",
				chatId = "chat-1",
				phase = CallPhase.RINGING,
				actorUserId = "other",
				media = CallMedia.VIDEO,
			),
		)

		assertEquals(
			RingState.Content(
				callId = "call-1",
				chatId = "chat-1",
				title = "Михаил Макбук",
				personId = "person-1",
				video = true,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `same call EXPECT content`() = runTest {
		whenever(readChatUseCase.invoke(any())) doReturn chat

		viewModel.applyIntent(
			RingIntent.Update(
				callId = "call-1",
				chatId = "chat-1",
				phase = CallPhase.RINGING,
				actorUserId = "other",
				media = CallMedia.AUDIO,
			),
		)

		viewModel.applyIntent(
			RingIntent.Update(
				callId = "call-1",
				chatId = "chat-1",
				phase = CallPhase.RINGING,
				actorUserId = "other",
				media = CallMedia.AUDIO,
			),
		)

		assertEquals(
			RingState.Content(
				callId = "call-1",
				chatId = "chat-1",
				title = "Михаил Макбук",
				personId = "person-1",
				video = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `decline EXPECT initial`() = runTest {
		whenever(readChatUseCase.invoke(any())) doReturn chat

		viewModel.applyIntent(
			RingIntent.Update(
				callId = "call-1",
				chatId = "chat-1",
				phase = CallPhase.RINGING,
				actorUserId = "other",
				media = CallMedia.AUDIO,
			),
		)

		viewModel.applyIntent(RingIntent.Decline("call-1"))

		assertEquals(RingState.Initial, viewModel.state.value)
	}

	@Test
	fun `other call ended EXPECT content`() = runTest {
		whenever(readChatUseCase.invoke(any())) doReturn chat

		viewModel.applyIntent(
			RingIntent.Update(
				callId = "call-1",
				chatId = "chat-1",
				phase = CallPhase.RINGING,
				actorUserId = "other",
				media = CallMedia.AUDIO,
			),
		)

		viewModel.applyIntent(
			RingIntent.Update(
				callId = "call-2",
				chatId = "chat-1",
				phase = CallPhase.ENDED,
				actorUserId = "other",
				media = CallMedia.AUDIO,
			),
		)

		assertEquals(
			RingState.Content(
				callId = "call-1",
				chatId = "chat-1",
				title = "Михаил Макбук",
				personId = "person-1",
				video = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `answer EXPECT accepted`() = runTest {
		whenever(readChatUseCase.invoke(any())) doReturn chat

		viewModel.applyIntent(
			RingIntent.Update(
				callId = "call-1",
				chatId = "chat-1",
				phase = CallPhase.RINGING,
				actorUserId = "other",
				media = CallMedia.AUDIO,
			),
		)

		viewModel.event.observeForever(eventObserver)
		viewModel.applyIntent(
			RingIntent.Answer(
				callId = "call-1",
				chatId = "chat-1",
				title = "Анна",
				personId = "person-1",
				video = false,
			),
		)

		verify(eventObserver).onChanged(RingEvent.Accepted("call-1"))
	}

	@Test
	fun `decline EXPECT closed`() = runTest {
		whenever(readChatUseCase.invoke(any())) doReturn chat

		viewModel.applyIntent(
			RingIntent.Update(
				callId = "call-1",
				chatId = "chat-1",
				phase = CallPhase.RINGING,
				actorUserId = "other",
				media = CallMedia.AUDIO,
			),
		)

		viewModel.event.observeForever(eventObserver)
		viewModel.applyIntent(RingIntent.Decline("call-1"))

		verify(eventObserver).onChanged(RingEvent.Closed("call-1"))
	}

	@Test
	fun `open EXPECT incoming screen`() = runTest {
		viewModel.applyIntent(
			RingIntent.Open(
				callId = "call-1",
				chatId = "chat-1",
				title = "Михаил Макбук",
				personId = "person-1",
				video = true,
				accepted = false,
			),
		)

		verify(router).openIncoming(
			chatId = "chat-1",
			title = "Михаил Макбук",
			personId = "person-1",
			callId = "call-1",
			video = true,
			accepted = false,
		)
	}

	@Test
	fun `read failure EXPECT error`() = runTest {
		whenever(readChatUseCase.invoke(any())).doThrowSafe(IOException())

		viewModel.applyIntent(
			RingIntent.Update(
				callId = "call-1",
				chatId = "chat-1",
				phase = CallPhase.RINGING,
				actorUserId = "other",
				media = CallMedia.AUDIO,
			),
		)

		assertEquals(
			RingState.Error(message = R.string.error_no_connection),
			viewModel.state.value,
		)
	}

	@Test
	fun `session ended EXPECT loading`() = runTest {
		whenever(readChatUseCase.invoke(any())).doThrowSafe(GatewayException(code = GatewayCode.UNAUTHORIZED))

		viewModel.applyIntent(
			RingIntent.Update(
				callId = "call-1",
				chatId = "chat-1",
				phase = CallPhase.RINGING,
				actorUserId = "other",
				media = CallMedia.AUDIO,
			),
		)

		assertEquals(
			RingState.Loading(
				callId = "call-1",
				chatId = "chat-1",
				video = false,
			),
			viewModel.state.value,
		)
	}
}