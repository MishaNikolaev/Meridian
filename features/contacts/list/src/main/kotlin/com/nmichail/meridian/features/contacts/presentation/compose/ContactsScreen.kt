package com.nmichail.meridian.features.contacts.presentation.compose

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.ui.button.MUiButton
import com.nmichail.meridian.component.ui.button.model.MUiButtonModel
import com.nmichail.meridian.component.ui.button.model.MUiButtonStyle
import com.nmichail.meridian.component.ui.effect.LiveDataEffect
import com.nmichail.meridian.component.ui.error.MUiErrorInPlace
import com.nmichail.meridian.component.ui.snackbar.MUiSnackbarHost
import com.nmichail.meridian.component.ui.snackbar.showErrorSnackBar
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.SelectedTheme
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.contacts.R
import com.nmichail.meridian.features.contacts.presentation.ContactsEvent
import com.nmichail.meridian.features.contacts.presentation.ContactsIntent
import com.nmichail.meridian.features.contacts.presentation.ContactsState
import com.nmichail.meridian.component.ui.R as UiR
import kotlinx.coroutines.flow.StateFlow

@Composable
fun ContactsScreen(
	state: StateFlow<ContactsState>,
	event: LiveData<ContactsEvent>,
	onIntent: (ContactsIntent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()
	val context = LocalContext.current
	val snackBarHostState = remember { SnackbarHostState() }
	var permitted by remember {
		mutableStateOf(
			ContextCompat.checkSelfPermission(
				context,
				Manifest.permission.READ_CONTACTS,
			) == PackageManager.PERMISSION_GRANTED,
		)
	}

	ContactsLoad(permitted = permitted, onIntent = onIntent)

	ContactsEvents(
		event = event,
		snackBarHostState = snackBarHostState,
	)

	val ground = if (SelectedTheme.isDarkTheme()) palette.page else palette.surface

	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(ground),
	) {
		Column(modifier = Modifier.fillMaxSize()) {
			if (!permitted || uiState !is ContactsState.Content) {
				ContactsBar()
			}

			if (permitted) {
				ContactsBody(
					state = uiState,
					onIntent = onIntent,
				)
			} else {
				PermissionNotice(
					onGranted = { permitted = true },
					modifier = Modifier.weight(1f),
				)
			}
		}

		MUiSnackbarHost(
			snackBarHostState = snackBarHostState,
			modifier = Modifier
				.align(Alignment.BottomCenter)
				.padding(horizontal = 16.dp, vertical = 24.dp),
		)
	}
}

@Composable
private fun ContactsLoad(
	permitted: Boolean,
	onIntent: (ContactsIntent) -> Unit,
) {
	val lifecycleOwner = LocalLifecycleOwner.current

	LaunchedEffect(permitted) {
		if (permitted) {
			onIntent(ContactsIntent.Load)
		}
	}

	DisposableEffect(lifecycleOwner, permitted) {
		val observer = LifecycleEventObserver { _, event ->
			if (event == Lifecycle.Event.ON_RESUME && permitted) {
				onIntent(ContactsIntent.Load)
			}
		}

		lifecycleOwner.lifecycle.addObserver(observer)
		onDispose {
			lifecycleOwner.lifecycle.removeObserver(observer)
		}
	}
}

@Composable
private fun ContactsEvents(
	event: LiveData<ContactsEvent>,
	snackBarHostState: SnackbarHostState,
) {
	val context = LocalContext.current
	LiveDataEffect(event) { value ->
		val message = when (value) {
			ContactsEvent.CannotWriteSelf -> R.string.contacts_write_self
			is ContactsEvent.CannotOpenChat -> value.message
		}
		showErrorSnackBar(
			snackBarHostState = snackBarHostState,
			message = context.getString(message),
		)
	}
}

@Composable
private fun ColumnScope.ContactsBody(
	state: ContactsState,
	onIntent: (ContactsIntent) -> Unit,
) {
	when (state) {
		ContactsState.Initial,
		ContactsState.Loading,
		-> Unit

		is ContactsState.Error -> Box(
			modifier = Modifier
				.weight(1f)
				.fillMaxWidth()
				.padding(horizontal = 24.dp),
			contentAlignment = Alignment.Center,
		) {
			MUiErrorInPlace(
				message = stringResource(state.message),
				retry = stringResource(UiR.string.error_retry),
				onRetry = { onIntent(ContactsIntent.Load) },
			)
		}

		is ContactsState.Content -> ContactsContent(
			state = state,
			onIntent = onIntent,
			modifier = Modifier.weight(1f),
		)
	}
}

@Composable
private fun PermissionNotice(
	onGranted: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val permission = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.RequestPermission(),
	) { granted ->
		if (granted) {
			onGranted()
		}
	}

	Column(
		modifier = modifier
			.fillMaxWidth()
			.padding(horizontal = 24.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
	) {
		Text(
			text = stringResource(R.string.contacts_permission),
			style = MeridianType.bodyRegular,
			color = palette.textSecondary,
			textAlign = TextAlign.Center,
		)

		MUiButton(
			model = MUiButtonModel(
				style = MUiButtonStyle.Primary,
				label = stringResource(R.string.contacts_permission_allow),
			),
			onClick = { permission.launch(Manifest.permission.READ_CONTACTS) },
		)
	}
}