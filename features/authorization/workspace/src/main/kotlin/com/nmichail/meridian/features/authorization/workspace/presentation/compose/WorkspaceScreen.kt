package com.nmichail.meridian.features.authorization.workspace.presentation.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.ui.theme.palette
import kotlinx.coroutines.flow.StateFlow
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.button.MUiButton
import com.nmichail.meridian.component.ui.effect.DismissKeyboardOnDispose
import com.nmichail.meridian.component.ui.button.model.MUiButtonModel
import com.nmichail.meridian.component.ui.button.model.MUiButtonStyle
import com.nmichail.meridian.component.ui.snackbar.MUiSnackbarHost
import com.nmichail.meridian.component.ui.snackbar.showErrorSnackBar
import com.nmichail.meridian.component.ui.field.MUiTextField
import com.nmichail.meridian.component.ui.field.model.MUiFieldIcon
import com.nmichail.meridian.component.ui.field.model.MUiTextFieldModel
import com.nmichail.meridian.component.ui.text.MUiBodyRegularText
import com.nmichail.meridian.component.ui.text.MUiDisplayAuthText
import com.nmichail.meridian.features.authorization.workspace.R
import com.nmichail.meridian.features.authorization.workspace.presentation.WorkspaceStore

@Composable
fun WorkspaceScreen(
	state: StateFlow<WorkspaceStore.State>,
	onIntent: (WorkspaceStore.Intent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()

	val snackBarHostState = remember { SnackbarHostState() }

	WorkspaceAlerts(
		state = uiState,
		snackBarHostState = snackBarHostState,
		onIntent = onIntent,
	)

	DismissKeyboardOnDispose()

	Box(
		modifier = Modifier
			.fillMaxSize()
			.testTag(WorkspaceTags.ROOT),
	) {
		WorkspaceBody(
			state = uiState,
			onIntent = onIntent,
		)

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
private fun WorkspaceAlerts(
	state: WorkspaceStore.State,
	snackBarHostState: SnackbarHostState,
	onIntent: (WorkspaceStore.Intent) -> Unit,
) {
	val context = LocalContext.current
	val scope = rememberCoroutineScope()

	LaunchedEffect(state) {
		val error = state as? WorkspaceStore.State.Error ?: return@LaunchedEffect

		scope.showErrorSnackBar(
			snackBarHostState = snackBarHostState,
			message = context.getString(error.message),
		)
		onIntent(WorkspaceStore.Intent.DismissError)
	}
}

@Composable
private fun WorkspaceBody(
	state: WorkspaceStore.State,
	onIntent: (WorkspaceStore.Intent) -> Unit,
) {
	when (state) {
		is WorkspaceStore.State.Initial -> WorkspaceForm(
			state = WorkspaceStore.State.Content(
				host = "",
				email = "",
				password = "",
				devEnabled = state.devEnabled,
				submitting = false,
			),
			onIntent = onIntent,
		)

		is WorkspaceStore.State.Loading -> WorkspaceForm(
			state = WorkspaceStore.State.Content(
				host = state.host,
				email = state.email,
				password = state.password,
				devEnabled = state.devEnabled,
				submitting = true,
			),
			onIntent = onIntent,
		)

		is WorkspaceStore.State.Content -> WorkspaceForm(
			state = state,
			onIntent = onIntent,
		)

		is WorkspaceStore.State.Error   -> WorkspaceForm(
			state = WorkspaceStore.State.Content(
				host = state.host,
				email = state.email,
				password = state.password,
				devEnabled = state.devEnabled,
				submitting = false,
			),
			onIntent = onIntent,
		)
	}
}

@Composable
private fun WorkspaceForm(
	state: WorkspaceStore.State.Content,
	onIntent: (WorkspaceStore.Intent) -> Unit,
) {
	BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
		val formHeight = maxHeight

		Column(
			modifier = Modifier
				.fillMaxSize()
				.verticalScroll(rememberScrollState()),
		) {
			Column(
				modifier = Modifier
					.fillMaxWidth()
					.heightIn(min = formHeight)
					.padding(horizontal = 24.dp)
					.padding(top = 40.dp, bottom = 24.dp),
				verticalArrangement = Arrangement.spacedBy(16.dp),
			) {
				Row(
					modifier = Modifier.fillMaxWidth(),
					verticalAlignment = Alignment.Top,
				) {
					Box(modifier = Modifier.weight(1f)) {
						WorkspaceHeading()
					}

					if (state.devEnabled) {
						WorkspaceBuildModeButton(
							state = state,
							onIntent = onIntent,
						)
					}
				}

				Spacer(modifier = Modifier.height(12.dp))

				WorkspaceFields(
					state = state,
					onIntent = onIntent,
				)

				Spacer(modifier = Modifier.weight(1f))

				WorkspaceActions(onIntent = onIntent)
			}
		}
	}
}

@Composable
private fun WorkspaceBuildModeButton(
	state: WorkspaceStore.State.Content,
	onIntent: (WorkspaceStore.Intent) -> Unit,
) {
	IconButton(
		onClick = {
			onIntent(WorkspaceStore.Intent.OpenNetworkSelection)
		},
		enabled = !state.submitting,
	) {
		Icon(
			painter = painterResource(R.drawable.ic_workspace_settings),
			contentDescription = stringResource(UiR.string.build_modes_title),
			tint = palette.textSecondary,
			modifier = Modifier.size(22.dp),
		)
	}
}

@Composable
private fun WorkspaceFields(
	state: WorkspaceStore.State.Content,
	onIntent: (WorkspaceStore.Intent) -> Unit,
) {
	MUiTextField(
		model = MUiTextFieldModel(
			icon = MUiFieldIcon.Building,
			label = stringResource(R.string.workspace_host),
			value = state.host,
			outlined = true,
		),
		onValueChange = {
			onIntent(WorkspaceStore.Intent.ChangeHost(it))
		},
	)

	MUiTextField(
		model = MUiTextFieldModel(
			icon = MUiFieldIcon.Mail,
			label = stringResource(R.string.workspace_email),
			value = state.email,
			email = true,
			outlined = true,
		),
		onValueChange = {
			onIntent(WorkspaceStore.Intent.ChangeEmail(it))
		},
	)

	MUiTextField(
		model = MUiTextFieldModel(
			icon = MUiFieldIcon.None,
			label = stringResource(R.string.workspace_password),
			value = state.password,
			secret = true,
			outlined = true,
		),
		onValueChange = {
			onIntent(WorkspaceStore.Intent.ChangePassword(it))
		},
	)
}

@Composable
private fun WorkspaceActions(
	onIntent: (WorkspaceStore.Intent) -> Unit,
	modifier: Modifier = Modifier,
) {
	Column(
		modifier = modifier.fillMaxWidth(),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(16.dp),
	) {
		MUiButton(
			model = MUiButtonModel(
				style = MUiButtonStyle.Primary,
				label = stringResource(R.string.workspace_submit)
			),
			onClick = {
				onIntent(WorkspaceStore.Intent.Submit)
			},
		)

		ExternalAccountLinks(onIntent = onIntent)
	}
}

@Composable
private fun ExternalAccountLinks(onIntent: (WorkspaceStore.Intent) -> Unit) {
	Column(
		modifier = Modifier.fillMaxWidth(),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(4.dp),
	) {
		MUiButton(
			model = MUiButtonModel(
				style = MUiButtonStyle.Text,
				label = stringResource(R.string.workspace_external)
			),
			onClick = {
				onIntent(WorkspaceStore.Intent.OpenExternalSignIn)
			},
		)
	}
}

@Composable
private fun WorkspaceHeading() {
	val secondary = palette.textSecondary

	Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
		MUiDisplayAuthText(
			text = stringResource(R.string.workspace_title),
			modifier = Modifier.testTag(WorkspaceTags.TITLE),
		)

		MUiBodyRegularText(
			text = stringResource(R.string.workspace_hint),
			color = secondary,
		)
	}
}
