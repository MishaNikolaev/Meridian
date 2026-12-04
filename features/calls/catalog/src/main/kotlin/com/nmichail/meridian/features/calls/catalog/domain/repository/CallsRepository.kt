package com.nmichail.meridian.features.calls.catalog.domain.repository

import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRelay
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRecord

interface CallsRepository {
	suspend fun loadCallIce(): CallRelay

	suspend fun loadCalls(): List<CallRecord>
}