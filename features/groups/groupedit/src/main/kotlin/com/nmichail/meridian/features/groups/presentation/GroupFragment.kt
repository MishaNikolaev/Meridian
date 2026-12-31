package com.nmichail.meridian.features.groups.presentation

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
import com.nmichail.meridian.features.groups.di.GroupComponentHolder
import com.nmichail.meridian.features.groups.presentation.compose.GroupScreen
import kotlinx.coroutines.launch

fun getGroupScreen(): FullScreen = FullScreen(
	key = GroupFragment::class.java.name,
	fragmentClass = GroupFragment::class.java,
)

fun getGroupEditScreen(
	chatId: String,
	title: String,
	description: String,
): FullScreen = object : FullScreen(
	key = GroupFragment.GROUP_EDIT,
	fragmentClass = GroupFragment::class.java,
) {
	override fun createFragment(factory: FragmentFactory): Fragment = GroupFragment().apply {
		arguments = Bundle().apply {
			putBoolean("editing", true)

			putString("chatId", chatId)

			putString("title", title)

			putString("description", description)
		}
	}
}

class GroupFragment : FullScreenFragment() {
	companion object {
		internal const val GROUP_EDIT = "group-edit"
	}

	private val viewModel: GroupViewModel by viewModels {
		GroupComponentHolder.get().viewModelFactory()
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
		val arguments = arguments

		if (arguments?.getBoolean("editing") == true) {
			viewModel.accept(
				GroupStore.Intent.Open(
					chatId = arguments.getString("chatId").orEmpty(),
					title = arguments.getString("title").orEmpty(),
					description = arguments.getString("description").orEmpty(),
				),
			)
		} else {
			viewModel.accept(GroupStore.Intent.Load)
		}

		return ComposeView(requireContext()).apply {
			setContent {
				Screen {
					GroupScreen(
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
					is GroupStore.Label.Saved                  -> parentFragmentManager.setFragmentResult(
						GROUP_EDIT,
						Bundle().apply {
							putString("title", label.title)

							putString("description", label.description)
						},
					)

					is GroupStore.Label.NavigateBack,
					is GroupStore.Label.NavigateToConversation,
					-> Unit
				}
			}
		}
	}

	override fun navigateBack() {
		viewModel.accept(GroupStore.Intent.NavigateBack)
	}
}