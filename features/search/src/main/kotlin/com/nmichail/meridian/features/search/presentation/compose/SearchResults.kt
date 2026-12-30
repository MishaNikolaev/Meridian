package com.nmichail.meridian.features.search.presentation.compose

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.nmichail.meridian.features.search.R
import com.nmichail.meridian.features.search.presentation.SearchSection
import com.nmichail.meridian.features.search.presentation.SearchStore

@Composable
internal fun SearchResults(
	state: SearchStore.State.Content,
	onIntent: (SearchStore.Intent) -> Unit,
	modifier: Modifier = Modifier,
) {
	val people = state.people.forSection(state.section, SearchSection.PEOPLE)
	val chats = state.chats.forSection(state.section, SearchSection.CHATS)
	val messages = state.messages.forSection(state.section, SearchSection.TEXT)
	val files = state.files.forSection(state.section, SearchSection.FILES)
	val empty = listOf(people, chats, messages, files).all { items -> items.isEmpty() }

	if (empty) {
		SearchEmpty(modifier = modifier.fillMaxSize())
		return
	}

	LazyColumn(modifier = modifier.fillMaxSize()) {
		people(state = state, onIntent = onIntent)
		chats(state = state, onIntent = onIntent)
		messages(state = state, onIntent = onIntent)
		files(state = state, onIntent = onIntent)
	}
}

private fun LazyListScope.people(
	state: SearchStore.State.Content,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	val people = state.people.forSection(state.section, SearchSection.PEOPLE)
	if (people.isEmpty()) {
		return
	}

	item(key = "people") {
		SectionLabel(stringResource(R.string.search_people))
	}

	items(people, key = { person -> "person:${person.id}:${person.userId}" }) { person ->
		PersonHit(
			state = state,
			person = person,
			onIntent = onIntent,
		)
	}
}

private fun LazyListScope.chats(
	state: SearchStore.State.Content,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	val chats = state.chats.forSection(state.section, SearchSection.CHATS)
	if (chats.isEmpty()) {
		return
	}

	item(key = "chats") {
		SectionLabel(stringResource(R.string.search_chats))
	}

	items(chats, key = { chat -> "chat:${chat.id}" }) { chat ->
		ChatHit(
			state = state,
			chat = chat,
			onIntent = onIntent,
		)
	}
}

private fun LazyListScope.messages(
	state: SearchStore.State.Content,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	val messages = state.messages.forSection(state.section, SearchSection.TEXT)
	if (messages.isEmpty()) {
		return
	}

	item(key = "messages") {
		SectionLabel(stringResource(R.string.search_messages))
	}

	items(messages, key = { message -> "message:${message.chatId}" }) { message ->
		MessageHit(
			state = state,
			message = message,
			onIntent = onIntent,
		)
	}
}

private fun LazyListScope.files(
	state: SearchStore.State.Content,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	val files = state.files.forSection(state.section, SearchSection.FILES)
	if (files.isEmpty()) {
		return
	}

	item(key = "files") {
		SectionLabel(stringResource(R.string.search_files))
	}

	items(files, key = { file -> "file:${file.chatId}:${file.fileName}" }) { file ->
		FileHit(
			state = state,
			file = file,
			onIntent = onIntent,
		)
	}
}