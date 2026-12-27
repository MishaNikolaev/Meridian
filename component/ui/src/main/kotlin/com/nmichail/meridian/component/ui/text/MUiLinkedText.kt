package com.nmichail.meridian.component.ui.text

import android.text.SpannableString
import android.text.style.URLSpan
import android.text.util.Linkify
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.core.text.getSpans
import com.nmichail.meridian.component.ui.emoji.withSystemEmoji
import com.nmichail.meridian.core.validation.link.findWebLinks
import com.nmichail.meridian.core.validation.link.webLinkLabel
import kotlinx.coroutines.withTimeoutOrNull

private val conferenceLink = Regex("""(?i)(?:https?://)?meridian\.mtc\.ru/c/[A-Za-z0-9_-]+(?:\?[^\s)]*)?""")
private val mentionPattern = Regex("@[\\p{L}\\p{N}_]+")
private val markedMention = Regex("@\\{([0-9a-fA-F-]{36})\\|([^}]+)\\}")

@Composable
fun MUiLinkedText(
	text: String,
	style: TextStyle,
	modifier: Modifier,
	linkText: String?,
	textColor: Color,
	linkColor: Color,
	maxLines: Int,
	overflow: TextOverflow,
	onTextLayout: ((TextLayoutResult) -> Unit)?,
	mentionColor: Color?,
	onLinkClick: (String) -> Unit,
	onLinkLongClick: (String) -> Unit,
	onMentionClick: (String) -> Unit,
	selfId: String,
) {
	val layout = remember { LinkedLayout() }
	val clipboard = LocalClipboardManager.current
	val annotatedString = linkedMessage(
		text = text,
		linkText = linkText,
		linkColor = linkColor,
		mentionColor = mentionColor,
		selfId = selfId,
		onLinkClick = onLinkClick,
		onMentionClick = onMentionClick,
	)
	layout.annotated = annotatedString
	layout.onLongPress = { address ->
		clipboard.setText(AnnotatedString(address))
		onLinkLongClick(address)
	}

	Text(
		text = annotatedString,
		style = style,
		color = textColor,
		maxLines = maxLines,
		overflow = overflow,
		modifier = modifier.copyLinkOnLongPress(source = text, layout = layout),
		onTextLayout = { result ->
			layout.result = result
			onTextLayout?.invoke(result)
		},
	)
}

private fun linkedMessage(
	text: String,
	linkText: String?,
	linkColor: Color,
	mentionColor: Color?,
	selfId: String,
	onLinkClick: (String) -> Unit,
	onMentionClick: (String) -> Unit,
): AnnotatedString {
	val linkStyles = TextLinkStyles(
		style = SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline),
	)
	if (linkText != null) {
		return linkedPhrase(text, linkText, linkStyles, onLinkClick)
	}

	val linked = linkedText(text, linkStyles, mentionColor, selfId, onLinkClick, onMentionClick)
	val prefix = "Срок хранения до:"
	val builder = AnnotatedString.Builder(linked)
	var start = 0
	linked.text.split('\n').forEach { line ->
		if (line.startsWith(prefix)) {
			builder.addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, start + line.length)
		}
		start += line.length + 1
	}
	return builder.toAnnotatedString()
}

private data class TextLink(
	val address: String,
	val range: IntRange,
	val label: String
)

private fun linkedText(
	text: String,
	linkStyles: TextLinkStyles,
	mentionColor: Color?,
	selfId: String,
	onLinkClick: (String) -> Unit,
	onMentionClick: (String) -> Unit,
): AnnotatedString = AnnotatedString.Builder().apply {
	var offset = 0
	for (link in textLinks(text)) {
		if (link.range.first < offset) {
			continue
		}
		append(plainText(text.substring(offset, link.range.first), mentionColor, selfId, linkStyles, onMentionClick))
		withLink(LinkAnnotation.Clickable(link.address, linkStyles, { onLinkClick(link.address) })) {
			append(withSystemEmoji(link.label))
		}
		offset = link.range.last + 1
	}

	append(plainText(text.substring(offset), mentionColor, selfId, linkStyles, onMentionClick))
}.toAnnotatedString()

