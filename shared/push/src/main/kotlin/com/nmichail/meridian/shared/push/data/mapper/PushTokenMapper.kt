package com.nmichail.meridian.shared.push.data.mapper

import com.nmichail.meridian.shared.push.data.model.PushTokenCreationModel
import com.nmichail.meridian.shared.push.domain.entity.PushTokenCreation

private const val PLATFORM_FIREBASE = "FIREBASE"

internal fun PushTokenCreation.toModel() =
	PushTokenCreationModel(
		deviceId = deviceId,
		token = token,
		pushProviderName = PLATFORM_FIREBASE,
	)