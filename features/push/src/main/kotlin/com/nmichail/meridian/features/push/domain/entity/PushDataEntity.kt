package com.nmichail.meridian.features.push.domain.entity

data class PushDataEntity(
	val title: String,
	val body: String,
	val pushType: PushType,
	val chatId: String,
	val messageId: String,
	val threadRoot: String,
	val callId: String,
	val video: Boolean,
	val corporate: Boolean,
	val personId: String,
	val chatTitle: String,
	val photoId: String,
	val state: String,
)