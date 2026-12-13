package com.nmichail.meridian.features.contacts.presentation.compose

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.field.MUiSearchField
import com.nmichail.meridian.component.ui.text.MUiTitleScreenText
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.SelectedTheme
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.contacts.R
import com.nmichail.meridian.features.contacts.domain.entity.Contact
import com.nmichail.meridian.features.contacts.presentation.ContactsIntent
import com.nmichail.meridian.features.contacts.presentation.ContactsState

@Composable
internal fun ContactsBar() {
	MUiTitleScreenText(
		text = stringResource(R.string.contacts_title),
		color = palette.textPrimary,
		modifier = Modifier
			.fillMaxWidth()
			.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
	)
}

@Composable
internal fun ContactsContent(
	state: ContactsState.Content,
	onIntent: (ContactsIntent) -> Unit,
	modifier: Modifier = Modifier,
) {
	ContactsList(
		query = state.query,
		corporate = state.corporate,
		external = state.external,
		photoId = state.photoId,
		onIntent = onIntent,
		modifier = modifier,
	)
}

@Composable
private fun ContactsList(
	query: String,
	corporate: List<Contact>,
	external: List<Contact>,
	photoId: Map<String, String>,
	onIntent: (ContactsIntent) -> Unit,
	modifier: Modifier = Modifier,
) {
	LazyColumn(modifier = modifier.fillMaxSize()) {
		item(key = "title") {
			ContactsBar()
		}
		item(key = "search") {
			MUiSearchField(
				value = query,
				onValueChange = { value -> onIntent(ContactsIntent.ChangeQuery(query = value)) },
				open = true,
				placeholder = stringResource(R.string.contacts_search),
				hint = if (SelectedTheme.isDarkTheme()) Color.White else palette.textPrimary,
			)
		}
		if (corporate.isEmpty() && external.isEmpty()) {
			item(key = "empty") {
				Box(
					modifier = Modifier.fillParentMaxSize(),
					contentAlignment = Alignment.Center,
				) {
					Text(
						text = stringResource(R.string.contacts_empty),
						style = MeridianType.bodyRegular,
						color = palette.textSecondary,
						textAlign = TextAlign.Center,
					)
				}
			}

			return@LazyColumn
		}
		if (corporate.isNotEmpty()) {
			item(key = "corporate") {
				ContactSection(title = stringResource(R.string.contacts_corporate))
			}

			items(corporate, key = { contact -> contact.id }) { contact ->
				if (contact.userId.isNotEmpty() && contact.photo.isEmpty()) {
					LaunchedEffect(contact.userId) {
						onIntent(ContactsIntent.LoadPhoto(userId = contact.userId))
					}
				}

				ContactRow(
					contact = contact,
					photoId = photoId[contact.userId].orEmpty(),
					onIntent = onIntent,
				)
			}
		}
		if (external.isNotEmpty()) {
			item(key = "external") {
				ContactSection(title = stringResource(R.string.contacts_external))
			}

			items(external, key = { contact -> contact.id }) { contact ->
				ContactRow(contact = contact, photoId = "", onIntent = onIntent)
			}
		}
	}
}

@Composable
private fun ContactSection(title: String) {
	Text(
		text = title,
		style = MeridianType.captionSmall.copy(fontWeight = FontWeight.SemiBold),
		color = palette.textSecondary,
		modifier = Modifier
			.fillMaxWidth()
			.background(palette.page)
			.padding(
				start = 16.dp,
				end = 16.dp,
				top = 8.dp,
				bottom = 6.dp
			),
	)
}

@Composable
private fun ContactRow(
	contact: Contact,
	photoId: String,
	onIntent: (ContactsIntent) -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable { onIntent(ContactsIntent.OpenPerson(contact = contact)) }
			.padding(
				horizontal = 16.dp,
				vertical = 8.dp
			),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		PhotoFace(
			name = contact.name,
			photoId = photoId,
			photoUri = contact.photo,
			size = 48.dp,
		)

		Column(
			modifier = Modifier.weight(1f),
			verticalArrangement = Arrangement.spacedBy(2.dp),
		) {
			Text(
				text = contact.name,
				style = MeridianType.bodyName,
				color = palette.textPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)

			if (contact.subtitle.isNotEmpty()) {
				Text(
					text = contact.subtitle,
					style = MeridianType.captionDefault,
					color = palette.textSecondary,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
			}
		}

		if (!contact.corporate && contact.phone.isNotEmpty()) {
			InviteAction(phone = contact.phone)
		}
	}
}

@Composable
private fun InviteAction(phone: String) {
	val context = LocalContext.current
	val message = stringResource(R.string.contacts_invite_message)
	var opened by remember { mutableStateOf(false) }

	Image(
		painter = painterResource(R.drawable.ic_contact_add),
		contentDescription = stringResource(R.string.contacts_invite),
		colorFilter = ColorFilter.tint(palette.accentPrimary),
		modifier = Modifier
			.size(20.dp)
			.clickable { opened = true },
	)
	if (opened) {
		InviteDialog(
			phone = phone,
			onDismiss = { opened = false },
			onPhone = {
				context.openMessage(phone = phone, body = message)
				opened = false
			},
		)
	}
}

@Composable
private fun InviteDialog(
	phone: String,
	onDismiss: () -> Unit,
	onPhone: () -> Unit,
) {
	Dialog(onDismissRequest = onDismiss) {
		Column(
			modifier = Modifier
				.width(312.dp)
				.clip(RoundedCornerShape(28.dp))
				.background(palette.surface)
				.padding(24.dp),
			verticalArrangement = Arrangement.spacedBy(16.dp),
		) {
			Text(
				text = stringResource(R.string.contacts_invite),
				style = MeridianType.titleCard,
				color = palette.textPrimary,
			)

			Text(
				text = phone,
				style = MeridianType.bodyRegular,
				color = palette.accentPrimary,
				modifier = Modifier.clickable(onClick = onPhone),
			)
		}
	}
}

private fun Context.openMessage(phone: String, body: String) {
	val number = phone.filter { char -> char.isDigit() || char == '+' }
	val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$number")).apply {
		putExtra("sms_body", body)
	}
	try {
		startActivity(intent)
	} catch (_: ActivityNotFoundException) {
		Unit
	}
}