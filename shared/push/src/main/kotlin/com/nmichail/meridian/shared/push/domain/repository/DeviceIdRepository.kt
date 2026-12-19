package com.nmichail.meridian.shared.push.domain.repository

interface DeviceIdRepository {

	suspend fun get(): String
}