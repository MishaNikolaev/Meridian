package com.nmichail.meridian.core.fakenetwork.methods

import com.nmichail.meridian.core.fakenetwork.FakeRoute
import com.nmichail.meridian.core.fakenetwork.extentions.noContent

internal fun deleteRoutes(): List<FakeRoute> = listOf(
	FakeRoute("/messages/{messageId}") {
		noContent()
	},

	FakeRoute("/chats/{chatId}/members/{userId}") {
		noContent()
	},

	FakeRoute("/media/{id}") {
		noContent()
	},
)
