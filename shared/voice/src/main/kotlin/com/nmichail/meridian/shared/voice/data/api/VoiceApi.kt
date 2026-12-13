package com.nmichail.meridian.shared.voice.data.api

import com.nmichail.meridian.shared.voice.data.dto.VoiceTranscript
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Path

interface VoiceApi {
	@GET("api/gateway/media/{id}/transcript")
	suspend fun transcriptVoice(@Path("id") id: String): VoiceTranscript
}
