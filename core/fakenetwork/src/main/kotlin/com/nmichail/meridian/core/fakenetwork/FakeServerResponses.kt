package com.nmichail.meridian.core.fakenetwork

import com.nmichail.meridian.core.fakenetwork.models.MockResponse

object FakeServerResponses {

	private val registry = FakeResponseRegistry()

	fun takeNextResponse(method: String, path: String, query: String?): MockResponse? =
		registry.takeNext(NormalizedRequest.from(method, path, query))

	fun replyExact(
		method: String,
		path: String,
		responses: List<MockResponse>,
		query: String? = null,
	) {
		registry.registerExact(NormalizedRequest.from(method, path, query), responses)
	}

	fun replyRegex(
		method: String,
		pathRegex: Regex,
		responses: List<MockResponse>,
		queryRegex: Regex? = null,
	) {
		registry.registerRegex(
			RegexMock(
				method = normalizeMethod(method),
				pathRegex = pathRegex,
				queryRegex = queryRegex,
				responses = ResponseSequence(responses),
			),
		)
	}

	fun clear() {
		registry.clear()
	}
}