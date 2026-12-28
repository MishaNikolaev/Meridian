package com.nmichail.meridian.shared.signal.di

import com.nmichail.meridian.shared.signal.domain.repository.SignalRepository

interface SignalSessionApi {
	fun signalRepository(): SignalRepository
}
