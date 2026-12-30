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
import com.nmichail.meridian.features.search.presentation.SearchSection
import com.nmichail.meridian.features.search.presentation.SearchStore
import com.nmichail.meridian.component.ui.R as UiR
import kotlinx.coroutines.flow.StateFlow

@Composable
fun SearchScreen(
	state: StateFlow<SearchStore.State>,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()

	LaunchedEffect(Unit) {
		onIntent(SearchStore.Intent.Load)
	}

	when (val current = uiState) {
		SearchStore.State.Initial,
		SearchStore.State.Loading,
									 -> SearchPending(
			state = current,
			onIntent = onIntent,
		)

		is SearchStore.State.Error   -> SearchFailure(
			state = current,
			onIntent = onIntent,
		)

		is SearchStore.State.Content -> SearchPage(
			state = current,
			onIntent = onIntent,
		)
	}
}

@Composable
private fun SearchPending(
	state: SearchStore.State,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		SearchBar(
			state = state,
			onIntent = onIntent,
		)
	}
}

@Composable
private fun SearchFailure(
	state: SearchStore.State.Error,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		SearchBar(
			state = state,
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
				message = stringResource(state.message),
				retry = stringResource(UiR.string.error_retry),
				onRetry = {
					onIntent(SearchStore.Intent.Load)
				},
			)
		}
	}
}

@Composable
private fun SearchPage(
	state: SearchStore.State.Content,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		SearchBar(
			state = state,
			onIntent = onIntent,
		)

		SearchChips(
			state = state,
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
	state: SearchStore.State.Content,
	onIntent: (SearchStore.Intent) -> Unit,
	modifier: Modifier = Modifier,
) {
	when {
		state.query.isBlank() -> SearchRecent(
			state = state,
			onIntent = onIntent,
			modifier = modifier,
		)

		else                  -> SearchResults(
			state = state,
			onIntent = onIntent,
			modifier = modifier,
		)
	}
}

internal fun <T> List<T>.forSection(
	section: SearchSection,
	item: SearchSection,
): List<T> {
	if (section == SearchSection.ALL || section == item) {
		return this
	}
	return emptyList()
}