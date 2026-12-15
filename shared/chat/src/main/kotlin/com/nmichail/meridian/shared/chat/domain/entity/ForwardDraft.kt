package com.nmichail.meridian.shared.chat.domain.entity

data class ForwardDraft(
	val from: String,
	val photoId: String,
	val items: List<ForwardItem>,
)