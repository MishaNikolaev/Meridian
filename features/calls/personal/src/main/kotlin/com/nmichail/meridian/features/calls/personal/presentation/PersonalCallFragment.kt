package com.nmichail.meridian.features.calls.personal.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentFactory
import androidx.fragment.app.viewModels
import com.nmichail.meridian.component.ui.compose.Screen
import com.nmichail.meridian.core.navigation.screen.FullScreen
import com.nmichail.meridian.core.navigation.screen.FullScreenFragment
import com.nmichail.meridian.features.calls.personal.di.PersonalComponentHolder
import com.nmichail.meridian.features.calls.personal.presentation.compose.call.PersonalCallContent
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.shared.calls.domain.entity.RingStage

fun getCallScreen(
	chatId: String,
	title: String,
	personId: String,
	incoming: Boolean,
	callId: String,
	video: Boolean,
	accepted: Boolean = false,
): FullScreen = object : FullScreen(
	key = "call-$chatId-$incoming-$video",
	fragmentClass = PersonalCallFragment::class.java,
) {
	override fun createFragment(factory: FragmentFactory): Fragment = PersonalCallFragment().apply {
		arguments = Bundle().apply {
			putString("chatId", chatId)
			putString("title", title)
			putString("personId", personId)
			putBoolean("incoming", incoming)
			putString("callId", callId)
			putBoolean("video", video)
			putBoolean("accepted", accepted)
		}
	}
}

class PersonalCallFragment : FullScreenFragment() {

	private val viewModel: PersonalCallViewModel by viewModels {
		PersonalComponentHolder.get().viewModelFactory()
	}

	override fun onCreateView(
		inflater: LayoutInflater,
		container: ViewGroup?,
		savedInstanceState: Bundle?,
	): View = ComposeView(requireContext()).apply {
		setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
		setContent {
			val args = requireArguments()
			Screen {
				PersonalCallContent(
					state = viewModel.state,
					open = PersonalCallIntent.Open(
						chatId = args.getString("chatId").orEmpty(),
						callId = args.getString("callId").orEmpty(),
						incoming = args.getBoolean("incoming"),
						video = args.getBoolean("video"),
						accepted = args.getBoolean("accepted"),
					),
					title = args.getString("title").orEmpty(),
					personId = args.getString("personId").orEmpty(),
					onIntent = viewModel::applyIntent,
					onClose = { viewModel.applyIntent(PersonalCallIntent.NavigateBack) },
				)
			}
		}
	}

	override fun navigateBack() {
		when (val current = viewModel.state.value) {
			is PersonalCallState.Content -> if (current.stage == RingStage.ENDED) {
				viewModel.applyIntent(PersonalCallIntent.NavigateBack)
			} else {
				viewModel.applyIntent(
					PersonalCallIntent.Phase(
						phase = if (current.stage == RingStage.INCOMING) {
							CallPhase.DECLINED
						} else {
							CallPhase.ENDED
						},
					),
				)
			}
			else -> viewModel.applyIntent(PersonalCallIntent.NavigateBack)
		}
	}
}