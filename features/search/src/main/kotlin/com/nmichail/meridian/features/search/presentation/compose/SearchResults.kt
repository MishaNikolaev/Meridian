package com.nmichail.meridian.features.search.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.text.highlightSearchMatch
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.search.R
import com.nmichail.meridian.features.search.domain.entity.SearchChat
import com.nmichail.meridian.features.search.domain.entity.SearchFile
import com.nmichail.meridian.features.search.domain.entity.SearchMessage
import com.nmichail.meridian.features.search.domain.entity.SearchPerson
import com.nmichail.meridian.features.search.presentation.SearchIntent
import com.nmichail.meridian.features.search.presentation.SearchState

@Composable
internal fun SearchResults(
	state: SearchState.Content,
	onIntent: (SearchIntent) -> Unit,
	modifier: Modifier = Modifier,
) {
	val empty = listOf(state.people, state.chats, state.messages, state.files).all { items -> items.isEmpty() }
	if (empty) {
		SearchEmpty(modifier = modifier.fillMaxSize())
		return
	}
	val chatPhotoId = remember(state.searchChats) {
		state.searchChats.associate { chat -> chat.id to chat.photoId }
	}
	LazyColumn(modifier = modifier.fillMaxSize()) {
		people(state.people, state.query, state.photoId, onIntent)
		chats(state.chats, state.query, state.photoId, onIntent)
		messages(state.messages, state.query, state.photoId, chatPhotoId, onIntent)
		files(state.files, state.query, state.photoId, chatPhotoId, onIntent)
	}
}

private fun LazyListScope.people(
	people: List<SearchPerson>,
	query: String,
	photoId: Map<String, String>,
	onIntent: (SearchIntent) -> Unit,
) {
	if (people.isEmpty()) {
		return
	}

	item(key = "people") {
		SectionLabel(stringResource(R.string.search_people))
	}

	items(people, key = { person -> "person:${person.id}:${person.userId}" }) { person ->
		HitRow(
			title = person.name,
			note = person.subtitle,
			query = query,
			time = "",
			userId = person.userId,
			person = true,
			photo = person.photo,
			photoId = photoId[person.userId].orEmpty(),
			onIntent = onIntent,
			direct = true,
			corporate = person.corporate,
			onClick = {
				onIntent(
					SearchIntent.OpenPerson(
						id = person.id,
						userId = person.userId,
						name = person.name,
						phone = person.phone,
						photo = person.photo,
						corporate = person.corporate,
					),
				)
			},
		)
	}
}

private fun LazyListScope.chats(
	chats: List<SearchChat>,
	query: String,
	photoId: Map<String, String>,
	onIntent: (SearchIntent) -> Unit,
) {
	if (chats.isEmpty()) {
		return
	}

	item(key = "chats") {
		SectionLabel(stringResource(R.string.search_chats))
	}

	items(chats, key = { chat -> "chat:${chat.id}" }) { chat ->
		HitRow(
			title = chat.title,
			note = chat.lastMessage,
			query = query,
			time = chat.sentAt.orEmpty(),
			userId = chat.personId,
			person = false,
			photo = "",
			photoId = chat.photoId.ifEmpty { photoId[chat.personId].orEmpty() },
			onIntent = onIntent,
			direct = chat.direct,
			corporate = chat.corporate,
			onClick = {
				onIntent(
					SearchIntent.OpenChat(
						chatId = chat.id,
						title = chat.title,
						corporate = chat.corporate,
						personId = chat.personId,
					),
				)
			},
		)
	}
}

private fun LazyListScope.messages(
	messages: List<SearchMessage>,
	query: String,
	photoId: Map<String, String>,
	chatPhotoId: Map<String, String>,
	onIntent: (SearchIntent) -> Unit,
) {
	if (messages.isEmpty()) {
		return
	}

	item(key = "messages") {
		SectionLabel(stringResource(R.string.search_messages))
	}

	items(messages, key = { message -> "message:${message.chatId}" }) { message ->
		HitRow(
			title = message.title,
			note = message.text,
			query = query,
			time = message.sentAt.orEmpty(),
			userId = message.personId,
			person = false,
			photo = "",
			photoId = chatPhotoId[message.chatId].orEmpty().ifEmpty { photoId[message.personId].orEmpty() },
			onIntent = onIntent,
			direct = message.direct,
			corporate = message.corporate,
			onClick = {
				onIntent(
					SearchIntent.OpenChat(
						chatId = message.chatId,
						title = message.title,
						corporate = message.corporate,
						personId = message.personId,
					),
				)
			},
		)
	}
}

