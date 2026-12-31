package com.nmichail.meridian.features.groups.info.presentation

import com.nmichail.meridian.features.groups.info.presentation.file.GroupFile
import com.nmichail.meridian.features.groups.info.presentation.file.GroupTab
sealed interface GroupInfoIntent {
	data class Load(
		val chatId: String,
		val title: String,
		val members: List<String>,
	) : GroupInfoIntent

	data object Back : GroupInfoIntent

	data object CancelAdd : GroupInfoIntent

	data class ChangeQuery(val query: String) : GroupInfoIntent

	data class Pick(val userId: String) : GroupInfoIntent

	data class Member(val name: String) : GroupInfoIntent

	data class Profile(
		val name: String,
		val corporate: Boolean,
	) : GroupInfoIntent

	data object Dismiss : GroupInfoIntent

	data class MakeAdmin(val name: String) : GroupInfoIntent

	data class Remove(val name: String) : GroupInfoIntent

	data class Transfer(val name: String) : GroupInfoIntent

	data object More : GroupInfoIntent

	data object Edit : GroupInfoIntent

	data object StartAdd : GroupInfoIntent

	data object OpenSearch : GroupInfoIntent

	data class ChangeSearchQuery(
		val query: String
	) : GroupInfoIntent

	data class OpenMessage(
		val messageId: String,
		val corporate: Boolean
	) : GroupInfoIntent

	data class ChangeLogin(
		val login: String,
	) : GroupInfoIntent

	data object ConfirmAdd : GroupInfoIntent

	data object Leave : GroupInfoIntent

	data object OpenMedia : GroupInfoIntent

	data object StartCall : GroupInfoIntent

	data object CloseMedia : GroupInfoIntent

	data class ChooseTab(val tab: GroupTab) : GroupInfoIntent

	data class OpenSaved(
		val file: GroupFile
	) : GroupInfoIntent

	data class PlaySaved(
		val file: GroupFile
	) : GroupInfoIntent

	data class PlayVoice(
		val fileId: String
	) : GroupInfoIntent

	data class Apply(
		val title: String,
		val description: String,
	) : GroupInfoIntent

	data class OpenPlan(
		val corporate: Boolean,
	) : GroupInfoIntent

	data object OpenNotifications : GroupInfoIntent

	data object CloseNotifications : GroupInfoIntent

	data class ToggleNotifications(
		val enabled: Boolean,
	) : GroupInfoIntent
}