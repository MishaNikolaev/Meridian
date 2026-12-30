package com.nmichail.meridian.core.fakenetwork.extentions

import androidx.annotation.RawRes
import java.net.HttpURLConnection

internal data class FakeResponse(
	val code: Int = HttpURLConnection.HTTP_OK,
	val description: String,
	@RawRes val res: Int? = null,
	val body: String? = null,
)
