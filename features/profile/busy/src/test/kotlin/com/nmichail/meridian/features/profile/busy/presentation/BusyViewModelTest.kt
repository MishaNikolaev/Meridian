package com.nmichail.meridian.features.profile.busy.presentation

import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.core.network.error.GatewayCode
import com.nmichail.meridian.core.network.error.GatewayException
import com.nmichail.meridian.core.network.error.presentation.BlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.presentation.ErrorReactionOptions
import com.nmichail.meridian.core.network.R as NetworkR
import com.nmichail.meridian.shared.busy.domain.usecase.LoadOwnBusyUseCase
import com.nmichail.meridian.shared.busy.domain.usecase.SaveBusySlotsUseCase
import com.nmichail.meridian.testutils.TestCoroutineExtension
import com.nmichail.meridian.testutils.doThrowSafe
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(TestCoroutineExtension::class)
class BusyViewModelTest {
	init {
		Dispatchers.setMain(UnconfinedTestDispatcher())
	}

	private val loadOwnBusyUseCase: LoadOwnBusyUseCase = mock()
	private val saveBusySlotsUseCase: SaveBusySlotsUseCase = mock()
	private val router: BusyRouter = mock()
	private val errorDelegate: ErrorDelegate = mock()
	private val viewModel = BusyViewModel(
		storeFactory = BusyStoreFactory(
			storeFactory = DefaultStoreFactory(),
			loadOwnBusyUseCase = loadOwnBusyUseCase,
			saveBusySlotsUseCase = saveBusySlotsUseCase,
			errorDelegate = errorDelegate,
		),
		router = router,
	)

	@Test
	fun `load EXPECT slots loaded`() = runTest {
		whenever(loadOwnBusyUseCase.invoke(LocalDate.now().toString())) doReturn listOf(0, 2)

		viewModel.accept(BusyStore.Intent.Load)

		assertEquals(setOf(0, 2), (viewModel.state.value as BusyStore.State.Content).slots)
	}

	@Test
	fun `toggle EXPECT slot saved`() = runTest {
		whenever(loadOwnBusyUseCase.invoke(LocalDate.now().toString())) doReturn emptyList()
		whenever(saveBusySlotsUseCase.invoke(LocalDate.now().toString(), listOf(1))) doReturn listOf(1)
		viewModel.accept(BusyStore.Intent.Load)

		viewModel.accept(BusyStore.Intent.Toggle(1))

		assertEquals(setOf(1), (viewModel.state.value as BusyStore.State.Content).slots)
	}

	@Test
	fun `toggle on a future day EXPECT updated content`() = runTest {
		val future = LocalDate.now().plusMonths(1)
		whenever(loadOwnBusyUseCase(LocalDate.now().toString())) doReturn emptyList()
		whenever(loadOwnBusyUseCase(future.toString())) doReturn listOf(4)
		whenever(saveBusySlotsUseCase(future.toString(), listOf(4, 6))) doReturn listOf(4, 6)
		viewModel.accept(BusyStore.Intent.PickDay(future))

		viewModel.accept(BusyStore.Intent.Toggle(6))

		assertEquals(BusyStore.State.Content(future, setOf(4, 6), false), viewModel.state.value)
	}

	@Test
	fun `pick a future day EXPECT slots loaded for that day`() = runTest {
		val future = LocalDate.now().plusMonths(1)
		whenever(loadOwnBusyUseCase(LocalDate.now().toString())) doReturn emptyList()
		whenever(loadOwnBusyUseCase(future.toString())) doReturn listOf(4)

		viewModel.accept(BusyStore.Intent.PickDay(future))

		verify(loadOwnBusyUseCase).invoke(future.toString())
	}

