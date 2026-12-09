package com.nmichail.meridian.features.contacts.data.dto

data class ContactDto(
	val id: String,
	val name: String,
	val company: String,
	val title: String,
	val organization: Boolean,
	val photo: String,
	val phone: String,
)