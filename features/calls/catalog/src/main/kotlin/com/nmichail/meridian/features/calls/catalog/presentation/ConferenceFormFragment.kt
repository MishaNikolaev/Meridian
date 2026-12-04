package com.nmichail.meridian.features.calls.catalog.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import com.nmichail.meridian.features.calls.catalog.presentation.compose.list.FindTime
import com.nmichail.meridian.features.calls.catalog.presentation.compose.list.PlanConference
import com.nmichail.meridian.features.calls.catalog.presentation.compose.list.StartConference

fun getConferenceFormScreen(): FullScreen = FullScreen(
	key = ConferenceFormFragment::class.java.name,
	fragmentClass = ConferenceFormFragment::class.java,
)

class ConferenceFormFragment : FullScreenFragment() {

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
				when (content.screen) {
					CallsDestination.Start -> StartConference(
						link = content.conferenceLink.orEmpty(),
						onBack = { viewModel.applyIntent(CallsIntent.Back) },
						onStart = { title -> viewModel.applyIntent(CallsIntent.OpenMeeting(title = title)) },
						onPhoto = { bytes, type ->
							viewModel.applyIntent(CallsIntent.InstallPhoto(bytes = bytes, type = type))
						},
					)
					CallsDestination.Plan -> PlanConference(
						link = content.conferenceLink.orEmpty(),
						onBack = { viewModel.applyIntent(CallsIntent.Back) },
						onFind = { viewModel.applyIntent(CallsIntent.OpenFind) },
						onPhoto = { bytes, type ->
							viewModel.applyIntent(CallsIntent.InstallPhoto(bytes = bytes, type = type))
						},
						onPlan = { title, details ->
							viewModel.applyIntent(CallsIntent.SavePlan(title = title, details = details))
						},
					)
					CallsDestination.Meeting -> ConferenceLobby(
						title = content.lobbyTitle,
						organizer = content.lobbyOrganizer,
						link = content.conferenceLink.orEmpty(),
						onLeave = { viewModel.applyIntent(CallsIntent.Back) },
					)
					CallsDestination.Find -> FindTime(
						day = content.day,
						people = content.people,
						free = content.people?.let(::openSlots).orEmpty(),
						onDay = { viewModel.applyIntent(CallsIntent.PickDay(it)) },
						onBack = { viewModel.applyIntent(CallsIntent.Back) },
					)
					else -> Unit
				}
			}
		}
	}

	override fun navigateBack() {
		viewModel.applyIntent(CallsIntent.Back)
	}
}