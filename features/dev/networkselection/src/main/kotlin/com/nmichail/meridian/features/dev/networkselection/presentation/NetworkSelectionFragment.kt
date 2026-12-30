package com.nmichail.meridian.features.dev.networkselection.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.viewModels
import com.nmichail.meridian.component.ui.compose.Screen
import com.nmichail.meridian.core.navigation.screen.FullScreen
import com.nmichail.meridian.core.navigation.screen.FullScreenFragment
import com.nmichail.meridian.features.dev.networkselection.di.NetworkSelectionComponentHolder
import com.nmichail.meridian.features.dev.networkselection.presentation.compose.NetworkSelectionScreen

fun getNetworkSelectionScreen(): FullScreen = FullScreen(
	key = NetworkSelectionFragment::class.java.name,
	fragmentClass = NetworkSelectionFragment::class.java,
)

class NetworkSelectionFragment : FullScreenFragment() {

	private val viewModel: NetworkSelectionViewModel by viewModels {
		NetworkSelectionComponentHolder.get().viewModelFactory()
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
		ComposeView(requireContext()).apply {
			setContent {
				Screen {
					NetworkSelectionScreen(
						state = viewModel.state,
						onIntent = viewModel::applyIntent,
					)
				}
			}
		}

	override fun navigateBack() {
		viewModel.applyIntent(NetworkSelectionIntent.NavigateBack)
	}
}