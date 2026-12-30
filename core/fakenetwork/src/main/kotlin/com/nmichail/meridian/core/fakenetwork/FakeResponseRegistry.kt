package com.nmichail.meridian.core.fakenetwork

import com.nmichail.meridian.core.fakenetwork.models.MockResponse
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

private const val NOT_FOUND_INDEX = -1

internal class FakeResponseRegistry {

	private val exactResponses = ConcurrentHashMap<String, ResponseSequence>()
	private val regexResponses = CopyOnWriteArrayList<RegexMock>()

	fun takeNext(request: NormalizedRequest): MockResponse? {
		if (request.query != null) {
			exactResponses[request.key]?.next()?.let { return it }
		}

		exactResponses[request.keyIgnoringQuery]?.next()?.let { return it }

		return findRegexResponse(request, checkQuery = true)
			?: findRegexResponse(request, checkQuery = false)
	}

	private fun findRegexResponse(
		request: NormalizedRequest,
		checkQuery: Boolean,
	): MockResponse? = regexResponses.firstOrNull { mock ->
		(mock.queryRegex != null) == checkQuery && mock.matches(request)
	}?.responses?.next()

	fun registerExact(request: NormalizedRequest, responses: List<MockResponse>) {
		exactResponses[request.key] = ResponseSequence(responses)
	}

	fun registerRegex(mock: RegexMock) {
		synchronized(regexResponses) {
			val existingIndex = regexResponses.indexOfFirst(mock::hasSameRequestPattern)

			if (existingIndex == NOT_FOUND_INDEX) {
				regexResponses.add(mock)
			} else {
				regexResponses[existingIndex] = mock
			}
		}
	}

	fun clear() {
		exactResponses.clear()
		synchronized(regexResponses) {
			regexResponses.clear()
		}
	}
}