package com.nmichail.meridian.features.person.data.mapper

import com.nmichail.meridian.features.person.data.dto.PersonDto
import com.nmichail.meridian.features.person.data.dto.PublicProfileDto
import com.nmichail.meridian.features.person.domain.entity.PersonProfile
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

internal fun PublicProfileDto.toProfile(server: String): PersonProfile = PersonProfile(
	name = displayName,
	position = position.orEmpty(),
	department = department.orEmpty(),
	division = division.orEmpty(),
	office = office.orEmpty(),
	server = server,
	status = statusText.orEmpty(),
	vacationUntil = vacationUntil.orEmpty(),
	manager = managerName.orEmpty(),
	managerId = managerUserId.orEmpty(),
	email = email.orEmpty(),
	phone = phone.orEmpty(),
	photo = photoId.orEmpty(),
	online = online,
	lastSeenAt = lastSeenAt.orEmpty(),
)

internal fun Json.readPeople(jsonText: String): Map<String, PersonDto> = try {
	decodeFromString(jsonText)
} catch (_: SerializationException) {
	emptyMap()
}

internal fun Json.writePeople(people: Map<String, PersonDto>): String = encodeToString(people)

internal fun PersonProfile.toDto(): PersonDto = PersonDto(
	name = name,
	position = position,
	department = department,
	division = division,
	office = office,
	server = server,
	status = status,
	vacationUntil = vacationUntil,
	manager = manager,
	managerId = managerId,
	email = email,
	phone = phone,
	photo = photo,
	online = online,
	lastSeenAt = lastSeenAt,
)

internal fun PersonDto.toProfile(): PersonProfile = PersonProfile(
	name = name,
	position = position,
	department = department,
	division = division,
	office = office,
	server = server,
	status = status,
	vacationUntil = vacationUntil,
	manager = manager,
	managerId = managerId,
	email = email,
	phone = phone,
	photo = photo,
	online = online,
	lastSeenAt = lastSeenAt,
)