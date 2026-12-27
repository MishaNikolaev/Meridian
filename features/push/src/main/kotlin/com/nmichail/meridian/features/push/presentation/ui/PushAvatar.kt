package com.nmichail.meridian.features.push.presentation.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import coil3.ImageLoader
import coil3.request.SuccessResult
import coil3.toBitmap
import com.nmichail.meridian.component.photopicker.photoRequest
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.initials.initials
import kotlin.coroutines.cancellation.CancellationException

internal suspend fun loadPushAvatar(
	context: Context,
	imageLoader: ImageLoader,
	photoId: String,
	name: String,
): Bitmap {
	val photo = try {
		loadIcon(context, imageLoader, photoId)?.asCircle()
	} catch (error: CancellationException) {
		throw error
	} catch (_: Exception) {
		null
	}

	return photo ?: initialsAvatar(name)
}

private suspend fun loadIcon(
	context: Context,
	imageLoader: ImageLoader,
	photoId: String,
): Bitmap? {
	if (photoId.isBlank()) {
		return null
	}

	return try {
		val result = imageLoader.execute(photoRequest(context, photoId, AVATAR_SIZE))
		(result as? SuccessResult)?.image?.toBitmap()
	} catch (error: CancellationException) {
		throw error
	} catch (_: Exception) {
		null
	}
}

internal fun Bitmap.asCircle(): Bitmap {
	val source = softwareBitmap()
	val size = minOf(source.width, source.height)
	val output = createBitmap(size, size)
	val canvas = Canvas(output)
	val paint = Paint(Paint.ANTI_ALIAS_FLAG)
	val rect = Rect(0, 0, size, size)
	canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)
	paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
	val left = (source.width - size) / 2
	val top = (source.height - size) / 2
	canvas.drawBitmap(source, Rect(left, top, left + size, top + size), rect, paint)
	return output
}

private fun Bitmap.softwareBitmap(): Bitmap {
	if (config != Bitmap.Config.HARDWARE) {
		return this
	}

	return checkNotNull(copy(Bitmap.Config.ARGB_8888, false))
}

internal fun botAvatar(
	context: Context,
	size: Int = AVATAR_SIZE,
	initials: String = BOT_INITIALS,
	fillColor: Int = BOT_FILL,
	ink: Int = BOT_INK,
): Bitmap {
	val output = createBitmap(size, size)
	val canvas = Canvas(output)
	val radius = size / 2f
	val strokeWidth = size * BOT_BORDER_RATIO
	val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = fillColor
		style = Paint.Style.FILL
	}
	val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = BOT_BORDER
		style = Paint.Style.STROKE
		this.strokeWidth = strokeWidth
	}
	canvas.drawCircle(radius, radius, radius - strokeWidth / 2f, fill)
	canvas.drawCircle(radius, radius, radius - strokeWidth / 2f, stroke)
	val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = ink
		textAlign = Paint.Align.CENTER
		typeface = ResourcesCompat.getFont(context, UiR.font.inter_bold)
			?: Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
		textSize = size * BOT_TEXT_RATIO
	}
	val y = radius - (text.descent() + text.ascent()) / 2f
	canvas.drawText(initials, radius, y, text)
	return output
}

internal fun photoAvatar(context: Context, drawable: Int, size: Int = AVATAR_SIZE): Bitmap {
	val photo = BitmapFactory.decodeResource(context.resources, drawable)
	return Bitmap.createScaledBitmap(photo, size, size, true).asCircle()
}

@Suppress("MagicNumber")
internal fun atlassianAvatar(context: Context, size: Int = AVATAR_SIZE): Bitmap {
	val output = createBitmap(size, size)
	val canvas = Canvas(output)
	val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = BOT_FILL
		style = Paint.Style.FILL
	}
	val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = BOT_BORDER
		style = Paint.Style.STROKE
		strokeWidth = size * BOT_BORDER_RATIO
	}
	canvas.drawCircle(size / 2f, size / 2f, size / 2f, fill)
	canvas.drawCircle(size / 2f, size / 2f, size / 2f - stroke.strokeWidth / 2f, stroke)
	val mark = BitmapFactory.decodeResource(context.resources, UiR.drawable.atlassian_mark)
	val inset = (size * 0.18f).toInt()
	canvas.drawBitmap(mark, null, Rect(inset, inset, size - inset, size - inset), Paint(Paint.ANTI_ALIAS_FLAG))
	return output
}

internal fun initialsAvatar(name: String, size: Int = AVATAR_SIZE): Bitmap {
	val output = createBitmap(size, size)
	val canvas = Canvas(output)
	val background = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = avatarColor(name)
		style = Paint.Style.FILL
	}

	canvas.drawCircle(size / 2f, size / 2f, size / 2f, background)
	val label = initials(name).ifBlank { "?" }
	val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = 0xFFFFFFFF.toInt()
		textAlign = Paint.Align.CENTER
		typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
		textSize = size * TEXT_SIZE_RATIO
	}

	val y = size / 2f - (text.descent() + text.ascent()) / 2f
	canvas.drawText(label, size / 2f, y, text)
	return output
}

private fun avatarColor(name: String): Int {
	val colors = intArrayOf(0xFF2E7D32.toInt(), 0xFF6A1B9A.toInt(), 0xFF1A73E8.toInt())

	return colors[name.hashCode().mod(colors.size)]
}

internal const val BOT_REVIEW_CHAT = "bot:review"
internal const val BOT_JIRA_CHAT = "bot:jira"

internal const val BOT_VACATION_CHAT = "bot:vacation"
internal const val BOT_CONFERENCE_CHAT = "bot:conference"
internal const val BOT_RECORDINGS_CHAT = "bot:recordings"
internal val BOT_CHATS = setOf(
	BOT_REVIEW_CHAT,
	BOT_JIRA_CHAT,
	BOT_VACATION_CHAT,
	BOT_CONFERENCE_CHAT,
	BOT_RECORDINGS_CHAT,
)

private const val AVATAR_SIZE = 256
private const val TEXT_SIZE_RATIO = 0.38f
private const val BOT_TEXT_RATIO = 0.42f
private const val BOT_BORDER_RATIO = 0.02f
private const val BOT_INITIALS = "CR"
internal const val BOT_FILL = 0xFFFFFFFF.toInt()
internal const val RECORDINGS_INK = 0xFFE53935.toInt()
private const val BOT_INK = 0xFF000000.toInt()
private const val BOT_BORDER = 0xFFE7EAF0.toInt()
