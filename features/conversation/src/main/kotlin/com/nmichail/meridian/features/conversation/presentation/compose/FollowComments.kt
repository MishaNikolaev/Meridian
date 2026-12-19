package com.nmichail.meridian.features.conversation.presentation.compose

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nmichail.meridian.features.conversation.presentation.compose.component.DayLine
import com.nmichail.meridian.features.conversation.presentation.compose.message.quoteIndex
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine

internal const val FOCUS_FLASH_MS = 1_500L

@Composable
internal fun FollowMessages(listState: LazyListState, newest: ChatLine?, messageId: String?, index: Int) {
	val focusPending = FocusMessage(listState, messageId, index)
	LaunchedEffect(newest?.id) {
		val firstVisibleItemIndex = listState.firstVisibleItemIndex

		if (!focusPending && (newest?.mine == true || firstVisibleItemIndex <= 1)) {
			listState.animateScrollToItem(0)
		}
	}
}

@Composable
internal fun ScrollToPinned(listState: LazyListState, focusLineId: String?, days: Map<String, List<DayLine>>) {
	LaunchedEffect(focusLineId) {
		val id = focusLineId ?: return@LaunchedEffect
		val index = days.quoteIndex(id)
		if (index >= 0) {
			listState.animateScrollToItem(index)
		}
	}
}

@Composable
internal fun ScrollToPinnedComment(
	listState: LazyListState,
	focusLineId: String?,
	messages: List<ChatLine>,
	root: ChatLine?,
) {
	LaunchedEffect(focusLineId) {
		val id = focusLineId ?: return@LaunchedEffect
		val index = messages.indexOfFirst { line -> line.id == id }
		val offset = if (root != null) 2 else 0
		when {
			index >= 0 -> listState.animateScrollToItem(index + offset)
			root?.id == id -> listState.animateScrollToItem(0)
		}
	}
}

@Composable
internal fun FollowComments(listState: LazyListState, messages: List<ChatLine>, root: ChatLine?, messageId: String?) {
	val newest = messages.lastOrNull()
	val offset = if (root != null) 2 else 0
	val index = messages.indexOfFirst { message -> message.id == messageId }
	val focusPending = FocusMessage(listState, messageId, if (index >= 0) index + offset else -1)
	LaunchedEffect(newest?.id) {
		if (focusPending || newest == null) {
			return@LaunchedEffect
		}
		val tail = messages.lastIndex + offset
		val lastIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
		if (newest.mine || lastIndex == null || lastIndex >= tail - 1) {
			listState.animateScrollToItem(tail)
		}
	}
}

@Composable
private fun FocusMessage(listState: LazyListState, messageId: String?, index: Int): Boolean {
	var focused by rememberSaveable(messageId) { mutableStateOf(false) }
	val pending = messageId != null && !focused

	LaunchedEffect(messageId, index) {
		if (pending && index >= 0) {
			listState.scrollToItem(index)
		}
	}
	return pending
}
