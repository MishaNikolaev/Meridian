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
import com.nmichail.meridian.features.profile.presentation.ProfileIntent

@Composable
internal fun CorporateFacts(
	host: String,
	division: String,
	department: String,
	position: String,
	manager: String,
	managerId: String,
	email: String,
	onIntent: (ProfileIntent) -> Unit,
) {
	val lines = corporateLines(
		host = host,
		division = division,
		department = department,
		position = position,
		manager = manager,
		managerId = managerId,
		email = email,
		onIntent = onIntent,
	)

	if (lines.isEmpty()) {
		return
	}

	Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
		SectionTitle(stringResource(R.string.profile_corporate))

		Column(
			modifier = Modifier
				.fillMaxWidth()
				.clip(RoundedCornerShape(20.dp))
				.background(palette.surface)
				.padding(vertical = 4.dp),
		) {
			lines.forEachIndexed { index, line ->
				InfoLine(line)

				if (index != lines.lastIndex) {
					BoxDivider(start = 44.dp)
				}
			}
		}
	}
}

private fun corporateLines(
	host: String,
	division: String,
	department: String,
	position: String,
	manager: String,
	managerId: String,
	email: String,
	onIntent: (ProfileIntent) -> Unit,
): List<FactLine> = listOfNotNull(
	host.takeIf { value -> value.isNotBlank() }?.let { value ->
		FactLine(R.drawable.ic_profile_server, value, R.string.profile_server, tag = ProfileTags.HOST)
	},
	division.takeIf { value -> value.isNotEmpty() }?.let { value ->
		FactLine(R.drawable.ic_profile_people, value, R.string.profile_division, tag = ProfileTags.DIVISION)
	},
	department.takeIf { value -> value.isNotEmpty() }?.let { value ->
		FactLine(R.drawable.ic_profile_people, value, R.string.profile_department, tag = ProfileTags.DEPARTMENT)
	},
	position.takeIf { value -> value.isNotEmpty() }?.let { value ->
		FactLine(R.drawable.ic_profile_work, value, R.string.profile_position, tag = ProfileTags.POSITION)
	},
	manager.takeIf { value -> value.isNotEmpty() }?.let { value ->
		FactLine(
			icon = R.drawable.ic_profile_people,
			value = value,
			label = R.string.profile_manager,
			tag = ProfileTags.MANAGER,
			link = managerId.isNotEmpty(),
			onClick = if (managerId.isEmpty()) {
				null
			} else {
				{ onIntent(ProfileIntent.OpenManager) }
			},
		)
	},
	email.takeIf { value -> value.isNotEmpty() }?.let { value ->
		FactLine(R.drawable.ic_profile_mail, value, R.string.profile_email, tag = ProfileTags.EMAIL)
	},
)

private data class FactLine(
	val icon: Int,
	val value: String,
	val label: Int,
	val tag: String? = null,
	val link: Boolean = false,
	val onClick: (() -> Unit)? = null,
)

@Composable
private fun InfoLine(line: FactLine) {
	val action = if (line.onClick == null) {
		Modifier
	} else {
		Modifier.clickable(onClick = line.onClick)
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
			painter = painterResource(line.icon),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textPrimary),
			modifier = Modifier.size(20.dp),
		)

		Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
			Text(
				text = line.value,
				style = MeridianType.bodyDefault,
				color = if (line.link) palette.accentPrimary else palette.textPrimary,
				modifier = Modifier.then(line.tag?.let { Modifier.testTag(it) } ?: Modifier),
			)

			Text(
				text = stringResource(line.label),
				style = MeridianType.captionSmall,
				color = palette.textSecondary,
			)
		}
	}
}

@Composable
internal fun AppearanceBlock(
	version: String,
	devEnabled: Boolean,
	networkModeName: String?,
	onIntent: (ProfileIntent) -> Unit,
	onPlan: () -> Unit,
	onAbout: () -> Unit,
	onNotifications: () -> Unit,
) {
	var open by remember { mutableStateOf(false) }
	val choice = themeChoice()

	MoreBlock(
		version = version,
		theme = stringResource(choice.label()),
		onAppearance = { open = true },
		onNotifications = onNotifications,
		onPlan = onPlan,
		onAbout = onAbout,
		devEnabled = devEnabled,
		networkModeName = networkModeName,
		onNetworkSelection = { onIntent(ProfileIntent.OpenNetworkSelection) },
	)

	ThemeDialog(
		open = open,
		onDismiss = { open = false },
	)
}

@Composable
internal fun MoreBlock(
	version: String,
	theme: String,
	onAppearance: () -> Unit,
	onNotifications: () -> Unit,
	onPlan: () -> Unit,
	onAbout: () -> Unit,
	devEnabled: Boolean,
	networkModeName: String?,
	onNetworkSelection: () -> Unit,
) {
	Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
		SectionTitle(stringResource(R.string.profile_more))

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
				onClick = onNotifications,
			)

			BoxDivider(start = 58.dp)

			MoreLine(
				icon = R.drawable.ic_profile_calendar,
				title = R.string.profile_plan,
				tag = ProfileTags.PLAN,
				onClick = onPlan,
			)

			BoxDivider(start = 58.dp)

			MoreLine(
				icon = R.drawable.ic_profile_info,
				title = R.string.profile_about,
				value = version,
				tag = ProfileTags.ABOUT,
				onClick = onAbout,
			)

			if (devEnabled) {
				BoxDivider(start = 58.dp)
				MoreLine(
					icon = R.drawable.ic_profile_server,
					title = UiR.string.build_modes_title,
					value = networkModeName,
					onClick = onNetworkSelection,
				)
			}
		}
	}
}

@Composable
private fun SectionTitle(title: String) {
	Text(
		text = title,
		style = MeridianType.bodySmall.copy(fontWeight = FontWeight.SemiBold),
		color = palette.textSecondary,
	)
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
			.then(tag?.let { Modifier.testTag(it) } ?: Modifier)
			.padding(horizontal = 12.dp, vertical = 6.dp),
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