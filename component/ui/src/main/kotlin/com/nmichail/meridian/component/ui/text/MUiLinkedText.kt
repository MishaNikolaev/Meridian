package com.nmichail.meridian.component.ui.text

import android.text.SpannableString
import android.text.style.URLSpan
import android.text.util.Linkify
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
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
import com.nmichail.meridian.component.ui.theme.SelectedTheme
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.core.validation.link.findWebLinks
import com.nmichail.meridian.core.validation.link.webLinkLabel

private val conferenceLink = Regex("""(?i)(?:https?://)?meridian\.mtc\.ru/c/[A-Za-z0-9_-]+(?:\?[^\s)]*)?""")
private val mentionPattern = Regex("@[\\p{L}\\p{N}_]+")
private val markedMention = Regex("@\\{([0-9a-fA-F-]{36})\\|([^}]+)\\}")

@Composable
fun MUiLinkedText(
	text: String,
	style: TextStyle,
	modifier: Modifier = Modifier,
	linkText: String? = null,
	textColor: Color = Color.Unspecified,
	linkColor: Color = if (SelectedTheme.isDarkTheme()) Color.White else palette.accentPrimary,
	maxLines: Int = Int.MAX_VALUE,
	overflow: TextOverflow = TextOverflow.Clip,
	onTextLayout: ((TextLayoutResult) -> Unit)? = null,
	mentionColor: Color? = null,
	onLinkClick: (String) -> Unit = {},
	onLinkLongClick: (String) -> Unit = {},
	onMentionClick: (String) -> Unit = {},
	selfId: String = "",
) {
	var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

	val clipboard = LocalClipboardManager.current
	val currentOnLinkClick = rememberUpdatedState(onLinkClick)
	val currentOnLinkLongClick by rememberUpdatedState(onLinkLongClick)

	val linkStyles = TextLinkStyles(
		style = SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline),
	)

	val currentOnMentionClick = rememberUpdatedState(onMentionClick)
	val annotatedString = rememberLinkedString(
		text = text,
		linkText = linkText,
		linkStyles = linkStyles,
		mentionColor = mentionColor,
		selfId = selfId,
		onLinkClick = { address -> currentOnLinkClick.value(address) },
		onMentionClick = { mention -> currentOnMentionClick.value(mention) },
	)

	Text(
		text = annotatedString,
		style = style,
		color = textColor,
		maxLines = maxLines,
		overflow = overflow,
		modifier = modifier.copyLinkOnLongPress(
			text = annotatedString,
			layout = { textLayoutResult },
			onLongPress = { address ->
				clipboard.setText(AnnotatedString(address))

				currentOnLinkLongClick(address)
			},
		),
		onTextLayout = { layout ->
			textLayoutResult = layout

			onTextLayout?.invoke(layout)
		},
	)
}

@Composable
private fun rememberLinkedString(
	text: String,
	linkText: String?,
	linkStyles: TextLinkStyles,
	mentionColor: Color?,
	selfId: String,
	onLinkClick: (String) -> Unit,
	onMentionClick: (String) -> Unit,
): AnnotatedString = remember(text, linkText, linkStyles, mentionColor, selfId) {
	if (linkText != null) {
		linkedPhrase(text, linkText, linkStyles, onLinkClick)
	} else {
		linkedText(text, linkStyles, mentionColor, selfId, onLinkClick, onMentionClick)
	}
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
	val web = findWebLinks(text).map { link -> TextLink(link.url, link.range, webLinkLabel(link.url)) }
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

private fun AnnotatedString.linkAt(layout: TextLayoutResult?, offset: Offset): String? {
	val position = layout?.getOffsetForPosition(offset) ?: return null

	return linkTagAt(position)
}

private fun Modifier.copyLinkOnLongPress(
	text: AnnotatedString,
	layout: () -> TextLayoutResult?,
	onLongPress: (String) -> Unit,
): Modifier = pointerInput(text) {
	awaitEachGesture {
		val down = awaitFirstDown(pass = PointerEventPass.Initial)

		val released = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
			waitForUpOrCancellation(pass = PointerEventPass.Initial)
		}

		if (released != null) {
			return@awaitEachGesture
		}

		val address = text.linkAt(layout(), down.position) ?: return@awaitEachGesture

		onLongPress(address)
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