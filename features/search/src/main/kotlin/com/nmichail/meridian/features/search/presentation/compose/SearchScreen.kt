package com.nmichail.meridian.features.search.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.ui.error.MUiErrorInPlace
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.search.presentation.SearchIntent
import com.nmichail.meridian.features.search.presentation.SearchState
import com.nmichail.meridian.component.ui.R as UiR
import kotlinx.coroutines.flow.StateFlow

@Composable
fun SearchScreen(
	state: StateFlow<SearchState>,
	onIntent: (SearchIntent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()
	LaunchedEffect(Unit) {
		onIntent(SearchIntent.Load)
	}
	when (val current = uiState) {
		SearchState.Initial,
		SearchState.Loading,
		-> SearchPending(onIntent = onIntent)

		is SearchState.Error -> SearchFailure(
			message = current.message,
			onIntent = onIntent,
		)

		is SearchState.Content -> SearchPage(
			state = current,
			onIntent = onIntent,
		)
	}
}

@Composable
private fun SearchPending(
	onIntent: (SearchIntent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		SearchBar(
			query = "",
			onIntent = onIntent,
		)
	}
}

@Composable
private fun SearchFailure(
	message: Int,
	onIntent: (SearchIntent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		SearchBar(
			query = "",
			onIntent = onIntent,
		)

		Box(
			modifier = Modifier
				.weight(1f)
				.fillMaxWidth()
				.padding(horizontal = 24.dp),
			contentAlignment = Alignment.Center,
		) {
			MUiErrorInPlace(
				message = stringResource(message),
				retry = stringResource(UiR.string.error_retry),
				onRetry = { onIntent(SearchIntent.Load) },
			)
		}
	}
}

@Composable
private fun SearchPage(
	state: SearchState.Content,
	onIntent: (SearchIntent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		SearchBar(
			query = state.query,
			onIntent = onIntent,
		)

		SearchChips(
			section = state.section,
			onIntent = onIntent,
		)

		SearchBody(
			state = state,
			onIntent = onIntent,
			modifier = Modifier.weight(1f),
		)
	}
}

@Composable
private fun SearchBody(
	state: SearchState.Content,
	onIntent: (SearchIntent) -> Unit,
	modifier: Modifier = Modifier,
) {
	when {
		state.query.isBlank() -> SearchRecent(
			recent = state.recent,
			people = state.people,
			onIntent = onIntent,
			modifier = modifier,
		)

		else -> SearchResults(
			query = state.query,
			people = state.people,
			chats = state.chats,
			messages = state.messages,
			files = state.files,
			onIntent = onIntent,
			modifier = modifier,
		)
	}
}