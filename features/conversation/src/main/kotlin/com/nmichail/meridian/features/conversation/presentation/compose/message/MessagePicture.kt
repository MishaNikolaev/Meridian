package com.nmichail.meridian.features.conversation.presentation.compose.message

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import com.nmichail.meridian.component.photopicker.photoRequest

private val PHOTO_MAX_WIDTH = 280.dp
private val PHOTO_MAX_HEIGHT = 372.dp
private val PHOTO_FALLBACK = DpSize(width = 160.dp, height = 120.dp)

@Composable
internal fun MessagePicture(
	fileId: String,
	onOpen: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val context = LocalContext.current
	val density = LocalDensity.current
	val painter = rememberAsyncImagePainter(
		model = photoRequest(context, fileId, pixels = 2160),
	)
	val state by painter.state.collectAsState()
	val image = (state as? AsyncImagePainter.State.Success)?.result?.image
	val intrinsic = if (image != null && image.width > 0 && image.height > 0) {
		Size(width = image.width.toFloat(), height = image.height.toFloat())
	} else {
		painter.intrinsicSize
	}
	val box = photoBox(intrinsic = intrinsic, density = density)

	Image(
		painter = painter,
		contentDescription = null,
		contentScale = ContentScale.Fit,
		modifier = modifier
			.size(width = box.width, height = box.height)
			.clickable(onClick = onOpen),
	)
}

private fun photoBox(intrinsic: Size, density: Density): DpSize {
	if (intrinsic.missing()) {
		return PHOTO_FALLBACK
	}

	val width = with(density) { intrinsic.width.toDp() }
	val height = with(density) { intrinsic.height.toDp() }
	val scale = minOf(1f, PHOTO_MAX_WIDTH / width, PHOTO_MAX_HEIGHT / height)

	return DpSize(width = width * scale, height = height * scale)
}

private fun Size.missing(): Boolean = width.missing() || height.missing()

private fun Float.missing(): Boolean = isNaN() || this <= 0f