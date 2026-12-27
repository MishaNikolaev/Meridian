package com.nmichail.meridian.features.bots.presentation.compose

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.LiveData
import com.nmichail.meridian.component.ui.effect.LiveDataEffect
import com.nmichail.meridian.component.ui.snackbar.showErrorSnackBar
import com.nmichail.meridian.core.network.R as NetworkR
import com.nmichail.meridian.features.bots.presentation.BotChatEvent
import com.nmichail.meridian.features.bots.presentation.openRecording
import kotlinx.coroutines.launch

@Composable
internal fun BotChatEvents(
	event: LiveData<BotChatEvent>,
	snackBarHostState: SnackbarHostState,
) {
	val context = LocalContext.current

	LiveDataEffect(event) { value ->
		when (value) {
			is BotChatEvent.OpenUrl -> try {
				context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(value.url)))
			} catch (_: ActivityNotFoundException) {
			}

			is BotChatEvent.OpenFile -> launch {
				context.openRecording(value.name, value.type, value.bytes)
			}

			BotChatEvent.NoConnection -> showErrorSnackBar(
				snackBarHostState = snackBarHostState,
				message = context.getString(NetworkR.string.error_no_connection),
			)

			BotChatEvent.Error -> showErrorSnackBar(
				snackBarHostState = snackBarHostState,
				title = context.getString(NetworkR.string.error_event_title),
				message = context.getString(NetworkR.string.error_unknown),
			)
		}
	}
}