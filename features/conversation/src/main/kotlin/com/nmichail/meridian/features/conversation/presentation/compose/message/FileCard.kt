package com.nmichail.meridian.features.conversation.presentation.compose.message

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.nmichail.meridian.component.photopicker.photoRequest
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.R
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.chat.presentation.mediaType
import com.nmichail.meridian.shared.chat.presentation.savedBytes

@Composable
internal fun FileCard(line: ChatLine, title: Color, onOpen: () -> Unit) {
	val kind = line.fileType.mediaType()
	val context = LocalContext.current

	Row(
		modifier = Modifier.clickable(onClick = onOpen),
		horizontalArrangement = Arrangement.spacedBy(10.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		if (kind.startsWith("image/") && line.fileId.isNotEmpty()) {
			AsyncImage(
				model = photoRequest(context, line.fileId, pixels = 240),
				contentDescription = line.fileName,
				contentScale = ContentScale.Crop,
				modifier = Modifier
					.size(54.dp)
					.clip(RoundedCornerShape(12.dp)),
			)
		} else {
			FileMark(name = line.fileName, type = line.fileType, size = 54.dp)
		}
		Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
			Text(
				text = line.fileName,
				style = MeridianType.bodyDefault,
				color = title,
				maxLines = 2,
				overflow = TextOverflow.Ellipsis,
			)
			Text(
				text = line.fileType.fileNote(),
				style = MeridianType.chatMeta,
				color = palette.textSecondary,
				maxLines = 1,
			)
		}
	}
}

@Composable
internal fun FileMark(name: String, type: String, size: Dp) {
	val label = fileLabel(name = name, type = type)
	Column(
		modifier = Modifier
			.size(size)
			.clip(RoundedCornerShape(12.dp))
			.background(fileMarkColor(label)),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
	) {
		Image(
			painter = painterResource(R.drawable.ic_file),
			contentDescription = name.ifEmpty { type },
			colorFilter = ColorFilter.tint(Color.White),
			modifier = Modifier.size(size = size * 0.42f),
		)

		Text(
			text = label,
			style = MeridianType.captionSmall.copy(
				fontWeight = FontWeight.Bold,
				fontSize = (size.value * 0.18f).sp,
			),
			color = Color.White,
			maxLines = 1,
		)
	}
}

@Suppress("MagicNumber")
private fun String.fileNote(): String {
	return savedBytes().byteLabel()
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
		return "${kb.toInt()} КБ"
	}
	return "${"%.1f".format(kb / kilo).replace('.', ',')} МБ"
}

@Suppress("MagicNumber")
private fun fileLabel(name: String, type: String): String {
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
	"PDF" -> Color(color = 0xFFD32F2F)
	"DOC", "DOCX" -> Color(color = 0xFF1E88E5)
	"XLS", "XLSX" -> Color(color = 0xFF43A047)
	"PPT", "PPTX" -> Color(color = 0xFFFB8C00)
	"MP3", "M4A", "AAC", "WAV", "OGG" -> Color(color = 0xFF5C6BC0)
	"ZIP", "RAR", "7Z" -> Color(color = 0xFF8D6E63)
	else -> Color(color = 0xFF78909C)
}