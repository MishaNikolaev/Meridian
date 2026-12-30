package com.nmichail.meridian.core.navigation.screen

import androidx.fragment.app.Fragment

class MainHostScreen(
	key: String,
	fragmentClass: Class<out FullScreenFragment>,
	createFragment: (() -> Fragment)? = null,
) : FullScreen(key, fragmentClass, createFragment)
