package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.CatalogChannel
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import javax.inject.Inject

class LoadCatalogUseCase @Inject constructor(
	private val repository: ChatRepository,
) : suspend () -> List<CatalogChannel> by repository::loadCatalog