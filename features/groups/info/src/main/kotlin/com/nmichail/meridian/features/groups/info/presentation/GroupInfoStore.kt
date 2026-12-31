package com.nmichail.meridian.features.groups.info.presentation

import com.arkivanov.mvikotlin.core.store.Store
import com.nmichail.meridian.core.validation.username.UsernameValidationItem
import com.nmichail.meridian.features.groups.info.domain.entity.GroupLinkPreview
import com.nmichail.meridian.features.groups.info.presentation.file.GroupFile
import com.nmichail.meridian.features.groups.info.presentation.file.GroupLink
import com.nmichail.meridian.features.groups.info.presentation.file.GroupMate
import com.nmichail.meridian.features.groups.info.presentation.file.GroupTab
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.organization.domain.entity.OrganizationMember

interface GroupInfoStore : Store<GroupInfoStore.Intent, GroupInfoStore.State, GroupInfoStore.Label> {

	sealed interface Intent {
		data class Load(
			val chatId: String,
			val title: String,
			val members: List<String>,
			val corporate: Boolean,
		) : Intent

		data object Back : Intent

		data object CancelAdd : Intent

		data class ChangeQuery(
			val query: String,
		) : Intent

		data class Pick(
			val userId: String,
		) : Intent

		data class Member(
			val name: String,
		) : Intent

		data class Profile(
			val name: String,
		) : Intent

		data object Dismiss : Intent

		data class MakeAdmin(
			val name: String,
		) : Intent

		data class Remove(
			val name: String,
		) : Intent

		data class Transfer(
			val name: String,
		) : Intent

		data object More : Intent

		data object Edit : Intent

		data object StartAdd : Intent

		data object OpenSearch : Intent

		data class ChangeSearchQuery(
			val query: String,
		) : Intent

		data class OpenMessage(
			val messageId: String,
		) : Intent

		data class ChangeLogin(
			val login: String,
		) : Intent

		data object ConfirmAdd : Intent

		data object Leave : Intent

		data object OpenMedia : Intent

		data object StartCall : Intent

		data object CloseMedia : Intent

		data class ChooseTab(
			val tab: GroupTab,
		) : Intent

		data class OpenSaved(
			val file: GroupFile,
		) : Intent

		data class PlaySaved(
			val file: GroupFile,
		) : Intent

		data class PlayVoice(
			val fileId: String,
		) : Intent

		data class Apply(
			val title: String,
			val description: String,
		) : Intent

		data object OpenPlan : Intent

		data object OpenNotifications : Intent

		data object CloseNotifications : Intent

		data class ToggleNotifications(
			val enabled: Boolean,
		) : Intent
	}

	sealed interface State {
		data object Initial : State

		data class Loading(
			val content: Content,
		) : State

		data class Content(
			val chatId: String,
			val title: String,
			val description: String,
			val mates: List<GroupMate>,
			val canEdit: Boolean,
			val photo: String,
			val menu: String?,
			val more: Boolean,
			val adding: Boolean,
			val login: UsernameValidationItem,
			val refused: Boolean,
			val failed: Boolean,
			val denied: Int,
			val candidates: List<OrganizationMember>,
			val query: String,
			val media: Boolean,
			val files: List<GroupFile>,
			val links: List<GroupLink>,
			val previews: Map<String, GroupLinkPreview>,
			val voices: List<ChatLine>,
			val tab: GroupTab,
			val searchQuery: String?,
			val searchResults: List<ChatLine>,
			val searchLoading: Boolean,
			val searchError: Int?,
			val openedMediaId: String?,
			val notificationsEnabled: Boolean,
			val notificationsDialog: Boolean,
			val sprint: String,
			val channel: Boolean,
			val corporate: Boolean,
		) : State

		data class Error(
			val content: Content,
			val message: Int,
		) : State
	}

	sealed interface Label {
		data object NavigateBack : Label

		data object ExitChat : Label

		data class NavigateToEdit(
			val chatId: String,
			val title: String,
			val description: String,
		) : Label

		data class NavigateToPerson(
			val userId: String,
			val corporate: Boolean,
		) : Label

		data class NavigateToMessage(
			val chatId: String,
			val title: String,
			val corporate: Boolean,
			val messageId: String,
			val rootId: String?,
		) : Label

		data class NavigateToCall(
			val chatId: String,
			val title: String,
			val video: Boolean,
		) : Label

		data class NavigateToPlan(
			val chatId: String,
			val title: String,
			val corporate: Boolean,
		) : Label

		class Opened(
			val name: String,
			val type: String,
			val bytes: ByteArray,
		) : Label

		class VoiceReady(
			val fileId: String,
			val bytes: ByteArray,
		) : Label
	}
}