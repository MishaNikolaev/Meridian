package com.nmichail.meridian.features.search.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.search.R
import com.nmichail.meridian.features.search.domain.entity.SearchPerson
import com.nmichail.meridian.features.search.presentation.SearchIntent

@Composable
internal fun SearchRecent(
	recent: List<String>,
	people: List<SearchPerson>,
	photoId: Map<String, String>,
	onIntent: (SearchIntent) -> Unit,
	modifier: Modifier = Modifier,
) {
	Column(
		modifier = modifier.verticalScroll(rememberScrollState()),
	) {
		if (recent.isNotEmpty()) {
			SectionLabel(stringResource(R.string.search_recent))
			recent.forEach { query ->
				RecentRow(
					query = query,
					onIntent = onIntent,
				)
			}
		}

		if (people.isNotEmpty()) {
			SectionLabel(stringResource(R.string.search_recent_people))
			RecentPeople(
				people = people,
				photoId = photoId,
				onIntent = onIntent,
			)
		}
	}
}

@Composable
internal fun SectionLabel(title: String) {
	Text(
		text = title,
		modifier = Modifier.padding(
			start = 16.dp,
			end = 16.dp,
			top = 8.dp,
			bottom = 6.dp
		),
		style = MeridianType.captionSmall.copy(
			fontWeight = FontWeight.SemiBold
		),
		color = palette.textSecondary,
	)
}

@Composable
private fun RecentRow(
	query: String,
	onIntent: (SearchIntent) -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable { onIntent(SearchIntent.OpenRecent(query = query)) }
			.padding(
				horizontal = 16.dp,
				vertical = 8.dp
			),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Image(
			painter = painterResource(R.drawable.ic_history),
			contentDescription = null,
			modifier = Modifier.size(20.dp),
			colorFilter = ColorFilter.tint(palette.textSecondary),
		)

		Text(
			text = query,
			modifier = Modifier.weight(1f),
			style = MeridianType.bodyDefault,
			color = palette.textPrimary,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
		)

		Image(
			painter = painterResource(UiR.drawable.ic_close),
			contentDescription = null,
			modifier = Modifier
				.size(14.dp)
				.clickable { onIntent(SearchIntent.RemoveRecent(query = query)) }
				.padding(1.dp),
			colorFilter = ColorFilter.tint(palette.textSecondary),
		)
	}
}

@Composable
private fun RecentPeople(
	people: List<SearchPerson>,
	photoId: Map<String, String>,
	onIntent: (SearchIntent) -> Unit,
) {
	LazyRow(
		modifier = Modifier
			.fillMaxWidth()
			.height(120.dp),
		contentPadding = PaddingValues(
			horizontal = 16.dp,
			vertical = 8.dp
		),
		horizontalArrangement = Arrangement.spacedBy(16.dp),
	) {
		items(
			items = people,
			key = { person -> "${person.id}:${person.userId}" },
		) { person ->
			PersonMark(
				person = person,
				photoId = photoId[person.userId].orEmpty(),
				onIntent = onIntent,
			)
		}
	}
}

@Composable
private fun PersonMark(
	person: SearchPerson,
	photoId: String,
	onIntent: (SearchIntent) -> Unit,
) {
	Column(
		horizontalAlignment = Alignment.CenterHorizontally,
		modifier = Modifier
			.width(104.dp)
			.clickable {
				onIntent(
					SearchIntent.OpenPerson(
						id = person.id,
						userId = person.userId,
						name = person.name,
						phone = person.phone,
						photo = person.photo,
						corporate = person.corporate,
					),
				)
			},
	) {
		SearchAvatar(
			name = person.name,
			photoId = photoId,
			photoUri = person.photo,
			userId = person.userId,
			onIntent = onIntent,
		)

		Text(
			text = person.name,
			modifier = Modifier.padding(top = 6.dp),
			style = MeridianType.captionSmall.copy(fontWeight = FontWeight.SemiBold),
			color = palette.textPrimary,
			textAlign = TextAlign.Center,
			maxLines = 2,
			overflow = TextOverflow.Ellipsis,
		)
	}
}