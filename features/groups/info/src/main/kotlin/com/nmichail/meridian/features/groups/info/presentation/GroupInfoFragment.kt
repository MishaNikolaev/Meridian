package com.nmichail.meridian.features.groups.info.presentation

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
import com.nmichail.meridian.component.playback.MediaPlayback
import com.nmichail.meridian.component.ui.compose.Screen
import com.nmichail.meridian.core.navigation.screen.FullScreen
import com.nmichail.meridian.core.navigation.screen.FullScreenFragment
import com.nmichail.meridian.features.groups.info.di.GroupInfoComponentHolder
import com.nmichail.meridian.features.groups.info.presentation.file.openSaved
import com.nmichail.meridian.features.groups.info.presentation.compose.GroupInfoScreen
import kotlinx.coroutines.launch

fun getGroupInfoScreen(
	chatId: String,
	title: String,
	members: List<String>,
	corporate: Boolean,
): FullScreen = object : FullScreen(
	key = "group-info-$chatId",
	fragmentClass = GroupInfoFragment::class.java,
) {
	override fun createFragment(factory: FragmentFactory): Fragment = GroupInfoFragment().apply {
		arguments = Bundle().apply {
			putString("chatId", chatId)
			putString("title", title)
			putStringArray("members", members.toTypedArray())
			putBoolean("corporate", corporate)
		}
	}
}

class GroupInfoFragment : FullScreenFragment() {

	private companion object {

		const val GROUP_EDIT = "group-edit"
	}

	private val viewModel: GroupInfoViewModel by viewModels {
		GroupInfoComponentHolder.get().viewModelFactory()
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		parentFragmentManager.setFragmentResultListener(GROUP_EDIT, this) { _, bundle ->
			viewModel.accept(
				GroupInfoStore.Intent.Apply(
					title = bundle.getString("title").orEmpty(),
					description = bundle.getString("description").orEmpty(),
				),
			)
		}
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
		val arguments = requireArguments()

		viewModel.accept(
			GroupInfoStore.Intent.Load(
				chatId = arguments.getString("chatId").orEmpty(),
				title = arguments.getString("title").orEmpty(),
				members = arguments.getStringArray("members")?.toList().orEmpty(),
				corporate = arguments.getBoolean("corporate"),
			),
		)

		return ComposeView(requireContext()).apply {
			setContent {
				Screen {
					GroupInfoScreen(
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
					is GroupInfoStore.Label.Opened     -> launch {
						requireContext().openSaved(
							name = label.name,
							type = label.type,
							bytes = label.bytes,
						)
					}

					is GroupInfoStore.Label.VoiceReady -> MediaPlayback.play(
						requireContext(),
						label.fileId,
						label.bytes,
						"audio/mp4",
					)

					is GroupInfoStore.Label.NavigateBack,
					is GroupInfoStore.Label.ExitChat,
					is GroupInfoStore.Label.NavigateToEdit,
					is GroupInfoStore.Label.NavigateToPerson,
					is GroupInfoStore.Label.NavigateToMessage,
					is GroupInfoStore.Label.NavigateToCall,
					is GroupInfoStore.Label.NavigateToPlan,
					-> Unit
				}
			}
		}
	}

	override fun navigateBack() {
		viewModel.accept(GroupInfoStore.Intent.Back)
	}
}