private fun textLinks(text: String): List<TextLink> {
	val web = findWebLinks(text).map { link ->
		val path = link.url.substringAfter("://").substringAfter('/')
		val label = when {
			!path.contains("api/gateway/recordings/")  -> null
			path.trimEnd('/').endsWith("/audio")       -> "аудио"
			path.trimEnd('/').endsWith("/video")       -> "видео"
			else                                       -> null
		}
		val prefix = label?.let { "$it: " }.orEmpty()
		val start = if (prefix.isNotEmpty() && text.substring(0, link.range.first).endsWith(prefix)) {
			link.range.first - prefix.length
		} else {
			link.range.first
		}
		TextLink(link.url, start..link.range.last, label ?: webLinkLabel(link.url))
	}
	val conferences = conferenceLink.findAll(text).map { match ->
		TextLink(match.value, match.range, webLinkLabel(match.value))
	}

	val spannable = SpannableString(text).apply { Linkify.addLinks(this, Linkify.EMAIL_ADDRESSES) }
	val emails = spannable.getSpans<URLSpan>().asSequence().map { span ->
		val range = spannable.getSpanStart(span) until spannable.getSpanEnd(span)
		TextLink(span.url.removePrefix("mailto:"), range, text.substring(range))
	}

	return (web + conferences + emails).sortedBy { link -> link.range.first }.toList()
}

private data class MentionHit(
	val range: IntRange,
	val label: String,
	val target: String,
	val mine: Boolean,
)

private fun mentionHits(text: String, selfId: String): List<MentionHit> {
	val marked = markedMention.findAll(text).map { match ->
		MentionHit(
			range = match.range,
			label = "@${match.groupValues[2]}",
			target = match.groupValues[1],
			mine = selfId.isNotBlank() && match.groupValues[1].equals(selfId, ignoreCase = true),
		)
	}
	val plain = mentionPattern.findAll(text).map { match ->
		MentionHit(
			range = match.range,
			label = match.value,
			target = match.value.removePrefix("@"),
			mine = false,
		)
	}
	return (marked + plain).sortedBy { hit -> hit.range.first }.toList()
}

private fun plainText(
	text: String,
	mentionColor: Color?,
	selfId: String,
	linkStyles: TextLinkStyles,
	onMentionClick: (String) -> Unit,
): AnnotatedString = AnnotatedString.Builder().apply {
	var offset = 0
	mentionHits(text, selfId).forEach { hit ->
		if (hit.range.first < offset) {
			return@forEach
		}
		append(withSystemEmoji(text.substring(offset, hit.range.first)))
		val style = SpanStyle(
			color = mentionColor ?: Color.Unspecified,
			fontWeight = if (hit.mine) FontWeight.Bold else null,
		)
		withLink(
			LinkAnnotation.Clickable(
				tag = hit.target,
				styles = if (mentionColor == null && !hit.mine) linkStyles else TextLinkStyles(style),
				linkInteractionListener = { onMentionClick(hit.target) },
			),
		) {
			append(hit.label)
		}
		offset = hit.range.last + 1
	}
	append(withSystemEmoji(text.substring(offset)))
}.toAnnotatedString()

private fun linkedPhrase(
	text: String,
	linkText: String,
	linkStyles: TextLinkStyles,
	onLinkClick: (String) -> Unit,
): AnnotatedString = AnnotatedString.Builder(text).apply {
	val start = text.indexOf(linkText, ignoreCase = true)

	if (start < 0) {
		return@apply
	}

	addLink(
		clickable = LinkAnnotation.Clickable(
			tag = linkText,
			styles = linkStyles,
			linkInteractionListener = { onLinkClick(linkText) },
		),
		start = start,
		end = start + linkText.length,
	)
}.toAnnotatedString()

private class LinkedLayout {
	var result: TextLayoutResult? = null
	var annotated = AnnotatedString("")
	var onLongPress: (String) -> Unit = {}
}

private fun AnnotatedString.linkAt(layout: TextLayoutResult?, offset: Offset): String? {
	val position = layout?.getOffsetForPosition(offset) ?: return null

	return linkTagAt(position)
}

private fun Modifier.copyLinkOnLongPress(
	source: String,
	layout: LinkedLayout,
): Modifier = pointerInput(source) {
	awaitEachGesture {
		val down = awaitFirstDown(pass = PointerEventPass.Initial)

		val released = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
			waitForUpOrCancellation(pass = PointerEventPass.Initial)
		}

		if (released != null) {
			return@awaitEachGesture
		}

		val address = layout.annotated.linkAt(layout.result, down.position) ?: return@awaitEachGesture

		layout.onLongPress(address)
	}
}

private fun AnnotatedString.linkTagAt(position: Int): String? {
	if (position !in 0 until length) {
		return null
	}

	return getLinkAnnotations(position, position + 1)
		.firstOrNull()
		?.item
		?.let { it as? LinkAnnotation.Clickable }
		?.tag
}