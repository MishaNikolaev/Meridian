package com.nmichail.meridian.features.authorization.splash.presentation

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import com.nmichail.meridian.component.ui.theme.MeridianTheme
import com.nmichail.meridian.core.navigation.screen.FullScreen
import com.nmichail.meridian.core.navigation.screen.FullScreenFragment
import com.nmichail.meridian.core.navigation.screen.Screen
import com.nmichail.meridian.features.authorization.splash.di.SplashComponentHolder
import com.nmichail.meridian.features.authorization.splash.presentation.compose.SplashScreen

fun getSplashScreen(targetScreen: Screen?): FullScreen = FullScreen(
	key = SplashFragment::class.java.name,
	fragmentClass = SplashFragment::class.java,
	createFragment = { SplashFragment.newInstance(targetScreen) },
)

class SplashFragment : FullScreenFragment() {

	companion object {

		private const val TARGET_SCREEN = "TARGET_SCREEN"

		fun newInstance(targetScreen: Screen?): SplashFragment =
			SplashFragment().apply {
				arguments = Bundle().apply {
					if (targetScreen != null) {
						putInt(TARGET_SCREEN, targetScreen.ordinal)
					}
				}
			}
	}

	private val viewModel: SplashViewModel by viewModel()

	private val targetScreen: Screen?
		get() {
			val screenId = arguments?.getInt(TARGET_SCREEN, -1) ?: -1
			return if (screenId != -1) {
				Screen.entries[screenId]
			} else {
				null
			}
		}

	override fun onAttach(context: Context) {
		super.onAttach(context)
		SplashComponentHolder.get().inject(this)
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
		viewModel.accept(
			SplashStore.Intent.LoadInitialData(
				targetScreen = targetScreen,
			),
		)

		return ComposeView(requireContext()).apply {
			setContent {
				MeridianTheme {
					SplashScreen()
				}
			}
		}
	}

	override fun navigateBack() = Unit
}
