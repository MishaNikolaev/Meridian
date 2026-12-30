package com.nmichail.meridian.features.dev.networkselection.domain.usecase

import com.nmichail.meridian.core.network.config.Endpoint
import com.nmichail.meridian.features.dev.networkselection.domain.repository.EndpointRepository
import javax.inject.Inject

class GetEndpointsUseCase @Inject constructor(
	repository: EndpointRepository,
) : () -> List<Endpoint> by repository::getEndpoints