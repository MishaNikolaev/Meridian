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
import com.nmichail.meridian.features.bots.presentation.compose.BotChatScreen

fun getBotChatScreen(botId: String, messageId: String): FullScreen = object : FullScreen(
	key = listOf("bot", botId, "chat", messageId).joinToString("-"),
	fragmentClass = BotChatFragment::class.java,
) {
	override fun createFragment(factory: FragmentFactory): Fragment = BotChatFragment().apply {
		arguments = Bundle().apply {
			putString("botId", botId)
			putString("messageId", messageId)
		}
	}
}

class BotChatFragment : FullScreenFragment() {

	private val viewModel: BotChatViewModel by viewModels {
		BotsComponentHolder.get().viewModelFactory()
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
		val botId = arguments?.getString("botId").orEmpty()
		val messageId = arguments?.getString("messageId").orEmpty()
		return ComposeView(requireContext()).apply {
			setContent {
				Screen {
					BotChatScreen(
						state = viewModel.state,
						event = viewModel.event,
						botId = botId,
						messageId = messageId,
						onIntent = viewModel::applyIntent,
					)
				}
			}
		}
	}

	override fun navigateBack() {
		viewModel.applyIntent(BotChatIntent.Back)
	}
}