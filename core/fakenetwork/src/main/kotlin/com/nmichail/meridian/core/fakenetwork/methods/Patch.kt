package com.nmichail.meridian.core.fakenetwork.methods

import com.nmichail.meridian.core.fakenetwork.FakeRoute
import com.nmichail.meridian.core.fakenetwork.R
import com.nmichail.meridian.core.fakenetwork.extentions.notFound
import com.nmichail.meridian.core.fakenetwork.extentions.ok

internal fun patchRoutes(): List<FakeRoute> = listOf(
	FakeRoute("/profile") {
		ok(R.raw.profile)
	},

	FakeRoute("/chats/{chatId}") { request ->
		chats[request.segment(1)]?.let(::ok) ?: notFound("CHAT_NOT_FOUND")
	},
)
