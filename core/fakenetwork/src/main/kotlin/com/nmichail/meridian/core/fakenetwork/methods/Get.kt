package com.nmichail.meridian.core.fakenetwork.methods

import com.nmichail.meridian.core.fakenetwork.FakeRoute
import com.nmichail.meridian.core.fakenetwork.R
import com.nmichail.meridian.core.fakenetwork.extentions.notFound
import com.nmichail.meridian.core.fakenetwork.extentions.ok

internal fun getRoutes(): List<FakeRoute> =
	getProfileRoutes() +
		getChatRoutes() +
		getCallRoutes() +
		getBotRoutes() +
		getJiraRoutes() +
		getContentRoutes()

private fun getProfileRoutes(): List<FakeRoute> = listOf(
	FakeRoute("/profile") {
		ok(R.raw.profile)
	},

	FakeRoute("/profile/busy/board") {
		ok(R.raw.busy_board)
	},

	FakeRoute("/profile/{userId}") { request ->
		profiles[request.segment(1)]?.let(::ok) ?: ok(R.raw.public_profile)
	},

	FakeRoute("/organization/members") {
		ok(R.raw.organization_members)
	},

	FakeRoute("/users") { request ->
		ok(usersResource(request.query("query")))
	},
)

private fun getChatRoutes(): List<FakeRoute> = listOf(
	FakeRoute("/catalog") {
		ok(R.raw.catalog)
	},

	FakeRoute("/chats") {
		ok(R.raw.chats_page)
	},

	FakeRoute("/chats/{chatId}") { request ->
		chats[request.segment(1)]?.let(::ok) ?: notFound("CHAT_NOT_FOUND")
	},

	FakeRoute("/chats/{chatId}/messages") { request ->
		messages[request.segment(1)]?.let(::ok) ?: ok(R.raw.empty_messages)
	},

	FakeRoute("/keys/{userId}") { request ->
		keys[request.segment(1)]?.let(::ok) ?: notFound()
	},

	FakeRoute("/notification/setting") {
		ok(R.raw.notification_settings)
	},
)

private fun getCallRoutes(): List<FakeRoute> = listOf(
	FakeRoute("/calls") { request ->
		if (request.query("cursor").isBlank()) {
			ok(R.raw.calls_page)
		} else {
			ok(R.raw.calls_page_next)
		}
	},

	FakeRoute("/calls/ice") {
		ok(R.raw.ice)
	},

	FakeRoute("/calls/conferences") {
		ok(R.raw.conferences)
	},

	FakeRoute("/calls/conferences/{code}/record") {
		ok(R.raw.recording_status)
	},

	FakeRoute("/calls/{callId}") { request ->
		calls[request.segment(1)]?.let(::ok) ?: notFound()
	},

	FakeRoute("/calls/{callId}/signals") {
		ok(R.raw.empty_signals)
	},
)

private fun getBotRoutes(): List<FakeRoute> = listOf(
	FakeRoute("/bots/review") {
		ok(R.raw.bot_review)
	},

	FakeRoute("/bots/review/messages") {
		ok(R.raw.bot_review_messages)
	},

	FakeRoute("/bots/jira") {
		ok(R.raw.bot_jira)
	},

	FakeRoute("/bots/jira/messages") {
		ok(R.raw.bot_jira_messages)
	},

	FakeRoute("/bots/vacation") {
		ok(R.raw.bot_vacation)
	},

	FakeRoute("/bots/vacation/messages") {
		ok(R.raw.bot_vacation_messages)
	},

	FakeRoute("/bots/conference") {
		ok(R.raw.bot_conference)
	},

	FakeRoute("/bots/conference/messages") {
		ok(R.raw.bot_conference_messages)
	},

	FakeRoute("/bots/recordings") {
		ok(R.raw.bot_recordings)
	},

	FakeRoute("/bots/recordings/messages") {
		ok(R.raw.bot_recordings_messages)
	},
)

private fun getJiraRoutes(): List<FakeRoute> = listOf(
	FakeRoute("/jira/epics/match") { request ->
		ok(jiraMatchResource(request.query("title")))
	},

	FakeRoute("/jira/epics/{epicKey}/plan") { request ->
		jiraPlans[request.segment(2)]?.let(::ok) ?: notFound()
	},
)

private fun getContentRoutes(): List<FakeRoute> = listOf(
	FakeRoute("/media/{id}/transcript") {
		ok(R.raw.transcript)
	},

	FakeRoute("/media/{id}") {
		notFound()
	},

	FakeRoute("/recordings/{id}/{format}") {
		notFound()
	},
)

private fun usersResource(query: String): Int {
	val value = query.lowercase()

	if (value.isBlank()) {
		return R.raw.members
	}

	return userQueries.firstOrNull { (keys, _) ->
		keys.any(value::contains)
	}?.second ?: R.raw.users_empty
}

private fun jiraMatchResource(title: String): Int = when {
	title.contains("JAS-0007") -> R.raw.jira_match_jas_7
	title.contains("JAS-0001") -> R.raw.jira_match_jas_1
	title.contains("JAS-0013") -> R.raw.jira_match_jas_13
	title.contains("JAS-0034") -> R.raw.jira_match_jas_34
	else                      -> R.raw.jira_match_empty
}

private val userQueries = listOf(
	listOf("алекс", "alex") to R.raw.users_alex,
	listOf("анн", "волк", "anna") to R.raw.users_anna,
	listOf("дмитр", "dmitry") to R.raw.users_dmitry,
	listOf("мар", "maria") to R.raw.users_maria,
	listOf("серг", "sergey") to R.raw.users_sergey,
	listOf("ольг", "olga") to R.raw.users_olga,
	listOf("павел", "pavel") to R.raw.users_pavel,
	listOf("иван", "ivan") to R.raw.users_ivan,
	listOf("елен", "elena") to R.raw.users_elena,
)

