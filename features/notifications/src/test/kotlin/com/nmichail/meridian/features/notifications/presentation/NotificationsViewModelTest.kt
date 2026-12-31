package com.nmichail.meridian.features.notifications.presentation

import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.shared.calls.domain.entity.PlacedCall
import com.nmichail.meridian.shared.calls.domain.usecase.LoadCallUseCase
import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import com.nmichail.meridian.shared.push.domain.entity.NotificationKind
import com.nmichail.meridian.shared.push.domain.usecase.MarkAllNotificationsReadUseCase
import com.nmichail.meridian.shared.push.domain.usecase.MarkNotificationReadUseCase
import com.nmichail.meridian.shared.push.domain.usecase.ObserveNotificationFeedUseCase
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class NotificationsViewModelTest {

	private val message = NotificationEvent(
		id = "1",
		kind = NotificationKind.MESSAGE,
		title = "Анна",
		body = "привет",
		chatId = "chat",
		messageId = "m1",
		threadRoot = "root",
		callId = "",
		personId = "p1",
		chatTitle = "Анна",
		corporate = false,
		video = false,
		photoId = "",
		createdAt = 1L,
		read = false,
	)
	private val feed = MutableStateFlow(listOf(message))
	private val callEvent = NotificationEvent(
		id = "2",
		kind = NotificationKind.CALL,
		title = "Анна",
		body = "",
		chatId = "chat",
		messageId = "",
		threadRoot = "",
		callId = "call-1",
		personId = "p1",
		chatTitle = "Анна",
		corporate = false,
		video = false,
		photoId = "",
		createdAt = 1L,
		read = true,
	)
	private val placed = PlacedCall(
		callId = "call-1",
		chatId = "chat",
		initiatorUserId = "p1",
		state = CallPhase.RINGING,
	)

	private val observeNotificationFeedUseCase: ObserveNotificationFeedUseCase = mock()
	private val markNotificationReadUseCase: MarkNotificationReadUseCase = mock()
	private val markAllNotificationsReadUseCase: MarkAllNotificationsReadUseCase = mock()
	private val loadCallUseCase: LoadCallUseCase = mock()
	private val router: NotificationsRouter = mock()
	private val viewModel = NotificationsViewModel(
		storeFactory = NotificationsStoreFactory(
			storeFactory = DefaultStoreFactory(),
			observeNotificationFeedUseCase = observeNotificationFeedUseCase,
			markNotificationReadUseCase = markNotificationReadUseCase,
			markAllNotificationsReadUseCase = markAllNotificationsReadUseCase,
			loadCallUseCase = loadCallUseCase,
		),
		router = router,
	)

	@Test
	fun `load EXPECT content`() = runTest {
		whenever(observeNotificationFeedUseCase.invoke()) doReturn feed

		viewModel.accept(NotificationsStore.Intent.Load)

		assertEquals(
			NotificationsStore.State.Content(events = listOf(message)),
			viewModel.state.value,
		)
	}

	@Test
	fun `load EXPECT mark all read`() = runTest {
		whenever(observeNotificationFeedUseCase.invoke()) doReturn feed

		viewModel.accept(NotificationsStore.Intent.Load)

		verify(markAllNotificationsReadUseCase).invoke()
	}

	@Test
	fun `open message EXPECT conversation`() = runTest {
		whenever(observeNotificationFeedUseCase.invoke()) doReturn feed
		viewModel.accept(NotificationsStore.Intent.Load)

		viewModel.accept(NotificationsStore.Intent.Open(event = message))

		verify(router).openConversation(
			chatId = "chat",
			title = "Анна",
			corporate = false,
			personId = "p1",
			rootMessageId = "root",
			focusedMessageId = "m1",
		)
	}

	@Test
	fun `open ringing call EXPECT incoming`() = runTest {
		whenever(observeNotificationFeedUseCase.invoke()) doReturn MutableStateFlow(listOf(callEvent))
		whenever(loadCallUseCase.invoke("call-1")) doReturn placed
		viewModel.accept(NotificationsStore.Intent.Load)

		viewModel.accept(NotificationsStore.Intent.Open(event = callEvent))

		verify(router).openIncomingCall(
			chatId = "chat",
			title = "Анна",
			personId = "p1",
			callId = "call-1",
			video = false,
		)
	}

	@Test
	fun `open finished call EXPECT conversation`() = runTest {
		whenever(observeNotificationFeedUseCase.invoke()) doReturn MutableStateFlow(listOf(callEvent))
		whenever(loadCallUseCase.invoke("call-1")) doReturn placed.copy(state = CallPhase.ENDED)
		viewModel.accept(NotificationsStore.Intent.Load)

		viewModel.accept(NotificationsStore.Intent.Open(event = callEvent))

		verify(router).openConversation(
			chatId = "chat",
			title = "Анна",
			corporate = false,
			personId = "p1",
			rootMessageId = null,
			focusedMessageId = null,
		)
	}
}