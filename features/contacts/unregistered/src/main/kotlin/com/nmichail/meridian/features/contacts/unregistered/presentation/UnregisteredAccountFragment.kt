package com.nmichail.meridian.features.contacts.unregistered.presentation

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
import com.nmichail.meridian.features.contacts.unregistered.di.UnregisteredAccountComponentHolder
import com.nmichail.meridian.features.contacts.unregistered.presentation.compose.UnregisteredAccountScreen

fun getUnregisteredAccountScreen(id: String, name: String, phone: String, photo: String): FullScreen = object : FullScreen(
	key = "unregistered-$id",
	fragmentClass = UnregisteredAccountFragment::class.java,
) {
	override fun createFragment(factory: FragmentFactory): Fragment = UnregisteredAccountFragment().apply {
		arguments = Bundle().apply {
			putString("name", name)
			putString("phone", phone)
			putString("photo", photo)
		}
	}
}

class UnregisteredAccountFragment : FullScreenFragment() {

	private val viewModel: UnregisteredAccountViewModel by viewModels {
		UnregisteredAccountComponentHolder.get().viewModelFactory()
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
		ComposeView(requireContext()).apply {
			setContent {
				Screen {
					val arguments = requireArguments()
					UnregisteredAccountScreen(
						name = arguments.getString("name").orEmpty(),
						phone = arguments.getString("phone").orEmpty(),
						photo = arguments.getString("photo").orEmpty(),
						onIntent = viewModel::applyIntent,
					)
				}
			}
		}

	override fun navigateBack() {
		viewModel.applyIntent(UnregisteredAccountIntent.Back)
	}
}