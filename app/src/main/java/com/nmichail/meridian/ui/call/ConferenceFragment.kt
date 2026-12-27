package com.nmichail.meridian.ui.call

import android.os.Bundle
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.ui.theme.MeridianTheme
import com.nmichail.meridian.core.navigation.screen.FullScreen
import com.nmichail.meridian.core.navigation.screen.FullScreenFragment
import com.nmichail.meridian.di.ChatSessionHolder
import com.nmichail.meridian.features.calls.catalog.di.CallsComponentHolder
import com.nmichail.meridian.features.calls.catalog.presentation.CallsIntent
import com.nmichail.meridian.features.calls.conference.di.ConferenceComponentHolder
import com.nmichail.meridian.features.calls.conference.presentation.ConferenceIntent
import com.nmichail.meridian.features.calls.conference.presentation.ConferenceState
import com.nmichail.meridian.features.calls.conference.presentation.compose.conference.ConferencePreview
import com.nmichail.meridian.features.calls.conference.presentation.compose.conference.ConferenceScreen
import com.nmichail.meridian.shared.calls.domain.entity.FinishedConference

private const val CODE = "code"
private const val TITLE = "title"
private const val PHOTO = "photo"

fun getConferenceScreen(code: String, title: String = "", photoId: String = ""): FullScreen = object : FullScreen(
	key = "conference-$code",
	fragmentClass = ConferenceFragment::class.java,
) {
	override fun createFragment(factory: FragmentFactory): Fragment = ConferenceFragment().apply {
		arguments = Bundle().apply {
			putString(CODE, code)
			putString(TITLE, title)
			putString(PHOTO, photoId)
		}
	}
}

class ConferenceFragment : FullScreenFragment() {

	private val viewModel by lazy { ConferenceComponentHolder.conferenceViewModel() }

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		val code = requireNotNull(requireArguments().getString(CODE))
		val title = requireArguments().getString(TITLE).orEmpty()
		val photoId = requireArguments().getString(PHOTO).orEmpty()
		val intent = if (title.isEmpty() && photoId.isEmpty()) {
			ConferenceIntent.JoinMeeting(code)
		} else {
			ConferenceIntent.OpenMeeting(title = title, code = code, photoId = photoId)
		}
		viewModel.applyIntent(intent)
	}

	override fun onCreateView(
		inflater: LayoutInflater,
		container: ViewGroup?,
		savedInstanceState: Bundle?,
	): View = ComposeView(requireContext()).apply {
		setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
		setContent {
			MeridianTheme {
				val state by viewModel.state.collectAsStateWithLifecycle()
				ConferenceScreen(
					state = state,
					event = viewModel.event,
					onIntent = viewModel::applyIntent,
					onFinished = {
						val conference = viewModel.state.value as? ConferenceState.Content
						if (conference != null) {
							val endedAt = System.currentTimeMillis()
							val duration = (SystemClock.elapsedRealtime() - conference.media.connectedAt).coerceAtLeast(0)
							CallsComponentHolder.callsViewModel().applyIntent(
								CallsIntent.AddFinished(
									FinishedConference(
										code = conference.code,
										title = conference.title,
										participants = conference.media.participants.size + 1,
										startedAt = endedAt - duration,
										endedAt = endedAt,
										photoId = conference.photoId,
										faces = listOfNotNull(conference.profile?.photoId?.ifBlank { null }) +
											conference.media.participants.mapNotNull { participant ->
												conference.participantProfiles[participant.userId]?.photoId?.ifBlank { null }
											},
									),
								),
							)
						}
					},
				)
			}
		}
	}

	override fun navigateBack() {
		viewModel.applyIntent(ConferenceIntent.Minimize)
	}
}

class ConferencePreviewFragment : Fragment() {

	override fun onCreateView(
		inflater: LayoutInflater,
		container: ViewGroup?,
		savedInstanceState: Bundle?,
	): View = ComposeView(requireContext()).apply {
		setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
		setContent {
			val session by ChatSessionHolder.session.collectAsStateWithLifecycle()
			key(session) {
				if (session != null) {
					val viewModel = ConferenceComponentHolder.conferenceViewModel()
					val state by viewModel.state.collectAsStateWithLifecycle()
					val content = state as? ConferenceState.Content
					if (content != null && content.minimized) {
						MeridianTheme {
							ConferencePreview(
								state = content,
								onOpen = { viewModel.applyIntent(ConferenceIntent.Restore) },
							)
						}
					}
				}
			}
		}
	}
}
