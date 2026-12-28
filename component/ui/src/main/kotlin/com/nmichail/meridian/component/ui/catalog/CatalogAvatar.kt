package com.nmichail.meridian.component.ui.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.R
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette

@Composable
fun CatalogAvatar(
	chatId: String,
	size: Dp = 48.dp,
	style: TextStyle = MeridianType.bodyName,
) {
	val look = catalogLook(chatId)

	Box(
		modifier = Modifier
			.size(size)
			.clip(CircleShape)
			.background(Brush.linearGradient(listOf(look.start, look.end))),
		contentAlignment = Alignment.Center,
	) {
		Text(
			text = stringResource(look.initials),
			style = style,
			color = palette.textOnAccent,
		)
	}
}

private data class CatalogLook(
	val initials: Int,
	val start: Color,
	val end: Color,
)

private fun catalogLook(chatId: String): CatalogLook = when (chatId) {
	"c1000001-0001-4000-8000-000000000001" -> CatalogLook(
		initials = R.string.catalog_info_initials,
		start = Color(color = 0xFF947115),
		end = Color(color = 0xFFB65410),
	)
	"c1000002-0001-4000-8000-000000000002" -> CatalogLook(
		initials = R.string.catalog_news_initials,
		start = Color(color = 0xFF4678B6),
		end = Color(color = 0xFF2563EB),
	)
	"c1000003-0001-4000-8000-000000000003" -> CatalogLook(
		initials = R.string.catalog_release_initials,
		start = Color(color = 0xFF7A65B6),
		end = Color(color = 0xFF7C3AED),
	)
	"c1000004-0001-4000-8000-000000000004" -> CatalogLook(
		initials = R.string.catalog_support_initials,
		start = Color(color = 0xFF1B7D71),
		end = Color(color = 0xFF0F766E),
	)
	"c1000005-0001-4000-8000-000000000005" -> CatalogLook(
		initials = R.string.catalog_knowledge_initials,
		start = Color(color = 0xFF475569),
		end = Color(color = 0xFF0F172A),
	)
	"c1000006-0001-4000-8000-000000000006" -> CatalogLook(
		initials = R.string.catalog_hr_initials,
		start = Color(color = 0xFFB25385),
		end = Color(color = 0xFFE11D48),
	)
	else -> CatalogLook(
		initials = R.string.catalog_info_initials,
		start = Color(color = 0xFF947115),
		end = Color(color = 0xFFB65410),
	)
}