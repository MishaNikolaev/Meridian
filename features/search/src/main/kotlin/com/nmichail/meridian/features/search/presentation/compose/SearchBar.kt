package com.nmichail.meridian.features.search.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.search.R
import com.nmichail.meridian.features.search.presentation.SearchStore

@Composable
internal fun SearchBar(
	state: SearchStore.State,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(
				start = 16.dp,
				end = 16.dp,
				top = 8.dp,
				bottom = 4.dp
			),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Image(
			painter = painterResource(UiR.drawable.ic_back),
			contentDescription = null,
			modifier = Modifier
				.size(16.dp)
				.clickable { onIntent(SearchStore.Intent.NavigateBack) },
			colorFilter = ColorFilter.tint(palette.textPrimary),
		)

		SearchField(
			state = state,
			onIntent = onIntent,
			modifier = Modifier.weight(1f),
		)
	}
}

@Composable
private fun SearchField(
	state: SearchStore.State,
	onIntent: (SearchStore.Intent) -> Unit,
	modifier: Modifier = Modifier,
) {
	val query = when (state) {
		is SearchStore.State.Content -> state.query
		else                         -> ""
	}
	val focus = remember { FocusRequester() }
	val keyboard = LocalSoftwareKeyboardController.current

	LaunchedEffect(Unit) {
		focus.requestFocus()
		keyboard?.show()
	}

	BasicTextField(
		value = query,
		onValueChange = { onIntent(SearchStore.Intent.ChangeQuery(query = it)) },
		modifier = modifier.focusRequester(focus),
		textStyle = MeridianType.bodyRegular.copy(color = palette.textPrimary),
		cursorBrush = SolidColor(palette.accentButton),
		singleLine = true,
		keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
		keyboardActions = KeyboardActions(
			onSearch = { onIntent(SearchStore.Intent.Submit) },
		),
		decorationBox = { inner ->
			FieldBox(
				state = state,
				onIntent = onIntent,
				inner = inner,
			)
		},
	)
}

@Composable
private fun FieldBox(
	state: SearchStore.State,
	onIntent: (SearchStore.Intent) -> Unit,
	inner: @Composable () -> Unit,
) {
	val query = when (state) {
		is SearchStore.State.Content -> state.query
		else                         -> ""
	}

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(14.dp))
			.background(palette.field)
			.border(
				width = 1.5.dp,
				color = palette.accentButton,
				shape = RoundedCornerShape(14.dp),
			)
			.padding(
				horizontal = 16.dp,
				vertical = 15.dp
			),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(10.dp),
	) {
		Image(
			painter = painterResource(UiR.drawable.ic_search),
			contentDescription = null,
			modifier = Modifier.size(20.dp),
			colorFilter = ColorFilter.tint(palette.textSecondary),
		)

		FieldValue(
			state = state,
			inner = inner,
			modifier = Modifier.weight(1f),
		)

		if (query.isNotEmpty()) {
			Image(
				painter = painterResource(UiR.drawable.ic_close),
				contentDescription = null,
				modifier = Modifier
					.size(16.dp)
					.clickable { onIntent(SearchStore.Intent.ChangeQuery(query = "")) }
					.padding(2.dp),
				colorFilter = ColorFilter.tint(palette.textSecondary),
			)
		}
	}
}

@Composable
private fun FieldValue(
	state: SearchStore.State,
	inner: @Composable () -> Unit,
	modifier: Modifier = Modifier,
) {
	val query = when (state) {
		is SearchStore.State.Content -> state.query
		else                         -> ""
	}

	Box(modifier = modifier) {
		if (query.isEmpty()) {
			Text(
				text = stringResource(R.string.search_placeholder),
				style = MeridianType.bodyRegular,
				color = palette.textTertiary,
				maxLines = 1,
			)
		}
		inner()
	}
}