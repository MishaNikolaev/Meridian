package com.nmichail.meridian.features.contacts.data.datasource

import android.annotation.SuppressLint
import android.content.Context
import android.database.Cursor
import android.provider.ContactsContract
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.features.contacts.data.dto.ContactDto
import javax.inject.Inject

interface ContactLocalDataSource {

	suspend fun readContacts(): List<ContactDto>
}

class ContactLocalDataSourceImpl @Inject constructor(
	@ApplicationContext private val context: Context,
) : ContactLocalDataSource {

	private companion object {

		val PROJECTION = arrayOf(
			ContactsContract.Data.CONTACT_ID,
			ContactsContract.Data.DISPLAY_NAME_PRIMARY,
			ContactsContract.Data.MIMETYPE,
			ContactsContract.CommonDataKinds.Organization.COMPANY,
			ContactsContract.CommonDataKinds.Organization.TITLE,
		)

		const val SELECTION = "${ContactsContract.Data.MIMETYPE} IN (?, ?, ?)"

		val SELECTION_ARGS = arrayOf(
			ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE,
			ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE,
			ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE,
		)
	}

	@SuppressLint("MissingPermission")
	override suspend fun readContacts(): List<ContactDto> {
		val photos = photos()
		return context.contentResolver.query(
			ContactsContract.Data.CONTENT_URI,
			PROJECTION,
			SELECTION,
			SELECTION_ARGS,
			ContactsContract.Data.DISPLAY_NAME_PRIMARY,
		)?.use { cursor -> cursor.readRows() }.orEmpty().map { row ->
			row.copy(photo = photos[row.id].orEmpty())
		}
	}

	@SuppressLint("MissingPermission")
	private fun photos(): Map<String, String> {
		val cursor = context.contentResolver.query(
			ContactsContract.Contacts.CONTENT_URI,
			arrayOf(
				ContactsContract.Contacts._ID,
				ContactsContract.Contacts.PHOTO_THUMBNAIL_URI,
			),
			"${ContactsContract.Contacts.PHOTO_THUMBNAIL_URI} IS NOT NULL",
			null,
			null,
		) ?: return emptyMap()
		return cursor.use { rows ->
			val id = rows.getColumnIndexOrThrow(ContactsContract.Contacts._ID)
			val photo = rows.getColumnIndexOrThrow(ContactsContract.Contacts.PHOTO_THUMBNAIL_URI)
			buildMap {
				while (rows.moveToNext()) {
					val uri = rows.getString(photo).orEmpty()
					if (uri.isNotEmpty()) {
						put(rows.getString(id).orEmpty(), uri)
					}
				}
			}
		}
	}

	private fun Cursor.readRows(): List<ContactDto> = buildList {
		while (moveToNext()) {
			add(readRow())
		}
	}

	private fun Cursor.readRow(): ContactDto {
		val mime = getString(getColumnIndexOrThrow(ContactsContract.Data.MIMETYPE)).orEmpty()
		val organization = mime == ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE
		val number = mime == ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE

		return ContactDto(
			id = getString(getColumnIndexOrThrow(ContactsContract.Data.CONTACT_ID)).orEmpty(),
			name = getString(getColumnIndexOrThrow(ContactsContract.Data.DISPLAY_NAME_PRIMARY)).orEmpty(),
			company = if (organization) {
				getString(getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Organization.COMPANY)).orEmpty()
			} else {
				""
			},
			title = if (organization) {
				getString(getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Organization.TITLE)).orEmpty()
			} else {
				""
			},
			organization = organization,
			photo = "",
			phone = if (number) {
				getString(getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)).orEmpty()
			} else {
				""
			},
		)
	}
}