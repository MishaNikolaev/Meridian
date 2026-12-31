package com.nmichail.meridian.features.groups.info.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.logging.store.LoggingStoreFactory
import com.nmichail.meridian.component.photopicker.domain.usecase.DownloadPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.ReadChatPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.SaveChatPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.SavePersonPhotoUseCase
import com.nmichail.meridian.core.network.error.ForbiddenException
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseExecutor
import com.nmichail.meridian.core.validation.username.UsernameValidationItem
import com.nmichail.meridian.core.validation.username.ValidateUsernameUseCase
import com.nmichail.meridian.core.validation.username.isValid
import com.nmichail.meridian.features.groups.info.domain.MatchGroupMembersUseCase
import com.nmichail.meridian.features.groups.info.domain.entity.GroupLinkPreview
import com.nmichail.meridian.features.groups.info.domain.usecase.LoadGroupLinkPreviewUseCase
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoStore.Intent
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoStore.Label
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoStore.State
import com.nmichail.meridian.features.groups.info.presentation.file.GroupFile
import com.nmichail.meridian.features.groups.info.presentation.file.GroupLink
import com.nmichail.meridian.features.groups.info.presentation.file.GroupMate
import com.nmichail.meridian.features.groups.info.presentation.file.GroupTab
import com.nmichail.meridian.features.groups.info.presentation.file.canManageMembers
import com.nmichail.meridian.features.groups.info.presentation.file.findMessages
import com.nmichail.meridian.features.groups.info.presentation.file.groupLinks
import com.nmichail.meridian.features.groups.info.presentation.file.groupTabForFile
import com.nmichail.meridian.features.groups.info.presentation.file.savedFile
import com.nmichail.meridian.shared.bots.atlassian.domain.usecase.MatchGroupEpicUseCase
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.chat.domain.entity.ChatProfile
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.usecase.FindPersonUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.LoadMessagesUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadCachedMessagesUseCase
import com.nmichail.meridian.shared.group.domain.usecase.AddChatMemberUseCase
import com.nmichail.meridian.shared.group.domain.usecase.LeaveChatUseCase
import com.nmichail.meridian.shared.group.domain.usecase.PromoteChatUseCase
import com.nmichail.meridian.shared.group.domain.usecase.ReadChatProfileUseCase
import com.nmichail.meridian.shared.group.domain.usecase.RemoveChatMemberUseCase
import com.nmichail.meridian.shared.group.domain.usecase.SearchPeopleUseCase
import com.nmichail.meridian.shared.group.domain.usecase.TransferChatUseCase
import com.nmichail.meridian.shared.organization.domain.entity.OrganizationMember
import com.nmichail.meridian.shared.organization.domain.usecase.ReadOrganizationMembersUseCase
import com.nmichail.meridian.shared.push.domain.usecase.IsChatNotificationsEnabledUseCase
import com.nmichail.meridian.shared.push.domain.usecase.ObserveChatNotificationsEnabledUseCase
import com.nmichail.meridian.shared.push.domain.usecase.SetChatNotificationsEnabledUseCase
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest

