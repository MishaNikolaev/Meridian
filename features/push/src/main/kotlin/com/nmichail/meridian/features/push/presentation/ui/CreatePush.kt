package com.nmichail.meridian.features.push.presentation.ui

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.graphics.drawable.IconCompat
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.features.push.R

const val PUSH_THRESHOLD = 2
const val SUMMARY_PUSH_ID = 0

@SuppressLint("MissingPermission")
fun createPush(
	channelId: String,
	id: Int,
	title: String,
	body: String,
	groupKey: String,
	intent: Intent,
	intentRequestCode: Int,
	context: Context,
	category: String,
	priority: Int = NotificationCompat.PRIORITY_DEFAULT,
	visibility: Int = NotificationCompat.VISIBILITY_PRIVATE,
	largeIcon: Bitmap,
	senderName: String = title,
	conversationTitle: String?,
	shortcutId: String?,
) {
	val notificationManager = NotificationManagerCompat.from(context)

	val pendingIntent = PendingIntent.getActivity(
		context,
		intentRequestCode,
		intent,
		PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
	)

	val style = if (category == NotificationCompat.CATEGORY_MESSAGE) {
		val sender = Person.Builder()
			.setName(senderName.ifBlank { title })
			.setIcon(IconCompat.createWithBitmap(largeIcon))
			.build()
		NotificationCompat.MessagingStyle(Person.Builder().setName("Я").build())
			.addMessage(body, System.currentTimeMillis(), sender)
			.also { messaging ->
				if (!conversationTitle.isNullOrBlank()) {
					messaging.conversationTitle = conversationTitle
					messaging.isGroupConversation = true
				}
			}
	} else {
		NotificationCompat.BigTextStyle().bigText(body)
	}

	val builder = NotificationCompat.Builder(context, channelId)
		.setContentTitle(title)
		.setContentText(body)
		.setSmallIcon(UiR.drawable.default_push_icon)
		.setLargeIcon(largeIcon)
		.setStyle(style)
		.setPriority(priority)
		.setCategory(category)
		.setVisibility(visibility)
		.setContentIntent(pendingIntent)
		.setAutoCancel(true)
		.setGroup(groupKey)
		.apply {
			if (!shortcutId.isNullOrBlank()) {
				setShortcutId(shortcutId)
			}
		}

	notificationManager.notify(id, builder.build())
}

@SuppressLint("MissingPermission")
fun updateSummaryPush(
	channelId: String,
	context: Context,
	groupKey: String,
	category: String,
	summaryPushText: String,
	priority: Int = NotificationCompat.PRIORITY_DEFAULT,
	visibility: Int = NotificationCompat.VISIBILITY_PRIVATE,
) {
	val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
		?: error("Error receiving NotificationManager")
	val activeNotifications = notificationManager.activeNotifications.map { it.id to it.notification }

	if (activeNotifications.size > PUSH_THRESHOLD) {
		val summaryBuilder = NotificationCompat.Builder(context, channelId)
			.setContentTitle(summaryPushText)
			.setPriority(priority)
			.setCategory(category)
			.setSmallIcon(UiR.drawable.default_push_icon)
			.setVisibility(visibility)
			.setGroup(groupKey)
			.setGroupSummary(true)
			.build()

		notificationManager.notify(SUMMARY_PUSH_ID, summaryBuilder)
	} else {
		notificationManager.cancel(SUMMARY_PUSH_ID)
	}
}

fun cancelPush(context: Context, id: Int) {
	NotificationManagerCompat.from(context).cancel(id)
}

fun cancelCallPush(context: Context, callId: String) {
	if (callId.isBlank()) {
		return
	}
	cancelPush(context, callId.hashCode())
	updateSummaryPush(
		channelId = PushChannels.CALL_CHANNEL_ID,
		context = context,
		groupKey = PushChannels.CALL_CHANNEL_ID,
		category = NotificationCompat.CATEGORY_CALL,
		summaryPushText = context.getString(R.string.summary_push_text),
	)
}