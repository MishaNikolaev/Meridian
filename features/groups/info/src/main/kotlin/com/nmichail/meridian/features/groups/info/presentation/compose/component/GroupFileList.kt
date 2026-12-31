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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nmichail.meridian.component.photopicker.photoRequest
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.groups.info.R
import com.nmichail.meridian.features.groups.info.presentation.file.GroupFile
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoStore
import com.nmichail.meridian.shared.chat.presentation.mediaType
import com.nmichail.meridian.shared.chat.presentation.savedBytes
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

@Composable
internal fun GroupFileList(
	files: List<GroupFile>,
	onIntent: (GroupInfoStore.Intent) -> Unit,
	modifier: Modifier = Modifier,
) {
	LazyColumn(modifier = modifier) {
		itemsIndexed(items = files, key = { index, file -> "$index-${file.id}" }) { _, file ->
			FileRow(file = file, onClick = { onIntent(GroupInfoStore.Intent.OpenSaved(file)) })
		}
	}
}

@Composable
private fun FileRow(file: GroupFile, onClick: () -> Unit) {
	val details = fileDetails(file)

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable(onClick = onClick)
			.padding(horizontal = 16.dp, vertical = 10.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(14.dp),
	) {
		FileMark(file = file)
		Column(
			modifier = Modifier.weight(1f),
			verticalArrangement = Arrangement.spacedBy(3.dp),
		) {
			Text(
				text = file.name.ifEmpty { file.type.mediaType() },
				style = MeridianType.bodyName,
				color = palette.textPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
			if (details.isNotEmpty()) {
				Text(
					text = details,
					style = MeridianType.bodySmall,
					color = palette.textSecondary,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
			}
		}
	}
}

@Composable
private fun FileMark(file: GroupFile) {
	val mime = file.type.mediaType()
	val shape = RoundedCornerShape(12.dp)

	when {
		mime.startsWith("image/") -> {
			val context = LocalContext.current
			val pixels = with(LocalDensity.current) { 54.dp.roundToPx() }
			AsyncImage(
				model = photoRequest(context, file.id, pixels),
				contentDescription = file.name,
				contentScale = ContentScale.Crop,
				modifier = Modifier
					.size(54.dp)
					.clip(shape),
			)
		}

		mime.startsWith("video/") -> {
			Box(
				modifier = Modifier
					.size(54.dp)
					.clip(shape)
					.background(palette.surface),
				contentAlignment = Alignment.Center,
			) {
				Image(
					painter = painterResource(R.drawable.ic_group_play),
					contentDescription = null,
					colorFilter = ColorFilter.tint(palette.textPrimary),
					modifier = Modifier.size(20.dp),
				)
			}
		}

		else -> {
			val label = file.extensionLabel()
			Box(
				modifier = Modifier
					.size(54.dp)
					.clip(shape)
					.background(fileMarkColor(label)),
				contentAlignment = Alignment.Center,
			) {
				Text(
					text = label,
					style = MeridianType.captionSmall.copy(fontWeight = FontWeight.Bold),
					color = Color.White,
					maxLines = 1,
				)
			}
		}
	}
}

@Composable
private fun fileDetails(file: GroupFile): String {
	val sentAt = remember(file.sentAt) { fileDate(file.sentAt) }
	val date = sentAt?.let { time ->
		stringResource(R.string.group_voice_sent_at, time.first, time.second)
	}
	val size = file.type.savedBytes().byteLabel()
	return listOfNotNull(date, size.takeIf(String::isNotEmpty)).joinToString(" ")
}

@Suppress("MagicNumber")
private fun GroupFile.extensionLabel(): String {
	val fromName = name.substringAfterLast('.', "").uppercase()
	if (fromName.isNotEmpty() && fromName.length <= 4) {
		return fromName
	}
	return type.mediaType().substringAfter('/', "").uppercase().let { subtype ->
		when (subtype) {
			"JPEG" -> "JPG"
			"QUICKTIME" -> "MOV"
			"MPEG" -> "MP3"
			else -> subtype.substringBefore('+').take(4).ifEmpty { "FILE" }
		}
	}
}

@Suppress("MagicNumber")
private fun fileMarkColor(label: String): Color = when (label) {
	"PDF" -> Color(color = 0xFFE53935)
	"DOC", "DOCX" -> Color(color = 0xFF1E88E5)
	"XLS", "XLSX" -> Color(color = 0xFF43A047)
	"PPT", "PPTX" -> Color(color = 0xFFFB8C00)
	"MP3", "M4A", "AAC", "WAV", "OGG" -> Color(color = 0xFF5C6BC0)
	"ZIP", "RAR", "7Z" -> Color(color = 0xFF8D6E63)
	else -> Color(color = 0xFF78909C)
}

@Suppress("MagicNumber")
private fun Long.byteLabel(): String {
	val kilo = 1024.0
	if (this <= 0L) {
		return ""
	}
	if (this < kilo) {
		return "$this Б"
	}
	val kb = this / kilo
	if (kb < kilo) {
		return "${"%.1f".format(kb).replace('.', ',')} КБ"
	}
	return "${"%.1f".format(kb / kilo).replace('.', ',')} МБ"
}

private val fileDayFormat = DateTimeFormatter.ofPattern("dd.MM.yy")
private val fileTimeFormat = DateTimeFormatter.ofPattern("HH:mm")

private fun fileDate(sentAt: String?): Pair<String, String>? {
	if (sentAt.isNullOrBlank()) {
		return null
	}

	return try {
		val time = Instant.parse(sentAt).atZone(ZoneId.systemDefault())
		time.format(fileDayFormat) to time.format(fileTimeFormat)
	} catch (_: DateTimeParseException) {
		null
	}
}
