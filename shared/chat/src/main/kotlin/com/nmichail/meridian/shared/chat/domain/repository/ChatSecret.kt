package com.nmichail.meridian.shared.chat.domain.repository

interface ChatSecret {

	fun encrypt(chatId: String, value: String): String

	fun decrypt(chatId: String, value: String): String
}
