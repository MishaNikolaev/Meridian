package com.nmichail.meridian.shared.bots.data.mapper

import com.nmichail.meridian.shared.bots.data.dto.BotCardDto
import com.nmichail.meridian.shared.bots.data.dto.BotCommandDto
import com.nmichail.meridian.shared.bots.domain.entity.BotCard
import com.nmichail.meridian.shared.bots.domain.entity.BotCommand

internal fun BotCardDto.toCard() = BotCard(
	title = title,
	subtitle = subtitle,
	description = description,
	started = started,
	repository = repository,
	commands = commands.map { it.toCommand() },
	preview = preview,
	sentAt = sentAt,
	unread = unread,
)

private fun BotCommandDto.toCommand() = BotCommand(
	command = command,
	hint = hint,
)