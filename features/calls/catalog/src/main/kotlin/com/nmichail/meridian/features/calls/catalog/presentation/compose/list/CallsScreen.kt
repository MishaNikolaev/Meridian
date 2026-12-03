package com.nmichail.meridian.features.calls.catalog.presentation.compose.list

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.tab.MUiPagerTabs
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.calls.catalog.R
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRecord
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallsDestination
import com.nmichail.meridian.features.calls.conference.domain.entity.FinishedConference
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.features.calls.catalog.presentation.CallPage
import com.nmichail.meridian.features.calls.catalog.presentation.CallsIntent
import com.nmichail.meridian.features.calls.catalog.presentation.CallsState
import com.nmichail.meridian.features.calls.catalog.presentation.openSlots
import kotlinx.coroutines.flow.drop

@Composable
fun CallsScreen(
	state: CallsState,
	onIntent: (CallsIntent) -> Unit,
) {
	LaunchedEffect(Unit) {
		onIntent(CallsIntent.LoadInitialData)
	}

	when (state) {
		CallsState.Initial, CallsState.Loading -> Unit
		is CallsState.Error -> Text(
			text = stringResource(state.message),
			style = MeridianType.bodyDefault,
			color = palette.textSecondary,
			modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
		)
		is CallsState.Content -> CallsContent(state = state, onIntent = onIntent)
	}
}

@Composable
private fun CallsContent(
	state: CallsState.Content,
	onIntent: (CallsIntent) -> Unit,
) {
	BackHandler(enabled = state.screen != CallsDestination.List) {
		onIntent(CallsIntent.Back)
	}
	when (state.screen) {
		CallsDestination.Start -> StartConference(
			link = state.conferenceLink.orEmpty(),
			onBack = { onIntent(CallsIntent.Back) },
			onStart = { title -> onIntent(CallsIntent.OpenMeeting(title = title)) },
		)
		CallsDestination.Plan -> PlanConference(
			onBack = { onIntent(CallsIntent.Back) },
			onFind = { onIntent(CallsIntent.OpenFind) },
		)
		CallsDestination.Find -> FindTime(
			day = state.day,
			people = state.people,
			free = state.people?.let(::openSlots).orEmpty(),
			onDay = { onIntent(CallsIntent.PickDay(it)) },
			onBack = { onIntent(CallsIntent.Back) },
		)
		CallsDestination.Solo -> Unit
		CallsDestination.Meeting -> Unit
		CallsDestination.List -> CallHome(
			page = state.page,
			calls = state.calls,
			finished = state.finished,
			selfId = state.selfId,
			onPage = { onIntent(CallsIntent.OpenPage(it)) },
			onStart = { onIntent(CallsIntent.OpenStart) },
			onPlan = { onIntent(CallsIntent.OpenPlan) },
		)
	}
}

@Composable
private fun CallHome(
	page: CallPage,
	calls: List<CallRecord>,
	finished: List<FinishedConference>,
	selfId: String,
	onPage: (CallPage) -> Unit,
	onStart: () -> Unit,
	onPlan: () -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.canvas),
	) {
		val pagerState = rememberPagerState(
			initialPage = page.ordinal,
			pageCount = { CallPage.entries.size },
		)
		LaunchedEffect(page) {
			val index = page.ordinal
			if (pagerState.currentPage != index) {
				pagerState.animateScrollToPage(index)
			}
		}
		LaunchedEffect(pagerState) {
			snapshotFlow { pagerState.settledPage }.drop(1).collect { index ->
				onPage(CallPage.entries[index])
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
			onSelect = { index -> onPage(CallPage.entries[index]) },
		)
		HorizontalPager(
			state = pagerState,
			modifier = Modifier.weight(1f),
		) { index ->
			Column(
				modifier = Modifier
					.fillMaxSize()
					.verticalScroll(rememberScrollState()),
			) {
				when (CallPage.entries[index]) {
					CallPage.Conferences -> ConferencePage(
						finished = finished,
						onStart = onStart,
						onPlan = onPlan,
					)
					CallPage.History -> HistoryPage(rows = calls, selfId = selfId)
					CallPage.Missed -> HistoryPage(
						rows = calls.filter { call -> call.phase == CallPhase.MISSED },
						selfId = selfId,
					)
				}
			}
		}
	}
}

private fun CallPage.label(): Int = when (this) {
	CallPage.Conferences -> R.string.calls_tab_meetings
	CallPage.History -> R.string.calls_tab_calls
	CallPage.Missed -> R.string.calls_tab_missed
}