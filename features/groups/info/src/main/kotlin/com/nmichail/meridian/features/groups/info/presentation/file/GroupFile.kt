package com.nmichail.meridian.features.groups.info.presentation.file

data class GroupFile(
	val id: String,
	val name: String,
	val type: String,
	val sentAt: String? = null,
)
