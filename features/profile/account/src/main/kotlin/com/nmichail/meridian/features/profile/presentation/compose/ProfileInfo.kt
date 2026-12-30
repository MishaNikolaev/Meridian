package com.nmichail.meridian.features.profile.presentation.compose

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.ThemeDialog
import com.nmichail.meridian.component.ui.theme.label
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.component.ui.theme.themeChoice
import com.nmichail.meridian.features.profile.R
import com.nmichail.meridian.features.profile.presentation.ProfileStore

@Composable
internal fun CorporateFacts(
	content: ProfileStore.State.Content,
	onIntent: (ProfileStore.Intent) -> Unit,
) {
	if (!corporateVisible(content)) {
		return
	}

	Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
		Text(
			text = stringResource(R.string.profile_corporate),
			style = MeridianType.bodySmall.copy(fontWeight = FontWeight.SemiBold),
			color = palette.textSecondary,
		)

		Column(
			modifier = Modifier
				.fillMaxWidth()
				.clip(RoundedCornerShape(20.dp))
				.background(palette.surface)
				.padding(vertical = 4.dp),
		) {
			val workShown = CorporateWork(content)
			CorporatePerson(
				content = content,
				onIntent = onIntent,
				workShown = workShown,
			)
		}
	}
}

private fun corporateVisible(content: ProfileStore.State.Content): Boolean {
	if (content.host.isNotBlank()) {
		return true
	}

	if (content.division.isNotEmpty()) {
		return true
	}

	if (content.department.isNotEmpty()) {
		return true
	}

	if (content.position.isNotEmpty()) {
		return true
	}

	if (content.manager.isNotEmpty()) {
		return true
	}

	return content.email.isNotEmpty()
}

@Composable
private fun CorporateWork(content: ProfileStore.State.Content): Boolean {
	var previous = false

	if (content.host.isNotBlank()) {
		InfoLine(
			icon = R.drawable.ic_profile_server,
			value = content.host,
			label = R.string.profile_server,
			tag = ProfileTags.HOST,
		)
		previous = true
	}

	if (content.division.isNotEmpty()) {
		if (previous) {
			BoxDivider(start = 44.dp)
		}

		InfoLine(
			icon = R.drawable.ic_profile_people,
			value = content.division,
			label = R.string.profile_division,
			tag = ProfileTags.DIVISION,
		)
		previous = true
	}

	if (content.department.isNotEmpty()) {
		if (previous) {
			BoxDivider(start = 44.dp)
		}

		InfoLine(
			icon = R.drawable.ic_profile_people,
			value = content.department,
			label = R.string.profile_department,
			tag = ProfileTags.DEPARTMENT,
		)
		previous = true
	}

	if (content.position.isNotEmpty()) {
		if (previous) {
			BoxDivider(start = 44.dp)
		}

		InfoLine(
			icon = R.drawable.ic_profile_work,
			value = content.position,
			label = R.string.profile_position,
			tag = ProfileTags.POSITION,
		)
		previous = true
	}

	return previous
}

@Composable
private fun CorporatePerson(
	content: ProfileStore.State.Content,
	onIntent: (ProfileStore.Intent) -> Unit,
	workShown: Boolean,
) {
	var previous = workShown

	if (content.manager.isNotEmpty()) {
		if (previous) {
			BoxDivider(start = 44.dp)
		}

		InfoLine(
			icon = R.drawable.ic_profile_people,
			value = content.manager,
			label = R.string.profile_manager,
			tag = ProfileTags.MANAGER,
			link = content.managerId.isNotEmpty(),
			onClick = if (content.managerId.isEmpty()) {
				null
			} else {
				{
					onIntent(ProfileStore.Intent.OpenManager)
				}
			},
		)
		previous = true
	}

	if (content.email.isNotEmpty()) {
		if (previous) {
			BoxDivider(start = 44.dp)
		}

		InfoLine(
			icon = R.drawable.ic_profile_mail,
			value = content.email,
			label = R.string.profile_email,
			tag = ProfileTags.EMAIL,
		)
	}
}

@Composable
private fun InfoLine(
	icon: Int,
	value: String,
	label: Int,
	tag: String? = null,
	link: Boolean = false,
	onClick: (() -> Unit)? = null,
) {
	val action = if (onClick == null) {
		Modifier
	} else {
		Modifier.clickable(onClick = onClick)
	}

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.then(action)
			.padding(horizontal = 12.dp, vertical = 7.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Image(
			painter = painterResource(icon),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textPrimary),
			modifier = Modifier.size(20.dp),
		)

		Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
			Text(
				text = value,
				style = MeridianType.bodyDefault,
				color = if (link) palette.accentPrimary else palette.textPrimary,
				modifier = Modifier.then(
					tag?.let {
						Modifier.testTag(it)
					} ?: Modifier
				),
			)

			Text(
				text = stringResource(label),
				style = MeridianType.captionSmall,
				color = palette.textSecondary,
			)
		}
	}
}

