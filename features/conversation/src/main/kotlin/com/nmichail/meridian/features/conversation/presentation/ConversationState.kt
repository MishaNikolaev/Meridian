package com.nmichail.meridian.features.conversation.presentation

import com.nmichail.meridian.features.conversation.presentation.compose.component.DayLine
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.chat.domain.entity.ChatPerson
import com.nmichail.meridian.shared.chat.domain.entity.ChatReaction
import com.nmichail.meridian.shared.chat.domain.entity.ForwardItem

sealed interface ConversationState {
	data object Initial : ConversationState

	data object Loading : ConversationState

	data class Content(
		val title: String,
		val lines: List<ChatLine>,
		val days: Map<String, List<DayLine>>,
		val members: Int,
		val people: List<ChatPerson>,
		val selfName: String,
		val chatId: String,
		val bot: Boolean,
		val draft: String,
		val mentionQuery: String?,
		val mentions: List<ChatPerson>,
		val mentionEveryone: Boolean,
		val editingId: String?,
		val editingText: String,
		val sending: Boolean,
		val menuLineId: String?,
		val pinnedId: List<String>,
		val selectedId: Set<String>,
		val forwardFrom: String,
		val forwardContent: ForwardContent,
		val forwardPhotoId: String,
		val forwardItems: List<ForwardItem>,
		val reactions: Map<String, Set<String>>,
		val reactionViewers: Map<String, List<ChatReaction>>,
		val usedReactions: List<String>,
		val corporate: Boolean,
		val replyAuthor: String,
		val replyName: String,
		val replyText: String,
		val rootId: String?,
		val personId: String,
		val barPhoto: String,
		val files: List<DraftFile>,
		val fileName: String,
		val previews: List<ByteArray>,
		val photo: String,
		val voiceText: Map<String, String>,
		val voiceReading: Set<String>,
	) : ConversationState

	data class Error(
		val message: Int,
	) : ConversationState
}

sealed interface ForwardContent {
	data object None : ForwardContent
	data class Many(val count: Int) : ForwardContent
	data object Photo : ForwardContent
	data object File : ForwardContent
	data class Text(val value: String) : ForwardContent
}