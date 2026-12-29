package com.nmichail.meridian.core.fakenetwork.methods

import com.nmichail.meridian.core.fakenetwork.FakeRoute
import com.nmichail.meridian.core.fakenetwork.R
import com.nmichail.meridian.core.fakenetwork.extentions.noContent
import com.nmichail.meridian.core.fakenetwork.extentions.ok

internal fun putRoutes(): List<FakeRoute> = listOf(
	FakeRoute("/profile/avatar") {
		ok(R.raw.avatar_saved)
	},

	FakeRoute("/profile/busy/slots") {
		ok(R.raw.busy_day)
	},

	FakeRoute("/notification/setting") {
		ok(R.raw.notification_settings)
	},

	FakeRoute("/messages/{messageId}/reaction") {
		noContent()
	},
)