@Composable
internal fun AppearanceBlock(
	version: String,
	content: ProfileStore.State.Content?,
	devEnabled: Boolean,
	networkModeName: String?,
	onIntent: (ProfileStore.Intent) -> Unit,
) {
	var themeOpen by remember { mutableStateOf(false) }
	var notificationsOpen by remember { mutableStateOf(false) }
	val choice = themeChoice()

	Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
		Text(
			text = stringResource(R.string.profile_more),
			style = MeridianType.bodySmall.copy(fontWeight = FontWeight.SemiBold),
			color = palette.textSecondary,
		)

		MoreLines(
			version = version,
			theme = stringResource(choice.label()),
			content = content,
			devEnabled = devEnabled,
			networkModeName = networkModeName,
			onIntent = onIntent,
			onAppearance = { themeOpen = true },
			onNotifications = { notificationsOpen = true },
		)
	}

	ThemeDialog(
		open = themeOpen,
		onDismiss = { themeOpen = false },
	)

	if (notificationsOpen && content != null) {
		NotificationsDialog(
			content = content,
			onIntent = onIntent,
			onDismiss = { notificationsOpen = false },
		)
	}
}

@Composable
private fun MoreLines(
	version: String,
	theme: String,
	content: ProfileStore.State.Content?,
	devEnabled: Boolean,
	networkModeName: String?,
	onIntent: (ProfileStore.Intent) -> Unit,
	onAppearance: () -> Unit,
	onNotifications: () -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(20.dp))
			.background(palette.surface)
			.padding(vertical = 4.dp),
	) {
		MoreLine(
			icon = R.drawable.ic_profile_palette,
			title = R.string.profile_appearance,
			value = theme,
			tag = ProfileTags.APPEARANCE,
			onClick = onAppearance,
		)
		BoxDivider(start = 58.dp)
		MoreLine(
			icon = R.drawable.ic_profile_bell,
			title = R.string.profile_notifications,
			onClick = {
				if (content != null && content.pushSettings.isNotEmpty()) {
					onNotifications()
				}
			},
		)
		BoxDivider(start = 58.dp)
		MoreLine(
			icon = R.drawable.ic_profile_calendar,
			title = R.string.profile_plan,
			tag = ProfileTags.PLAN,
			onClick = { onIntent(ProfileStore.Intent.OpenPlan) },
		)
		BoxDivider(start = 58.dp)
		MoreLine(
			icon = R.drawable.ic_profile_info,
			title = R.string.profile_about,
			value = version,
			tag = ProfileTags.ABOUT,
			onClick = { onIntent(ProfileStore.Intent.OpenAbout) },
		)
		if (devEnabled) {
			BoxDivider(start = 58.dp)
			MoreLine(
				icon = R.drawable.ic_profile_server,
				title = UiR.string.build_modes_title,
				value = networkModeName,
				onClick = { onIntent(ProfileStore.Intent.OpenNetworkSelection) },
			)
		}
	}
}

@Composable
private fun MoreLine(
	icon: Int,
	title: Int,
	value: String? = null,
	tag: String? = null,
	onClick: (() -> Unit)? = null,
) {
	val action = if (onClick == null) {
		Modifier
	} else {
		Modifier.clickable(onClick = onClick)
	}

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.then(action)
			.then(tag?.let {
				Modifier.testTag(it)
			} ?: Modifier
			)
			.padding(
				horizontal = 12.dp,
				vertical = 6.dp
			),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(10.dp),
	) {
		Box(
			modifier = Modifier.size(36.dp),
			contentAlignment = Alignment.Center,
		) {
			Image(
				painter = painterResource(icon),
				contentDescription = null,
				colorFilter = ColorFilter.tint(palette.textPrimary),
				modifier = Modifier.size(22.dp),
			)
		}

		Text(
			text = stringResource(title),
			style = MeridianType.bodyDefault,
			color = palette.textPrimary,
			modifier = Modifier.weight(1f),
		)

		if (!value.isNullOrBlank()) {
			Text(
				text = value,
				style = MeridianType.captionDefault,
				color = palette.textSecondary,
			)
		}

		Image(
			painter = painterResource(UiR.drawable.ic_chevron_right),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textSecondary),
			modifier = Modifier.size(18.dp),
		)
	}
}

@Composable
private fun BoxDivider(start: Dp) {
	Box(
		modifier = Modifier
			.padding(start = start, end = 12.dp)
			.fillMaxWidth()
			.height(1.dp)
			.background(palette.borderDefault),
	)
}