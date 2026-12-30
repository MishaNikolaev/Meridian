package com.nmichail.meridian.features.search.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.search.R
import com.nmichail.meridian.features.search.domain.entity.SearchFile
import com.nmichail.meridian.features.search.domain.entity.SearchMessage
import com.nmichail.meridian.features.search.presentation.SearchSection
import com.nmichail.meridian.features.search.presentation.SearchStore
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.contacts.domain.entity.Contact

@Composable
internal fun SearchRecent(
	state: SearchStore.State.Content,
	onIntent: (SearchStore.Intent) -> Unit,
	modifier: Modifier = Modifier,
) {
	val people = state.people.forSection(
		state.section,
		SearchSection.PEOPLE
	)

	Column(
		modifier = modifier.verticalScroll(rememberScrollState()),
	) {
		if (state.recent.isNotEmpty()) {
			SectionLabel(stringResource(R.string.search_recent))
			state.recent.forEach { query ->
				RecentRow(
					query = query,
					onIntent = onIntent,
				)
			}
		}

		if (people.isNotEmpty()) {
			SectionLabel(stringResource(R.string.search_recent_people))
			RecentPeople(
				state = state,
				onIntent = onIntent,
			)
		}
	}
}

@Composable
internal fun SectionLabel(title: String) {
	Text(
		text = title,
		modifier = Modifier.padding(
			start = 16.dp,
			end = 16.dp,
			top = 8.dp,
			bottom = 6.dp
		),
		style = MeridianType.captionSmall.copy(
			fontWeight = FontWeight.SemiBold
		),
		color = palette.textSecondary,
	)
}

@Composable
private fun RecentRow(
	query: String,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable { onIntent(SearchStore.Intent.OpenRecent(query = query)) }
			.padding(
				horizontal = 16.dp,
				vertical = 8.dp
			),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Image(
			painter = painterResource(R.drawable.ic_history),
			contentDescription = null,
			modifier = Modifier.size(20.dp),
			colorFilter = ColorFilter.tint(palette.textSecondary),
		)

		Text(
			text = query,
			modifier = Modifier.weight(1f),
			style = MeridianType.bodyDefault,
			color = palette.textPrimary,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
		)

		Image(
			painter = painterResource(UiR.drawable.ic_close),
			contentDescription = null,
			modifier = Modifier
				.size(14.dp)
				.clickable {
					onIntent(SearchStore.Intent.RemoveRecent(query = query))
				}
				.padding(1.dp),
			colorFilter = ColorFilter.tint(palette.textSecondary),
		)
	}
}

@Composable
private fun RecentPeople(
	state: SearchStore.State.Content,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	val people = state.people.forSection(state.section, SearchSection.PEOPLE)

	LazyRow(
		modifier = Modifier
			.fillMaxWidth()
			.height(120.dp),
		contentPadding = PaddingValues(
			horizontal = 16.dp,
			vertical = 8.dp
		),
		horizontalArrangement = Arrangement.spacedBy(16.dp),
	) {
		items(
			items = people,
			key = { person -> "${person.id}:${person.userId}" },
		) { person ->
			PersonMark(
				state = state,
				person = person,
				onIntent = onIntent,
			)
		}
	}
}

@Composable
private fun PersonMark(
	state: SearchStore.State.Content,
	person: Contact,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	Column(
		horizontalAlignment = Alignment.CenterHorizontally,
		modifier = Modifier
			.width(104.dp)
			.clickable {
				onIntent(
					SearchStore.Intent.OpenPerson(
						id = person.id,
						userId = person.userId,
						name = person.name,
						phone = person.phone,
						photo = person.photo,
						corporate = person.corporate,
					),
				)
			},
	) {
		SearchAvatar(
			state = state,
			person = person,
			onIntent = onIntent,
		)

		Text(
			text = person.name,
			modifier = Modifier.padding(top = 6.dp),
			style = MeridianType.captionSmall.copy(fontWeight = FontWeight.SemiBold),
			color = palette.textPrimary,
			textAlign = TextAlign.Center,
			maxLines = 2,
			overflow = TextOverflow.Ellipsis,
		)
	}
}

@Composable
internal fun SearchAvatar(
	state: SearchStore.State.Content,
	person: Contact,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	val photoId = state.photoId[person.userId].orEmpty()
	if (person.userId.isNotEmpty() && photoId.isEmpty() && person.photo.isEmpty()) {
		LaunchedEffect(person.userId) {
			onIntent(SearchStore.Intent.LoadPhoto(userId = person.userId))
		}
	}

	PhotoFace(
		name = person.name,
		photoId = photoId,
		photoUri = person.photo,
		size = 48.dp,
	)
}

@Composable
internal fun SearchAvatar(
	state: SearchStore.State.Content,
	chat: Chat,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	val personId = chat.personId.orEmpty()
	val title = chat.title.ifBlank {
		state.persons.firstOrNull { person ->
			person.userId.isNotEmpty() && person.userId == personId
		}?.name.orEmpty()
	}
	val photoId = chat.photoId.ifEmpty {
		state.photoId[personId].orEmpty()
	}
	val direct = chat.type == ChatType.DIRECT

	if (direct && personId.isNotEmpty() && photoId.isEmpty()) {
		LaunchedEffect(personId) {
			onIntent(SearchStore.Intent.LoadPhoto(userId = personId))
		}
	}

	PhotoFace(
		name = title,
		photoId = photoId,
		size = 48.dp,
		corner = if (direct) 24.dp else 14.dp,
	)
}

@Composable
internal fun SearchAvatar(
	state: SearchStore.State.Content,
	message: SearchMessage,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	val title = message.title.ifBlank {
		state.persons.firstOrNull { person ->
			person.userId.isNotEmpty() && person.userId == message.personId
		}?.name.orEmpty()
	}

	val chatPhotoId = state.searchChats.firstOrNull { chat ->
		chat.id == message.chatId
	}?.photoId.orEmpty()

	val photoId = chatPhotoId.ifEmpty {
		state.photoId[message.personId].orEmpty()
	}

	if (message.direct && message.personId.isNotEmpty() && photoId.isEmpty()) {
		LaunchedEffect(message.personId) {
			onIntent(SearchStore.Intent.LoadPhoto(userId = message.personId))
		}
	}

	PhotoFace(
		name = title,
		photoId = photoId,
		size = 48.dp,
		corner = if (message.direct) 24.dp else 14.dp,
	)
}

@Composable
internal fun SearchAvatar(
	state: SearchStore.State.Content,
	file: SearchFile,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	val title = file.title.ifBlank {
		state.persons.firstOrNull { person ->
			person.userId.isNotEmpty() && person.userId == file.personId
		}?.name.orEmpty()
	}
	val chatPhotoId = state.searchChats.firstOrNull { chat ->
		chat.id == file.chatId
	}?.photoId.orEmpty()

	val photoId = chatPhotoId.ifEmpty {
		state.photoId[file.personId].orEmpty()
	}

	if (file.direct && file.personId.isNotEmpty() && photoId.isEmpty()) {
		LaunchedEffect(file.personId) {
			onIntent(SearchStore.Intent.LoadPhoto(userId = file.personId))
		}
	}

	PhotoFace(
		name = title,
		photoId = photoId,
		size = 48.dp,
		corner = if (file.direct) 24.dp else 14.dp,
	)
}