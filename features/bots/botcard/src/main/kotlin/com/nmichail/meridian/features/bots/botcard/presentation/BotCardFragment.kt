package com.nmichail.meridian.features.bots.botcard.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentFactory
import androidx.fragment.app.viewModels
import com.nmichail.meridian.component.ui.compose.Screen
import com.nmichail.meridian.core.navigation.screen.FullScreen
import com.nmichail.meridian.core.navigation.screen.FullScreenFragment
import com.nmichail.meridian.features.bots.botcard.di.BotCardComponentHolder
import com.nmichail.meridian.features.bots.botcard.presentation.compose.BotCardScreen

fun getBotCardScreen(botId: String): FullScreen = object : FullScreen(
	key = "bot-$botId-card",
	fragmentClass = BotCardFragment::class.java,
) {
	override fun createFragment(factory: FragmentFactory): Fragment = BotCardFragment().apply {
		arguments = Bundle().apply {
			putString("botId", botId)
		}
	}
}

class BotCardFragment : FullScreenFragment() {

	private val viewModel: BotCardViewModel by viewModels {
		BotCardComponentHolder.get().viewModelFactory()
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
		viewModel.accept(
			BotCardStore.Intent.Load(
				botId = arguments?.getString("botId").orEmpty(),
			),
		)

		return ComposeView(requireContext()).apply {
			setContent {
				Screen {
					BotCardScreen(
						state = viewModel.state,
						onIntent = viewModel::accept,
					)
				}
			}
		}
	}

	override fun navigateBack() {
		viewModel.accept(BotCardStore.Intent.Back)
	}
}
