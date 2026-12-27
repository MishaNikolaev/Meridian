package com.nmichail.meridian.shared.calls.domain.repository

import com.nmichail.meridian.shared.calls.domain.entity.CallRelay

interface CallIceRepository {
	suspend fun loadCallIce(): CallRelay
}