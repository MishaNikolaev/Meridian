package com.nmichail.meridian.features.calls.conference.presentation.compose.media

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

internal val LocalCallCapture = staticCompositionLocalOf<CallCapture?> { null }

@Composable
internal fun WithCallCamera(content: @Composable () -> Unit) {
	val context = LocalContext.current
	var allowed by remember { mutableStateOf(false) }
	val launcher = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.RequestMultiplePermissions(),
	) { answer ->
		allowed = answer[Manifest.permission.CAMERA] == true &&
			answer[Manifest.permission.RECORD_AUDIO] == true
	}
	LaunchedEffect(Unit) {
		launcher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
	}

	val capture = remember(allowed) {
		if (allowed) CallCapture(context.applicationContext) else null
	}

	DisposableEffect(capture) {
		onDispose { capture?.stop() }
	}
	CompositionLocalProvider(LocalCallCapture provides capture, content = content)
}