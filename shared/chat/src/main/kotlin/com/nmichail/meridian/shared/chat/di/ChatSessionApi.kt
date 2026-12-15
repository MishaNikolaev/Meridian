package com.nmichail.meridian.shared.chat.di

import com.nmichail.meridian.shared.chat.data.datasource.ChatDataSource
import com.nmichail.meridian.shared.chat.data.datasource.MessageDataSource
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import com.nmichail.meridian.shared.chat.domain.repository.ForwardDraftRepository
import com.nmichail.meridian.shared.chat.domain.repository.ReactionRepository

interface ChatSessionApi {

	fun chatRepository(): ChatRepository

	fun reactionRepository(): ReactionRepository

	fun forwardDraftRepository(): ForwardDraftRepository

	fun messageDataSource(): MessageDataSource

	fun chatDataSource(): ChatDataSource
}