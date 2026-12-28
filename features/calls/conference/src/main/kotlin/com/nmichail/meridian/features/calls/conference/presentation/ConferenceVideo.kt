package com.nmichail.meridian.features.calls.conference.presentation

import io.livekit.android.room.Room
import io.livekit.android.room.track.VideoTrack

@ConsistentCopyVisibility
data class ConferenceVideo internal constructor(
	internal val session: Room,
	internal val track: VideoTrack,
	internal val mirror: Boolean,
)
