package com.nmichail.meridian.features.groups.plan.presentation

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentFactory
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.nmichail.meridian.component.ui.compose.Screen
import com.nmichail.meridian.core.navigation.screen.FullScreen
import com.nmichail.meridian.core.navigation.screen.FullScreenFragment
import com.nmichail.meridian.features.groups.plan.di.PlanComponentHolder
import com.nmichail.meridian.features.groups.plan.presentation.compose.PlanScreen
import kotlinx.coroutines.launch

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
		PlanComponentHolder.get().viewModelFactory()
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
		val arguments = requireArguments()

		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = arguments.getString("chatId").orEmpty(),
				groupTitle = arguments.getString("title").orEmpty(),
				corporate = arguments.getBoolean("corporate"),
			),
		)

		return ComposeView(requireContext()).apply {
			setContent {
				Screen {
					PlanScreen(
						state = viewModel.state,
						onIntent = viewModel::accept,
					)
				}
			}
		}
	}

	override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
		super.onViewCreated(view, savedInstanceState)

		viewLifecycleOwner.lifecycleScope.launch {
			viewModel.store.labels.collect { label ->
				when (label) {
					is PlanStore.Label.OpenUrl                -> try {
						requireContext().startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(label.url)))
					} catch (_: ActivityNotFoundException) {
					}

					is PlanStore.Label.NavigateBack,
					is PlanStore.Label.NavigateToConversation,
					-> Unit
				}
			}
		}
	}

	override fun navigateBack() {
		viewModel.accept(PlanStore.Intent.Back)
	}
}