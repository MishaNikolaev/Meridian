package com.nmichail.meridian.features.calls.catalog.presentation.compose.list

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.calls.catalog.R
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRecord
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private const val MINUTE = 60

@Composable
internal fun HistoryPage(
	rows: List<CallRecord>,
	emptyMessage: Int,
	onCall: (CallRecord) -> Unit,
) {
	if (rows.isEmpty()) {
		Text(
			text = stringResource(emptyMessage),
			style = MeridianType.bodyDefault,
			color = palette.textSecondary,
			textAlign = TextAlign.Center,
			modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp),
		)
		return
	}

	Column {
		rows.forEach { row -> HistoryRow(row = row, onCall = onCall) }
	}
}

@Composable
private fun HistoryRow(row: CallRecord, onCall: (CallRecord) -> Unit) {
	val missed = row.phase == CallPhase.MISSED || row.phase == CallPhase.DECLINED
	val name = row.title.ifBlank { stringResource(R.string.calls_history_fallback) }
	val time = historyTime(row.startedAt)
	val detail = historyDetail(row = row)

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(palette.canvas)
			.clickable { onCall(row) }
			.padding(horizontal = 16.dp, vertical = 8.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		PhotoFace(
			name = name,
			photoId = row.photoId,
			size = 48.dp,
			style = MeridianType.captionSmall,
		)
		Column(
			modifier = Modifier.weight(1f),
			verticalArrangement = Arrangement.spacedBy(3.dp),
		) {
			HistoryName(name = name, time = time)
			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(5.dp),
			) {
				Image(
					painter = painterResource(historyIcon(row)),
					contentDescription = null,
					modifier = Modifier.size(14.dp),
				)
				Text(
					text = detail,
					style = MeridianType.captionDefault,
					color = if (missed) palette.statusError else palette.textSecondary,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
			}
		}
	}
}

@Composable
private fun HistoryName(name: String, time: String) {
	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(6.dp),
	) {
		Image(
			painter = painterResource(UiR.drawable.ic_building),
			contentDescription = null,
			modifier = Modifier.size(14.dp),
		)
		Text(
			text = name,
			style = MeridianType.bodyDefault,
			color = palette.textPrimary,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f),
		)
		Text(
			text = time,
			style = MeridianType.captionSmall,
			color = palette.textSecondary,
		)
	}
}

@Composable
private fun historyTime(startedAt: String): String {
	val instant = startedAt.toInstantOrNull() ?: return stringResource(R.string.calls_history_unknown)
	val zone = ZoneId.systemDefault()
	val local = instant.atZone(zone)
	val today = LocalDate.now(zone)
	return when (local.toLocalDate()) {
		today -> stringResource(R.string.calls_history_clock, local.hour, local.minute)
		today.minusDays(1) -> stringResource(R.string.calls_history_yesterday)
		else -> stringResource(
			R.string.calls_history_day,
			local.dayOfMonth,
			stringArrayResource(R.array.calls_history_months)[local.monthValue - 1],
		)
	}
}

@Composable
private fun historyDetail(row: CallRecord): String {
	val base = stringResource(historyLabel(row))
	if (row.phase == CallPhase.RINGING || row.phase == CallPhase.ACCEPTED) {
		return stringResource(R.string.calls_history_live)
	}
	val start = row.startedAt.toInstantOrNull() ?: return base
	val end = row.endedAt?.toInstantOrNull() ?: return base
	val seconds = Duration.between(start, end).seconds.coerceAtLeast(0)
	val wholeMinutes = seconds / MINUTE
	val hours = (wholeMinutes / MINUTE).toInt()
	val minutes = (wholeMinutes % MINUTE).toInt()
	val rest = (seconds % MINUTE).toInt()
	return if (hours > 0) {
		stringResource(R.string.calls_history_span_long, base, hours, minutes, rest)
	} else {
		stringResource(R.string.calls_history_span, base, minutes, rest)
	}
}

private fun historyLabel(row: CallRecord): Int {
	val group = row.chatType == ChatType.GROUP || row.chatType == ChatType.CHANNEL
	return when {
		row.phase == CallPhase.MISSED -> R.string.calls_history_missed
		row.phase == CallPhase.DECLINED -> R.string.calls_history_declined
		group -> R.string.calls_history_group
		row.outgoing -> R.string.calls_history_outgoing
		else -> R.string.calls_history_incoming
	}
}

private fun historyIcon(row: CallRecord): Int {
	val group = row.chatType == ChatType.GROUP || row.chatType == ChatType.CHANNEL
	return when {
		row.phase == CallPhase.MISSED || row.phase == CallPhase.DECLINED -> R.drawable.ic_call_missed
		group || !row.outgoing -> R.drawable.ic_call_in
		else -> R.drawable.ic_call_out
	}
}

private fun String.toInstantOrNull(): Instant? =
	try {
		Instant.parse(this)
	} catch (_: Exception) {
		null
	}
