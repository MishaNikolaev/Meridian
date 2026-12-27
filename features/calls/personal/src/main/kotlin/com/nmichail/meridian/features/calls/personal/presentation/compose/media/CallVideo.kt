package com.nmichail.meridian.features.calls.personal.presentation.compose.media

import android.Manifest
import android.content.pm.PackageManager
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import org.webrtc.SurfaceViewRenderer

@Composable
fun RequestCallPermissions(
	video: Boolean,
	active: Boolean,
	onGranted: () -> Unit,
) {
	val context = LocalContext.current
	val launcher = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.RequestMultiplePermissions(),
	) { answer ->
		val microphone = answer[Manifest.permission.RECORD_AUDIO] == true
		val camera = !video || answer[Manifest.permission.CAMERA] == true
		if (active && microphone && camera) {
			onGranted()
		}
	}

	LaunchedEffect(video, active) {
		if (!active) {
			return@LaunchedEffect
		}

		val permissions = if (video) {
			arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA)
		} else {
			arrayOf(Manifest.permission.RECORD_AUDIO)
		}

		if (permissions.all { permission ->
				ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
			}
		) {
			onGranted()
		} else {
			launcher.launch(permissions)
		}
	}
}

@Composable
fun CallPicture(
	modifier: Modifier,
	onAttach: (SurfaceViewRenderer) -> Unit,
	onDetach: (SurfaceViewRenderer) -> Unit,
) {
	AndroidView(
		modifier = modifier,
		factory = { viewContext ->
			SurfaceViewRenderer(viewContext).apply {
				layoutParams = ViewGroup.LayoutParams(
					ViewGroup.LayoutParams.MATCH_PARENT,
					ViewGroup.LayoutParams.MATCH_PARENT,
				)
				onAttach(this)
			}
		},
		onRelease = onDetach,
	)
}