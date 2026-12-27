package com.nmichail.meridian.shared.chat.data.repository

import com.nmichail.meridian.shared.chat.data.cipher.ChatCipher
import com.nmichail.meridian.shared.chat.domain.repository.ChatSecret
import javax.inject.Inject

class ChatSecretImpl @Inject constructor() : ChatSecret {

	override fun encrypt(chatId: String, value: String): String = ChatCipher.encrypt(chatId, value)

	override fun decrypt(chatId: String, value: String): String = ChatCipher.decrypt(chatId, value)
}
