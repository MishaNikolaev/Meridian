package com.nmichail.meridian.features.search.presentation.compose

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.chip.MUiChip
import com.nmichail.meridian.component.ui.chip.model.MUiChipModel
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.features.search.R
import com.nmichail.meridian.features.search.presentation.SearchStore
import com.nmichail.meridian.features.search.presentation.SearchSection

@Composable
internal fun SearchChips(
	state: SearchStore.State.Content,
	onIntent: (SearchStore.Intent) -> Unit,
) {
	Row(
		modifier = Modifier
			.horizontalScroll(rememberScrollState())
			.padding(
				horizontal = 16.dp,
				vertical = 8.dp
			),
		horizontalArrangement = Arrangement.spacedBy(8.dp),
	) {
		SearchSection.entries.forEach { item ->
			MUiChip(
				model = MUiChipModel(
					label = stringResource(item.label()),
					selected = item == state.section,
				),
				onClick = {
					onIntent(SearchStore.Intent.ChangeSection(section = item))
				},
				textStyle = MeridianType.captionDefault.copy(fontWeight = FontWeight.Medium),
				horizontalPadding = 14.dp,
				verticalPadding = 8.dp,
			)
		}
	}
}

private fun SearchSection.label(): Int = when (this) {
	SearchSection.ALL    -> R.string.search_section_all
	SearchSection.CHATS  -> R.string.search_section_chats
	SearchSection.PEOPLE -> R.string.search_section_people
	SearchSection.TEXT   -> R.string.search_section_text
	SearchSection.FILES  -> R.string.search_section_files
}