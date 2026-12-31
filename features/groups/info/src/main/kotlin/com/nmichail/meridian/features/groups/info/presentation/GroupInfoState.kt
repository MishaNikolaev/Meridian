package com.nmichail.meridian.features.groups.info.presentation

import com.nmichail.meridian.features.groups.info.presentation.file.GroupFile
import com.nmichail.meridian.features.groups.info.presentation.file.GroupLink
import com.nmichail.meridian.features.groups.info.presentation.file.GroupMate
import com.nmichail.meridian.features.groups.info.presentation.file.GroupTab
import com.nmichail.meridian.core.validation.username.UsernameValidationItem
import com.nmichail.meridian.features.groups.info.domain.entity.GroupLinkPreview
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.organization.domain.entity.OrganizationMember

sealed interface GroupInfoState {
	data object Initial : GroupInfoState

	data class Loading(
		val content: Content,
	) : GroupInfoState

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
	) : GroupInfoState

	data class Error(
		val content: Content,
		val message: Int,
	) : GroupInfoState
}