private val profiles = mapOf(
	"10000000-0000-4000-8000-000000000001" to R.raw.profile_alex,
	"10000000-0000-4000-8000-000000000002" to R.raw.profile_anna,
	"10000000-0000-4000-8000-000000000003" to R.raw.profile_dmitry,
	"10000000-0000-4000-8000-000000000004" to R.raw.profile_maria,
	"10000000-0000-4000-8000-000000000005" to R.raw.profile_sergey,
	"10000000-0000-4000-8000-000000000006" to R.raw.profile_olga,
	"10000000-0000-4000-8000-000000000007" to R.raw.profile_pavel,
	"10000000-0000-4000-8000-000000000010" to R.raw.profile_ivan,
	"10000000-0000-4000-8000-000000000011" to R.raw.profile_elena,
	"0c0c0c0c-0000-4000-8000-000000000001" to R.raw.profile_channel,
)

private val keys = mapOf(
	"10000000-0000-4000-8000-000000000001" to R.raw.keys_alex,
	"10000000-0000-4000-8000-000000000002" to R.raw.keys_anna,
	"10000000-0000-4000-8000-000000000003" to R.raw.keys_dmitry,
	"10000000-0000-4000-8000-000000000004" to R.raw.keys_maria,
	"10000000-0000-4000-8000-000000000005" to R.raw.keys_sergey,
	"10000000-0000-4000-8000-000000000006" to R.raw.keys_olga,
	"10000000-0000-4000-8000-000000000007" to R.raw.keys_pavel,
	"10000000-0000-4000-8000-000000000010" to R.raw.keys_ivan,
	"10000000-0000-4000-8000-000000000011" to R.raw.keys_elena,
	"0c0c0c0c-0000-4000-8000-000000000001" to R.raw.keys_channel,
)

internal val chats = mapOf(
	"20000000-0000-4000-8000-000000000001" to R.raw.chat_anna,
	"20000000-0000-4000-8000-000000000002" to R.raw.chat_jas_7,
	"20000000-0000-4000-8000-000000000004" to R.raw.chat_dmitry,
	"20000000-0000-4000-8000-000000000005" to R.raw.chat_maria,
	"20000000-0000-4000-8000-000000000006" to R.raw.chat_jas_1,
	"20000000-0000-4000-8000-000000000007" to R.raw.chat_ivan,
	"20000000-0000-4000-8000-000000000008" to R.raw.chat_elena,
	"20000000-0000-4000-8000-000000000009" to R.raw.chat_partners,
	"20000000-0000-4000-8000-000000000012" to R.raw.chat_jas_13,
	"20000000-0000-4000-8000-000000000013" to R.raw.chat_jas_34,
	"c1000001-0001-4000-8000-000000000001" to R.raw.chat_catalog_info,
	"c1000002-0001-4000-8000-000000000002" to R.raw.chat_catalog_news,
	"c1000003-0001-4000-8000-000000000003" to R.raw.chat_catalog_release,
	"c1000004-0001-4000-8000-000000000004" to R.raw.chat_catalog_support,
	"c1000005-0001-4000-8000-000000000005" to R.raw.chat_catalog_knowledge,
	"c1000006-0001-4000-8000-000000000006" to R.raw.chat_catalog_hr,
)

private val messages = mapOf(
	"20000000-0000-4000-8000-000000000001" to R.raw.messages_anna,
	"20000000-0000-4000-8000-000000000002" to R.raw.messages_jas_7,
	"20000000-0000-4000-8000-000000000004" to R.raw.messages_dmitry,
	"20000000-0000-4000-8000-000000000005" to R.raw.messages_maria,
	"20000000-0000-4000-8000-000000000006" to R.raw.messages_jas_1,
	"20000000-0000-4000-8000-000000000007" to R.raw.messages_ivan,
	"20000000-0000-4000-8000-000000000008" to R.raw.messages_elena,
	"20000000-0000-4000-8000-000000000009" to R.raw.messages_partners,
	"20000000-0000-4000-8000-000000000012" to R.raw.messages_jas_13,
	"20000000-0000-4000-8000-000000000013" to R.raw.messages_jas_34,
	"c1000001-0001-4000-8000-000000000001" to R.raw.messages_catalog_info,
	"c1000002-0001-4000-8000-000000000002" to R.raw.messages_catalog_news,
	"c1000003-0001-4000-8000-000000000003" to R.raw.messages_catalog_release,
	"c1000004-0001-4000-8000-000000000004" to R.raw.messages_catalog_support,
	"c1000005-0001-4000-8000-000000000005" to R.raw.messages_catalog_knowledge,
	"c1000006-0001-4000-8000-000000000006" to R.raw.messages_catalog_hr,
)

private val calls = mapOf(
	"40000000-0000-4000-8000-000000000001" to R.raw.call_anna,
	"40000000-0000-4000-8000-000000000002" to R.raw.call_dmitry,
	"40000000-0000-4000-8000-000000000003" to R.raw.call_ivan,
	"40000000-0000-4000-8000-000000000099" to R.raw.started_call,
)

private val jiraPlans = mapOf(
	"JAS-1" to R.raw.jira_plan_jas_1,
	"JAS-7" to R.raw.jira_plan_jas_7,
	"JAS-13" to R.raw.jira_plan_jas_13,
	"JAS-34" to R.raw.jira_plan_jas_34,
)
