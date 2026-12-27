package com.nmichail.meridian.features.calls.conference.presentation.compose.conference

import android.content.Context
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceVideo
import io.livekit.android.renderer.TextureViewRenderer
import livekit.org.webrtc.RendererCommon

internal fun ConferenceVideo.attach(context: Context): TextureViewRenderer =
	TextureViewRenderer(context).also { renderer ->
		session.initVideoRenderer(renderer)
		renderer.setMirror(mirror)
		renderer.setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FILL)
		track.addRenderer(renderer)
	}

internal fun ConferenceVideo.detach(renderer: TextureViewRenderer) {
	track.removeRenderer(renderer)
	renderer.release()
}