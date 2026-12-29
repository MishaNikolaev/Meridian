package com.nmichail.meridian.features.dev.networkselection.domain.usecase

import com.nmichail.meridian.core.network.config.Endpoint
import com.nmichail.meridian.features.dev.networkselection.domain.repository.EndpointRepository
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class SetEndpointUseCaseTest {

	private val repository: EndpointRepository = mock()
	private val useCase = SetEndpointUseCase(repository)

	@Test
	fun `invoke EXPECT repository set endpoint`() {
		useCase(Endpoint.Debug)

		verify(repository).setEndpoint(Endpoint.Debug)
	}
}