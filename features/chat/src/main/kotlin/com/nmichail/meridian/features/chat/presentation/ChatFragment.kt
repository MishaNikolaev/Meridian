package com.nmichail.meridian.features.chat.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.ComposeView
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.nmichail.meridian.component.ui.compose.Screen
import com.nmichail.meridian.core.navigation.screen.FullScreen
import com.nmichail.meridian.core.navigation.screen.FullScreenFragment
import com.nmichail.meridian.features.chat.di.ChatComponentHolder
import com.nmichail.meridian.features.chat.presentation.compose.ChatScreen

fun getChatScreen(): FullScreen = FullScreen(
	key = ChatFragment::class.java.name,
	fragmentClass = ChatFragment::class.java,
)

class ChatFragment : FullScreenFragment() {
	private val viewModel: ChatViewModel by viewModels {
		ChatComponentHolder.get().viewModelFactory()
	}

	private val notificationsPermission = registerForActivityResult(
		ActivityResultContracts.RequestPermission(),
	) { }

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		requestNotificationsPermission()
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
		ComposeView(requireContext()).apply {
			setContent {
				Screen {
					ChatScreen(
						state = viewModel.state,
						onIntent = viewModel::applyIntent,
						event = viewModel.event,
					)
				}
			}
		}

	override fun navigateBack() {
		viewModel.applyIntent(ChatIntent.NavigateBack)
	}

	private fun requestNotificationsPermission() {
		if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
			return
		}

		val granted = ContextCompat.checkSelfPermission(
			requireContext(),
			Manifest.permission.POST_NOTIFICATIONS,
		) == PackageManager.PERMISSION_GRANTED

		if (!granted) {
			notificationsPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
		}
	}
}