package com.nmichail.meridian.shared.bots.data.mapper

import com.nmichail.meridian.shared.bots.data.dto.BotActionDto
import com.nmichail.meridian.shared.bots.data.dto.BotMessageDto
import com.nmichail.meridian.shared.bots.domain.entity.BotAction
import com.nmichail.meridian.shared.bots.domain.entity.BotMessage

internal fun BotMessageDto.toMessage() = BotMessage(
	id = id,
	mine = mine,
	title = title,
	text = text,
	meta = meta,
	sentAt = sentAt,
	url = url,
	pullNumber = pullNumber,
	actions = actions.map { it.toAction() },
)

private fun BotActionDto.toAction() = BotAction(
	id = id,
	label = label,
)