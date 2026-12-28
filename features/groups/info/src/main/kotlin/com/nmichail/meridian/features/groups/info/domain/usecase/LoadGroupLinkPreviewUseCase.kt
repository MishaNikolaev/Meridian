package com.nmichail.meridian.features.groups.info.domain.usecase

import com.nmichail.meridian.features.groups.info.domain.entity.GroupLinkPreview
import com.nmichail.meridian.features.groups.info.domain.repository.GroupLinkRepository
import javax.inject.Inject

class LoadGroupLinkPreviewUseCase @Inject constructor(
	private val repository: GroupLinkRepository,
) {

	suspend operator fun invoke(url: String): GroupLinkPreview? = repository.loadPreview(url)
}
