package com.nmichail.meridian.features.conversation.presentation

import java.net.URLDecoder

interface ConversationRouter {

	fun navigateToDiscussion(
		chatId: String,
		title: String,
		corporate: Boolean,
		messageId: String,
		personId: String,
	)

	fun navigateToConversation(
		chatId: String,
		title: String,
		corporate: Boolean,
		personId: String,
	)

	fun navigateToForward()

	fun navigateToPerson(
		userId: String,
		corporate: Boolean,
	)

	fun navigateToGroup(
		chatId: String,
		title: String,
		members: List<String>,
		corporate: Boolean,
	)

	fun navigateBack()

	fun navigateToCall(chatId: String, title: String, personId: String, video: Boolean)

	fun openWebLink(url: String)

	fun navigateToConference(code: String, title: String, photoId: String)
}

internal fun conferenceCode(url: String): String? {
	val link = "meridian.mtc.ru/c/"
	val address = url.replaceFirst(Regex("^https?://", RegexOption.IGNORE_CASE), "")
	if (!address.startsWith(link, ignoreCase = true)) {
		return null
	}
	val code = address.substring(link.length).substringBefore('/').substringBefore('?').substringBefore('#')
	return code.takeIf { it.isNotEmpty() }
}

internal fun conferenceTitle(url: String): String = conferenceQuery(url, "title")

internal fun conferenceQuery(url: String, name: String): String {
	val query = url.substringAfter('?', "")
	if (query.isEmpty()) {
		return ""
	}
	val value = query.split('&').firstNotNullOfOrNull { part ->
		val key = part.substringBefore('=')
		if (!key.equals(name, ignoreCase = true)) {
			null
		} else {
			part.substringAfter('=', "")
		}
	} ?: return ""
	return URLDecoder.decode(value, Charsets.UTF_8.name())
}