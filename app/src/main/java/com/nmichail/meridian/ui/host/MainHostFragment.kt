package com.nmichail.meridian.ui.host

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.viewModels
import com.nmichail.meridian.MeridianApplication
import com.nmichail.meridian.component.ui.bar.model.MUiBottomDestination
import com.nmichail.meridian.component.ui.theme.MeridianTheme
import com.nmichail.meridian.core.navigation.screen.FullScreenFragment
import com.nmichail.meridian.core.navigation.screen.MainHostScreen
import com.nmichail.meridian.core.navigation.screen.Screen
import com.nmichail.meridian.features.calls.catalog.di.CallsComponentHolder
import com.nmichail.meridian.features.calls.catalog.presentation.CallsViewModel
import com.nmichail.meridian.features.calls.catalog.presentation.compose.list.CallsScreen
import com.nmichail.meridian.features.chat.di.ChatComponentHolder
import com.nmichail.meridian.features.chat.presentation.ChatViewModel
import com.nmichail.meridian.features.chat.presentation.compose.ChatScreen
import com.nmichail.meridian.features.contacts.di.ContactsComponentHolder
import com.nmichail.meridian.features.contacts.presentation.ContactsViewModel
import com.nmichail.meridian.features.contacts.presentation.compose.ContactsScreen
import com.nmichail.meridian.features.profile.di.ProfileComponentHolder
import com.nmichail.meridian.features.profile.presentation.ProfileViewModel
import com.nmichail.meridian.features.profile.presentation.compose.ProfileScreen
import com.nmichail.meridian.features.mainhost.presentation.MainHostRouter
import com.nmichail.meridian.navigation.router.host.MainHostRouterHolder

fun getMainHostScreen(targetScreen: Screen = Screen.SCREEN_HOME): MainHostScreen = MainHostScreen(
	key = MainHostFragment::class.java.name,
	fragmentClass = MainHostFragment::class.java,
	createFragment = { MainHostFragment.newInstance(targetScreen) },
)

class MainHostFragment : FullScreenFragment() {

	companion object {

		private const val TAB = "tab"
		private const val TARGET_SCREEN = "TARGET_SCREEN"

		fun newInstance(targetScreen: Screen): MainHostFragment =
			MainHostFragment().apply {
				arguments = Bundle().apply {
					putInt(TARGET_SCREEN, targetScreen.ordinal)
				}
			}
	}

	private lateinit var router: MainHostRouter

	private val networkConfig
		get() = (requireActivity().application as MeridianApplication).networkConfig

	private val selected = mutableStateOf(MUiBottomDestination.HOME)

	private val viewModel: ProfileViewModel by viewModels {
		ProfileComponentHolder.get().viewModelFactory()
	}

	private val chatViewModel: ChatViewModel by viewModels {
		ChatComponentHolder.get().viewModelFactory()
	}

	private val callsViewModel: CallsViewModel by lazy {
		CallsComponentHolder.callsViewModel()
	}

	private val contactsViewModel: ContactsViewModel by viewModels {
		ContactsComponentHolder.get().viewModelFactory()
	}

	override fun onAttach(context: Context) {
		super.onAttach(context)
		router = MainHostRouterHolder.get()
		MainHostRouterHolder.setHomeListener {
			selected.value = MUiBottomDestination.HOME
		}
	}

	override fun onDetach() {
		MainHostRouterHolder.setHomeListener(null)

		super.onDetach()
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		val restored = savedInstanceState?.getString(TAB)
		if (restored != null) {
			selected.value = MUiBottomDestination.valueOf(restored)
			return
		}

		selected.value = when (targetScreen()) {
			Screen.SCREEN_CONTACTS -> MUiBottomDestination.CONTACTS
			Screen.SCREEN_CALLS    -> MUiBottomDestination.CALLS
			Screen.SCREEN_PROFILE  -> MUiBottomDestination.PROFILE
			else                   -> MUiBottomDestination.HOME
		}
	}

	override fun onSaveInstanceState(outState: Bundle) {
		outState.putString(TAB, selected.value.name)
		super.onSaveInstanceState(outState)
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
		ComposeView(requireContext()).apply {
			setContent {
				MeridianTheme {
					val callsState by callsViewModel.state.collectAsState()
					MainHostScreen(
						selected = selected.value,
						onSelect = { selected.value = it },
						home = {
							ChatScreen(
								state = chatViewModel.state,
								onIntent = chatViewModel::applyIntent,
								event = chatViewModel.event,
							)
						},
						contacts = {
							ContactsScreen(
								state = contactsViewModel.state,
								event = contactsViewModel.event,
								onIntent = contactsViewModel::applyIntent,
							)
						},
						calls = {
							CallsScreen(
								state = callsState,
								onIntent = callsViewModel::applyIntent,
							)
						},
						profile = {
							ProfileScreen(
								state = viewModel.state,
								onIntent = viewModel::applyIntent,
								devEnabled = networkConfig.canSelectMode,
								networkModeName = when {
									!networkConfig.canSelectMode -> null
									networkConfig.mock           -> "Mock"
									else                         -> networkConfig.endpoint.name
								},
							)
						},
					)
				}
			}
		}

	private fun targetScreen(): Screen {
		val screenId = arguments?.getInt(TARGET_SCREEN, Screen.SCREEN_HOME.ordinal) ?: Screen.SCREEN_HOME.ordinal
		return Screen.entries[screenId]
	}

	override fun navigateBack() {
		if (selected.value == MUiBottomDestination.HOME) {
			router.navigateBack()
		} else {
			selected.value = MUiBottomDestination.HOME
		}
	}
}