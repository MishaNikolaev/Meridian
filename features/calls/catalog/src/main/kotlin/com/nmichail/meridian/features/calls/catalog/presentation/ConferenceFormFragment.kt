package com.nmichail.meridian.features.calls.catalog.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.ui.compose.Screen
import com.nmichail.meridian.core.navigation.screen.FullScreen
import com.nmichail.meridian.core.navigation.screen.FullScreenFragment
import com.nmichail.meridian.features.calls.catalog.di.CallsComponentHolder
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallsDestination
import com.nmichail.meridian.features.calls.catalog.presentation.compose.list.ConferenceLobby
import com.nmichail.meridian.features.calls.catalog.presentation.compose.list.ConferencePeople
import com.nmichail.meridian.features.calls.catalog.presentation.compose.list.FindTime
import com.nmichail.meridian.features.calls.catalog.presentation.compose.list.PlanConference
import com.nmichail.meridian.features.calls.catalog.presentation.compose.list.StartConference
import kotlinx.coroutines.delay

fun getConferenceFormScreen(): FullScreen = FullScreen(
	key = ConferenceFormFragment::class.java.name,
	fragmentClass = ConferenceFormFragment::class.java,
)

class ConferenceFormFragment : FullScreenFragment() {
	private companion object {
		const val LOBBY_REFRESH_MS = 2_000L
	}

	private val viewModel by lazy { CallsComponentHolder.callsViewModel() }

	override fun onCreateView(
		inflater: LayoutInflater,
		container: ViewGroup?,
		savedInstanceState: Bundle?,
	): View = ComposeView(requireContext()).apply {
		setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
		setContent {
			Screen {
				val state by viewModel.state.collectAsStateWithLifecycle()
				val content = state as? CallsState.Content ?: return@Screen
				LaunchedEffect(content.screen, content.conferenceCode) {
					if (content.screen != CallsDestination.Meeting || content.lobbyHost || content.lobbyOpened) {
						return@LaunchedEffect
					}
					while (true) {
						delay(LOBBY_REFRESH_MS)
						viewModel.applyIntent(CallsIntent.LoadInitialData)
					}
				}
				when (content.screen) {
					CallsDestination.Start   -> StartConference(
						link = content.conferenceLink.orEmpty(),
						title = content.draftTitle,
						guests = content.guests,
						people = content.candidates,
						onIntent = viewModel::applyIntent,
					)

					CallsDestination.Plan    -> PlanForm(content, viewModel::applyIntent)
					CallsDestination.People  -> ConferencePeople(
						candidates = content.candidates,
						guests = content.guests,
						query = content.guestQuery,
						onIntent = viewModel::applyIntent,
					)

					CallsDestination.Meeting -> ConferenceLobby(
						title = content.lobbyTitle,
						link = content.conferenceLink.orEmpty(),
						host = content.lobbyHost,
						opened = content.lobbyOpened,
						onStart = {
							viewModel.applyIntent(CallsIntent.OpenMeeting(title = content.lobbyTitle))
						},
						onLeave = { viewModel.applyIntent(CallsIntent.Back) },
					)

					CallsDestination.Find    -> FindSchedule(content, viewModel::applyIntent)
					else                     -> Unit
				}
			}
		}
	}

	@Composable
	private fun PlanForm(content: CallsState.Content, onIntent: (CallsIntent) -> Unit) {
		PlanConference(
			link = content.conferenceLink.orEmpty(),
			day = content.day,
			slot = content.slot,
			title = content.draftTitle,
			guests = content.guests,
			people = content.candidates,
			onIntent = onIntent,
		)
	}

	@Composable
	private fun FindSchedule(content: CallsState.Content, onIntent: (CallsIntent) -> Unit) {
		FindTime(
			day = content.day,
			slot = content.slot,
			busyPersons = content.busyPersons,
			contactList = content.contactList,
			free = content.freeSlots,
			onDay = {
				onIntent(CallsIntent.PickDay(it))
			},
			onSlot = {
				onIntent(CallsIntent.PickSlot(it))
			},
			onBack = {
				onIntent(CallsIntent.Back)
			},
		)
	}

	override fun navigateBack() {
		viewModel.applyIntent(CallsIntent.Back)
	}
}
