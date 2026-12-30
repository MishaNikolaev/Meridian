package com.nmichail.meridian.core.fakenetwork

import com.nmichail.meridian.core.fakenetwork.models.MockResponse

internal class ResponseSequence(
	private val responses: List<MockResponse>,
) {

	private var index: Int = 0

	fun next(): MockResponse? {
		if (responses.isEmpty()) {
			return null
		}

		synchronized(this) {
			val currentIndex = index
			val result = responses[currentIndex]
			if (currentIndex < responses.lastIndex) {
				index = currentIndex + 1
			}
			return result
		}
	}
}