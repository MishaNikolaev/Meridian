package com.nmichail.meridian.features.groups.info.presentation.compose.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.error.MUiErrorInPlace
import com.nmichail.meridian.component.ui.field.MUiTextField
import com.nmichail.meridian.component.ui.field.model.MUiFieldIcon
import com.nmichail.meridian.component.ui.field.model.MUiTextFieldModel
import com.nmichail.meridian.component.ui.text.highlightSearchMatch
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.groups.info.R
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoIntent
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoState
import com.nmichail.meridian.features.groups.info.presentation.file.GroupMate
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.component.ui.R as UiR

@Composable
internal fun GroupSearch(
	state: GroupInfoState.Content,
	query: String,
	corporate: Boolean,
	onIntent: (GroupInfoIntent) -> Unit,
) {
	val members = remember(state.mates) { state.mates.associateBy(GroupMate::userId) }
	val error = state.searchError

	Column(modifier = Modifier.fillMaxSize().background(palette.page)) {
		GroupSearchBar(query = query, onIntent = onIntent)

		when {
			state.searchLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
				CircularProgressIndicator(color = palette.accentPrimary)
			}

			error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
				MUiErrorInPlace(
					message = stringResource(error),
					retry = stringResource(UiR.string.error_retry),
					onRetry = { onIntent(GroupInfoIntent.OpenSearch) },
				)
			}

			query.isBlank() -> Unit
			state.searchResults.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
				Text(
					text = stringResource(R.string.group_search_empty),
					style = MeridianType.bodyDefault,
					color = palette.textSecondary,
				)
			}

			else -> LazyColumn(
				modifier = Modifier.fillMaxSize(),
				contentPadding = PaddingValues(horizontal = 16.dp),
			) {
				items(state.searchResults, key = ChatLine::id) { line ->
					SearchMessage(
						line = line,
						member = members[line.authorId],
						query = query,
						groupName = state.title,
						groupPhotoId = state.photo,
						onClick = { onIntent(GroupInfoIntent.OpenMessage(line.id, corporate)) },
					)
				}
			}
		}
	}
}

@Composable
private fun GroupSearchBar(query: String, onIntent: (GroupInfoIntent) -> Unit) {
	val focus = remember { FocusRequester() }
	val keyboard = LocalSoftwareKeyboardController.current

	LaunchedEffect(Unit) {
		focus.requestFocus()
		keyboard?.show()
	}

	Row(
		modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Image(
			painter = painterResource(UiR.drawable.ic_back),
			contentDescription = stringResource(UiR.string.error_back),
			modifier = Modifier.size(16.dp).clickable { onIntent(GroupInfoIntent.Back) },
			colorFilter = ColorFilter.tint(palette.textPrimary),
		)

		MUiTextField(
			model = MUiTextFieldModel(
				icon = MUiFieldIcon.Search,
				value = query,
				placeholder = stringResource(R.string.group_search_placeholder),
			),
			onValueChange = { value -> onIntent(GroupInfoIntent.ChangeSearchQuery(value)) },
			container = palette.field,
			focusRequester = focus,
			modifier = Modifier.weight(1f),
		)
	}
}

@Composable
private fun SearchMessage(
	line: ChatLine,
	member: GroupMate?,
	query: String,
	groupName: String,
	groupPhotoId: String,
	onClick: () -> Unit,
) {
	val author = line.author.orEmpty().ifBlank { member?.name.orEmpty() }.ifBlank { groupName }
	val authorPhotoId = line.authorPhoto.ifBlank { member?.photoId.orEmpty() }
	val showGroupPhoto = authorPhotoId.isBlank() && groupPhotoId.isNotBlank()

	Row(
		modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp),
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		PhotoFace(
			name = if (showGroupPhoto) groupName else author,
			photoId = authorPhotoId.ifBlank { groupPhotoId },
			size = 48.dp,
			corner = if (showGroupPhoto) 14.dp else 24.dp,
		)
		Column(
			modifier = Modifier.weight(1f),
			verticalArrangement = Arrangement.spacedBy(3.dp),
		) {
			Text(
				text = author,
				style = MeridianType.bodyName,
				color = palette.textPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)

			Text(
				text = highlightSearchMatch(line.text.ifBlank { line.fileName }, query, palette.accentPrimary),
				style = MeridianType.captionDefault.copy(fontSize = 15.sp, lineHeight = 20.sp),
				color = palette.textSecondary,
			)

			if (line.text.isNotBlank() && line.fileName.isNotBlank() && line.fileName != line.text) {
				Text(
					text = highlightSearchMatch(line.fileName, query, palette.accentPrimary),
					style = MeridianType.captionDefault,
					color = palette.textSecondary,
				)
			}
		}
	}
}