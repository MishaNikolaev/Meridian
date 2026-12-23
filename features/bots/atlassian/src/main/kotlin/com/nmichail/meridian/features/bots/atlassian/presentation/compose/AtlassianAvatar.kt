package com.nmichail.meridian.features.bots.atlassian.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.theme.palette

@Suppress("MagicNumber")
@Composable
fun AtlassianAvatar(size: Int) {
	Box(
		modifier = Modifier
			.size(size.dp)
			.clip(CircleShape)
			.background(Color.White)
			.border(1.dp, palette.borderDefault, CircleShape),
		contentAlignment = Alignment.Center,
	) {
		Image(
			painter = painterResource(UiR.drawable.atlassian_mark),
			contentDescription = "Atlassian",
			modifier = Modifier
				.size(size.dp)
				.padding((size * 0.18f).dp),
		)
	}
}