package com.nmichail.meridian.features.contacts.unregistered.presentation.compose

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.contacts.unregistered.R
import com.nmichail.meridian.features.contacts.unregistered.presentation.UnregisteredAccountIntent

@Composable
fun UnregisteredAccountScreen(
	name: String,
	phone: String,
	photo: String,
	onIntent: (UnregisteredAccountIntent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		AccountBack(onIntent)
		AccountFace(name = name, photo = photo)
		AccountName(name)

		if (phone.isNotEmpty()) {
			AccountPersonal(phone)
		}
	}
}

@Composable
private fun AccountBack(onIntent: (UnregisteredAccountIntent) -> Unit) {
	Box(
		modifier = Modifier
			.padding(start = 4.dp, top = 8.dp)
			.size(40.dp)
			.clickable { onIntent(UnregisteredAccountIntent.Back) },
		contentAlignment = Alignment.Center,
	) {
		Image(
			painter = painterResource(UiR.drawable.ic_back),
			contentDescription = null,
			colorFilter = ColorFilter.tint(Color.Black),
			modifier = Modifier.size(18.dp),
		)
	}
}

@Composable
private fun AccountFace(name: String, photo: String) {
	Box(
		modifier = Modifier
			.fillMaxWidth()
			.padding(top = 8.dp),
		contentAlignment = Alignment.Center,
	) {
		PhotoFace(
			name = name,
			size = 120.dp,
			photoId = "",
			photoUri = photo,
			style = MeridianType.displayAuth,
		)
	}
}

@Composable
private fun AccountName(name: String) {
	Row(
		modifier = Modifier.padding(
			start = 16.dp,
			top = 20.dp,
			end = 16.dp
		),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Image(
			painter = painterResource(R.drawable.ic_account_person),
			contentDescription = null,
			modifier = Modifier.size(22.dp),
		)

		Text(
			text = name,
			style = MeridianType.titleCard.copy(fontWeight = FontWeight.Medium),
			color = palette.textPrimary,
			modifier = Modifier.padding(start = 12.dp),
		)
	}
}

@Composable
private fun AccountPersonal(phone: String) {
	Box(
		modifier = Modifier
			.padding(top = 16.dp)
			.fillMaxWidth()
			.height(1.dp)
			.background(palette.borderDefault),
	)

	Text(
		text = stringResource(R.string.unregistered_personal),
		style = MeridianType.bodyName,
		color = palette.textPrimary,
		modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp),
	)

	AccountPhone(phone)
}

@Composable
private fun AccountPhone(phone: String) {
	val context = LocalContext.current
	Row(
		modifier = Modifier
			.clickable {
				context.openDialer(phone)
			}
			.padding(
				start = 16.dp,
				top = 16.dp,
				end = 16.dp
			),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Image(
			painter = painterResource(R.drawable.ic_account_phone),
			contentDescription = null,
			modifier = Modifier.size(22.dp),
		)

		Column(modifier = Modifier.padding(start = 12.dp)) {
			Text(
				text = phone,
				style = MeridianType.bodyDefault,
				color = palette.accentPrimary,
			)

			Text(
				text = stringResource(R.string.unregistered_phone),
				style = MeridianType.captionDefault,
				color = palette.textSecondary,
			)
		}
	}
}

private fun Context.openDialer(phone: String) {
	val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null))
	try {
		startActivity(intent)
	} catch (_: ActivityNotFoundException) {
		Unit
	}
}