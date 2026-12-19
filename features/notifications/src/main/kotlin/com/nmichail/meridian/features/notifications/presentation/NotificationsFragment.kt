package com.nmichail.meridian.features.notifications.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.viewModels
import com.nmichail.meridian.component.ui.compose.Screen
import com.nmichail.meridian.core.navigation.screen.FullScreen
import com.nmichail.meridian.core.navigation.screen.FullScreenFragment
import com.nmichail.meridian.features.notifications.di.NotificationsComponentHolder
import com.nmichail.meridian.features.notifications.presentation.compose.NotificationsScreen

fun getNotificationsScreen(): FullScreen = FullScreen(
	key = NotificationsFragment::class.java.name,
	fragmentClass = NotificationsFragment::class.java,
)

class NotificationsFragment : FullScreenFragment() {

	private val viewModel: NotificationsViewModel by viewModels {
		NotificationsComponentHolder.get().viewModelFactory()
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
		ComposeView(requireContext()).apply {
			setContent {
				Screen {
					NotificationsScreen(
						state = viewModel.state,
						onIntent = viewModel::applyIntent,
					)
				}
			}
		}

	override fun navigateBack() {
		viewModel.applyIntent(NotificationsIntent.NavigateBack)
	}
}