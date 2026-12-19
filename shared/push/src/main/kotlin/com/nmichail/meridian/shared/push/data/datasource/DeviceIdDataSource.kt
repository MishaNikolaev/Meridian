package com.nmichail.meridian.shared.push.data.datasource

import com.google.firebase.installations.FirebaseInstallations
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

interface DeviceIdDataSource {

	suspend fun getDeviceId(): String
}

class DeviceIdDataSourceImpl @Inject constructor(
	private val firebaseInstallations: FirebaseInstallations,
) : DeviceIdDataSource {

	override suspend fun getDeviceId(): String =
		firebaseInstallations.id.await()
}