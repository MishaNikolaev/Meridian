package com.nmichail.meridian.core.fakenetwork.extentions

import com.nmichail.meridian.core.fakenetwork.FakeServerResponses
import com.nmichail.meridian.core.fakenetwork.models.MockResponse

object MockServerDslExtensions {

	private const val DEFAULT_HTTP_STATUS_OK = 200
	private const val EMPTY_STRING = ""

	fun response(code: Int = DEFAULT_HTTP_STATUS_OK, body: String = EMPTY_STRING): MockResponse =
		MockResponse(code, body)

	fun registerReply(requestLine: String, body: String, code: Int = DEFAULT_HTTP_STATUS_OK) =
		registerReply(requestLine, response(code, body))

	fun registerReply(requestLine: String, response: MockResponse) =
		registerReply(requestLine, listOf(response))

	fun registerReply(requestLine: String, responses: List<MockResponse>) {
		val parsed = parseRequest(requestLine)
		if (parsed.containsRegex()) {
			FakeServerResponses.replyRegex(
				method = parsed.method,
				pathRegex = parsed.path.toRegex(),
				responses = responses,
				queryRegex = parsed.query?.toRegex(),
			)
		} else {
			FakeServerResponses.replyExact(
				method = parsed.method,
				path = parsed.path,
				responses = responses,
				query = parsed.query,
			)
		}
	}
}