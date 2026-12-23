package com.nmichail.meridian.features.chat.presentation.compose.preview

import com.nmichail.meridian.features.chat.presentation.ChatSection
import com.nmichail.meridian.features.chat.presentation.ChatState
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatDiscussion
import com.nmichail.meridian.shared.chat.domain.entity.ChatType

internal val previewCorporateChats = listOf(
	Chat(
		id = "1",
		type = ChatType.DIRECT,
		title = "Новикова Анна",
		preview = "Макеты уже обновила",
		fileId = "",
		fileName = "",
		fileType = "",
		sentAt = "2026-10-27T03:00:00Z",
		unread = 2,
		corporate = true,
		mentioned = false,
		personId = null,
		discussionRoot = null,
		discussionText = null,
		discussionComment = null,
		discussionSentAt = null,
		photoId = "",
	),
	Chat(
		id = "2",
		type = ChatType.GROUP,
		title = "Мобильная разработка",
		preview = "Созвон в 15:00",
		fileId = "",
		fileName = "",
		fileType = "",
		sentAt = "2026-10-26T03:00:00Z",
		unread = 0,
		corporate = true,
		mentioned = false,
		personId = null,
		discussionRoot = null,
		discussionText = null,
		discussionComment = null,
		discussionSentAt = null,
		photoId = "",
	),
)

internal val previewExternalChats = listOf(
	Chat(
		id = "3",
		type = ChatType.DIRECT,
		title = "Иванов Кирилл",
		preview = "Глянь последний фрейм",
		fileId = "",
		fileName = "",
		fileType = "",
		sentAt = "2026-10-27T01:00:00Z",
		unread = 1,
		corporate = false,
		mentioned = false,
		personId = null,
		discussionRoot = null,
		discussionText = null,
		discussionComment = null,
		discussionSentAt = null,
		photoId = "",
	),
)

internal val previewChats = previewCorporateChats + previewExternalChats

internal val previewDiscussions = listOf(
	ChatDiscussion(
		chatId = "2",
		messageId = "root",
		title = "Мобильная разработка",
		text = "Макеты экрана оплаты уже обновил?",
		comment = "Анна: Да, залила",
		sentAt = "2026-10-27T03:00:00Z",
		corporate = true,
		type = ChatType.GROUP,
		personId = null,
		photoId = "",
	),
)

internal val previewContent = ChatState.Content(
	corporate = true,
	section = ChatSection.ALL,
	corporateChats = previewCorporateChats,
	externalTabChats = previewExternalChats,
	corporateDiscussions = previewDiscussions,
	externalTabDiscussions = emptyList(),
	createOpen = false,
	forwarding = false,
	unreadNotifications = 0,
	reviewPreview = "",
	reviewSentAt = "",
	reviewUnread = 0,
	jiraPreview = "",
	jiraSentAt = "",
	jiraUnread = 0,
)

internal val previewEmptyContent = ChatState.Content(
	corporate = true,
	section = ChatSection.ALL,
	corporateChats = emptyList(),
	externalTabChats = emptyList(),
	corporateDiscussions = emptyList(),
	externalTabDiscussions = emptyList(),
	createOpen = false,
	forwarding = false,
	unreadNotifications = 0,
	reviewPreview = "",
	reviewSentAt = "",
	reviewUnread = 0,
	jiraPreview = "",
	jiraSentAt = "",
	jiraUnread = 0,
)

internal val previewDiscussionsContent = ChatState.Content(
	corporate = true,
	section = ChatSection.DISCUSSIONS,
	corporateChats = previewCorporateChats,
	externalTabChats = previewExternalChats,
	corporateDiscussions = previewDiscussions,
	externalTabDiscussions = emptyList(),
	createOpen = false,
	forwarding = false,
	unreadNotifications = 0,
	reviewPreview = "",
	reviewSentAt = "",
	reviewUnread = 0,
	jiraPreview = "",
	jiraSentAt = "",
	jiraUnread = 0,
)

internal val previewExternalContent = ChatState.Content(
	corporate = false,
	section = ChatSection.ALL,
	corporateChats = previewCorporateChats,
	externalTabChats = previewExternalChats,
	corporateDiscussions = previewDiscussions,
	externalTabDiscussions = emptyList(),
	createOpen = false,
	forwarding = false,
	unreadNotifications = 0,
	reviewPreview = "",
	reviewSentAt = "",
	reviewUnread = 0,
	jiraPreview = "",
	jiraSentAt = "",
	jiraUnread = 0,
)

internal val previewCreateContent = ChatState.Content(
	corporate = true,
	section = ChatSection.ALL,
	corporateChats = previewCorporateChats,
	externalTabChats = previewExternalChats,
	corporateDiscussions = previewDiscussions,
	externalTabDiscussions = emptyList(),
	createOpen = true,
	forwarding = false,
	unreadNotifications = 0,
	reviewPreview = "",
	reviewSentAt = "",
	reviewUnread = 0,
	jiraPreview = "",
	jiraSentAt = "",
	jiraUnread = 0,
)
