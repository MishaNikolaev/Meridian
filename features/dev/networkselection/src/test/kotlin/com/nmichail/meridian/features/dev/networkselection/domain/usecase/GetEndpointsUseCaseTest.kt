package com.nmichail.meridian.features.dev.networkselection.domain.usecase

import com.nmichail.meridian.core.network.config.Endpoint
import com.nmichail.meridian.features.dev.networkselection.domain.repository.EndpointRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class GetEndpointsUseCaseTest {

	private val repository: EndpointRepository = mock()
	private val useCase = GetEndpointsUseCase(repository)

	@Test
	fun `invoke EXPECT repository endpoints`() {
		whenever(repository.getEndpoints()) doReturn Endpoint.entries

		val actual = useCase()

		assertEquals(Endpoint.entries, actual)
	}
}