private fun LazyListScope.files(
	files: List<SearchFile>,
	query: String,
	photoId: Map<String, String>,
	chatPhotoId: Map<String, String>,
	onIntent: (SearchIntent) -> Unit,
) {
	if (files.isEmpty()) {
		return
	}

	item(key = "files") {
		SectionLabel(stringResource(R.string.search_files))
	}

	items(files, key = { file -> "file:${file.chatId}:${file.fileName}" }) { file ->
		HitRow(
			title = file.title,
			note = file.fileName,
			query = query,
			time = file.sentAt.orEmpty(),
			userId = file.personId,
			person = false,
			photo = "",
			photoId = chatPhotoId[file.chatId].orEmpty().ifEmpty { photoId[file.personId].orEmpty() },
			onIntent = onIntent,
			direct = file.direct,
			corporate = file.corporate,
			onClick = {
				onIntent(
					SearchIntent.OpenChat(
						chatId = file.chatId,
						title = file.title,
						corporate = file.corporate,
						personId = file.personId,
					),
				)
			},
		)
	}
}

private fun String.voiceName(): Boolean = startsWith("voice-") && endsWith(".m4a")

@Composable
private fun HitRow(
	title: String,
	note: String,
	query: String,
	time: String,
	userId: String,
	person: Boolean,
	photo: String,
	photoId: String,
	direct: Boolean,
	corporate: Boolean,
	onIntent: (SearchIntent) -> Unit,
	onClick: () -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable(onClick = onClick)
			.padding(
				horizontal = 16.dp,
				vertical = 8.dp
			),
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		SearchAvatar(
			name = title,
			photoId = photoId,
			photoUri = photo,
			userId = if (direct) userId else "",
			onIntent = onIntent,
			group = !direct && !person,
		)

		Column(
			modifier = Modifier.weight(1f),
			verticalArrangement = Arrangement.spacedBy(3.dp),
		) {
			HitTitle(
				title = title,
				query = query,
				time = time,
				direct = direct,
				corporate = corporate,
				person = person,
			)

			if (note.isNotEmpty()) {
				val text = if (note.voiceName()) stringResource(R.string.search_voice) else note
				Text(
					text = highlightSearchMatch(text, query, palette.accentPrimary),
					style = MeridianType.captionDefault.copy(fontSize = 15.sp, lineHeight = 20.sp),
					color = palette.textSecondary,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
			}
		}
	}
}

@Composable
private fun HitTitle(
	title: String,
	query: String,
	time: String,
	direct: Boolean,
	corporate: Boolean,
	person: Boolean,
) {
	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(6.dp),
	) {
		if (corporate && direct) {
			Image(
				painter = painterResource(UiR.drawable.ic_building),
				contentDescription = null,
				modifier = Modifier.size(16.dp),
			)
		}

		Text(
			text = highlightSearchMatch(title, query, palette.accentPrimary),
			style = if (person || direct) {
				MeridianType.bodyName
			} else {
				MeridianType.bodyDefault
			},
			color = palette.textPrimary,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f),
		)

		if (time.isNotEmpty()) {
			Text(
				text = time,
				style = MeridianType.chatMeta,
				color = palette.textSecondary,
			)
		}
	}
}

@Composable
internal fun SearchAvatar(
	name: String,
	photoId: String,
	photoUri: String,
	userId: String,
	onIntent: (SearchIntent) -> Unit,
	group: Boolean = false,
) {
	if (userId.isNotEmpty() && photoId.isEmpty() && photoUri.isEmpty()) {
		LaunchedEffect(userId) {
			onIntent(SearchIntent.LoadPhoto(userId = userId))
		}
	}

	PhotoFace(
		name = name,
		photoId = photoId,
		photoUri = photoUri,
		size = 48.dp,
		corner = if (group) 14.dp else 24.dp,
	)
}
