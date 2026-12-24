package com.nmichail.meridian.features.bots.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.R as UiR

@Composable
fun ConferenceAvatar(size: Int) {
	Image(
		painter = painterResource(UiR.drawable.conference_bot_avatar),
		contentDescription = null,
		modifier = Modifier.size(size.dp).clip(CircleShape),
		contentScale = ContentScale.Crop,
	)
}