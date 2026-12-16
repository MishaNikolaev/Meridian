package com.nmichail.meridian.features.conversation.presentation.compose.poll

private const val TEN = 10
private const val HUNDRED = 100
private const val ELEVEN = 11

internal fun singularRu(count: Int): Boolean {
	val ones = count % TEN
	val teens = count % HUNDRED
	return ones == 1 && teens != ELEVEN
}