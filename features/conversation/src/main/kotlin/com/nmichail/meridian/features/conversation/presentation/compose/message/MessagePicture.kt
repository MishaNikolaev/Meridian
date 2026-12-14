package com.nmichail.meridian.features.conversation.presentation.compose.message

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nmichail.meridian.component.photopicker.photoRequest

@Composable
internal fun MessagePicture(
	fileId: String,
	onOpen: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val context = LocalContext.current

	AsyncImage(
		model = photoRequest(context, fileId, pixels = 1440),
		contentDescription = null,
		contentScale = ContentScale.Crop,
		modifier = modifier
			.fillMaxWidth()
			.height(372.dp)
			.clickable(onClick = onOpen),
	)
}