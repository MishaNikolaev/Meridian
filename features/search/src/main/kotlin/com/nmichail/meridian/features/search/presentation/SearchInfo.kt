package com.nmichail.meridian.features.search.presentation

import android.content.Context
import com.nmichail.meridian.features.contacts.domain.entity.Contact
import com.nmichail.meridian.features.search.R
import com.nmichail.meridian.features.search.domain.entity.SearchChat
import com.nmichail.meridian.features.search.domain.entity.SearchPerson
import com.nmichail.meridian.features.search.domain.entity.SearchResult
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.dateconverter.DateConverter
import com.nmichail.meridian.shared.dateconverter.DatePattern
import java.time.LocalDate
import java.time.ZoneId

internal fun Contact.toSearchPerson() = SearchPerson(
	id = id,
	userId = userId,
	name = name,
	photo = photo,
	subtitle = subtitle,
	corporate = corporate,
	phone = phone,
)

internal fun Chat.toSearchChat(
	persons: List<SearchPerson>,
	dateConverter: DateConverter,
	context: Context,
): SearchChat {
	val personId = personId.orEmpty()
	val person = persons.firstOrNull { person -> person.userId.isNotEmpty() && person.userId == personId }
	return SearchChat(
		id = id,
		title = title.ifBlank { person?.name.orEmpty() },
		lastMessage = preview,
		sentAt = sentAt.format(dateConverter, context),
		personId = personId,
		photoId = photoId,
		corporate = corporate,
		direct = type == ChatType.DIRECT,
		fileName = fileName,
	)
}

internal fun recentPeople(
	persons: List<SearchPerson>,
	searchChats: List<SearchChat>,
): List<SearchPerson> {
	val people = persons.associateBy { person -> person.userId }
	val fromChats = searchChats.filter { chat -> chat.direct && chat.personId.isNotEmpty() }
		.distinctBy { chat -> chat.personId }
		.map { chat ->
			val person = people[chat.personId]
			SearchPerson(
				id = person?.id ?: chat.personId,
				userId = chat.personId,
				name = person?.name?.takeIf { name -> name.isNotBlank() } ?: chat.title,
				photo = person?.photo.orEmpty(),
				subtitle = person?.subtitle.orEmpty(),
				corporate = person?.corporate ?: chat.corporate,
				phone = person?.phone.orEmpty(),
			)
		}

	if (fromChats.isNotEmpty()) {
		return fromChats
	}

	return persons.filter { person -> person.corporate && person.userId.isNotEmpty() }
}

internal fun SearchResult.only(section: SearchSection): SearchResult = when (section) {
	SearchSection.ALL    -> this
	SearchSection.PEOPLE -> copy(chats = emptyList(), messages = emptyList(), files = emptyList())
	SearchSection.CHATS  -> copy(people = emptyList(), messages = emptyList(), files = emptyList())
	SearchSection.TEXT   -> copy(people = emptyList(), chats = emptyList(), files = emptyList())
	SearchSection.FILES  -> copy(people = emptyList(), chats = emptyList(), messages = emptyList())
}

private fun String?.format(dateConverter: DateConverter, context: Context): String {
	if (isNullOrBlank()) {
		return ""
	}
	val zone = ZoneId.systemDefault()
	val day = dateConverter.convertToDate(this).toInstant().atZone(zone).toLocalDate()
	val today = LocalDate.now(zone)
	return when {
		day == today              -> dateConverter.setFormat(this, DatePattern.TIME, zone)
		day == today.minusDays(1) -> context.getString(R.string.search_yesterday)

		else                      -> {
			val dayOfMonth = dateConverter.setFormat(this, DatePattern.DAY, zone)
			val month = dateConverter.setFormat(this, DatePattern.MONTH, zone)
			"$dayOfMonth.$month"
		}
	}
}