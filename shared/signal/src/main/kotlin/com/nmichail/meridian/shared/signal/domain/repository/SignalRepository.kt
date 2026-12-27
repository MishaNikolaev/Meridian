package com.nmichail.meridian.shared.signal.domain.repository

import com.nmichail.meridian.shared.signal.domain.entity.SignalCall

interface SignalRepository {

	suspend fun sendSignal(call: SignalCall, body: String)

	suspend fun loadSignals(call: SignalCall): List<String>
}