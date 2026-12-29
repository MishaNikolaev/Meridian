package com.nmichail.meridian.features.dev.networkselection.domain.usecase

import com.nmichail.meridian.core.network.config.Endpoint
import com.nmichail.meridian.features.dev.networkselection.domain.repository.EndpointRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class GetCurrentEndpointUseCaseTest {

	private val repository: EndpointRepository = mock()
	private val useCase = GetCurrentEndpointUseCase(repository)

	@Test
	fun `invoke EXPECT repository current endpoint`() {
		whenever(repository.getCurrentEndpoint()) doReturn Endpoint.Release

		val actual = useCase()

		assertEquals(Endpoint.Release, actual)
	}
}