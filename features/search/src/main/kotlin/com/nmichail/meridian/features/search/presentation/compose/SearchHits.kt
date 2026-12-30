package com.nmichail.meridian.features.search.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nmichail.meridian.component.ui.text.highlightSearchMatch
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.search.R
import com.nmichail.meridian.features.search.domain.entity.SearchFile
import com.nmichail.meridian.features.search.domain.entity.SearchMessage
import com.nmichail.meridian.features.search.presentation.SearchStore
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.contacts.domain.entity.Contact

@Composable
internal fun PersonHit(
	state: SearchStore.State.Content,
	person: Contact,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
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
			}
			.padding(
				horizontal = 16.dp,
				vertical = 8.dp
			),
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		SearchAvatar(
			state = state,
			person = person,
			onIntent = onIntent,
		)

		Column(
			modifier = Modifier.weight(1f),
			verticalArrangement = Arrangement.spacedBy(3.dp),
		) {
			HitTitle(
				state = state,
				person = person,
			)

			if (person.subtitle.isNotEmpty()) {
				Text(
					text = highlightSearchMatch(
						person.subtitle, state.query,
						palette.accentPrimary
					),
					style = MeridianType.captionDefault.copy(
						fontSize = 15.sp,
						lineHeight = 20.sp
					),
					color = palette.textSecondary,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
			}
		}
	}
}

@Composable
internal fun ChatHit(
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

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable {
				onIntent(
					SearchStore.Intent.OpenChat(
						chatId = chat.id,
						title = title,
						corporate = chat.corporate,
						personId = personId,
					),
				)
			}
			.padding(
				horizontal = 16.dp,
				vertical = 8.dp
			),
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		SearchAvatar(
			state = state,
			chat = chat,
			onIntent = onIntent,
		)

		Column(
			modifier = Modifier.weight(1f),
			verticalArrangement = Arrangement.spacedBy(3.dp),
		) {
			HitTitle(
				state = state,
				chat = chat,
			)

			if (chat.preview.isNotEmpty()) {
				ChatHitPreview(
					state = state,
					preview = chat.preview,
				)
			}
		}
	}
}

@Composable
internal fun MessageHit(
	state: SearchStore.State.Content,
	message: SearchMessage,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	val title = message.title.ifBlank {
		state.persons.firstOrNull { person ->
			person.userId.isNotEmpty() && person.userId == message.personId
		}?.name.orEmpty()
	}

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable {
				onIntent(
					SearchStore.Intent.OpenChat(
						chatId = message.chatId,
						title = title,
						corporate = message.corporate,
						personId = message.personId,
					),
				)
			}
			.padding(
				horizontal = 16.dp,
				vertical = 8.dp
			),
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		SearchAvatar(
			state = state,
			message = message,
			onIntent = onIntent,
		)

		Column(
			modifier = Modifier.weight(1f),
			verticalArrangement = Arrangement.spacedBy(3.dp),
		) {
			HitTitle(
				state = state,
				message = message,
			)

			if (message.text.isNotEmpty()) {
				val text = if (message.text.voiceName()) {
					stringResource(R.string.search_voice)
				} else {
					message.text
				}

				Text(
					text = highlightSearchMatch(text, state.query, palette.accentPrimary),
					style = MeridianType.captionDefault.copy(
						fontSize = 15.sp,
						lineHeight = 20.sp
					),
					color = palette.textSecondary,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
			}
		}
	}
}

@Composable
internal fun FileHit(
	state: SearchStore.State.Content,
	file: SearchFile,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	val title = file.title.ifBlank {
		state.persons.firstOrNull { person ->
			person.userId.isNotEmpty() && person.userId == file.personId
		}?.name.orEmpty()
	}

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable {
				onIntent(
					SearchStore.Intent.OpenChat(
						chatId = file.chatId,
						title = title,
						corporate = file.corporate,
						personId = file.personId,
					),
				)
			}
			.padding(
				horizontal = 16.dp,
				vertical = 8.dp
			),
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		SearchAvatar(
			state = state,
			file = file,
			onIntent = onIntent,
		)

		Column(
			modifier = Modifier.weight(1f),
			verticalArrangement = Arrangement.spacedBy(3.dp),
		) {
			HitTitle(
				state = state,
				file = file,
			)

			if (file.fileName.isNotEmpty()) {
				Text(
					text = highlightSearchMatch(
						file.fileName, state.query,
						palette.accentPrimary
					),
					style = MeridianType.captionDefault.copy(
						fontSize = 15.sp,
						lineHeight = 20.sp
					),
					color = palette.textSecondary,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
			}
		}
	}
}

