package com.nmichail.meridian.features.groups.info.presentation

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
import com.nmichail.meridian.features.groups.info.di.GroupInfoComponentHolder
import com.nmichail.meridian.features.groups.info.presentation.compose.PlanScreen

fun getPlanScreen(
	chatId: String,
	title: String,
	corporate: Boolean,
): FullScreen = object : FullScreen(
	key = "group-plan-$chatId",
	fragmentClass = PlanFragment::class.java,
) {
	override fun createFragment(factory: FragmentFactory): Fragment = PlanFragment().apply {
		arguments = Bundle().apply {
			putString("chatId", chatId)
			putString("title", title)
			putBoolean("corporate", corporate)
		}
	}
}

class PlanFragment : FullScreenFragment() {

	private val viewModel: PlanViewModel by viewModels {
		GroupInfoComponentHolder.get().viewModelFactory()
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
		ComposeView(requireContext()).apply {
			setContent {
				Screen {
					val arguments = requireArguments()
					PlanScreen(
						chatId = arguments.getString("chatId").orEmpty(),
						title = arguments.getString("title").orEmpty(),
						corporate = arguments.getBoolean("corporate"),
						state = viewModel.state,
						event = viewModel.event,
						onIntent = viewModel::applyIntent,
					)
				}
			}
		}

	override fun navigateBack() {
		viewModel.applyIntent(PlanIntent.Back)
	}
}