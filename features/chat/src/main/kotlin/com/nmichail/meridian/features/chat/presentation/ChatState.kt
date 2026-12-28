package com.nmichail.meridian.features.chat.presentation

import com.nmichail.meridian.shared.chat.domain.entity.CatalogChannel
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatDiscussion

enum class ChatSection {
	ALL,
	CATALOG,
	BOTS,
	DISCUSSIONS,
}

sealed interface ChatState {

	data object Initial : ChatState

	data object Loading : ChatState

	data class Content(
		val corporate: Boolean,
		val section: ChatSection,
		val corporateChats: List<Chat>,
		val externalTabChats: List<Chat>,
		val corporateDiscussions: List<ChatDiscussion>,
		val externalTabDiscussions: List<ChatDiscussion>,
		val createOpen: Boolean,
		val forwarding: Boolean,
		val unreadNotifications: Int,
		val reviewPreview: String,
		val reviewSentAt: String,
		val reviewUnread: Int,
		val jiraPreview: String,
		val jiraSentAt: String,
		val jiraUnread: Int,
		val vacationPreview: String,
		val vacationSentAt: String,
		val vacationUnread: Int,
		val conferencePreview: String,
		val conferenceSentAt: String,
		val conferenceUnread: Int,
		val recordingsPreview: String,
		val recordingsSentAt: String,
		val recordingsUnread: Int,
		val catalog: List<CatalogChannel>,
	) : ChatState

	data object Error : ChatState
}