package com.nmichail.meridian.core.navigation.screen

import android.os.Bundle
import androidx.activity.addCallback
import com.nmichail.meridian.core.presentation.ui.base.BaseFragment

abstract class FullScreenFragment : BaseFragment() {

	abstract fun navigateBack()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		requireActivity().onBackPressedDispatcher.addCallback(this) {
			navigateBack()
		}
	}
}
