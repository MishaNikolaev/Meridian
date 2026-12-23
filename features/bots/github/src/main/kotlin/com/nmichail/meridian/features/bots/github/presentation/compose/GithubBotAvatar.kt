package com.nmichail.meridian.features.bots.github.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nmichail.meridian.component.ui.theme.InterFamily
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.bots.github.R

@Composable
fun GithubBotAvatar(size: Int) {
	Box(
		modifier = Modifier
			.size(size.dp)
			.clip(CircleShape)
			.background(Color.White)
			.border(1.dp, palette.borderDefault, CircleShape),
		contentAlignment = Alignment.Center,
	) {
		Text(
			text = stringResource(R.string.github_bot_initials),
			style = TextStyle(
				fontFamily = InterFamily,
				fontWeight = FontWeight.Bold,
				fontSize = (size * 0.42f).sp,
				letterSpacing = (-0.6f).sp,
			),
			color = Color.Black,
		)
	}
}