package com.nmichail.meridian.features.dev.networkselection.presentation

import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.core.network.config.Endpoint
import com.nmichail.meridian.features.dev.networkselection.domain.usecase.GetCurrentEndpointUseCase
import com.nmichail.meridian.features.dev.networkselection.domain.usecase.GetEndpointsUseCase
import com.nmichail.meridian.features.dev.networkselection.domain.usecase.IsMockUseCase
import com.nmichail.meridian.features.dev.networkselection.domain.usecase.SetEndpointUseCase
import com.nmichail.meridian.features.dev.networkselection.domain.usecase.SetMockUseCase
import com.nmichail.meridian.shared.session.domain.usecase.LogoutUseCase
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
class NetworkSelectionViewModelTest {

	private val getCurrentEndpointUseCase: GetCurrentEndpointUseCase = mock()
	private val getEndpointsUseCase: GetEndpointsUseCase = mock()
	private val setEndpointUseCase: SetEndpointUseCase = mock()
	private val setMockUseCase: SetMockUseCase = mock()
	private val isMockUseCase: IsMockUseCase = mock()
	private val logoutUseCase: LogoutUseCase = mock()
	private val router: NetworkSelectionRouter = mock()
	private val endpoints = Endpoint.entries
	private val viewModel: NetworkSelectionViewModel

	init {
		whenever(getEndpointsUseCase.invoke()) doReturn endpoints
		whenever(getCurrentEndpointUseCase.invoke()) doReturn Endpoint.Debug
		whenever(isMockUseCase.invoke()) doReturn true
		viewModel = NetworkSelectionViewModel(
			storeFactory = NetworkSelectionStoreFactory(
				storeFactory = DefaultStoreFactory(),
				getCurrentEndpointUseCase = getCurrentEndpointUseCase,
				getEndpointsUseCase = getEndpointsUseCase,
				setEndpointUseCase = setEndpointUseCase,
				setMockUseCase = setMockUseCase,
				isMockUseCase = isMockUseCase,
				logoutUseCase = logoutUseCase,
			),
			router = router,
		)
	}

	@Test
	fun `open network selection EXPECT content with data`() {
		assertEquals(
			NetworkSelectionStore.State.Content(
				endpoints = endpoints,
				currentEndpoint = Endpoint.Debug,
				mockState = true,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `set endpoint EXPECT set endpoint use case invoke`() = runTest {
		viewModel.accept(NetworkSelectionStore.Intent.SetEndpoint(Endpoint.Release))

		verify(setEndpointUseCase).invoke(Endpoint.Release)
	}

	@Test
	fun `set endpoint EXPECT set mock use case invoke`() = runTest {
		viewModel.accept(NetworkSelectionStore.Intent.SetEndpoint(Endpoint.Release))

		verify(setMockUseCase).invoke(false)
	}

	@Test
	fun `set endpoint EXPECT state with new endpoint`() = runTest {
		viewModel.accept(NetworkSelectionStore.Intent.SetEndpoint(Endpoint.Release))

		assertEquals(
			NetworkSelectionStore.State.Content(
				endpoints = endpoints,
				currentEndpoint = Endpoint.Release,
				mockState = false,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `set mock EXPECT set mock use case invoke`() = runTest {
		viewModel.accept(NetworkSelectionStore.Intent.SetMock)

		verify(setMockUseCase).invoke(true)
	}

	@Test
	fun `set mock EXPECT state with mock`() = runTest {
		viewModel.accept(NetworkSelectionStore.Intent.SetMock)

		assertEquals(true, (viewModel.state.value as NetworkSelectionStore.State.Content).mockState)
	}

	@Test
	fun `navigate back EXPECT previous screen`() = runTest {
		viewModel.accept(NetworkSelectionStore.Intent.Back)

		verify(router).navigateBack()
	}

	@Test
	fun `set endpoint EXPECT logout`() = runTest {
		viewModel.accept(NetworkSelectionStore.Intent.SetEndpoint(Endpoint.Release))

		verify(logoutUseCase).invoke()
	}

	@Test
	fun `set mock EXPECT restart app`() = runTest {
		viewModel.accept(NetworkSelectionStore.Intent.SetMock)

		verify(router).restartApp()
	}
}
