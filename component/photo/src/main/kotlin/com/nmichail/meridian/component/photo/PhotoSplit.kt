package com.nmichail.meridian.component.photo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nmichail.meridian.component.photopicker.domain.entity.PersonPhoto
import com.nmichail.meridian.component.photopicker.photoLoader
import com.nmichail.meridian.component.photopicker.photoRequest
import com.nmichail.meridian.component.photopicker.photoUrl
import com.nmichail.meridian.component.ui.initials.initials
import com.nmichail.meridian.component.ui.initials.markColor
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import kotlin.math.ceil
import kotlin.math.sqrt

@Composable
fun PhotoSplit(
	photoId: String,
	faces: List<PersonPhoto>,
	modifier: Modifier = Modifier,
	corner: Dp = 0.dp,
) {
	val shape = RoundedCornerShape(corner)
	BoxWithConstraints(
		modifier = modifier.clip(shape),
	) {
		val cells = if (photoId.isNotEmpty()) {
			listOf(PersonPhoto(name = "", photoId = photoId))
		} else {
			faces.ifEmpty { listOf(PersonPhoto(name = "", photoId = "")) }
		}

		val columns = when (cells.size) {
			1 -> 1
			2 -> 2
			else -> ceil(sqrt(cells.size.toDouble())).toInt()
		}

		val rows = ceil(cells.size / columns.toFloat()).toInt()
		val cellWidth = maxWidth / columns
		val cellHeight = maxHeight / rows

		cells.forEachIndexed { index, face ->
			FaceCell(
				name = face.name,
				photoId = face.photoId,
				modifier = Modifier
					.offset(x = cellWidth * (index % columns), y = cellHeight * (index / columns))
					.size(width = cellWidth, height = cellHeight),
			)
		}
	}
}

@Composable
private fun FaceCell(name: String, photoId: String, modifier: Modifier) {
	val url = photoUrl(photoId)
	Box(
		modifier = modifier.background(if (url.isEmpty()) markColor(name) else palette.surface),
		contentAlignment = Alignment.Center,
	) {
		if (url.isEmpty()) {
			Text(
				text = initials(name),
				style = MeridianType.bodyName,
				color = palette.textOnAccent,
				textAlign = TextAlign.Center,
			)
		} else {
			val pixels = with(LocalDensity.current) { 256.dp.roundToPx() }

			AsyncImage(
				model = photoRequest(LocalContext.current, photoId, pixels),
				contentDescription = null,
				imageLoader = photoLoader(),
				contentScale = ContentScale.Crop,
				modifier = Modifier.fillMaxSize(),
			)
		}
	}
}