package com.nmichail.meridian.features.calls.catalog.presentation.compose.list

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.core.network.config.withConferenceTitle
import com.nmichail.meridian.features.calls.catalog.R

@Composable
internal fun ConferenceLinkLine(link: String, title: String) {
	val context = LocalContext.current
	val clipboard = LocalClipboard.current
	val shared = link.withConferenceTitle(title)
	if (shared.isEmpty()) {
		return
	}

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 16.dp, vertical = 11.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Image(
			painter = painterResource(R.drawable.ic_call_link),
			contentDescription = null,
			colorFilter = conferenceFormIconFilter(),
			modifier = Modifier.size(22.dp),
		)
		FormLineText(caption = stringResource(R.string.calls_link), value = shared)
		IconButton(onClick = {
			clipboard.nativeClipboard.setPrimaryClip(ClipData.newPlainText("text", shared))
		}) {
			Icon(
				painter = painterResource(R.drawable.ic_call_copy),
				contentDescription = stringResource(R.string.calls_copy_link),
				tint = palette.textPrimary,
			)
		}
		IconButton(onClick = { context.shareConferenceLink(shared) }) {
			Icon(
				painter = painterResource(R.drawable.ic_call_share),
				contentDescription = stringResource(R.string.calls_share),
				tint = palette.textPrimary,
			)
		}
	}
}

internal fun Context.shareConferenceLink(link: String) {
	val send = Intent(Intent.ACTION_SEND).apply {
		type = "text/plain"
		putExtra(Intent.EXTRA_TEXT, link)
	}
	startActivity(Intent.createChooser(send, null))
}