package com.nmichail.meridian.ui.call

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.viewModels
import com.nmichail.meridian.features.calls.catalog.di.CallsComponentHolder
import com.nmichail.meridian.features.calls.catalog.presentation.CallsIntent
import com.nmichail.meridian.features.calls.catalog.presentation.CallsState
import com.nmichail.meridian.features.calls.catalog.presentation.CallsViewModel
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentFactory
import com.nmichail.meridian.component.ui.compose.Screen
import com.nmichail.meridian.core.navigation.screen.FullScreen
import com.nmichail.meridian.core.navigation.screen.FullScreenFragment
import com.nmichail.meridian.features.calls.catalog.presentation.compose.conference.ConferenceRoom

fun getConferenceScreen(code: String, onBack: () -> Unit): FullScreen = object : FullScreen(
	key = "conference-$code",
	fragmentClass = ConferenceFragment::class.java,
) {
	override fun createFragment(factory: FragmentFactory): Fragment = ConferenceFragment().apply {
		arguments = Bundle().apply {
			putString("code", code)
		}
		back = onBack
	}
}

class ConferenceFragment : FullScreenFragment() {
	var back: (() -> Unit)? = null

	private val viewModel: CallsViewModel by viewModels {
		CallsComponentHolder.get().viewModelFactory()
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		if (viewModel.state.value == CallsState.Initial) {
			viewModel.applyIntent(CallsIntent.OpenMeeting(title = requireArguments().getString("code").orEmpty()))
		}
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
		ComposeView(requireContext()).apply {
			setContent {
				Screen {
					val state by viewModel.state.collectAsState()
					val content = state as? CallsState.Content
					if (content != null) {
						ConferenceRoom(
							title = content.title,
							profilePhoto = content.profilePhoto,
							onClose = ::navigateBack,
						)
					}
				}
			}
		}

	override fun navigateBack() {
		back?.invoke()
	}
}
