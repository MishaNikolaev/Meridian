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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.search.R
import com.nmichail.meridian.features.search.domain.entity.SearchChat
import com.nmichail.meridian.features.search.domain.entity.SearchFile
import com.nmichail.meridian.features.search.domain.entity.SearchMessage
import com.nmichail.meridian.features.search.domain.entity.SearchPerson
import com.nmichail.meridian.features.search.presentation.SearchIntent

@Composable
internal fun SearchResults(
	query: String,
	people: List<SearchPerson>,
	chats: List<SearchChat>,
	messages: List<SearchMessage>,
	files: List<SearchFile>,
	onIntent: (SearchIntent) -> Unit,
	modifier: Modifier = Modifier,
) {
	val empty = listOf<List<*>>(people, chats, messages, files).all { items -> items.isEmpty() }
	if (empty) {
		SearchEmpty(modifier = modifier.fillMaxSize())
		return
	}
	LazyColumn(modifier = modifier.fillMaxSize()) {
		people(people, query, onIntent)
		chats(chats, query, onIntent)
		messages(messages, query, onIntent)
		files(files, query, onIntent)
	}
}

private fun LazyListScope.people(
	people: List<SearchPerson>,
	query: String,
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
			chatId = "",
			photo = person.photo,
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
			chatId = chat.id,
			photo = "",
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
			chatId = message.chatId,
			photo = "",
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
			chatId = file.chatId,
			photo = "",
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
	chatId: String,
	photo: String,
	direct: Boolean,
	corporate: Boolean,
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
		HitMark(
			title = title,
			userId = userId,
			chatId = chatId,
			photo = photo,
			direct = direct,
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
				person = chatId.isEmpty(),
			)

			if (note.isNotEmpty()) {
				val text = if (note.voiceName()) stringResource(R.string.search_voice) else note
				Text(
					text = highlight(text, query, palette.accentPrimary),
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
			text = highlight(title, query, palette.accentPrimary),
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
private fun HitMark(
	title: String,
	userId: String,
	chatId: String,
	photo: String,
	direct: Boolean,
) {
	if (direct || chatId.isEmpty()) {
		PhotoFace(
			name = title,
			userId = userId,
			photoUri = photo,
			size = 48.dp,
		)
		return
	}

	PhotoFace(
		name = title,
		chatId = chatId,
		size = 48.dp,
		corner = 14.dp,
	)
}