package com.nmichail.meridian.features.dev.networkselection.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.dev.networkselection.R
import com.nmichail.meridian.features.dev.networkselection.presentation.NetworkSelectionIntent
import com.nmichail.meridian.features.dev.networkselection.presentation.NetworkSelectionState
import kotlinx.coroutines.flow.StateFlow

@Composable
fun NetworkSelectionScreen(
	state: StateFlow<NetworkSelectionState>,
	onIntent: (NetworkSelectionIntent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()

	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		NetworkSelectionBar(onIntent = onIntent)

		NetworkSelectionContent(
			state = uiState,
			onIntent = onIntent,
		)
	}
}

@Composable
private fun NetworkSelectionBar(onIntent: (NetworkSelectionIntent) -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(start = 8.dp, end = 16.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		IconButton(
			onClick = { onIntent(NetworkSelectionIntent.NavigateBack) },
			modifier = Modifier.size(48.dp),
		) {
			Icon(
				painter = painterResource(UiR.drawable.ic_back),
				contentDescription = stringResource(UiR.string.error_back),
				tint = palette.textPrimary,
				modifier = Modifier.size(16.dp),
			)
		}

		Text(
			text = stringResource(R.string.network_selection_title),
			style = MeridianType.titleCard,
			color = palette.textPrimary,
			modifier = Modifier.padding(start = 4.dp),
		)
	}
}

@Composable
private fun NetworkSelectionContent(
	state: NetworkSelectionState,
	onIntent: (NetworkSelectionIntent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 24.dp, vertical = 12.dp),
	) {
		state.endpoints.forEach { endpoint ->
			val selected = if (state.mockState) {
				false
			} else {
				endpoint == state.currentEndpoint
			}
			NetworkSelectionRow(
				title = endpoint.name,
				selected = selected,
				onClick = { onIntent(NetworkSelectionIntent.SetEndpoint(endpoint)) },
			)
			Spacer(modifier = Modifier.height(8.dp))
		}

		NetworkSelectionRow(
			title = stringResource(R.string.mock_name),
			selected = state.mockState,
			onClick = { onIntent(NetworkSelectionIntent.SetMock) },
		)
	}
}

@Composable
private fun NetworkSelectionRow(
	title: String,
	selected: Boolean,
	onClick: () -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable(enabled = !selected, onClick = onClick)
			.padding(vertical = 8.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		RadioButton(
			selected = selected,
			onClick = onClick,
			enabled = !selected,
		)

		Text(
			text = title,
			style = MeridianType.bodyDefault,
			color = palette.textPrimary,
		)
	}
}
