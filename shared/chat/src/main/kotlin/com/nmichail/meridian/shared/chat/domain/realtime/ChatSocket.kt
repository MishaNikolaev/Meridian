package com.nmichail.meridian.shared.chat.domain.realtime

interface ChatSocket {
	suspend fun listenIncoming(token: String, onMessage: suspend (String) -> Unit)
}
