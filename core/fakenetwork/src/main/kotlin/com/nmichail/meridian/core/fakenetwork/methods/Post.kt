package com.nmichail.meridian.core.fakenetwork.methods

import com.nmichail.meridian.core.fakenetwork.FakeRoute
import com.nmichail.meridian.core.fakenetwork.R
import com.nmichail.meridian.core.fakenetwork.extentions.created
import com.nmichail.meridian.core.fakenetwork.extentions.noContent
import com.nmichail.meridian.core.fakenetwork.extentions.notFound
import com.nmichail.meridian.core.fakenetwork.extentions.ok

internal fun postRoutes(): List<FakeRoute> =
	postSessionRoutes() +
		postChatRoutes() +
		postCallRoutes() +
		postContentRoutes()

private fun postSessionRoutes(): List<FakeRoute> = listOf(
	FakeRoute("/authorization") {
		ok(R.raw.session)
	},

	FakeRoute("/authorization/password") {
		ok(R.raw.session)
	},

	FakeRoute("/authorization/workspace") {
		ok(R.raw.session)
	},

	FakeRoute("/authorization/refresh") {
		ok(R.raw.session)
	},

	FakeRoute("/registration") {
		ok(R.raw.session)
	},

	FakeRoute("/logout") {
		noContent()
	},

	FakeRoute("/notification/push/token") {
		noContent()
	},
)

private fun postChatRoutes(): List<FakeRoute> = listOf(
	FakeRoute("/chats") {
		created(R.raw.created_chat)
	},

	FakeRoute("/chats/{chatId}/messages") {
		created(R.raw.created_message)
	},

	FakeRoute("/chats/{chatId}/members") {
		noContent()
	},

	FakeRoute("/chats/{chatId}/admins") {
		noContent()
	},

	FakeRoute("/chats/{chatId}/transfer") {
		noContent()
	},

	FakeRoute("/chats/{chatId}/leave") {
		noContent()
	},

	FakeRoute("/chats/{chatId}/invites") {
		created(R.raw.invite)
	},

	FakeRoute("/chat-invites/{code}/accept") { request ->
		chats[request.segment(1)]?.let(::ok) ?: ok(R.raw.chat_partners)
	},

	FakeRoute("/catalog/{chatId}/join") { request ->
		chats[request.segment(1)]?.let(::ok) ?: notFound("CHAT_NOT_FOUND")
	},

	FakeRoute("/messages/{messageId}/read") {
		noContent()
	},
)

private fun postCallRoutes(): List<FakeRoute> = listOf(
	FakeRoute("/calls") {
		created(R.raw.started_call)
	},

	FakeRoute("/calls/{callId}/state") {
		ok(R.raw.updated_call)
	},

	FakeRoute("/calls/{callId}/signal") {
		noContent()
	},

	FakeRoute("/calls/conferences") {
		created(R.raw.planned_conference)
	},

	FakeRoute("/calls/conferences/{code}/room") {
		ok(R.raw.conference_room)
	},

	FakeRoute("/calls/conferences/{code}/record") {
		ok(R.raw.recording_status)
	},

	FakeRoute("/calls/conferences/{code}/record/stop") {
		ok(R.raw.recording_status)
	},
)

private fun postContentRoutes(): List<FakeRoute> = listOf(
	FakeRoute("/bots/review/start") {
		ok(R.raw.bot_review)
	},

	FakeRoute("/bots/jira/start") {
		ok(R.raw.bot_jira)
	},

	FakeRoute("/bots/vacation/start") {
		ok(R.raw.bot_vacation)
	},

	FakeRoute("/bots/conference/start") {
		ok(R.raw.bot_conference)
	},

	FakeRoute("/bots/recordings/start") {
		ok(R.raw.bot_recordings)
	},

	FakeRoute("/bots/{botId}/messages") {
		created(R.raw.bot_message)
	},

	FakeRoute("/bots/{botId}/actions") {
		ok(R.raw.bot_message)
	},

	FakeRoute("/media/files") {
		created(R.raw.media_file)
	},
)
