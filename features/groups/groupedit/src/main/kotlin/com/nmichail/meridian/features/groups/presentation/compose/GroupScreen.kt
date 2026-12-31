package com.nmichail.meridian.features.groups.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.StateFlow
import com.nmichail.meridian.component.ui.button.MUiButton
import com.nmichail.meridian.component.ui.button.model.MUiButtonModel
import com.nmichail.meridian.component.ui.button.model.MUiButtonStyle
import com.nmichail.meridian.component.ui.validation.displayNameErrorMessage
import com.nmichail.meridian.component.ui.field.MUiTextField
import com.nmichail.meridian.component.ui.field.model.MUiFieldIcon
import com.nmichail.meridian.component.ui.field.model.MUiTextFieldModel
import com.nmichail.meridian.component.ui.text.MUiCaptionDefaultText
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.groups.R
import com.nmichail.meridian.features.groups.presentation.GroupStore
import com.nmichail.meridian.component.ui.R as UiR

@Composable
internal fun GroupScreen(
	state: StateFlow<GroupStore.State>,
	onIntent: (GroupStore.Intent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()

	when (val current = uiState) {
		GroupStore.State.Initial -> return

		is GroupStore.State.Loading -> GroupLoading(
			state = current,
			onIntent = onIntent,
		)

		is GroupStore.State.Content -> GroupContent(
			state = current,
			onIntent = onIntent,
		)

		is GroupStore.State.Error -> GroupError(
			state = current,
			onIntent = onIntent,
		)
	}
}

@Composable
private fun GroupBar(
	onIntent: (GroupStore.Intent) -> Unit,
) {
	val border = palette.borderDefault

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(palette.bar)
			.drawBehind {
				val stroke = 1.dp.toPx()

				drawLine(
					border,
					Offset(
						0f,
						size.height
					),
					Offset(
						size.width,
						size.height
					),
					stroke,
				)
			}
			.padding(
				horizontal = 16.dp,
				vertical = 14.dp
			),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Image(
			painter = painterResource(UiR.drawable.ic_back),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textPrimary),
			modifier = Modifier
				.size(16.dp)
				.clickable {
					onIntent(GroupStore.Intent.NavigateBack)
				},
		)
	}
}

@Composable
private fun GroupLoading(
	state: GroupStore.State.Loading,
	onIntent: (GroupStore.Intent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		GroupBar(onIntent = onIntent)

		Column(
			modifier = Modifier
				.weight(1f)
				.fillMaxWidth()
				.verticalScroll(rememberScrollState())
				.padding(
					start = 16.dp,
					end = 16.dp,
					top = 24.dp,
					bottom = 16.dp
				),
			verticalArrangement = Arrangement.spacedBy(12.dp),
		) {
			GroupPhoto(
				state = state,
				onPhoto = { bytes, type ->
					onIntent(
						GroupStore.Intent.InstallPhoto(
							bytes = bytes,
							type = type
						)
					)
				},
			)

			GroupFields(
				state = state.content,
				onIntent = onIntent,
			)
		}

		GroupSubmit(onIntent = onIntent)
	}
}

@Composable
private fun GroupContent(
	state: GroupStore.State.Content,
	onIntent: (GroupStore.Intent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		GroupBar(onIntent = onIntent)

		Column(
			modifier = Modifier
				.weight(1f)
				.fillMaxWidth()
				.verticalScroll(rememberScrollState())
				.padding(
					start = 16.dp,
					end = 16.dp,
					top = 24.dp,
					bottom = 16.dp
				),
			verticalArrangement = Arrangement.spacedBy(12.dp),
		) {
			GroupPhoto(
				state = state,
				onPhoto = { bytes, type ->
					onIntent(
						GroupStore.Intent.InstallPhoto(
							bytes = bytes,
							type = type
						)
					)
				},
			)

			GroupFields(
				state = state,
				onIntent = onIntent,
			)
		}

		GroupSubmit(onIntent = onIntent)
	}
}

@Composable
private fun GroupError(
	state: GroupStore.State.Error,
	onIntent: (GroupStore.Intent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		GroupBar(onIntent = onIntent)

		Column(
			modifier = Modifier
				.weight(1f)
				.fillMaxWidth()
				.verticalScroll(rememberScrollState())
				.padding(
					start = 16.dp,
					end = 16.dp,
					top = 24.dp,
					bottom = 16.dp
				),
			verticalArrangement = Arrangement.spacedBy(12.dp),
		) {
			GroupPhoto(
				state = state,
				onPhoto = { bytes, type ->
					onIntent(
						GroupStore.Intent.InstallPhoto(
							bytes = bytes,
							type = type
						)
					)
				},
			)

			GroupFields(
				state = state.content,
				onIntent = onIntent,
			)
		}

		GroupSubmit(
			state = state,
			onIntent = onIntent,
		)
	}
}

@Composable
private fun GroupFields(
	state: GroupStore.State.Content,
	onIntent: (GroupStore.Intent) -> Unit,
) {
	Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
		MUiTextField(
			model = MUiTextFieldModel(
				icon = MUiFieldIcon.None,
				value = state.title.data,
				label = stringResource(R.string.group_field_name),
				error = stringResource(
					id = displayNameErrorMessage(
						state = state.title.validationState
					)
				),
			),
			onValueChange = {
				onIntent(GroupStore.Intent.ChangeTitle(title = it))
			},
			container = palette.surface,
			stroke = palette.borderDefault,
		)

		MUiTextField(
			model = MUiTextFieldModel(
				icon = MUiFieldIcon.None,
				value = state.description,
				label = stringResource(R.string.group_field_description),
			),
			onValueChange = {
				onIntent(GroupStore.Intent.ChangeDescription(description = it))
			},
			container = palette.surface,
			stroke = palette.borderDefault,
		)
	}
}

@Composable
private fun GroupSubmit(
	onIntent: (GroupStore.Intent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.padding(
				start = 16.dp,
				end = 16.dp,
				bottom = 16.dp
			),
	) {
		MUiButton(
			model = MUiButtonModel(
				style = MUiButtonStyle.Primary,
				label = stringResource(R.string.group_save),
			),
			onClick = {
				onIntent(GroupStore.Intent.Submit)
			},
			modifier = Modifier.fillMaxWidth(),
		)
	}
}

@Composable
private fun GroupSubmit(
	state: GroupStore.State.Error,
	onIntent: (GroupStore.Intent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.padding(
				start = 16.dp,
				end = 16.dp,
				bottom = 16.dp
			),
		verticalArrangement = Arrangement.spacedBy(8.dp),
	) {
		MUiCaptionDefaultText(
			text = stringResource(state.message),
			color = palette.statusError,
		)

		MUiButton(
			model = MUiButtonModel(
				style = MUiButtonStyle.Primary,
				label = stringResource(R.string.group_save),
			),
			onClick = {
				onIntent(GroupStore.Intent.Submit)
			},
			modifier = Modifier.fillMaxWidth(),
		)
	}
}