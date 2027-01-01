package com.nmichail.meridian.features.authorization.signin.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.ui.button.MUiButton
import com.nmichail.meridian.component.ui.button.model.MUiButtonModel
import com.nmichail.meridian.component.ui.button.model.MUiButtonStyle
import com.nmichail.meridian.component.ui.validation.passwordErrorMessage
import com.nmichail.meridian.component.ui.validation.usernameErrorMessage
import com.nmichail.meridian.component.ui.effect.DismissKeyboardOnDispose
import com.nmichail.meridian.component.ui.theme.palette
import kotlinx.coroutines.flow.StateFlow
import com.nmichail.meridian.component.ui.field.MUiTextField
import com.nmichail.meridian.component.ui.field.model.MUiFieldIcon
import com.nmichail.meridian.component.ui.field.model.MUiTextFieldModel
import com.nmichail.meridian.component.ui.text.MUiBodyDefaultText
import com.nmichail.meridian.component.ui.text.MUiCaptionSmallText
import com.nmichail.meridian.component.ui.text.MUiDisplayAuthText
import com.nmichail.meridian.core.validation.password.PasswordValidationItem
import com.nmichail.meridian.core.validation.username.UsernameValidationItem
import com.nmichail.meridian.features.authorization.signin.R
import com.nmichail.meridian.features.authorization.signin.presentation.SignInStore

@Composable
fun SignInScreen(
	state: StateFlow<SignInStore.State>,
	onIntent: (SignInStore.Intent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()

	DismissKeyboardOnDispose()
	when (val current = uiState) {
		SignInStore.State.Initial -> SignInInitialForm(onIntent = onIntent)

		is SignInStore.State.Form -> SignInForm(
			state = current,
			onIntent = onIntent,
		)
	}
}

@Composable
private fun SignInInitialForm(onIntent: (SignInStore.Intent) -> Unit) {
	SignInForm(
		state = SignInStore.State.Content(
			username = UsernameValidationItem(),
			password = PasswordValidationItem(),
		),
		onIntent = onIntent,
	)
}

@Composable
private fun SignInForm(
	state: SignInStore.State.Form,
	onIntent: (SignInStore.Intent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.canvas)
			.verticalScroll(rememberScrollState())
			.padding(horizontal = 24.dp, vertical = 32.dp),
		verticalArrangement = Arrangement.spacedBy(16.dp),
	) {
		MUiDisplayAuthText(text = stringResource(R.string.sign_in_title))

		SignInUsernameField(
			state = state,
			onIntent = onIntent,
		)

		SignInPasswordField(
			state = state,
			onIntent = onIntent,
		)

		SignInError(state = state)

		MUiButton(
			model = MUiButtonModel(
				style = MUiButtonStyle.Primary,
				label = stringResource(R.string.sign_in_submit),
			),
			onClick = {
				onIntent(SignInStore.Intent.Submit)
			},
		)

		SignInLinks(onIntent = onIntent)
	}
}

@Composable
private fun SignInUsernameField(
	state: SignInStore.State.Form,
	onIntent: (SignInStore.Intent) -> Unit,
) {
	MUiTextField(
		model = MUiTextFieldModel(
			icon = MUiFieldIcon.None,
			value = state.username.data,
			placeholder = stringResource(R.string.sign_in_login),
			error = stringResource(id = usernameErrorMessage(state = state.username.validationState)),
			outlined = true,
		),
		onValueChange = {
			onIntent(SignInStore.Intent.ChangeUsername(it))
		},
	)
}

@Composable
private fun SignInPasswordField(
	state: SignInStore.State.Form,
	onIntent: (SignInStore.Intent) -> Unit,
) {
	MUiTextField(
		model = MUiTextFieldModel(
			icon = MUiFieldIcon.None,
			value = state.password.data,
			placeholder = stringResource(R.string.sign_in_password),
			error = stringResource(id = passwordErrorMessage(state = state.password.validationState)),
			secret = true,
			outlined = true,
		),
		onValueChange = {
			onIntent(SignInStore.Intent.ChangePassword(it))
		},
	)
}

@Composable
private fun SignInError(state: SignInStore.State.Form) {
	if (state is SignInStore.State.Error) {
		MUiCaptionSmallText(
			text = stringResource(state.message),
			color = MaterialTheme.colorScheme.error,
		)
	}
}

@Composable
private fun SignInLinks(onIntent: (SignInStore.Intent) -> Unit) {
	Column(
		modifier = Modifier.fillMaxWidth(),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(8.dp),
	) {
		MUiButton(
			model = MUiButtonModel(
				style = MUiButtonStyle.Text,
				label = stringResource(R.string.sign_in_create_account)
			),
			onClick = {
				onIntent(SignInStore.Intent.OpenRegistration)
			},
		)
		HorizontalDivider(color = palette.borderDefault)
		MUiBodyDefaultText(
			text = stringResource(R.string.sign_in_workspace),
			color = palette.textPrimary,
			textAlign = TextAlign.Center,
			modifier = Modifier
				.clickable {
					onIntent(SignInStore.Intent.OpenWorkspace)
				}
				.padding(8.dp),
		)
	}
}