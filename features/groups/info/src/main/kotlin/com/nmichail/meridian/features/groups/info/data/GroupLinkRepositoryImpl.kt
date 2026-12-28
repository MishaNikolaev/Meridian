package com.nmichail.meridian.features.groups.info.data

import com.nmichail.meridian.features.groups.info.domain.entity.GroupLinkPreview
import com.nmichail.meridian.features.groups.info.domain.repository.GroupLinkRepository
import javax.inject.Inject

class GroupLinkRepositoryImpl @Inject constructor() : GroupLinkRepository {

	override suspend fun loadPreview(url: String): GroupLinkPreview? = GroupLinkPreviewLoader.load(url)
}