	@Test
	fun `toggle on a future day EXPECT slots saved for that day`() = runTest {
		val future = LocalDate.now().plusMonths(1)
		whenever(loadOwnBusyUseCase(LocalDate.now().toString())) doReturn emptyList()
		whenever(loadOwnBusyUseCase(future.toString())) doReturn listOf(4)
		whenever(saveBusySlotsUseCase(future.toString(), listOf(4, 6))) doReturn listOf(4, 6)
		viewModel.accept(BusyStore.Intent.PickDay(future))

		viewModel.accept(BusyStore.Intent.Toggle(6))

		verify(saveBusySlotsUseCase).invoke(future.toString(), listOf(4, 6))
	}

	@Test
	fun `pick a past day EXPECT today content`() = runTest {
		whenever(loadOwnBusyUseCase.invoke(LocalDate.now().toString())) doReturn listOf(4)
		viewModel.accept(BusyStore.Intent.Load)

		viewModel.accept(BusyStore.Intent.PickDay(LocalDate.now().minusDays(1)))

		assertEquals(BusyStore.State.Content(LocalDate.now(), setOf(4), false), viewModel.state.value)
	}

	@Test
	fun `pick a past day EXPECT no extra slot loads`() = runTest {
		whenever(loadOwnBusyUseCase.invoke(LocalDate.now().toString())) doReturn emptyList()

		viewModel.accept(BusyStore.Intent.PickDay(LocalDate.now().minusDays(1)))

		verify(loadOwnBusyUseCase, times(1)).invoke(LocalDate.now().toString())
	}

	@Test
	fun `failed save EXPECT last saved slots restored`() = runTest {
		val today = LocalDate.now()
		whenever(loadOwnBusyUseCase(today.toString())) doReturn listOf(4)
		whenever(saveBusySlotsUseCase(today.toString(), listOf(1, 4))) doThrow IllegalStateException("Save failed")
		viewModel.accept(BusyStore.Intent.Load)

		viewModel.accept(BusyStore.Intent.Toggle(1))

		assertEquals(BusyStore.State.Content(today, setOf(4), false), viewModel.state.value)
	}

	@Test
	fun `failed save EXPECT error reported`() = runTest {
		val today = LocalDate.now()
		val error = IllegalStateException("Save failed")
		whenever(loadOwnBusyUseCase(today.toString())) doReturn listOf(4)
		whenever(saveBusySlotsUseCase(today.toString(), listOf(1, 4))) doThrow error
		viewModel.accept(BusyStore.Intent.Load)

		viewModel.accept(BusyStore.Intent.Toggle(1))

		verify(errorDelegate).processNonBlockingError(error)
	}

	@Test
	fun `load failure EXPECT error`() = runTest {
		whenever(loadOwnBusyUseCase.invoke(LocalDate.now().toString())) doThrowSafe IOException()
		whenever(
			errorDelegate.processBlockingError(any(), any<BusyStore.Intent>(), anyOrNull()),
		) doReturn BlockingErrorProcessResult.NotHandled(
			recommended = ErrorReactionOptions.RetryOnly(BusyStore.Intent.Load),
		)

		viewModel.accept(BusyStore.Intent.Load)

		assertEquals(
			BusyStore.State.Error(
				day = LocalDate.now(),
				message = NetworkR.string.error_no_connection,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `session ended EXPECT loading`() = runTest {
		whenever(loadOwnBusyUseCase.invoke(LocalDate.now().toString())) doThrowSafe GatewayException(
			code = GatewayCode.UNAUTHORIZED,
		)
		whenever(
			errorDelegate.processBlockingError(any(), any<BusyStore.Intent>(), anyOrNull()),
		) doReturn BlockingErrorProcessResult.Handled

		viewModel.accept(BusyStore.Intent.Load)

		assertEquals(BusyStore.State.Loading(day = LocalDate.now()), viewModel.state.value)
	}

	@Test
	fun `navigate back EXPECT router method invocation`() = runTest {
		viewModel.accept(BusyStore.Intent.Back)

		verify(router).navigateBack()
	}
}