@Composable
private fun ChatHitPreview(
	state: SearchStore.State.Content,
	preview: String,
) {
	val text = if (preview.voiceName()) {
		stringResource(R.string.search_voice)
	} else {
		preview
	}

	Text(
		text = highlightSearchMatch(
			text, state.query,
			palette.accentPrimary
		),
		style = MeridianType.captionDefault.copy(
			fontSize = 15.sp,
			lineHeight = 20.sp
		),
		color = palette.textSecondary,
		maxLines = 1,
		overflow = TextOverflow.Ellipsis,
	)
}

@Composable
private fun HitTitle(
	state: SearchStore.State.Content,
	person: Contact,
) {
	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(6.dp),
	) {
		if (person.corporate) {
			Image(
				painter = painterResource(UiR.drawable.ic_building),
				contentDescription = null,
				modifier = Modifier.size(16.dp),
			)
		}

		Text(
			text = highlightSearchMatch(
				person.name, state.query,
				palette.accentPrimary
			),
			style = MeridianType.bodyName,
			color = palette.textPrimary,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f),
		)
	}
}

@Composable
private fun HitTitle(
	state: SearchStore.State.Content,
	chat: Chat,
) {
	val personId = chat.personId.orEmpty()
	val title = chat.title.ifBlank {
		state.persons.firstOrNull { person ->
			person.userId.isNotEmpty() && person.userId == personId
		}?.name.orEmpty()
	}
	val direct = chat.type == ChatType.DIRECT

	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(6.dp),
	) {
		if (chat.corporate && direct) {
			Image(
				painter = painterResource(UiR.drawable.ic_building),
				contentDescription = null,
				modifier = Modifier.size(16.dp),
			)
		}

		Text(
			text = highlightSearchMatch(
				title, state.query,
				palette.accentPrimary
			),
			style = if (direct) {
				MeridianType.bodyName
			} else {
				MeridianType.bodyDefault
			},
			color = palette.textPrimary,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f),
		)

		val time = formatSearchTime(chat.sentAt)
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
private fun HitTitle(
	state: SearchStore.State.Content,
	message: SearchMessage,
) {
	val title = message.title.ifBlank {
		state.persons.firstOrNull { person ->
			person.userId.isNotEmpty() && person.userId == message.personId
		}?.name.orEmpty()
	}

	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(6.dp),
	) {
		if (message.corporate && message.direct) {
			Image(
				painter = painterResource(UiR.drawable.ic_building),
				contentDescription = null,
				modifier = Modifier.size(16.dp),
			)
		}

		Text(
			text = highlightSearchMatch(
				title,
				state.query, palette.accentPrimary
			),
			style = if (message.direct) {
				MeridianType.bodyName
			} else {
				MeridianType.bodyDefault
			},
			color = palette.textPrimary,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f),
		)

		val time = formatSearchTime(message.sentAt)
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
private fun HitTitle(
	state: SearchStore.State.Content,
	file: SearchFile,
) {
	val title = file.title.ifBlank {
		state.persons.firstOrNull { person ->
			person.userId.isNotEmpty() && person.userId == file.personId
		}?.name.orEmpty()
	}

	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(6.dp),
	) {
		if (file.corporate && file.direct) {
			Image(
				painter = painterResource(UiR.drawable.ic_building),
				contentDescription = null,
				modifier = Modifier.size(16.dp),
			)
		}

		Text(
			text = highlightSearchMatch(
				title,
				state.query,
				palette.accentPrimary
			),
			style = if (file.direct) {
				MeridianType.bodyName
			} else {
				MeridianType.bodyDefault
			},
			color = palette.textPrimary,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f),
		)

		val time = formatSearchTime(file.sentAt)
		if (time.isNotEmpty()) {
			Text(
				text = time,
				style = MeridianType.chatMeta,
				color = palette.textSecondary,
			)
		}
	}
}

internal fun String.voiceName(): Boolean = startsWith("voice-") && endsWith(".m4a")