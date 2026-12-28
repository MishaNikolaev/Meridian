package com.nmichail.meridian.shared.contacts.domain.entity

data class Contact(
	val id: String,
	val name: String,
	val company: String,
	val title: String,
	val userId: String,
	val subtitle: String,
	val corporate: Boolean,
	val photo: String,
	val phone: String,
)