package com.nmichail.meridian.features.bots.presentation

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
import com.nmichail.meridian.features.bots.di.BotsComponentHolder
import com.nmichail.meridian.features.bots.presentation.compose.BotCardScreen

fun getBotCardScreen(): FullScreen = object : FullScreen(
	key = "bot-review-card",
	fragmentClass = BotCardFragment::class.java,
) {
	override fun createFragment(factory: FragmentFactory): Fragment = BotCardFragment()
}

class BotCardFragment : FullScreenFragment() {

	private val viewModel: BotCardViewModel by viewModels {
		BotsComponentHolder.get().viewModelFactory()
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
		ComposeView(requireContext()).apply {
			setContent {
				Screen {
					BotCardScreen(
						state = viewModel.state,
						onIntent = viewModel::applyIntent,
					)
				}
			}
		}

	override fun navigateBack() {
		viewModel.applyIntent(BotCardIntent.Back)
	}
}