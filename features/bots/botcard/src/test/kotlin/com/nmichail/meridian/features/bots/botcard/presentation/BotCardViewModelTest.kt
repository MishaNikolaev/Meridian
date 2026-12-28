package com.nmichail.meridian.features.bots.botcard.presentation

import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.shared.bots.domain.entity.BotCard
import com.nmichail.meridian.shared.bots.domain.entity.BotCommand
import com.nmichail.meridian.shared.bots.domain.usecase.LoadBotCardUseCase
import com.nmichail.meridian.shared.bots.domain.usecase.SendBotMessageUseCase
import com.nmichail.meridian.shared.bots.domain.usecase.StartBotUseCase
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
class BotCardViewModelTest {

	private val loadBotCardUseCase: LoadBotCardUseCase = mock()
	private val startBotUseCase: StartBotUseCase = mock()
	private val sendBotMessageUseCase: SendBotMessageUseCase = mock()
	private val router: BotCardRouter = mock()
	private val viewModel = BotCardViewModel(
		loadBotCardUseCase,
		startBotUseCase,
		sendBotMessageUseCase,
		mock<ErrorDelegate>(),
		router,
	)
	private val loadCard = BotCardIntent.Load(botId = "review")
	private val card = BotCard(
		title = "Code Review Bot",
		subtitle = "Корпоративный бот",
		description = "Описание",
		started = false,
		repository = "MishaNikolaev/Meridian",
		commands = listOf(BotCommand("/help", "Справка")),
		preview = "",
		sentAt = "",
		unread = 0,
	)

	@Test
	fun `load bot card EXPECT Code Review Bot title`() = runTest {
		whenever(loadBotCardUseCase.invoke("review")).doReturn(card)

		viewModel.applyIntent(loadCard)

		val state = viewModel.state.value as BotCardState.Content
		assertEquals("Code Review Bot", state.title)
	}

	@Test
	fun `load bot card EXPECT bot is not started`() = runTest {
		whenever(loadBotCardUseCase.invoke("review")).doReturn(card)

		viewModel.applyIntent(loadCard)

		val state = viewModel.state.value as BotCardState.Content
		assertEquals(false, state.started)
	}

	@Test
	fun `press launch on stopped bot EXPECT start bot called`() = runTest {
		whenever(loadBotCardUseCase.invoke("review")).doReturn(card)
		whenever(startBotUseCase.invoke("review")).doReturn(card.copy(started = true))
		viewModel.applyIntent(loadCard)

		viewModel.applyIntent(BotCardIntent.Start)

		verify(startBotUseCase).invoke("review")
	}

	@Test
	fun `press launch on stopped bot EXPECT bot card closed`() = runTest {
		whenever(loadBotCardUseCase.invoke("review")).doReturn(card)
		whenever(startBotUseCase.invoke("review")).doReturn(card.copy(started = true))
		viewModel.applyIntent(loadCard)

		viewModel.applyIntent(BotCardIntent.Start)

		verify(router).navigateBack()
	}

	@Test
	fun `press launch on stopped bot EXPECT bot marked started`() = runTest {
		whenever(loadBotCardUseCase.invoke("review")).doReturn(card)
		whenever(startBotUseCase.invoke("review")).doReturn(card.copy(started = true))
		viewModel.applyIntent(loadCard)

		viewModel.applyIntent(BotCardIntent.Start)

		assertEquals(true, (viewModel.state.value as BotCardState.Content).started)
	}

	@Test
	fun `press back on bot card EXPECT previous screen`() = runTest {
		viewModel.applyIntent(BotCardIntent.Back)

		verify(router).navigateBack()
	}
}