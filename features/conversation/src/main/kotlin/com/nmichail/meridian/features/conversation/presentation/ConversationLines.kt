package com.nmichail.meridian.features.conversation.presentation

import com.nmichail.meridian.features.conversation.presentation.compose.component.days
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.chat.domain.entity.ChatThread
import java.time.Instant

internal fun helloThread(title: String): ChatThread = ChatThread(
	lines = listOf(
		ChatLine(
			id = "hello",
			mine = false,
			text = "",
			sentAt = Instant.now().toString(),
			author = title,
			authorId = "",
			replyAuthor = null,
			replyText = null,
			threadRoot = null,
			deleted = false,
			edited = false,
			service = false,
			fileId = "",
			fileName = "",
			fileType = "",
			poll = null,
			vote = null,
			end = null,
			loudness = emptyList(),
			authorPhoto = "",
			forwardFrom = null,
			forwardPhotoId = "",
		),
	),
	members = 0,
	readUpTo = null,
	reactions = emptyMap(),
	reactionViewers = emptyMap(),
	people = emptyList(),
	selfName = "",
	description = "",
	photoId = "",
	writable = true,
	type = null,
)

internal fun ConversationState.Content.withBotMessage(
	text: String,
	replyAuthor: String,
	replyText: String,
): ConversationState.Content {
	val next = lines + ChatLine(
		id = "${lines.size}",
		mine = true,
		text = text,
		sentAt = Instant.now().toString(),
		author = null,
		authorId = "",
		replyAuthor = replyAuthor.ifEmpty { null },
		replyText = replyText.ifEmpty { null },
		threadRoot = rootId,
		deleted = false,
		edited = false,
		service = false,
		fileId = "",
		fileName = "",
		fileType = "",
		poll = null,
		vote = null,
		end = null,
		loudness = emptyList(),
		authorPhoto = "",
		forwardFrom = null,
		forwardPhotoId = "",
	)

	return copy(
		replyAuthor = "",
		replyName = "",
		replyText = "",
		lines = next,
		days = next.days(),
	)
}

internal fun ConversationState.Content.without(messageIds: Set<String>): ConversationState.Content {
	val next = lines.map { line ->
		if (line.id in messageIds) {
			line.asDeleted()
		} else {
			line
		}
	}

	return copy(
		lines = next,
		days = next.days(),
		pollVotes = pollVotes.filterKeys { messageId -> messageId !in messageIds },
		selectedId = emptySet(),
		menuLineId = null,
		pinnedId = pinnedId.filter { messageId -> messageId !in messageIds },
		reactions = reactions.filterKeys { messageId -> messageId !in messageIds },
		reactionViewers = reactionViewers.filterKeys { messageId -> messageId !in messageIds },
	)
}

internal fun ChatLine.asDeleted(): ChatLine = copy(
	text = "Сообщение удалено",
	deleted = true,
	edited = false,
	replyAuthor = null,
	replyText = null,
	fileId = "",
	fileName = "",
	fileType = "",
	poll = null,
	vote = null,
	end = null,
	loudness = emptyList(),
	forwardFrom = null,
	forwardPhotoId = "",
)