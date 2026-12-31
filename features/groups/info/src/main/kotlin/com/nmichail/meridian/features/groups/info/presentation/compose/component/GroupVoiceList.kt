package com.nmichail.meridian.features.groups.info.presentation.compose.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.playback.MediaPlayback
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.groups.info.R
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoStore
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.voice.presentation.formatVoiceDuration
import com.nmichail.meridian.shared.voice.presentation.voiceSeconds
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

@Composable
internal fun GroupVoiceList(
	voices: List<ChatLine>,
	onIntent: (GroupInfoStore.Intent) -> Unit,
	modifier: Modifier = Modifier,
) {
	val context = LocalContext.current
	val phase by MediaPlayback.phase.collectAsStateWithLifecycle()
	LazyColumn(modifier = modifier) {
		items(items = voices, key = ChatLine::id) { voice ->
			val active = phase.id == voice.fileId
			val playing = active && phase.playing
			VoiceRow(voice = voice, playing = playing) {
				when {
					playing -> MediaPlayback.pause(context)
					active -> MediaPlayback.resume(context)
					else -> onIntent(GroupInfoStore.Intent.PlayVoice(voice.fileId))
				}
			}
		}
	}
}

@Composable
private fun VoiceRow(voice: ChatLine, playing: Boolean, onClick: () -> Unit) {
	val author = if (voice.mine) {
		stringResource(R.string.group_voice_you)
	} else {
		voice.author.orEmpty().ifBlank { stringResource(R.string.group_voice_member) }
	}
	val sentAt = remember(voice.sentAt) { voiceDate(voice.sentAt) }
	val duration = voiceSeconds(voice.fileName).takeIf { seconds -> seconds > 0 }?.let(::formatVoiceDuration)
	val date = sentAt?.let { time ->
		stringResource(R.string.group_voice_sent_at, time.first, time.second)
	}
	val details = listOfNotNull(duration, date).joinToString(" ")

	Row(
		modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(14.dp),
	) {
		VoicePlayMark(author = author, photoId = voice.authorPhoto, playing = playing)
		Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
			Text(
				text = author,
				style = MeridianType.bodyName,
				color = palette.textPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
			if (details.isNotEmpty()) {
				Text(text = details, style = MeridianType.bodySmall, color = palette.textSecondary)
			}
		}
	}
}

@Composable
private fun VoicePlayMark(author: String, photoId: String, playing: Boolean) {
	Box(
		modifier = Modifier.size(48.dp).clip(CircleShape).background(palette.textTertiary),
		contentAlignment = Alignment.Center,
	) {
		if (photoId.isNotBlank()) {
			PhotoFace(name = author, photoId = photoId, size = 48.dp)
			Box(modifier = Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.3f)))
		}

		Image(
			painter = painterResource(if (playing) R.drawable.ic_group_pause else R.drawable.ic_group_play),
			contentDescription = stringResource(if (playing) R.string.group_voice_pause else R.string.group_voice_play),
			colorFilter = ColorFilter.tint(Color.White),
			modifier = Modifier.size(20.dp),
		)
	}
}

private val voiceDayFormat = DateTimeFormatter.ofPattern("dd.MM.yy")
private val voiceTimeFormat = DateTimeFormatter.ofPattern("HH:mm")

private fun voiceDate(sentAt: String?): Pair<String, String>? {
	if (sentAt.isNullOrBlank()) {
		return null
	}

	return try {
		val time = Instant.parse(sentAt).atZone(ZoneId.systemDefault())
		time.format(voiceDayFormat) to time.format(voiceTimeFormat)
	} catch (_: DateTimeParseException) {
		null
	}
}