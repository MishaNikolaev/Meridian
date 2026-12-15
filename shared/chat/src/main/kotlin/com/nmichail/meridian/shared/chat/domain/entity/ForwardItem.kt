package com.nmichail.meridian.shared.chat.domain.entity

data class ForwardItem(
	val text: String,
	val author: String,
	val fileId: String,
	val fileName: String,
	val fileType: String,
)