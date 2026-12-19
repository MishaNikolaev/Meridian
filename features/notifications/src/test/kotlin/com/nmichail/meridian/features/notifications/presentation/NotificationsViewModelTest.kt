package com.nmichail.meridian.features.notifications.presentation

import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import com.nmichail.meridian.shared.push.domain.entity.NotificationKind
import com.nmichail.meridian.shared.push.domain.usecase.MarkAllNotificationsReadUseCase
import com.nmichail.meridian.shared.push.domain.usecase.MarkNotificationReadUseCase
import com.nmichail.meridian.shared.push.domain.usecase.ObserveNotificationFeedUseCase
import com.nmichail.meridian.testutils.InstantExecutorExtension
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

@ExtendWith(TestCoroutineExtension::class, InstantExecutorExtension::class)
class NotificationsViewModelTest {

	private val feed = MutableStateFlow(
		listOf(
			NotificationEvent(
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
			),
		),
	)
	private val observeNotificationFeedUseCase: ObserveNotificationFeedUseCase = mock()
	private val markNotificationReadUseCase: MarkNotificationReadUseCase = mock()
	private val markAllNotificationsReadUseCase: MarkAllNotificationsReadUseCase = mock()
	private val router: NotificationsRouter = mock()
	private val viewModel = NotificationsViewModel(
		observeNotificationFeedUseCase,
		markNotificationReadUseCase,
		markAllNotificationsReadUseCase,
		router,
	)

	@Test
	fun `load EXPECT content and mark all read`() = runTest {
		whenever(observeNotificationFeedUseCase.invoke()) doReturn feed

		viewModel.applyIntent(NotificationsIntent.Load)

		val content = viewModel.state.value as NotificationsState.Content
		assertEquals(1, content.items.size)
		assertEquals("Анна", content.items.single().event.title)
		verify(markAllNotificationsReadUseCase).invoke()
	}

	@Test
	fun `open message EXPECT conversation`() = runTest {
		whenever(observeNotificationFeedUseCase.invoke()) doReturn feed
		viewModel.applyIntent(NotificationsIntent.Load)
		val item = (viewModel.state.value as NotificationsState.Content).items.single()

		viewModel.applyIntent(NotificationsIntent.Open(item.event))

		verify(router).openConversation(
			chatId = "chat",
			title = "Анна",
			corporate = false,
			personId = "p1",
			rootMessageId = "root",
			focusedMessageId = "m1",
		)
	}
}