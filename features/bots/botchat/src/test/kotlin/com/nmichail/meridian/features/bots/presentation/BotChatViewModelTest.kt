package com.nmichail.meridian.features.bots.presentation

import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.shared.bots.domain.entity.BotCard
import com.nmichail.meridian.shared.bots.domain.entity.BotMessage
import com.nmichail.meridian.shared.bots.domain.usecase.ActBotMessageUseCase
import com.nmichail.meridian.shared.bots.domain.usecase.LoadBotMessagesUseCase
import com.nmichail.meridian.shared.bots.domain.usecase.SendBotMessageUseCase
import com.nmichail.meridian.shared.bots.domain.usecase.StartBotUseCase
import com.nmichail.meridian.shared.organization.domain.usecase.ReadOrganizationMembersUseCase
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class BotChatViewModelTest {

	private val startBotUseCase: StartBotUseCase = mock()
	private val loadBotMessagesUseCase: LoadBotMessagesUseCase = mock()
	private val sendBotMessageUseCase: SendBotMessageUseCase = mock()
	private val actBotMessageUseCase: ActBotMessageUseCase = mock()
	private val readOrganizationMembersUseCase: ReadOrganizationMembersUseCase = mock()
	private val getUserIdUseCase: GetUserIdUseCase = mock()
	private val router: BotsRouter = mock()
	private val viewModel = BotChatViewModel(
		startBotUseCase,
		loadBotMessagesUseCase,
		sendBotMessageUseCase,
		actBotMessageUseCase,
		readOrganizationMembersUseCase,
		getUserIdUseCase,
		mock<ErrorDelegate>(),
		router,
	)
	private val loadChat = BotChatIntent.Load(botId = "review", messageId = "")
	private val message = BotMessage(
		id = "1",
		mine = false,
		title = "Напоминание",
		text = "Открытых merge request сейчас нет",
		meta = emptyList(),
		sentAt = "2026-12-20T07:00:00Z",
		url = "",
		pullNumber = 0,
		actions = emptyList(),
	)

	@Test
	fun `load bot chat EXPECT saved messages`() = runTest {
		whenever(startBotUseCase.invoke("review")).doReturn(
			BotCard("Code Review Bot", "Бот", "Описание", true, "MishaNikolaev/Meridian", emptyList(), "", "", 0),
		)
		whenever(loadBotMessagesUseCase.invoke("review")).doReturn(listOf(message))

		viewModel.applyIntent(loadChat)

		val state = viewModel.state.value as BotChatState.Content
		assertEquals(1, state.messages.size)
	}

	@Test
	fun `load bot chat EXPECT reminder message title`() = runTest {
		whenever(startBotUseCase.invoke("review")).doReturn(
			BotCard("Code Review Bot", "Бот", "Описание", true, "MishaNikolaev/Meridian", emptyList(), "", "", 0),
		)
		whenever(loadBotMessagesUseCase.invoke("review")).doReturn(listOf(message))

		viewModel.applyIntent(loadChat)

		val state = viewModel.state.value as BotChatState.Content
		assertEquals("Напоминание", state.messages.first().title)
	}

	@Test
	fun `send help command EXPECT command sent to bot`() = runTest {
		whenever(startBotUseCase.invoke("review")).doReturn(
			BotCard("Code Review Bot", "Бот", "Описание", true, "MishaNikolaev/Meridian", emptyList(), "", "", 0),
		)
		whenever(loadBotMessagesUseCase.invoke("review")).doReturn(listOf(message))
		whenever(sendBotMessageUseCase.invoke("review", "/help")).doReturn(message)
		viewModel.applyIntent(loadChat)
		viewModel.applyIntent(BotChatIntent.Draft("/help"))

		viewModel.applyIntent(BotChatIntent.Send)

		verify(sendBotMessageUseCase).invoke("review", "/help")
	}

	@Test
	fun `send help command EXPECT message field cleared`() = runTest {
		whenever(startBotUseCase.invoke("review")).doReturn(
			BotCard("Code Review Bot", "Бот", "Описание", true, "MishaNikolaev/Meridian", emptyList(), "", "", 0),
		)
		whenever(loadBotMessagesUseCase.invoke("review")).doReturn(listOf(message))
		whenever(sendBotMessageUseCase.invoke("review", "/help")).doReturn(message)
		viewModel.applyIntent(loadChat)
		viewModel.applyIntent(BotChatIntent.Draft("/help"))

		viewModel.applyIntent(BotChatIntent.Send)

		assertEquals("", (viewModel.state.value as BotChatState.Content).draft)
	}
}
