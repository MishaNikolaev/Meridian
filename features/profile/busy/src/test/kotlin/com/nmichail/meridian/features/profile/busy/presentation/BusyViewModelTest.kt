package com.nmichail.meridian.features.profile.busy.presentation

import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.shared.busy.domain.usecase.LoadOwnBusyUseCase
import com.nmichail.meridian.shared.busy.domain.usecase.SaveBusySlotsUseCase
import com.nmichail.meridian.testutils.TestCoroutineExtension
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class BusyViewModelTest {
	private val loadOwnBusyUseCase: LoadOwnBusyUseCase = mock()
	private val saveBusySlotsUseCase: SaveBusySlotsUseCase = mock()
	private val router: BusyRouter = mock()
	private val errorDelegate: ErrorDelegate = mock()
	private val viewModel = BusyViewModel(
		loadOwnBusyUseCase = loadOwnBusyUseCase,
		saveBusySlotsUseCase = saveBusySlotsUseCase,
		errorDelegate = errorDelegate,
		router = router,
	)

	@Test
	fun `load EXPECT slots loaded`() = runTest {
		whenever(loadOwnBusyUseCase.invoke(LocalDate.now().toString())) doReturn listOf(0, 2)

		viewModel.applyIntent(BusyIntent.Load)

		assertEquals(setOf(0, 2), (viewModel.state.value as BusyState.Content).slots)
	}

	@Test
	fun `toggle EXPECT slot saved`() = runTest {
		whenever(loadOwnBusyUseCase.invoke(LocalDate.now().toString())) doReturn emptyList()
		whenever(saveBusySlotsUseCase.invoke(LocalDate.now().toString(), listOf(1))) doReturn listOf(1)
		viewModel.applyIntent(BusyIntent.Load)

		viewModel.applyIntent(BusyIntent.Toggle(1))

		assertEquals(setOf(1), (viewModel.state.value as BusyState.Content).slots)
	}

	@Test
	fun `toggle on a future day EXPECT updated content`() = runTest {
		val future = LocalDate.now().plusMonths(1)
		whenever(loadOwnBusyUseCase(future.toString())) doReturn listOf(4)
		whenever(saveBusySlotsUseCase(future.toString(), listOf(4, 6))) doReturn listOf(4, 6)
		viewModel.applyIntent(BusyIntent.PickDay(future))

		viewModel.applyIntent(BusyIntent.Toggle(6))

		assertEquals(BusyState.Content(future, setOf(4, 6), false), viewModel.state.value)
	}

	@Test
	fun `pick a future day EXPECT slots loaded for that day`() = runTest {
		val future = LocalDate.now().plusMonths(1)
		whenever(loadOwnBusyUseCase(future.toString())) doReturn listOf(4)

		viewModel.applyIntent(BusyIntent.PickDay(future))

		verify(loadOwnBusyUseCase).invoke(future.toString())
	}

	@Test
	fun `toggle on a future day EXPECT slots saved for that day`() = runTest {
		val future = LocalDate.now().plusMonths(1)
		whenever(loadOwnBusyUseCase(future.toString())) doReturn listOf(4)
		whenever(saveBusySlotsUseCase(future.toString(), listOf(4, 6))) doReturn listOf(4, 6)
		viewModel.applyIntent(BusyIntent.PickDay(future))

		viewModel.applyIntent(BusyIntent.Toggle(6))

		verify(saveBusySlotsUseCase).invoke(future.toString(), listOf(4, 6))
	}

	@Test
	fun `pick a past day EXPECT initial state`() = runTest {
		viewModel.applyIntent(BusyIntent.PickDay(LocalDate.now().minusDays(1)))

		assertEquals(BusyState.Initial, viewModel.state.value)
	}

	@Test
	fun `pick a past day EXPECT no slot loads`() = runTest {
		viewModel.applyIntent(BusyIntent.PickDay(LocalDate.now().minusDays(1)))

		verifyNoInteractions(loadOwnBusyUseCase)
	}

	@Test
	fun `failed save EXPECT last saved slots restored`() = runTest {
		val today = LocalDate.now()
		whenever(loadOwnBusyUseCase(today.toString())) doReturn listOf(4)
		whenever(saveBusySlotsUseCase(today.toString(), listOf(1, 4))) doThrow IllegalStateException("Save failed")
		viewModel.applyIntent(BusyIntent.Load)

		viewModel.applyIntent(BusyIntent.Toggle(1))

		assertEquals(BusyState.Content(today, setOf(4), false), viewModel.state.value)
	}

	@Test
	fun `failed save EXPECT error reported`() = runTest {
		val today = LocalDate.now()
		val error = IllegalStateException("Save failed")
		whenever(loadOwnBusyUseCase(today.toString())) doReturn listOf(4)
		whenever(saveBusySlotsUseCase(today.toString(), listOf(1, 4))) doThrow error
		viewModel.applyIntent(BusyIntent.Load)

		viewModel.applyIntent(BusyIntent.Toggle(1))

		verify(errorDelegate).processNonBlockingError(error)
	}

	@Test
	fun `navigate back EXPECT router method invocation`() = runTest {
		viewModel.applyIntent(BusyIntent.Back)

		verify(router).navigateBack()
	}
}