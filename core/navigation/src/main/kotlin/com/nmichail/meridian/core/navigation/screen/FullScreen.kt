package com.nmichail.meridian.core.navigation.screen

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentFactory

open class FullScreen(
	key: String,
	fragmentClass: Class<out FullScreenFragment>,
	private val createFragment: (() -> Fragment)? = null,
) : ScreenWrapper(key, fragmentClass) {

	override fun createFragment(factory: FragmentFactory): Fragment =
		createFragment?.invoke() ?: super.createFragment(factory)
}
