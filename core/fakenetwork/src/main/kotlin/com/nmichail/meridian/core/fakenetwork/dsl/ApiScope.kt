package com.nmichail.meridian.core.fakenetwork.dsl

import android.content.Context
import com.nmichail.meridian.core.fakenetwork.extentions.MockServerDslExtensions.registerReply
import com.nmichail.meridian.core.fakenetwork.extentions.MockServerDslExtensions.response
import com.nmichail.meridian.core.fakenetwork.extentions.getJson
import com.nmichail.meridian.core.fakenetwork.models.MockResponse

class ApiScope(private val context: Context) {

	private companion object {

		const val DEFAULT_ERROR_CODE = 400
	}

	infix fun String.reply(assetPath: String) =
		registerReply(this, readAssetJson(assetPath))

	infix fun String.reply(response: MockResponse) =
		registerReply(this, response)

	infix fun String.reply(responses: List<MockResponse>) =
		registerReply(this, responses)

	fun emptyResponse(): MockResponse = response()

	fun errorResponseAsset(assetPath: String, code: Int = DEFAULT_ERROR_CODE): MockResponse =
		response(code = code, body = readAssetJson(assetPath))

	fun errorAsset(assetPath: String, code: Int = DEFAULT_ERROR_CODE): MockResponse =
		errorResponseAsset(assetPath, code)

	private fun readAssetJson(assetPath: String): String =
		context.getJson(assetPath)
}