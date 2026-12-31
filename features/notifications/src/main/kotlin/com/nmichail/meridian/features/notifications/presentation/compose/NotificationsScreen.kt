package com.nmichail.meridian.features.notifications.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.ui.error.MUiErrorInPlace
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.notifications.R
import com.nmichail.meridian.features.notifications.presentation.NotificationsStore
import com.nmichail.meridian.component.ui.R as UiR
import kotlinx.coroutines.flow.StateFlow

@Composable
fun NotificationsScreen(
	state: StateFlow<NotificationsStore.State>,
	onIntent: (NotificationsStore.Intent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()

	LaunchedEffect(Unit) {
		onIntent(NotificationsStore.Intent.Load)
	}

	when (val current = uiState) {
		NotificationsStore.State.Initial,
		NotificationsStore.State.Loading,
											-> NotificationsStatus(
			state = current,
			onIntent = onIntent,
		)

		is NotificationsStore.State.Error   -> NotificationsStatus(
			state = current,
			onIntent = onIntent,
		)

		is NotificationsStore.State.Content -> if (current.events.isEmpty()) {
			NotificationsStatus(
				state = current,
				onIntent = onIntent,
			)
		} else {
			NotificationsFeed(
				state = current,
				onIntent = onIntent,
			)
		}
	}
}

@Composable
private fun NotificationsFeed(
	state: NotificationsStore.State.Content,
	onIntent: (NotificationsStore.Intent) -> Unit,
) {
	LazyColumn(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
		contentPadding = PaddingValues(bottom = 24.dp),
	) {
		item(key = "title") {
			NotificationsTitle()
		}
		items(state.events, key = { event -> event.id }
		) { event ->
			NotificationRow(
				event = event,
				onIntent = onIntent,
			)
		}
	}
}

@Composable
private fun NotificationsStatus(
	state: NotificationsStore.State,
	onIntent: (NotificationsStore.Intent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		NotificationsTitle()

		when (state) {
			NotificationsStore.State.Initial,
			NotificationsStore.State.Loading,
												-> Box(
				modifier = Modifier.fillMaxSize(),
				contentAlignment = Alignment.Center,
			) {
				CircularProgressIndicator(color = palette.accentPrimary)
			}

			is NotificationsStore.State.Error   -> Box(
				modifier = Modifier
					.fillMaxSize()
					.padding(horizontal = 24.dp),
				contentAlignment = Alignment.Center,
			) {
				MUiErrorInPlace(
					message = stringResource(state.message),
					retry = stringResource(UiR.string.error_retry),
					onRetry = {
						onIntent(NotificationsStore.Intent.Load)
					},
				)
			}

			is NotificationsStore.State.Content -> NotificationsEmpty()
		}
	}
}

@Composable
private fun NotificationsTitle() {
	Text(
		text = stringResource(R.string.notifications_title),
		style = MeridianType.titleCard,
		color = palette.textPrimary,
		modifier = Modifier
			.fillMaxWidth()
			.padding(
				horizontal = 16.dp,
				vertical = 16.dp
			),
	)
}

@Composable
private fun NotificationsEmpty() {
	Box(
		modifier = Modifier
			.fillMaxSize()
			.padding(horizontal = 40.dp),
		contentAlignment = Alignment.Center,
	) {
		Text(
			text = stringResource(R.string.notifications_empty),
			style = MeridianType.bodyDefault,
			color = palette.textSecondary,
		)
	}
}