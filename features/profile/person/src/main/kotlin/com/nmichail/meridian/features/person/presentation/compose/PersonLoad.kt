package com.nmichail.meridian.features.person.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nmichail.meridian.features.person.presentation.PersonStore

@Composable
internal fun PersonLoad(
	userId: String,
	corporate: Boolean,
	onIntent: (PersonStore.Intent) -> Unit,
) {
	val lifecycleOwner = LocalLifecycleOwner.current

	LaunchedEffect(userId) {
		onIntent(
			PersonStore.Intent.Load(
				userId = userId,
				corporate = corporate,
			),
		)
	}

	DisposableEffect(lifecycleOwner, userId) {
		val observer = LifecycleEventObserver { _, event ->
			if (event == Lifecycle.Event.ON_RESUME) {
				onIntent(
					PersonStore.Intent.Load(
						userId = userId,
						corporate = corporate,
					),
				)
			}
		}
		lifecycleOwner.lifecycle.addObserver(observer)
		onDispose {
			lifecycleOwner.lifecycle.removeObserver(observer)
		}
	}
}
