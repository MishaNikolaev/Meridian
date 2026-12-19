package com.nmichail.meridian.shared.push.data.mapper

import com.nmichail.meridian.shared.push.data.model.PushSettingDto
import com.nmichail.meridian.shared.push.data.model.PushSettingResultDto
import com.nmichail.meridian.shared.push.domain.entity.PushSettings

internal fun List<PushSettingResultDto>.toSettingEntity(): List<PushSettings> =
	map { it.toEntity() }

internal fun List<PushSettings>.toSettingModel(): List<PushSettingDto> =
	map { it.toModel() }

private fun PushSettings.toModel(): PushSettingDto =
	PushSettingDto(
		id = id,
		isEnabled = enabled,
		notifyBeforeMinutes = notifyBeforeMinutes,
	)

private fun PushSettingResultDto.toEntity(): PushSettings =
	PushSettings(
		id = id,
		description = description,
		enabled = isEnabled,
		notifyBeforeMinutes = notifyBeforeMinutes,
	)