package com.nmichail.meridian.features.push.presentation.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import android.util.Log
import coil3.ImageLoader
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.features.push.R
import com.nmichail.meridian.features.push.domain.entity.PushDataEntity
import com.nmichail.meridian.features.push.domain.entity.PushType
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

interface PushView {

	fun showChatPush(push: PushDataEntity)

	fun showCallPush(push: PushDataEntity)

	fun showGroupPush(push: PushDataEntity)
}

class PushViewImpl @Inject constructor(
	@ApplicationContext private val context: Context,
	private val imageLoader: ImageLoader,
) : PushView {

	private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

	override fun showChatPush(push: PushDataEntity) {
		showPush(
			push = push,
			channelId = PushChannels.CHAT_CHANNEL_ID,
			groupKey = PushChannels.CHAT_CHANNEL_ID,
			category = NotificationCompat.CATEGORY_MESSAGE,
			notificationId = messageNotificationId(push),
			intentRequestCode = 100,
		)
	}

	override fun showCallPush(push: PushDataEntity) {
		val notificationId = callNotificationId(push.callId)
		val ringing = push.state.isBlank() || push.state == "RINGING"
		val missed = push.state == "MISSED"
		if (!ringing && !missed) {
			cancelCallPush(context, push.callId)
			return
		}

		val callPush = if (missed) {
			push.copy(
				title = push.chatTitle.ifBlank { push.body }.ifBlank { push.title },
				body = context.getString(R.string.missed_call_push),
			)
		} else {
			push
		}
		showPush(
			push = callPush,
			channelId = PushChannels.CALL_CHANNEL_ID,
			groupKey = PushChannels.CALL_CHANNEL_ID,
			category = NotificationCompat.CATEGORY_CALL,
			notificationId = notificationId,
			intentRequestCode = notificationId,
			priority = if (ringing) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT,
		)
	}

	override fun showGroupPush(push: PushDataEntity) {
		showPush(
			push = push,
			channelId = PushChannels.GROUP_CHANNEL_ID,
			groupKey = PushChannels.GROUP_CHANNEL_ID,
			category = NotificationCompat.CATEGORY_MESSAGE,
			notificationId = messageNotificationId(push),
			intentRequestCode = 300,
		)
	}

	private fun showPush(
		push: PushDataEntity,
		groupKey: String,
		channelId: String,
		category: String,
		notificationId: Int,
		intentRequestCode: Int,
		priority: Int = NotificationCompat.PRIORITY_DEFAULT,
	) {
		scope.launch {
			try {
				val name = push.title.ifBlank { push.chatTitle }
				val review = push.chatId == BOT_REVIEW_CHAT
				val jira = push.chatId == BOT_JIRA_CHAT
				val vacation = push.chatId == BOT_VACATION_CHAT
				val conference = push.chatId == BOT_CONFERENCE_CHAT
				val recordings = push.chatId == BOT_RECORDINGS_CHAT
				val bot = push.chatId in BOT_CHATS
				val icon = when {
					jira -> atlassianAvatar(context)
					vacation -> photoAvatar(context, UiR.drawable.vacation_bot_avatar)
					conference -> photoAvatar(context, UiR.drawable.conference_bot_avatar)
					recordings -> botAvatar(context, initials = "RB", ink = RECORDINGS_INK)
					review -> botAvatar(context)
					else -> loadPushAvatar(context, imageLoader, push.photoId, name)
				}
				val conversationTitle = push.chatTitle.takeIf { title ->
					push.pushType == PushType.GROUP && title.isNotBlank()
				}
				val intent = pushIntent(push)
				withContext(Dispatchers.Main) {
					if (bot) {
						publishBotShortcut(context, icon, intent, name, push.chatId)
					}
					createPush(
						channelId = channelId,
						id = notificationId,
						title = push.title,
						body = push.body,
						groupKey = groupKey,
						intent = intent,
						intentRequestCode = intentRequestCode,
						context = context,
						category = category,
						priority = priority,
						largeIcon = icon,
						senderName = push.title,
						conversationTitle = conversationTitle,
						shortcutId = push.chatId.takeIf { bot },
					)
					updateSummaryPush(
						channelId = channelId,
						context = context,
						groupKey = groupKey,
						category = category,
						summaryPushText = context.getString(R.string.summary_push_text),
					)
				}
			} catch (error: CancellationException) {
				throw error
			} catch (error: Exception) {
				Log.e("MeridianPush", "showPush failed", error)
			}
		}
	}

	private fun pushIntent(push: PushDataEntity): Intent =
		Intent(PushExtras.ACTION_PUSH_CLICK).apply {
			setPackage(context.packageName)
			putExtra(PushExtras.EXTRA_PUSH_TYPE, push.pushType.name)
			putExtra(PushExtras.EXTRA_CHAT_ID, push.chatId)
			putExtra(PushExtras.EXTRA_MESSAGE_ID, push.messageId)
			putExtra(PushExtras.EXTRA_THREAD_ROOT, push.threadRoot)
			putExtra(PushExtras.EXTRA_CALL_ID, push.callId)
			putExtra(PushExtras.EXTRA_VIDEO, push.video)
			putExtra(PushExtras.EXTRA_CORPORATE, push.corporate)
			putExtra(PushExtras.EXTRA_PERSON_ID, push.personId)
			putExtra(PushExtras.EXTRA_STATE, push.state)
			putExtra(
				PushExtras.EXTRA_CHAT_TITLE,
				push.chatTitle.ifBlank { push.title },
			)
		}
}

private fun publishBotShortcut(
	context: Context,
	icon: Bitmap,
	intent: Intent,
	name: String,
	chatId: String,
) {
	val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
	launch.action = Intent.ACTION_MAIN
	launch.addCategory(Intent.CATEGORY_LAUNCHER)
	launch.putExtras(intent)
	val fallback = when (chatId) {
		BOT_JIRA_CHAT -> "Atlassian Bot"
		BOT_VACATION_CHAT -> "Vacation Bot"
		BOT_CONFERENCE_CHAT -> "Conference Notifier Bot"
		BOT_RECORDINGS_CHAT -> "Recordings Bot"
		else -> "Code Review Bot"
	}
	val person = Person.Builder()
		.setName(name.ifBlank { fallback })
		.setIcon(IconCompat.createWithBitmap(icon))
		.build()
	val shortcut = ShortcutInfoCompat.Builder(context, chatId)
		.setShortLabel(person.name ?: fallback)
		.setIcon(IconCompat.createWithBitmap(icon))
		.setIntent(launch)
		.setLongLived(true)
		.setPerson(person)
		.build()
	ShortcutManagerCompat.pushDynamicShortcut(context, shortcut)
}

private fun callNotificationId(callId: String): Int = callId.hashCode()

private fun messageNotificationId(push: PushDataEntity): Int {
	val key = push.messageId.ifBlank { "${push.chatId}:${push.body}:${push.title}" }
	return key.hashCode()
}
