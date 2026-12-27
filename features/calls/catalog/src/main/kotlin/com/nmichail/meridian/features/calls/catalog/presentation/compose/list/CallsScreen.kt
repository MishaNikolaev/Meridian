package com.nmichail.meridian.features.calls.catalog.presentation.compose.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.tab.MUiPagerTabs
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.calls.catalog.R
import com.nmichail.meridian.features.calls.catalog.presentation.CallPage
import com.nmichail.meridian.features.calls.catalog.presentation.CallsIntent
import com.nmichail.meridian.features.calls.catalog.presentation.CallsState
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop

@Composable
fun CallsScreen(
	state: CallsState,
	onIntent: (CallsIntent) -> Unit,
) {
	LaunchedEffect(Unit) {
		onIntent(CallsIntent.LoadInitialData)
		while (true) {
			delay(LIST_REFRESH)
			onIntent(CallsIntent.LoadInitialData)
		}
	}

	when (state) {
		CallsState.Initial, CallsState.Loading -> Unit
		is CallsState.Error                    -> Box(
			modifier = Modifier
				.fillMaxSize()
				.background(palette.canvas)
				.padding(horizontal = 24.dp),
			contentAlignment = Alignment.Center,
		) {
			Text(
				text = stringResource(state.message),
				style = MeridianType.bodyDefault,
				color = palette.textSecondary,
				textAlign = TextAlign.Center,
			)
		}

		is CallsState.Content                  -> CallsContent(state = state, onIntent = onIntent)
	}
}

@Composable
private fun CallsContent(
	state: CallsState.Content,
	onIntent: (CallsIntent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.canvas),
	) {
		val pagerState = rememberPagerState(
			initialPage = state.page.ordinal,
			pageCount = { CallPage.entries.size },
		)
		LaunchedEffect(state.page) {
			val index = state.page.ordinal
			if (pagerState.currentPage != index) {
				pagerState.animateScrollToPage(index)
			}
		}

		LaunchedEffect(pagerState) {
			snapshotFlow { pagerState.settledPage }.drop(1).collect { index ->
				onIntent(CallsIntent.OpenPage(CallPage.entries[index]))
			}
		}

		Text(
			text = stringResource(R.string.calls_title),
			style = MeridianType.titleCard,
			color = palette.textPrimary,
			modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 4.dp),
		)
		MUiPagerTabs(
			labels = CallPage.entries.map { page -> stringResource(page.label()) },
			position = pagerState.currentPage + pagerState.currentPageOffsetFraction,
			selected = pagerState.currentPage,
			onSelect = { index -> onIntent(CallsIntent.OpenPage(CallPage.entries[index])) },
		)
		HorizontalPager(
			state = pagerState,
			modifier = Modifier.weight(1f),
		) { index ->
			CallSheet(page = CallPage.entries[index], state = state, onIntent = onIntent)
		}
	}
}

@Composable
private fun CallSheet(page: CallPage, state: CallsState.Content, onIntent: (CallsIntent) -> Unit) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.verticalScroll(rememberScrollState()),
	) {
		when (page) {
			CallPage.Conferences -> ConferencePage(
				finished = state.finished,
				planned = state.planned,
				userId = state.selfId,
				onStart = { onIntent(CallsIntent.OpenStart) },
				onPlan = { onIntent(CallsIntent.OpenPlan) },
				onJoin = { onIntent(CallsIntent.OpenLobby(it)) },
				onPassed = { onIntent(CallsIntent.ArchivePassed) },
			)

			CallPage.History     -> HistoryPage(
				rows = state.calls,
				emptyMessage = R.string.calls_history_empty,
				onCall = { call -> onIntent(CallsIntent.OpenCall(call)) },
			)
			CallPage.Missed      -> HistoryPage(
				rows = state.calls.filter { call -> !call.outgoing && call.phase == CallPhase.MISSED },
				emptyMessage = R.string.calls_missed_empty,
				onCall = { call -> onIntent(CallsIntent.OpenCall(call)) },
			)
		}
	}
}

private fun CallPage.label(): Int = when (this) {
	CallPage.Conferences -> R.string.calls_tab_meetings
	CallPage.History     -> R.string.calls_tab_calls
	CallPage.Missed      -> R.string.calls_tab_missed
}

private const val LIST_REFRESH = 5_000L