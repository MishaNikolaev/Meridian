package com.nmichail.meridian.features.chat.presentation.compose.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.compose.Screen
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.chat.R

@Composable
internal fun ChatEmpty(
	modifier: Modifier = Modifier,
) {
	Column(
		modifier = modifier
			.fillMaxSize()
			.padding(horizontal = 24.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.Center,
	) {
		Text(
			text = stringResource(R.string.chat_empty),
			style = MeridianType.titleCard,
			color = palette.textPrimary,
			textAlign = TextAlign.Center,
		)

		Text(
			text = stringResource(R.string.chat_empty_text),
			modifier = Modifier.padding(top = 14.dp),
			style = MeridianType.bodySmall,
			color = palette.textSecondary,
			textAlign = TextAlign.Center,
		)
	}
}

@Preview
@Composable
private fun PreviewChatEmpty() {
	Screen {
		ChatEmpty()
	}
}
