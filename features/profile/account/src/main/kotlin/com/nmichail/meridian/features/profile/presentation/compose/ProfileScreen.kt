package com.nmichail.meridian.features.profile.presentation.compose

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.dialog.MUiDialog
import com.nmichail.meridian.component.ui.dialog.model.MUiDialogModel
import com.nmichail.meridian.component.ui.dialog.model.MUiDialogType
import com.nmichail.meridian.component.ui.snackbar.MUiSnackbarHost
import com.nmichail.meridian.component.ui.snackbar.SuccessSnackBarEffect
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.profile.R
import com.nmichail.meridian.features.profile.presentation.ProfileStore
import kotlinx.coroutines.flow.StateFlow

@Composable
fun ProfileScreen(
	state: StateFlow<ProfileStore.State>,
	onIntent: (ProfileStore.Intent) -> Unit,
	devEnabled: Boolean,
	networkModeName: String?,
) {
	val uiState by state.collectAsStateWithLifecycle()

	ProfileLoad(onIntent = onIntent)

	when (val current = uiState) {
		is ProfileStore.State.Initial,
		is ProfileStore.State.Loading,
									  -> ProfileError(
			message = null,
			onIntent = onIntent,
			devEnabled = devEnabled,
			networkModeName = networkModeName,
		)

		is ProfileStore.State.Error   -> ProfileError(
			message = current.message,
			onIntent = onIntent,
			devEnabled = devEnabled,
			networkModeName = networkModeName,
		)

		is ProfileStore.State.Content -> ProfileBody(
			content = current,
			onIntent = onIntent,
			devEnabled = devEnabled,
			networkModeName = networkModeName,
		)
	}
}

@Composable
private fun ProfileLoad(onIntent: (ProfileStore.Intent) -> Unit) {
	val lifecycleOwner = LocalLifecycleOwner.current

	LaunchedEffect(Unit) {
		onIntent(ProfileStore.Intent.LoadInitialData)
	}

	DisposableEffect(lifecycleOwner) {
		val observer = LifecycleEventObserver { _, event ->
			if (event == Lifecycle.Event.ON_RESUME) {
				onIntent(ProfileStore.Intent.LoadInitialData)
			}
		}

		lifecycleOwner.lifecycle.addObserver(observer)
		onDispose {
			lifecycleOwner.lifecycle.removeObserver(observer)
		}
	}
}

@Composable
private fun ProfileError(
	message: Int?,
	onIntent: (ProfileStore.Intent) -> Unit,
	devEnabled: Boolean,
	networkModeName: String?,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page)
			.testTag(ProfileTags.ROOT)
			.padding(
				start = 16.dp,
				end = 16.dp,
				top = 8.dp,
				bottom = 16.dp
			),
	) {
		ProfileHeader()

		Box(
			modifier = Modifier
				.weight(1f)
				.fillMaxWidth(),
			contentAlignment = Alignment.Center,
		) {
			if (message != null) {
				Text(
					text = stringResource(message),
					style = MeridianType.bodyDefault,
					color = palette.textSecondary,
					textAlign = TextAlign.Center,
					modifier = Modifier.testTag(ProfileTags.ERROR),
				)
			}
		}

		AppearanceBlock(
			version = appVersion(),
			content = null,
			devEnabled = devEnabled,
			networkModeName = networkModeName,
			onIntent = onIntent,
		)
	}
}

@Composable
private fun ProfileBody(
	content: ProfileStore.State.Content,
	onIntent: (ProfileStore.Intent) -> Unit,
	devEnabled: Boolean,
	networkModeName: String?,
) {
	val snackBarHostState = remember { SnackbarHostState() }

	SuccessSnackBarEffect(
		show = content.photoSaved,
		message = stringResource(R.string.profile_photo_saved),
		snackBarHostState = snackBarHostState,
		onConsumed = {
			onIntent(ProfileStore.Intent.DismissPhotoSaved)
		},
	)

	Box(
		modifier = Modifier
			.fillMaxSize()
			.testTag(ProfileTags.ROOT),
	) {
		Column(
			modifier = Modifier
				.fillMaxSize()
				.background(palette.page),
		) {
			ProfileList(
				content = content,
				onIntent = onIntent,
				devEnabled = devEnabled,
				networkModeName = networkModeName,
			)
		}

		MUiSnackbarHost(
			snackBarHostState = snackBarHostState,
			modifier = Modifier
				.align(Alignment.BottomCenter)
				.padding(
					horizontal = 16.dp,
					vertical = 24.dp
				),
		)
	}
}

