package com.nmichail.meridian.shared.calls.data.mapper

import com.nmichail.meridian.shared.calls.data.dto.PlannedConferenceDto
import com.nmichail.meridian.shared.calls.data.dto.PlannedGuestDto
import com.nmichail.meridian.shared.calls.domain.entity.PlannedConference
import com.nmichail.meridian.shared.calls.domain.entity.PlannedGuest

internal fun PlannedConferenceDto.toConference() = PlannedConference(
	code = code,
	title = title,
	details = details,
	photoId = photoId,
	organizerId = organizerId,
	guests = guests.map { guest -> PlannedGuest(userId = guest.userId, name = guest.name) },
	startsAt = startsAt,
	endsAt = endsAt,
	record = record,
	opened = opened,
)

internal fun PlannedConference.toDto(userId: String) = PlannedConferenceDto(
	code = code,
	title = title,
	details = details,
	photoId = photoId,
	organizerId = organizerId.ifBlank { userId },
	guests = guests.map { guest -> PlannedGuestDto(userId = guest.userId, name = guest.name) },
	startsAt = startsAt,
	endsAt = endsAt,
	record = record,
	opened = opened,
)