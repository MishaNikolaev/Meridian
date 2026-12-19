package com.nmichail.meridian.shared.push.data.repository

import com.nmichail.meridian.shared.push.data.datasource.DeviceIdDataSource
import com.nmichail.meridian.shared.push.domain.repository.DeviceIdRepository
import javax.inject.Inject

class DeviceIdRepositoryImpl @Inject constructor(
	private val dataSource: DeviceIdDataSource,
) : DeviceIdRepository {

	override suspend fun get(): String =
		dataSource.getDeviceId()
}