class GroupInfoStoreFactory @Inject constructor(
	private val storeFactory: StoreFactory,
	private val readChatProfileUseCase: ReadChatProfileUseCase,
	private val findPersonUseCase: FindPersonUseCase,
	private val addChatMemberUseCase: AddChatMemberUseCase,
	private val removeChatMemberUseCase: RemoveChatMemberUseCase,
	private val transferChatUseCase: TransferChatUseCase,
	private val promoteChatUseCase: PromoteChatUseCase,
	private val leaveChatUseCase: LeaveChatUseCase,
	private val validateUsernameUseCase: ValidateUsernameUseCase,
	private val loadPhotoUseCase: LoadPhotoUseCase,
	private val readChatPhotoUseCase: ReadChatPhotoUseCase,
	private val saveChatPhotoUseCase: SaveChatPhotoUseCase,
	private val savePersonPhotoUseCase: SavePersonPhotoUseCase,
	private val readOrganizationMembersUseCase: ReadOrganizationMembersUseCase,
	private val searchPeopleUseCase: SearchPeopleUseCase,
	private val loadMessagesUseCase: LoadMessagesUseCase,
	private val readCachedMessagesUseCase: ReadCachedMessagesUseCase,
	private val downloadPhotoUseCase: DownloadPhotoUseCase,
	private val matchGroupMembersUseCase: MatchGroupMembersUseCase,
	private val isChatNotificationsEnabledUseCase: IsChatNotificationsEnabledUseCase,
	private val observeChatNotificationsEnabledUseCase: ObserveChatNotificationsEnabledUseCase,
	private val setChatNotificationsEnabledUseCase: SetChatNotificationsEnabledUseCase,
	private val matchGroupEpicUseCase: MatchGroupEpicUseCase,
	private val loadGroupLinkPreviewUseCase: LoadGroupLinkPreviewUseCase,
) {

	internal fun create(): GroupInfoStore =
		object : GroupInfoStore, Store<Intent, State, Label> by LoggingStoreFactory(storeFactory).create(
			name = "GroupInfoStore",
			initialState = State.Initial,
			executorFactory = {
				ExecutorImpl(
					readChatProfileUseCase = readChatProfileUseCase,
					findPersonUseCase = findPersonUseCase,
					addChatMemberUseCase = addChatMemberUseCase,
					removeChatMemberUseCase = removeChatMemberUseCase,
					transferChatUseCase = transferChatUseCase,
					promoteChatUseCase = promoteChatUseCase,
					leaveChatUseCase = leaveChatUseCase,
					validateUsernameUseCase = validateUsernameUseCase,
					loadPhotoUseCase = loadPhotoUseCase,
					readChatPhotoUseCase = readChatPhotoUseCase,
					saveChatPhotoUseCase = saveChatPhotoUseCase,
					savePersonPhotoUseCase = savePersonPhotoUseCase,
					readOrganizationMembersUseCase = readOrganizationMembersUseCase,
					searchPeopleUseCase = searchPeopleUseCase,
					loadMessagesUseCase = loadMessagesUseCase,
					readCachedMessagesUseCase = readCachedMessagesUseCase,
					downloadPhotoUseCase = downloadPhotoUseCase,
					matchGroupMembersUseCase = matchGroupMembersUseCase,
					isChatNotificationsEnabledUseCase = isChatNotificationsEnabledUseCase,
					observeChatNotificationsEnabledUseCase = observeChatNotificationsEnabledUseCase,
					setChatNotificationsEnabledUseCase = setChatNotificationsEnabledUseCase,
					matchGroupEpicUseCase = matchGroupEpicUseCase,
					loadGroupLinkPreviewUseCase = loadGroupLinkPreviewUseCase,
				)
			},
			reducer = ReducerImpl,
		) {}

	private sealed interface Action

	private sealed interface Msg {
		data class Loaded(
			val chatId: String,
			val title: String,
			val members: List<String>,
			val corporate: Boolean,
			val notificationsEnabled: Boolean,
		) : Msg

		data class ProfileLoaded(
			val profile: ChatProfile,
			val photo: String,
		) : Msg

		data class ProfileFailed(
			val message: Int,
		) : Msg

		data class SprintLoaded(
			val sprint: String,
		) : Msg

		data class MemberPhotosLoaded(
			val photos: Map<String, String>,
		) : Msg

		data object Dismissed : Msg

		data object MoreToggled : Msg

		data object SearchClosed : Msg

		data object GalleryClosed : Msg

		data object MediaClosed : Msg

		data object AddClosed : Msg

		data class QueryChanged(
			val query: String,
		) : Msg

		data class CandidatesLoaded(
			val candidates: List<OrganizationMember>,
		) : Msg

		data object AddingStarted : Msg

		data object SearchStarted : Msg

		data class SearchLoaded(
			val results: List<ChatLine>,
		) : Msg

		data class SearchFailed(
			val message: Int,
		) : Msg

		data class SearchQueryChanged(
			val query: String,
			val results: List<ChatLine>,
		) : Msg

		data class MemberPicked(
			val member: GroupMate,
			val userId: String,
		) : Msg

		data class PickFailed(
			val person: OrganizationMember,
			val userId: String,
		) : Msg

		data class LoginChanged(
			val login: UsernameValidationItem,
		) : Msg

		data class Applied(
			val title: String,
			val description: String,
		) : Msg

		data class MenuToggled(
			val name: String,
		) : Msg

		data object MenuClosed : Msg

		data class AdminMade(
			val name: String,
			val userId: String,
		) : Msg

		data class MemberRemoved(
			val name: String,
			val userId: String,
		) : Msg

		data object RemoveDenied : Msg

		data object TransferFailed : Msg

		data object TransferStarted : Msg

		data class Transferred(
			val userId: String,
		) : Msg

		data class MemberConfirmed(
			val member: GroupMate,
		) : Msg

		data object LeaveStarted : Msg

		data object LeaveRefused : Msg

		data object MediaOpened : Msg

		data class MediaLoaded(
			val files: List<GroupFile>,
			val links: List<GroupLink>,
			val voices: List<ChatLine>,
		) : Msg

		data class PreviewLoaded(
			val url: String,
			val preview: GroupLinkPreview,
		) : Msg

		data class TabChosen(
			val tab: GroupTab,
		) : Msg

		data class GalleryOpened(
			val fileId: String,
		) : Msg

		data object NotificationsOpened : Msg

		data object NotificationsClosed : Msg

		data class NotificationsChanged(
			val enabled: Boolean,
		) : Msg

		data class RequestFailed(
			val message: Int,
		) : Msg
	}

	@Suppress("LargeClass")
	private class ExecutorImpl(
		private val readChatProfileUseCase: ReadChatProfileUseCase,
		private val findPersonUseCase: FindPersonUseCase,
		private val addChatMemberUseCase: AddChatMemberUseCase,
		private val removeChatMemberUseCase: RemoveChatMemberUseCase,
		private val transferChatUseCase: TransferChatUseCase,
		private val promoteChatUseCase: PromoteChatUseCase,
		private val leaveChatUseCase: LeaveChatUseCase,
		private val validateUsernameUseCase: ValidateUsernameUseCase,
		private val loadPhotoUseCase: LoadPhotoUseCase,
		private val readChatPhotoUseCase: ReadChatPhotoUseCase,
		private val saveChatPhotoUseCase: SaveChatPhotoUseCase,
		private val savePersonPhotoUseCase: SavePersonPhotoUseCase,
		private val readOrganizationMembersUseCase: ReadOrganizationMembersUseCase,
		private val searchPeopleUseCase: SearchPeopleUseCase,
		private val loadMessagesUseCase: LoadMessagesUseCase,
		private val readCachedMessagesUseCase: ReadCachedMessagesUseCase,
		private val downloadPhotoUseCase: DownloadPhotoUseCase,
		private val matchGroupMembersUseCase: MatchGroupMembersUseCase,
		private val isChatNotificationsEnabledUseCase: IsChatNotificationsEnabledUseCase,
		private val observeChatNotificationsEnabledUseCase: ObserveChatNotificationsEnabledUseCase,
		private val setChatNotificationsEnabledUseCase: SetChatNotificationsEnabledUseCase,
		private val matchGroupEpicUseCase: MatchGroupEpicUseCase,
		private val loadGroupLinkPreviewUseCase: LoadGroupLinkPreviewUseCase,
	) : BaseExecutor<Intent, Action, State, Msg, Label>() {

		private var loadProfileJob: Job? = null
		private var searchJob: Job? = null
		private var voicePlaybackJob: Job? = null
		private var notificationsJob: Job? = null
		private var leaveJob: Job? = null

		@Suppress("CyclomaticComplexMethod")
		override fun executeIntent(intent: Intent) {
			when (intent) {
				is Intent.Load                -> handleLoad(intent)
				is Intent.Back                -> handleBack()
				is Intent.CancelAdd           -> handleCancelAdd()
				is Intent.ChangeQuery         -> handleQuery(intent.query)
				is Intent.Pick                -> handlePick(intent.userId)
				is Intent.Member              -> handleMember(intent.name)
				is Intent.Profile             -> handleProfile(intent.name)
				is Intent.Dismiss             -> handleDismiss()
				is Intent.MakeAdmin           -> handleAdmin(intent.name)
				is Intent.Remove              -> handleRemove(intent.name)
				is Intent.Transfer            -> handleTransfer(intent.name)
				is Intent.More                -> handleMore()
				is Intent.Edit                -> handleEdit()
				is Intent.StartAdd            -> handleStartAdd()
				is Intent.OpenSearch          -> handleOpenSearch()
				is Intent.ChangeSearchQuery   -> handleSearchQuery(intent.query)
				is Intent.OpenMessage         -> handleOpenMessage(intent.messageId)
				is Intent.ChangeLogin         -> handleChangeLogin(intent.login)
				is Intent.ConfirmAdd          -> handleConfirm()
				is Intent.Leave               -> handleLeave()
				is Intent.OpenMedia           -> handleOpenMedia()
				is Intent.StartCall           -> handleStartCall()
				is Intent.CloseMedia          -> handleCloseMedia()
				is Intent.ChooseTab           -> handleTab(intent.tab)
				is Intent.OpenSaved           -> handleOpenSaved(intent.file)
				is Intent.PlaySaved           -> handleDownloadFile(intent.file)
				is Intent.PlayVoice           -> handlePlayVoice(intent.fileId)
				is Intent.Apply               -> handleApply(intent.title, intent.description)
				is Intent.OpenPlan            -> handleOpenPlan()
				is Intent.OpenNotifications   -> handleOpenNotifications()
				is Intent.CloseNotifications  -> handleCloseNotifications()
				is Intent.ToggleNotifications -> handleToggleNotifications(intent.enabled)
			}
		}

		private fun handleLoad(load: Intent.Load) {
			if (state() is State.Content || state() is State.Loading) {
				return
			}

			dispatch(
				Msg.Loaded(
					chatId = load.chatId,
					title = load.title,
					members = load.members,
					corporate = load.corporate,
					notificationsEnabled = isChatNotificationsEnabledUseCase(load.chatId),
				),
			)
			handleObserveNotifications(load.chatId)

			if (load.chatId.isEmpty()) {
				return
			}

			handleLoadProfile(load.chatId)
		}

		private fun handleLoadProfile(chatId: String) {
			loadProfileJob?.cancel()
			loadProfileJob = launchSafe {
				val profile = readChatProfileUseCase(chatId)

				if (state() !is State.Loading) {
					return@launchSafe
				}

				if (profile.photoId.isNotEmpty()) {
					saveChatPhotoUseCase(chatId, profile.photoId)
				}

				dispatch(
					Msg.ProfileLoaded(
						profile = profile,
						photo = profile.photoId.ifEmpty {
							readChatPhotoUseCase(chatId)
						},
					),
				)

				val content = state() as? State.Content ?: return@launchSafe
				handleSaveMemberPhotos(content.mates.map(GroupMate::userId))
				if (!content.channel) {
					handleLoadSprint(content.title)
				}
			} catch { error ->
				dispatch(Msg.ProfileFailed(message = error.userMessage()))
			}
		}

		private fun handleLoadSprint(title: String) {
			launchSafe {
				val epic = matchGroupEpicUseCase(title)
				dispatch(Msg.SprintLoaded(sprint = epic?.sprint.orEmpty()))
			} catch { _ ->
				dispatch(Msg.SprintLoaded(sprint = ""))
			}
		}

		private suspend fun handleSaveMemberPhotos(userIds: List<String>) {
			val photos = userIds.filter(String::isNotEmpty)
				.distinct().mapNotNull { userId ->
					val photoId = loadPhotoUseCase(userId)?.photoId.orEmpty()
					if (photoId.isEmpty()) {
						null
					} else {
						savePersonPhotoUseCase(userId, photoId)
						userId to photoId
					}
				}.toMap()

			if (photos.isEmpty()) {
				return
			}

			dispatch(Msg.MemberPhotosLoaded(photos = photos))
		}

		private fun handleFailure(error: Exception) {
			if (state() is State.Content) {
				return
			}

			dispatch(Msg.RequestFailed(message = error.userMessage()))
		}

		private fun handleDismiss() {
			if (state() !is State.Content) {
				return
			}

			dispatch(Msg.Dismissed)
		}

		private fun handleMore() {
			if (state() !is State.Content) {
				return
			}

			dispatch(Msg.MoreToggled)
		}

		private fun handleBack() {
			val current = state() as? State.Content

			if (current?.searchQuery != null) {
				searchJob?.cancel()
				dispatch(Msg.SearchClosed)
				return
			}

			if (current != null && current.openedMediaId != null) {
				dispatch(Msg.GalleryClosed)
				return
			}

			if (current != null && current.media) {
				dispatch(Msg.MediaClosed)
				return
			}

			if (current != null && current.adding) {
				dispatch(Msg.AddClosed)
				return
			}

			handleNavigateBack()
		}

		private fun handleCancelAdd() {
			if (state() !is State.Content) {
				return
			}

			dispatch(Msg.AddClosed)
		}

		private fun handleQuery(query: String) {
			val current = state() as? State.Content ?: return
			val lookup = query.trim()

			dispatch(Msg.QueryChanged(query = query))

			if (lookup.length.compareTo(other = 3) < 0) {
				launchSafe {
					val people = readOrganizationMembersUseCase()
					val currentState = state() as? State.Content ?: return@launchSafe

					if (currentState.query.trim() != lookup) {
						return@launchSafe
					}

					dispatch(
						Msg.CandidatesLoaded(
							candidates = matchGroupMembersUseCase(
								people,
								lookup,
								currentState.mates.mapNotNull { member ->
									member.userId.takeIf(String::isNotEmpty)
								}.toSet(),
							),
						),
					)
					handleSaveMemberPhotos(people.map(OrganizationMember::userId))
				} catch ::handleFailure

				return
			}

			launchSafe {
				val people = searchPeopleUseCase(lookup).map { person ->
					OrganizationMember(
						userId = person.userId,
						username = person.username,
						displayName = person.displayName,
						photoId = person.photoId,
					)
				}
				val currentState = state() as? State.Content ?: return@launchSafe

				if (currentState.query.trim() != lookup) {
					return@launchSafe
				}

				dispatch(
					Msg.CandidatesLoaded(
						candidates = matchGroupMembersUseCase(
							people,
							lookup,
							currentState.mates.mapNotNull { member ->
								member.userId.takeIf(String::isNotEmpty)
							}.toSet(),
						),
					),
				)
				handleSaveMemberPhotos(people.map(OrganizationMember::userId))
			} catch ::handleFailure
		}

		private fun handleStartAdd() {
			val current = state() as? State.Content ?: return

			if (!current.mates.canManageMembers()) {
				return
			}

			dispatch(Msg.AddingStarted)

			launchSafe {
				val people = readOrganizationMembersUseCase()
				val currentState = state() as? State.Content ?: return@launchSafe

				if (currentState.query.isBlank()) {
					dispatch(
						Msg.CandidatesLoaded(
							candidates = matchGroupMembersUseCase(
								people,
								currentState.query,
								currentState.mates.mapNotNull { member ->
									member.userId.takeIf(String::isNotEmpty)
								}.toSet(),
							),
						),
					)
				}

				handleSaveMemberPhotos(people.map(OrganizationMember::userId))
			} catch ::handleFailure
		}

		private fun handleOpenSearch() {
			val current = state() as? State.Content ?: return
			if (current.chatId.isEmpty() || searchJob?.isActive == true) {
				return
			}

			dispatch(Msg.SearchStarted)

			searchJob = launchSafe {
				val lines = loadMessagesUseCase(current.chatId).lines.asReversed()
				val content = state() as? State.Content ?: return@launchSafe
				val query = content.searchQuery ?: return@launchSafe

				dispatch(Msg.SearchLoaded(results = findMessages(lines, query)))
			} catch { error ->
				dispatch(Msg.SearchFailed(message = error.userMessage()))
			}
		}

		private fun handleSearchQuery(query: String) {
			val current = state() as? State.Content ?: return
			if (current.searchQuery == null) {
				return
			}

			val lines = readCachedMessagesUseCase(current.chatId)?.lines.orEmpty().asReversed()
			dispatch(
				Msg.SearchQueryChanged(
					query = query,
					results = findMessages(lines, query),
				),
			)
		}

		private fun handleOpenMessage(messageId: String) {
			val current = state() as? State.Content ?: return
			val message = current.searchResults.firstOrNull { line -> line.id == messageId } ?: return

			handleNavigateToMessage(
				chatId = current.chatId,
				title = current.title,
				corporate = current.corporate,
				messageId = message.id,
				rootId = message.threadRoot,
			)
		}

		private fun handlePick(userId: String) {
			val current = state() as? State.Content ?: return
			val person = current.candidates.find { candidate -> candidate.userId == userId } ?: return

			if (current.mates.any { mate -> mate.userId == userId }) {
				return
			}

			dispatch(
				Msg.MemberPicked(
					member = GroupMate(
						name = person.displayName.ifBlank { person.username },
						self = false,
						admin = false,
						userId = person.userId,
						owner = false,
						photoId = person.photoId,
					),
					userId = userId,
				),
			)

			if (current.chatId.isEmpty()) {
				return
			}

			launchSafe {
				addChatMemberUseCase(current.chatId, userId)
				handleSaveMemberPhotos(listOf(userId))
			} catch { error ->
				dispatch(
					Msg.PickFailed(
						person = person,
						userId = userId,
					),
				)
				handleFailure(error)
			}
		}

		private fun handleChangeLogin(login: String) {
			if (state() !is State.Content) {
				return
			}

			dispatch(Msg.LoginChanged(login = UsernameValidationItem(data = login)))
		}

		private fun handleApply(title: String, description: String) {
			if (state() !is State.Content) {
				return
			}

			dispatch(
				Msg.Applied(
					title = title,
					description = description,
				),
			)
		}

		private fun handleMember(name: String) {
			val current = state() as? State.Content ?: return
			val member = current.mates.find { person -> person.name == name && !person.self }

			if (member == null) {
				return
			}

			dispatch(Msg.MenuToggled(name = name))
		}

		private fun handleProfile(name: String) {
			val current = state() as? State.Content ?: return
			val member = current.mates.find { person ->
				person.name == name && !person.self && person.userId.isNotEmpty()
			} ?: return

			dispatch(Msg.MenuClosed)
			handleNavigateToPerson(userId = member.userId, corporate = current.corporate)
		}

		private fun handleAdmin(name: String) {
			val current = state() as? State.Content ?: return
			val member = current.mates.find { person -> person.name == name && !person.self && !person.owner } ?: return

			if (member.userId.isEmpty() || current.chatId.isEmpty()) {
				dispatch(
					Msg.AdminMade(
						name = name,
						userId = member.userId,
					),
				)
				return
			}

			launchSafe {
				promoteChatUseCase(current.chatId, member.userId)
				dispatch(
					Msg.AdminMade(
						name = name,
						userId = member.userId,
					),
				)
			} catch ::handleFailure
		}

		private fun handleRemove(name: String) {
			val current = state() as? State.Content ?: return

			if (!current.mates.canManageMembers()) {
				return
			}

			val member = current.mates.find { person -> person.name == name && !person.self } ?: return

			if (member.owner) {
				dispatch(Msg.RemoveDenied)
				return
			}

			if (member.userId.isEmpty() || current.chatId.isEmpty()) {
				dispatch(
					Msg.MemberRemoved(
						name = name,
						userId = member.userId,
					),
				)
				return
			}

			launchSafe {
				removeChatMemberUseCase(current.chatId, member.userId)
				dispatch(
					Msg.MemberRemoved(
						name = name,
						userId = member.userId,
					),
				)
			} catch ::handleRefuseRemove
		}

		private fun handleRefuseRemove(error: Exception) {
			if (error is ForbiddenException) {
				dispatch(Msg.RemoveDenied)
				return
			}

			handleFailure(error)
		}

		private fun handleTransfer(name: String) {
			val current = state() as? State.Content ?: return
			val member = current.mates.find { person -> person.name == name && !person.self } ?: return

			if (member.userId.isEmpty() || current.chatId.isEmpty()) {
				dispatch(Msg.TransferFailed)
				return
			}

			dispatch(Msg.TransferStarted)

			launchSafe {
				transferChatUseCase(current.chatId, member.userId)
				dispatch(Msg.Transferred(userId = member.userId))
			} catch {
				dispatch(Msg.TransferFailed)
			}
		}

		private fun handleConfirm() {
			val current = state() as? State.Content ?: return

			if (!current.mates.canManageMembers()) {
				return
			}

			val checked = validateUsernameUseCase(current.login.data.trim())

			if (!checked.isValid()) {
				dispatch(Msg.LoginChanged(login = checked))
				return
			}

			if (current.mates.any { mate -> mate.name.equals(checked.data, ignoreCase = true) }) {
				dispatch(Msg.AddClosed)
				dispatch(Msg.LoginChanged(login = UsernameValidationItem()))
				return
			}

			launchSafe {
				val person = findPersonUseCase(checked.data)
				addChatMemberUseCase(current.chatId, person.userId)
				dispatch(
					Msg.MemberConfirmed(
						member = GroupMate(
							name = person.displayName.ifBlank { person.username },
							self = false,
							admin = false,
							userId = person.userId,
							owner = false,
							photoId = person.photoId,
						),
					),
				)
				handleSaveMemberPhotos(listOf(person.userId))
			} catch ::handleFailure
		}

		private fun handleLeave() {
			val content = when (val current = state()) {
				is State.Content -> current
				is State.Loading -> current.content
				is State.Error   -> current.content
				State.Initial    -> return
			}

			if (content.chatId.isEmpty() || leaveJob?.isActive == true) {
				return
			}

			if (state() is State.Content) {
				dispatch(Msg.LeaveStarted)
			}

			leaveJob = launchSafe {
				leaveChatUseCase(content.chatId)
				handleExitChat()
			} catch ::handleRefuseLeave
		}

		private fun handleRefuseLeave(error: Exception) {
			if (error is ForbiddenException) {
				dispatch(Msg.LeaveRefused)
				return
			}

			handleFailure(error)
		}

		private fun handleOpenMedia() {
			val current = state() as? State.Content ?: return

			dispatch(Msg.MediaOpened)

			if (current.chatId.isEmpty()) {
				return
			}

			launchSafe {
				val lines = loadMessagesUseCase(current.chatId).lines

				dispatch(
					Msg.MediaLoaded(
						files = lines.mapNotNull(::savedFile),
						links = groupLinks(lines),
						voices = lines.asReversed().filter { line ->
							!line.deleted && line.fileId.isNotBlank() && groupTabForFile(line.fileType) == GroupTab.Voice
						},
					),
				)
				handleLoadLinkPreviews()
			} catch ::handleFailure
		}

		private fun handleLoadLinkPreviews() {
			val links = (state() as? State.Content)?.links.orEmpty()
			links.forEach { link ->
				launchSafe {
					val preview = loadGroupLinkPreviewUseCase(link.url) ?: return@launchSafe
					dispatch(
						Msg.PreviewLoaded(
							url = link.url,
							preview = preview,
						),
					)
				} catch { _ -> }
			}
		}

		private fun handleStartCall() {
			val current = state() as? State.Content ?: return
			if (current.chatId.isEmpty() || current.channel) {
				return
			}

			handleNavigateToCall(chatId = current.chatId, title = current.title)
		}

		private fun handleCloseMedia() {
			if (state() !is State.Content) {
				return
			}

			dispatch(Msg.MediaClosed)
		}

		private fun handleTab(tab: GroupTab) {
			if (state() !is State.Content) {
				return
			}

			dispatch(Msg.TabChosen(tab = tab))
		}

		private fun handleOpenSaved(file: GroupFile) {
			if (state() !is State.Content) {
				return
			}

			if (groupTabForFile(file.type) == GroupTab.Media) {
				dispatch(Msg.GalleryOpened(fileId = file.id))
				return
			}

			handleDownloadFile(file)
		}

		private fun handlePlayVoice(fileId: String) {
			val current = state() as? State.Content ?: return
			if (current.voices.none { line -> line.fileId == fileId }) {
				return
			}

			voicePlaybackJob?.cancel()
			voicePlaybackJob = launchSafe {
				handleVoiceReady(
					fileId = fileId,
					bytes = downloadPhotoUseCase(fileId),
				)
			} catch ::handleFailure
		}

		private fun handleDownloadFile(file: GroupFile) {
			launchSafe {
				handleOpened(
					name = file.name,
					type = file.type,
					bytes = downloadPhotoUseCase(file.id),
				)
			} catch ::handleFailure
		}

		private fun handleEdit() {
			val current = state() as? State.Content ?: return

			if (!current.canEdit || current.channel) {
				return
			}

			dispatch(Msg.Dismissed)
			handleNavigateToEdit(
				chatId = current.chatId,
				title = current.title,
				description = current.description,
			)
		}

		private fun handleObserveNotifications(chatId: String) {
			if (chatId.isBlank() || notificationsJob?.isActive == true) {
				return
			}

			notificationsJob = launchSafe {
				observeChatNotificationsEnabledUseCase(chatId).collectLatest { enabled ->
					dispatch(Msg.NotificationsChanged(enabled = enabled))
				}
			} catch { _ ->
			}
		}

		private fun handleOpenPlan() {
			val current = state() as? State.Content ?: return
			if (current.channel) {
				return
			}

			handleNavigateToPlan(
				chatId = current.chatId,
				title = current.title,
				corporate = current.corporate,
			)
		}

		private fun handleOpenNotifications() {
			if (state() !is State.Content) {
				return
			}

			dispatch(Msg.NotificationsOpened)
		}

		private fun handleCloseNotifications() {
			if (state() !is State.Content) {
				return
			}

			dispatch(Msg.NotificationsClosed)
		}

		private fun handleToggleNotifications(enabled: Boolean) {
			val current = state() as? State.Content ?: return
			if (current.chatId.isBlank()) {
				return
			}

			dispatch(Msg.NotificationsChanged(enabled = enabled))

			launchSafe {
				setChatNotificationsEnabledUseCase(
					current.chatId,
					enabled
				)
			} catch { _ ->
				dispatch(Msg.NotificationsChanged(enabled = !enabled))
			}
		}

		private fun handleNavigateBack() {
			publish(Label.NavigateBack)
		}

		private fun handleExitChat() {
			publish(Label.ExitChat)
		}

		private fun handleNavigateToEdit(
			chatId: String,
			title: String,
			description: String,
		) {
			publish(
				Label.NavigateToEdit(
					chatId = chatId,
					title = title,
					description = description,
				),
			)
		}

		private fun handleNavigateToPerson(
			userId: String,
			corporate: Boolean,
		) {
			publish(
				Label.NavigateToPerson(
					userId = userId,
					corporate = corporate,
				),
			)
		}

		private fun handleNavigateToMessage(
			chatId: String,
			title: String,
			corporate: Boolean,
			messageId: String,
			rootId: String?,
		) {
			publish(
				Label.NavigateToMessage(
					chatId = chatId,
					title = title,
					corporate = corporate,
					messageId = messageId,
					rootId = rootId,
				),
			)
		}

		private fun handleNavigateToCall(
			chatId: String,
			title: String,
		) {
			publish(
				Label.NavigateToCall(
					chatId = chatId,
					title = title,
					video = false,
				),
			)
		}

		private fun handleNavigateToPlan(
			chatId: String,
			title: String,
			corporate: Boolean,
		) {
			publish(
				Label.NavigateToPlan(
					chatId = chatId,
					title = title,
					corporate = corporate,
				),
			)
		}

		private fun handleOpened(
			name: String,
			type: String,
			bytes: ByteArray,
		) {
			publish(
				Label.Opened(
					name = name,
					type = type,
					bytes = bytes,
				),
			)
		}

		private fun handleVoiceReady(
			fileId: String,
			bytes: ByteArray,
		) {
			publish(
				Label.VoiceReady(
					fileId = fileId,
					bytes = bytes,
				),
			)
		}
	}

	private object ReducerImpl : Reducer<State, Msg> {

		@Suppress("LongMethod", "CyclomaticComplexMethod")
		override fun State.reduce(msg: Msg): State =
			when (msg) {
				is Msg.Loaded               -> {
					if (this is State.Content || this is State.Loading) {
						this
					} else {
						val content = State.Content(
							chatId = msg.chatId,
							title = msg.title,
							description = "",
							mates = buildList {
								add(
									GroupMate(
										name = "", self = true,
										admin = false, userId = "",
										owner = false,
										photoId = ""
									)
								)
								msg.members.forEach { name ->
									add(
										GroupMate(
											name = name, self = false,
											admin = false, userId = "",
											owner = false,
											photoId = ""
										)
									)
								}
							},
							canEdit = msg.chatId.isEmpty(),
							photo = "",
							menu = null,
							more = false,
							adding = false,
							login = UsernameValidationItem(),
							refused = false,
							failed = false,
							denied = 0,
							candidates = emptyList(),
							query = "",
							media = false,
							files = emptyList(),
							links = emptyList(),
							previews = emptyMap(),
							voices = emptyList(),
							tab = GroupTab.Media,
							searchQuery = null,
							searchResults = emptyList(),
							searchLoading = false,
							searchError = null,
							openedMediaId = null,
							notificationsEnabled = msg.notificationsEnabled,
							notificationsDialog = false,
							sprint = "",
							channel = false,
							corporate = msg.corporate,
						)

						if (msg.chatId.isEmpty()) {
							content
						} else {
							State.Loading(content = content)
						}
					}
				}

				is Msg.ProfileLoaded        -> {
					val loading = this as? State.Loading ?: return this
					val content = loading.content
					val channel = msg.profile.type == ChatType.CHANNEL
					val members = if (msg.profile.members.isEmpty() || msg.profile.selfId.isEmpty()) {
						content.mates.map { mate ->
							val name = if (mate.self && msg.profile.owner.isNotEmpty()) {
								msg.profile.owner
							} else {
								mate.name
							}

							mate.copy(name = name)
						}
					} else {
						msg.profile.members.map { person ->
							GroupMate(
								name = person.displayName.ifBlank { person.username },
								self = person.userId == msg.profile.selfId,
								admin = person.role == "ADMIN",
								userId = person.userId,
								owner = person.role == "OWNER",
								photoId = person.photoId,
							)
						}
					}

					content.copy(
						title = msg.profile.title.ifBlank { content.title },
						description = msg.profile.description,
						mates = members,
						canEdit = !channel && members.any { member -> member.self },
						channel = channel,
						photo = msg.photo,
					)
				}

				is Msg.ProfileFailed        -> {
					val loading = this as? State.Loading ?: return this
					State.Error(
						content = loading.content,
						message = msg.message,
					)
				}

				is Msg.SprintLoaded         -> when (this) {
					is State.Content -> copy(sprint = msg.sprint)
					else             -> this
				}

				is Msg.MemberPhotosLoaded   -> when (this) {
					is State.Content -> copy(
						mates = mates.map { mate ->
							mate.copy(photoId = msg.photos[mate.userId] ?: mate.photoId)
						},
						candidates = candidates.map { person ->
							person.copy(photoId = msg.photos[person.userId] ?: person.photoId)
						},
					)

					else             -> this
				}

				is Msg.Dismissed            -> when (this) {
					is State.Content -> copy(menu = null, more = false)
					else             -> this
				}

				is Msg.MoreToggled          -> when (this) {
					is State.Content -> copy(more = !more, menu = null)
					else             -> this
				}

				is Msg.SearchClosed         -> when (this) {
					is State.Content -> copy(
						searchQuery = null,
						searchResults = emptyList(),
						searchLoading = false,
						searchError = null,
					)

					else             -> this
				}

				is Msg.GalleryClosed        -> when (this) {
					is State.Content -> copy(openedMediaId = null)
					else             -> this
				}

				is Msg.MediaClosed          -> when (this) {
					is State.Content -> copy(media = false)
					else             -> this
				}

				is Msg.AddClosed            -> when (this) {
					is State.Content -> copy(
						adding = false,
						query = "",
					)

					else             -> this
				}

				is Msg.QueryChanged         -> when (this) {
					is State.Content -> copy(query = msg.query)
					else             -> this
				}

				is Msg.CandidatesLoaded     -> when (this) {
					is State.Content -> copy(candidates = msg.candidates)
					else             -> this
				}

				is Msg.AddingStarted        -> when (this) {
					is State.Content -> copy(
						adding = true,
						query = "",
						login = UsernameValidationItem(),
						menu = null,
						more = false,
					)

					else             -> this
				}

				is Msg.SearchStarted        -> when (this) {
					is State.Content -> copy(
						searchQuery = searchQuery.orEmpty(),
						searchLoading = true,
						searchError = null,
						more = false,
					)

					else             -> this
				}

				is Msg.SearchLoaded         -> when (this) {
					is State.Content -> copy(
						searchResults = msg.results,
						searchLoading = false,
					)

					else             -> this
				}

				is Msg.SearchFailed         -> when (this) {
					is State.Content -> copy(
						searchLoading = false,
						searchError = msg.message,
					)

					else             -> this
				}

				is Msg.SearchQueryChanged   -> when (this) {
					is State.Content -> copy(
						searchQuery = msg.query,
						searchResults = msg.results,
					)

					else             -> this
				}

				is Msg.MemberPicked         -> when (this) {
					is State.Content -> copy(
						mates = mates + msg.member,
						candidates = candidates.filter { candidate ->
							candidate.userId != msg.userId
						},
					)

					else             -> this
				}

				is Msg.PickFailed           -> when (this) {
					is State.Content -> copy(
						mates = mates.filter { mate -> mate.userId != msg.userId },
						candidates = (listOf(msg.person) + candidates)
							.distinctBy(OrganizationMember::userId),
					)

					else             -> this
				}

				is Msg.LoginChanged         -> when (this) {
					is State.Content -> copy(login = msg.login)
					else             -> this
				}

				is Msg.Applied              -> when (this) {
					is State.Content -> copy(
						title = msg.title,
						description = msg.description,
						menu = null,
						more = false,
					)

					else             -> this
				}

				is Msg.MenuToggled          -> when (this) {
					is State.Content -> copy(
						menu = msg.name.takeIf { menu != msg.name },
						more = false,
					)

					else             -> this
				}

				is Msg.MenuClosed           -> when (this) {
					is State.Content -> copy(menu = null, more = false)
					else             -> this
				}

				is Msg.AdminMade            -> when (this) {
					is State.Content -> copy(
						mates = mates.map { person ->
							when {
								msg.userId.isEmpty() && person.name == msg.name
									&& !person.self             -> person.copy(admin = true)

								msg.userId.isNotEmpty() &&
									person.userId == msg.userId -> person.copy(admin = true)

								else                            -> person
							}
						},
						menu = null,
					)

					else             -> this
				}

				is Msg.MemberRemoved        -> when (this) {
					is State.Content -> copy(
						mates = mates.filter { person ->
							if (msg.userId.isEmpty()) {
								person.self || person.name != msg.name
							} else {
								person.userId != msg.userId
							}
						},
						menu = null,
					)

					else             -> this
				}

				is Msg.RemoveDenied         -> when (this) {
					is State.Content -> copy(menu = null, denied = denied + 1)
					else             -> this
				}

				is Msg.TransferFailed       -> when (this) {
					is State.Content -> copy(menu = null, failed = true)
					else             -> this
				}

				is Msg.TransferStarted      -> when (this) {
					is State.Content -> copy(menu = null, failed = false)
					else             -> this
				}

				is Msg.Transferred          -> when (this) {
					is State.Content -> copy(
						mates = mates.map { person ->
							when {
								person.userId == msg.userId -> person.copy(owner = true, admin = false)
								person.self                 -> person.copy(owner = false, admin = true)
								else                        -> person
							}
						},
						menu = null,
					)

					else             -> this
				}

				is Msg.MemberConfirmed      -> when (this) {
					is State.Content -> copy(
						adding = false,
						login = UsernameValidationItem(),
						mates = mates + msg.member,
					)

					else             -> this
				}

				is Msg.LeaveStarted         -> when (this) {
					is State.Content -> copy(refused = false, more = false)
					else             -> this
				}

				is Msg.LeaveRefused         -> when (this) {
					is State.Content -> copy(refused = true)
					else             -> this
				}

				is Msg.MediaOpened          -> when (this) {
					is State.Content -> copy(media = true, menu = null, more = false)
					else             -> this
				}

				is Msg.MediaLoaded          -> when (this) {
					is State.Content -> copy(
						files = msg.files,
						links = msg.links,
						voices = msg.voices,
					)

					else             -> this
				}

				is Msg.PreviewLoaded        -> when (this) {
					is State.Content -> copy(previews = previews + (msg.url to msg.preview))
					else             -> this
				}

				is Msg.TabChosen            -> when (this) {
					is State.Content -> copy(tab = msg.tab)
					else             -> this
				}

				is Msg.GalleryOpened        -> when (this) {
					is State.Content -> copy(openedMediaId = msg.fileId)
					else             -> this
				}

				is Msg.NotificationsOpened  -> when (this) {
					is State.Content -> copy(
						notificationsDialog = true,
						menu = null,
						more = false,
					)

					else             -> this
				}

				is Msg.NotificationsClosed  -> when (this) {
					is State.Content -> copy(notificationsDialog = false)
					else             -> this
				}

				is Msg.NotificationsChanged -> when (this) {
					is State.Content -> if (notificationsEnabled == msg.enabled) {
						this
					} else {
						copy(notificationsEnabled = msg.enabled)
					}

					else             -> this
				}

				is Msg.RequestFailed        -> when (this) {
					is State.Loading -> State.Error(
						content = content,
						message = msg.message,
					)

					is State.Error   -> State.Error(
						content = content,
						message = msg.message,
					)

					else             -> this
				}
			}
	}
}