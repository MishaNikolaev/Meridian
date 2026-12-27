package com.nmichail.meridian.features.groups.info.domain.repository

import com.nmichail.meridian.features.groups.info.domain.entity.GroupLinkPreview

interface GroupLinkRepository {

	suspend fun loadPreview(url: String): GroupLinkPreview?
}