@Composable
private fun ColumnScope.ProfileList(
	content: ProfileStore.State.Content,
	onIntent: (ProfileStore.Intent) -> Unit,
	devEnabled: Boolean,
	networkModeName: String?,
) {
	Column(
		modifier = Modifier
			.weight(1f)
			.fillMaxWidth()
			.verticalScroll(rememberScrollState())
			.padding(
				start = 16.dp,
				end = 16.dp,
				top = 8.dp,
				bottom = 16.dp
			),
		verticalArrangement = Arrangement.spacedBy(12.dp),
	) {
		ProfileHeader()

		IdentityCard(
			content = content,
			onIntent = onIntent,
		)

		CorporateFacts(
			content = content,
			onIntent = onIntent,
		)

		AppearanceBlock(
			version = appVersion(),
			content = content,
			devEnabled = devEnabled,
			networkModeName = networkModeName,
			onIntent = onIntent,
		)

		LogoutRow(onIntent = onIntent)
	}
}

@Composable
private fun ProfileHeader() {
	Text(
		text = stringResource(R.string.profile_title),
		style = MeridianType.titleCard,
		color = palette.textPrimary,
		modifier = Modifier
			.fillMaxWidth()
			.padding(vertical = 4.dp)
			.testTag(ProfileTags.TITLE),
	)
}

@Composable
private fun LogoutRow(onIntent: (ProfileStore.Intent) -> Unit) {
	var confirm by remember { mutableStateOf(false) }

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(20.dp))
			.background(palette.surface)
			.testTag(ProfileTags.LOGOUT)
			.clickable { confirm = true }
			.padding(
				start = 16.dp,
				end = 14.dp,
				top = 14.dp,
				bottom = 14.dp
			),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Text(
			text = stringResource(R.string.profile_logout),
			style = MeridianType.bodyDefault,
			color = palette.statusError,
			modifier = Modifier.weight(1f),
		)

		Image(
			painter = painterResource(UiR.drawable.ic_chevron_right),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.statusError),
			modifier = Modifier.size(18.dp),
		)
	}

	if (confirm) {
		LogoutDialog(
			onIntent = onIntent,
			onDismiss = { confirm = false },
		)
	}
}

@Composable
private fun LogoutDialog(
	onIntent: (ProfileStore.Intent) -> Unit,
	onDismiss: () -> Unit,
) {
	MUiDialog(
		model = MUiDialogModel(
			type = MUiDialogType.Basic,
			title = stringResource(R.string.profile_logout_title),
			message = "",
			cancel = stringResource(R.string.profile_logout_cancel),
			confirm = stringResource(R.string.profile_logout_confirm),
			options = emptyList(),
			selectedOption = 0,
			fieldLabel = "",
			fieldValue = "",
		),
		onDismiss = onDismiss,
		onCancel = onDismiss,
		onConfirm = {
			onDismiss()
			onIntent(ProfileStore.Intent.Logout)
		},
		onOptionSelected = {},
	)
}

@Composable
private fun appVersion(): String {
	val context = LocalContext.current

	return remember(context) { context.packageVersion() }
}

private fun Context.packageVersion(): String {
	val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
		packageManager.getPackageInfo(
			packageName,
			PackageManager.PackageInfoFlags.of(0),
		)
	} else {
		@Suppress("DEPRECATION")
		packageManager.getPackageInfo(packageName, 0)
	}

	return info.versionName.orEmpty()
}