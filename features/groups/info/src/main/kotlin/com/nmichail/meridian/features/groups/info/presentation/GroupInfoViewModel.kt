package com.nmichail.meridian.features.groups.info.presentation

import com.nmichail.meridian.features.groups.info.presentation.file.GroupFile
import com.nmichail.meridian.features.groups.info.presentation.file.GroupLink
import com.nmichail.meridian.features.groups.info.presentation.file.GroupMate
import com.nmichail.meridian.features.groups.info.presentation.file.GroupTab
import com.nmichail.meridian.features.groups.info.presentation.file.canManageMembers
import com.nmichail.meridian.features.groups.info.presentation.file.groupTabForFile
import com.nmichail.meridian.component.photopicker.domain.usecase.ReadChatPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.DownloadPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.SaveChatPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.SavePersonPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.core.network.error.ForbiddenException
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.core.validation.link.findWebLinks
import com.nmichail.meridian.core.validation.search.ContainsSearchValidator
import com.nmichail.meridian.core.validation.username.UsernameValidationItem
import com.nmichail.meridian.core.validation.username.ValidateUsernameUseCase
import com.nmichail.meridian.core.validation.username.isValid
import com.nmichail.meridian.features.groups.info.domain.MatchGroupMembersUseCase
import com.nmichail.meridian.features.groups.info.domain.usecase.LoadGroupLinkPreviewUseCase
import com.nmichail.meridian.shared.bots.atlassian.domain.usecase.MatchGroupEpicUseCase
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.organization.domain.entity.OrganizationMember
import com.nmichail.meridian.shared.organization.domain.usecase.ReadOrganizationMembersUseCase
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
import com.nmichail.meridian.shared.push.domain.usecase.IsChatNotificationsEnabledUseCase
import com.nmichail.meridian.shared.push.domain.usecase.ObserveChatNotificationsEnabledUseCase
import com.nmichail.meridian.shared.push.domain.usecase.SetChatNotificationsEnabledUseCase
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest

@Suppress("LargeClass")
class GroupInfoViewModel @Inject constructor(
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
	private val router: GroupInfoRouter,
) : BaseViewModel<GroupInfoState, GroupInfoIntent, GroupInfoEvent>() {

	private var leaving = false
	private var loadProfileJob: Job? = null
	private var searchJob: Job? = null
	private var voicePlaybackJob: Job? = null
	private var notificationsJob: Job? = null

	override fun initState(): GroupInfoState = GroupInfoState.Initial

	override fun applyIntent(intent: GroupInfoIntent) {
		when (intent) {
			is GroupInfoIntent.Load              -> handleLoad(intent)
			is GroupInfoIntent.Back              -> handleNavigateBack()
			is GroupInfoIntent.CancelAdd         -> handleCancelAdd()
			is GroupInfoIntent.ChangeQuery       -> handleQuery(intent.query)
			is GroupInfoIntent.Pick              -> handlePick(intent.userId)
			is GroupInfoIntent.Member            -> handleMember(intent.name)
			is GroupInfoIntent.Profile           -> handleProfile(intent.name, intent.corporate)
			is GroupInfoIntent.Dismiss           -> handleDismiss()
			is GroupInfoIntent.MakeAdmin         -> handleAdmin(intent.name)
			is GroupInfoIntent.Remove            -> handleRemove(intent.name)
			is GroupInfoIntent.Transfer          -> handleTransfer(intent.name)
			is GroupInfoIntent.More              -> handleMore()
			is GroupInfoIntent.Edit              -> handleEdit()
			is GroupInfoIntent.StartAdd          -> handleStartAdd()
			is GroupInfoIntent.OpenSearch        -> handleOpenSearch()
			is GroupInfoIntent.ChangeSearchQuery -> handleSearchQuery(intent.query)
			is GroupInfoIntent.OpenMessage       -> handleOpenMessage(intent.messageId, intent.corporate)
			is GroupInfoIntent.ChangeLogin       -> handleChangeLogin(intent.login)
			is GroupInfoIntent.ConfirmAdd        -> handleConfirm()
			is GroupInfoIntent.Leave             -> handleLeave()
			is GroupInfoIntent.OpenMedia         -> handleOpenMedia()
			is GroupInfoIntent.StartCall         -> handleStartCall()
			is GroupInfoIntent.CloseMedia        -> handleCloseMedia()
			is GroupInfoIntent.ChooseTab         -> handleTab(intent.tab)
			is GroupInfoIntent.OpenSaved         -> handleOpenSaved(intent.file)
			is GroupInfoIntent.PlaySaved         -> handleDownloadFile(intent.file)
			is GroupInfoIntent.PlayVoice         -> handlePlayVoice(intent.fileId)
			is GroupInfoIntent.Apply             -> handleApply(intent.title, intent.description)
			is GroupInfoIntent.OpenPlan            -> handleOpenPlan(intent.corporate)
			is GroupInfoIntent.OpenNotifications   -> handleOpenNotifications()
			is GroupInfoIntent.CloseNotifications  -> handleCloseNotifications()
			is GroupInfoIntent.ToggleNotifications -> handleToggleNotifications(intent.enabled)
		}
	}

	private fun handleLoadInitial(load: GroupInfoIntent.Load): GroupInfoState.Content {
		val mates = buildList {
			add(GroupMate(name = "", self = true, admin = false, userId = "", owner = false, photoId = ""))
			load.members.forEach { name ->
				add(GroupMate(name = name, self = false, admin = false, userId = "", owner = false, photoId = ""))
			}
		}

		return GroupInfoState.Content(
			chatId = load.chatId,
			title = load.title,
			description = "",
			mates = mates,
			canEdit = load.chatId.isEmpty(),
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
			notificationsEnabled = isChatNotificationsEnabledUseCase(load.chatId),
			notificationsDialog = false,
			sprint = "",
			channel = false,
		)
	}

	private fun handleLoad(load: GroupInfoIntent.Load) {
		if (state.value is GroupInfoState.Content || state.value is GroupInfoState.Loading) {
			return
		}

		val content = handleLoadInitial(load)
		handleObserveNotifications(content.chatId)

		if (load.chatId.isEmpty()) {
			setState(content)
			return
		}

		setState(GroupInfoState.Loading(content = content))
		handleLoadProfile(content)
	}

	private fun handleLoadProfile(content: GroupInfoState.Content) {
		loadProfileJob?.cancel()
		loadProfileJob = launchTry {
			val profile = readChatProfileUseCase(content.chatId)
			val channel = profile.type == ChatType.CHANNEL

			if (state.value !is GroupInfoState.Loading) {
				return@launchTry
			}

			val previousMembers = content.mates
			val members = if (profile.members.isEmpty() || profile.selfId.isEmpty()) {
				previousMembers.map { mate ->
					val name = if (mate.self && profile.owner.isNotEmpty()) profile.owner else mate.name

					mate.copy(name = name)
				}
			} else {
				profile.members.map { person ->
					GroupMate(
						name = person.displayName.ifBlank { person.username },
						self = person.userId == profile.selfId,
						admin = person.role == "ADMIN",
						userId = person.userId,
						owner = person.role == "OWNER",
						photoId = person.photoId,
					)
				}
			}

			if (profile.photoId.isNotEmpty()) {
				saveChatPhotoUseCase(content.chatId, profile.photoId)
			}

			setState(
				content.copy(
					title = profile.title.ifBlank { content.title },
					description = profile.description,
					mates = members,
					canEdit = !channel && members.any { member -> member.self },
					channel = channel,
					photo = profile.photoId.ifEmpty { readChatPhotoUseCase(content.chatId) },
				),
			)

			handleSaveMemberPhotos(members.map(GroupMate::userId))
			if (!channel) {
				handleLoadSprint(profile.title.ifBlank { content.title })
			}
		} catch { error ->
			setState(GroupInfoState.Error(content = content, message = error.userMessage()))
		}
	}

	private fun handleLoadSprint(title: String) {
		launchTry {
			val epic = matchGroupEpicUseCase(title)
			val current = state.value as? GroupInfoState.Content ?: return@launchTry
			setState(current.copy(sprint = epic?.sprint.orEmpty()))
		} catch { _ ->
			val current = state.value as? GroupInfoState.Content ?: return@catch
			setState(current.copy(sprint = ""))
		}
	}

	private suspend fun handleSaveMemberPhotos(userIds: List<String>) {
		val photos = userIds.filter(String::isNotEmpty).distinct().mapNotNull { userId ->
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

		val current = state.value as? GroupInfoState.Content ?: return
		setState(
			current.copy(
				mates = current.mates.map { mate ->
					mate.copy(photoId = photos[mate.userId] ?: mate.photoId)
				},
				candidates = current.candidates.map { person ->
					person.copy(photoId = photos[person.userId] ?: person.photoId)
				},
			),
		)
	}

	private fun handleFailure(error: Exception) {
		if (state.value is GroupInfoState.Content) {
			return
		}

		val content = when (val current = state.value) {
			is GroupInfoState.Loading -> current.content
			is GroupInfoState.Error   -> current.content
			else                      -> return
		}

		setState(GroupInfoState.Error(content = content, message = error.userMessage()))
	}

	private fun handleDismiss() {
		val current = state.value as? GroupInfoState.Content ?: return

		setState(current.copy(menu = null, more = false))
	}

	private fun handleMore() {
		val current = state.value as? GroupInfoState.Content ?: return

		setState(current.copy(more = !current.more, menu = null))
	}

	private fun handleNavigateBack() {
		val current = state.value as? GroupInfoState.Content

		if (current?.searchQuery != null) {
			searchJob?.cancel()
			setState(current.copy(searchQuery = null, searchResults = emptyList(), searchLoading = false, searchError = null))
			return
		}

		if (current != null && current.openedMediaId != null) {
			setState(current.copy(openedMediaId = null))

			return
		}

		if (current != null && current.media) {
			setState(current.copy(media = false))

			return
		}

		if (current != null && current.adding) {
			setState(current.copy(adding = false, query = ""))

			return
		}

		router.navigateBack()
	}

	private fun handleCancelAdd() {
		val current = state.value as? GroupInfoState.Content ?: return

		setState(current.copy(adding = false, query = ""))
	}

	private fun handleQuery(query: String) {
		val current = state.value as? GroupInfoState.Content ?: return

		val lookup = query.trim()

		setState(current.copy(query = query))

		if (lookup.length.compareTo(other = 3) < 0) {
			launchTry {
				val people = readOrganizationMembersUseCase()
				val currentState = state.value as? GroupInfoState.Content ?: return@launchTry

				if (currentState.query.trim() != lookup) {
					return@launchTry
				}

				setState(
					currentState.copy(
						candidates = matchGroupMembersUseCase(
							people,
							lookup,
							currentState.mates.mapNotNull { member -> member.userId.takeIf(String::isNotEmpty) }.toSet(),
						),
					),
				)
				handleSaveMemberPhotos(people.map(OrganizationMember::userId))
			} catch ::handleFailure

			return
		}

		launchTry {
			val people = searchPeopleUseCase(lookup).map { person ->
				OrganizationMember(
					userId = person.userId,
					username = person.username,
					displayName = person.displayName,
					photoId = person.photoId,
				)
			}
			val currentState = state.value as? GroupInfoState.Content ?: return@launchTry

			if (currentState.query.trim() != lookup) {
				return@launchTry
			}

			setState(
				currentState.copy(
					candidates = matchGroupMembersUseCase(
						people,
						lookup,
						currentState.mates.mapNotNull { member -> member.userId.takeIf(String::isNotEmpty) }.toSet(),
					),
				),
			)
			handleSaveMemberPhotos(people.map(OrganizationMember::userId))
		} catch ::handleFailure
	}

	private fun handleStartAdd() {
		val current = state.value as? GroupInfoState.Content ?: return

		if (!current.mates.canManageMembers()) {
			return
		}

		setState(
			current.copy(
				adding = true,
				query = "",
				login = UsernameValidationItem(),
				menu = null,
				more = false,
			),
		)

		launchTry {
			val people = readOrganizationMembersUseCase()
			val currentState = state.value as? GroupInfoState.Content ?: return@launchTry

			if (currentState.query.isBlank()) {
				setState(
					currentState.copy(
						candidates = matchGroupMembersUseCase(
							people,
							currentState.query,
							currentState.mates.mapNotNull { member -> member.userId.takeIf(String::isNotEmpty) }.toSet(),
						),
					),
				)
			}

			handleSaveMemberPhotos(people.map(OrganizationMember::userId))
		} catch ::handleFailure
	}

	private fun handleOpenSearch() {
		val current = state.value as? GroupInfoState.Content ?: return
		if (current.chatId.isEmpty() || searchJob?.isActive == true) {
			return
		}

		setState(current.copy(searchQuery = current.searchQuery.orEmpty(), searchLoading = true, searchError = null, more = false))

		searchJob = launchTry {
			val lines = loadMessagesUseCase(current.chatId).lines.asReversed()
			val content = state.value as? GroupInfoState.Content ?: return@launchTry

			val query = content.searchQuery ?: return@launchTry
			setState(content.copy(searchResults = findMessages(lines, query), searchLoading = false))
		} catch { error ->
			val content = state.value as? GroupInfoState.Content ?: return@catch
			setState(content.copy(searchLoading = false, searchError = error.userMessage()))
		}
	}

	private fun handleSearchQuery(query: String) {
		val current = state.value as? GroupInfoState.Content ?: return
		if (current.searchQuery == null) {
			return
		}

		val lines = readCachedMessagesUseCase(current.chatId)?.lines.orEmpty().asReversed()
		setState(current.copy(searchQuery = query, searchResults = findMessages(lines, query)))
	}

	private fun handleOpenMessage(messageId: String, corporate: Boolean) {
		val current = state.value as? GroupInfoState.Content ?: return
		val message = current.searchResults.firstOrNull { line -> line.id == messageId } ?: return
		router.navigateToMessage(
			chatId = current.chatId,
			title = current.title,
			corporate = corporate,
			messageId = message.id,
			rootId = message.threadRoot,
		)
	}

	private fun handlePick(userId: String) {
		val current = state.value as? GroupInfoState.Content ?: return
		val person = current.candidates.find { candidate -> candidate.userId == userId } ?: return

		if (current.mates.any { mate -> mate.userId == userId }) {
			return
		}

		val member = GroupMate(
			name = person.displayName.ifBlank { person.username },
			self = false,
			admin = false,
			userId = person.userId,
			owner = false,
			photoId = person.photoId,
		)
		val remaining = current.candidates.filter { candidate -> candidate.userId != userId }

		setState(current.copy(mates = current.mates + member, candidates = remaining))

		if (current.chatId.isEmpty()) {
			return
		}

		launchTry {
			addChatMemberUseCase(current.chatId, userId)
			handleSaveMemberPhotos(listOf(userId))
		} catch { error ->
			val failed = state.value as? GroupInfoState.Content ?: return@catch

			setState(
				failed.copy(
					mates = failed.mates.filter { mate -> mate.userId != userId },
					candidates = (listOf(person) + failed.candidates).distinctBy(OrganizationMember::userId),
				),
			)
			handleFailure(error)
		}
	}

	private fun handleChangeLogin(login: String) {
		val current = state.value as? GroupInfoState.Content ?: return

		setState(current.copy(login = UsernameValidationItem(data = login)))
	}

	private fun handleApply(title: String, description: String) {
		val current = state.value as? GroupInfoState.Content ?: return

		setState(
			current.copy(
				title = title,
				description = description,
				menu = null,
				more = false,
			),
		)
	}

	private fun handleMember(name: String) {
		val current = state.value as? GroupInfoState.Content ?: return

		val member = current.mates.find { person -> person.name == name && !person.self }

		if (member == null) {
			return
		}

		setState(
			current.copy(
				menu = name.takeIf { current.menu != name },
				more = false,
			),
		)
	}

	private fun handleProfile(name: String, corporate: Boolean) {
		val current = state.value as? GroupInfoState.Content ?: return

		val member = current.mates.find { person -> person.name == name && !person.self && person.userId.isNotEmpty() } ?: return

		setState(current.copy(menu = null, more = false))

		router.navigateToPerson(userId = member.userId, corporate = corporate)
	}

	private fun handleAdmin(name: String) {
		val current = state.value as? GroupInfoState.Content ?: return

		val member = current.mates.find { person -> person.name == name && !person.self && !person.owner } ?: return

		if (member.userId.isEmpty() || current.chatId.isEmpty()) {
			setState(
				current.copy(
					mates = current.mates.map { person ->
						if (person.name == name && !person.self) person.copy(admin = true) else person
					},
					menu = null,
				),
			)

			return
		}

		launchTry {
			promoteChatUseCase(current.chatId, member.userId)

			val currentState = state.value as? GroupInfoState.Content ?: return@launchTry

			setState(
				currentState.copy(
					mates = currentState.mates.map { person ->
						if (person.userId == member.userId) person.copy(admin = true) else person
					},
					menu = null,
				),
			)
		} catch ::handleFailure
	}

	private fun handleRemove(name: String) {
		val current = state.value as? GroupInfoState.Content ?: return

		if (!current.mates.canManageMembers()) {
			return
		}

		val member = current.mates.find { person -> person.name == name && !person.self } ?: return

		if (member.owner) {
			setState(current.copy(menu = null, denied = current.denied + 1))

			return
		}

		if (member.userId.isEmpty() || current.chatId.isEmpty()) {
			setState(
				current.copy(
					mates = current.mates.filter { person -> person.self || person.name != name },
					menu = null,
				),
			)

			return
		}

		launchTry {
			removeChatMemberUseCase(current.chatId, member.userId)

			val currentState = state.value as? GroupInfoState.Content ?: return@launchTry

			setState(
				currentState.copy(
					mates = currentState.mates.filter { person -> person.userId != member.userId },
					menu = null,
				),
			)
		} catch ::refuseRemove
	}

	private fun refuseRemove(error: Exception) {
		if (error is ForbiddenException) {
			val current = state.value as? GroupInfoState.Content ?: return

			setState(current.copy(menu = null, denied = current.denied + 1))

			return
		}

		handleFailure(error)
	}

	private fun handleTransfer(name: String) {
		val current = state.value as? GroupInfoState.Content ?: return

		val member = current.mates.find { person -> person.name == name && !person.self } ?: return

		if (member.userId.isEmpty() || current.chatId.isEmpty()) {
			setState(current.copy(menu = null, failed = true))

			return
		}

		setState(current.copy(menu = null, failed = false))

		launchTry {
			transferChatUseCase(current.chatId, member.userId)

			val currentState = state.value as? GroupInfoState.Content ?: return@launchTry

			setState(
				currentState.copy(
					mates = currentState.mates.map { person ->
						when {
							person.userId == member.userId -> person.copy(owner = true, admin = false)
							person.self                    -> person.copy(owner = false, admin = true)
							else                           -> person
						}
					},
					menu = null,
				),
			)
		} catch {
			val currentState = state.value as? GroupInfoState.Content ?: return@catch

			setState(currentState.copy(failed = true))
		}
	}

	private fun handleConfirm() {
		val current = state.value as? GroupInfoState.Content ?: return

		if (!current.mates.canManageMembers()) {
			return
		}

		val checked = validateUsernameUseCase(current.login.data.trim())

		if (!checked.isValid()) {
			setState(current.copy(login = checked))

			return
		}

		if (current.mates.any { mate -> mate.name.equals(checked.data, ignoreCase = true) }) {
			setState(current.copy(adding = false, login = UsernameValidationItem()))

			return
		}

		launchTry {
			val person = findPersonUseCase(checked.data)
			addChatMemberUseCase(current.chatId, person.userId)
			val currentState = state.value as? GroupInfoState.Content ?: return@launchTry
			val name = person.displayName.ifBlank { person.username }

			val mate = GroupMate(
				name = name,
				self = false,
				admin = false,
				userId = person.userId,
				owner = false,
				photoId = person.photoId,
			)

			setState(
				currentState.copy(
					adding = false,
					login = UsernameValidationItem(),
					mates = currentState.mates + mate,
				),
			)

			handleSaveMemberPhotos(listOf(person.userId))
		} catch ::handleFailure
	}

	private fun handleLeave() {
		val content = when (val current = state.value) {
			is GroupInfoState.Content -> current
			is GroupInfoState.Loading -> current.content
			is GroupInfoState.Error   -> current.content
			else                      -> return
		}

		if (content.chatId.isEmpty() || leaving) {
			return
		}

		leaving = true

		val current = state.value as? GroupInfoState.Content
		if (current != null) {
			setState(current.copy(refused = false, more = false))
		}

		launchTry {
			leaveChatUseCase(content.chatId)

			router.exitChat()
		} catch ::refuseLeave
	}

	private fun refuseLeave(error: Exception) {
		leaving = false

		if (error is ForbiddenException) {
			val current = state.value as? GroupInfoState.Content ?: return

			setState(current.copy(refused = true))

			return
		}

		handleFailure(error)
	}

	private fun handleOpenMedia() {
		val current = state.value as? GroupInfoState.Content ?: return

		setState(current.copy(media = true, menu = null, more = false))

		if (current.chatId.isEmpty()) {
			return
		}

		launchTry {
			val lines = loadMessagesUseCase(current.chatId).lines
			val currentState = state.value as? GroupInfoState.Content ?: return@launchTry

			setState(
				currentState.copy(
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
		val links = (state.value as? GroupInfoState.Content)?.links.orEmpty()
		links.forEach { link ->
			launchTry {
				val preview = loadGroupLinkPreviewUseCase(link.url) ?: return@launchTry
				val current = state.value as? GroupInfoState.Content ?: return@launchTry
				setState(current.copy(previews = current.previews + (link.url to preview)))
			}
		}
	}

	private fun handleStartCall() {
		val current = state.value as? GroupInfoState.Content ?: return
		if (current.chatId.isEmpty() || current.channel) {
			return
		}
		router.navigateToCall(chatId = current.chatId, title = current.title, video = false)
	}

	private fun handleCloseMedia() {
		val current = state.value as? GroupInfoState.Content ?: return

		setState(current.copy(media = false))
	}

	private fun handleTab(tab: GroupTab) {
		val current = state.value as? GroupInfoState.Content ?: return

		setState(current.copy(tab = tab))
	}

	private fun handleOpenSaved(file: GroupFile) {
		val current = state.value as? GroupInfoState.Content ?: return

		if (groupTabForFile(file.type) == GroupTab.Media) {
			setState(current.copy(openedMediaId = file.id))
			return
		}

		handleDownloadFile(file)
	}

	private fun handlePlayVoice(fileId: String) {
		val current = state.value as? GroupInfoState.Content ?: return
		if (current.voices.none { line -> line.fileId == fileId }) {
			return
		}

		voicePlaybackJob?.cancel()
		voicePlaybackJob = launchTry {
			setEvent(GroupInfoEvent.VoiceReady(fileId, downloadPhotoUseCase(fileId)))
		} catch ::handleFailure
	}

	private fun handleDownloadFile(file: GroupFile) {
		launchTry {
			setEvent(
				GroupInfoEvent.Opened(
					name = file.name,
					type = file.type,
					bytes = downloadPhotoUseCase(file.id),
				),
			)
		} catch ::handleFailure
	}

	private fun handleEdit() {
		val current = state.value as? GroupInfoState.Content ?: return

		if (!current.canEdit || current.channel) {
			return
		}

		setState(current.copy(menu = null, more = false))

		router.navigateToEdit(
			chatId = current.chatId,
			title = current.title,
			description = current.description,
		)
	}

	private fun handleObserveNotifications(chatId: String) {
		if (chatId.isBlank() || notificationsJob?.isActive == true) {
			return
		}
		notificationsJob = launchTry {
			observeChatNotificationsEnabledUseCase(chatId).collectLatest { enabled ->
				val current = state.value as? GroupInfoState.Content ?: return@collectLatest
				if (current.notificationsEnabled != enabled) {
					setState(current.copy(notificationsEnabled = enabled))
				}
			}
		} catch { _ ->
			// ignored
		}
	}

	private fun handleOpenPlan(corporate: Boolean) {
		val current = state.value as? GroupInfoState.Content ?: return
		if (current.channel) {
			return
		}
		router.navigateToPlan(current.chatId, current.title, corporate)
	}

	private fun handleOpenNotifications() {
		val current = state.value as? GroupInfoState.Content ?: return
		setState(current.copy(notificationsDialog = true, menu = null, more = false))
	}

	private fun handleCloseNotifications() {
		val current = state.value as? GroupInfoState.Content ?: return
		setState(current.copy(notificationsDialog = false))
	}

	private fun handleToggleNotifications(enabled: Boolean) {
		val current = state.value as? GroupInfoState.Content ?: return
		if (current.chatId.isBlank()) {
			return
		}
		setState(current.copy(notificationsEnabled = enabled))
		launchTry {
			setChatNotificationsEnabledUseCase(current.chatId, enabled)
		} catch { _ ->
			val latest = state.value as? GroupInfoState.Content ?: return@catch
			setState(latest.copy(notificationsEnabled = !enabled))
		}
	}
}

private fun findMessages(lines: List<ChatLine>, query: String): List<ChatLine> {
	if (query.isBlank()) {
		return emptyList()
	}

	return lines.filter { line ->
		!line.deleted && !line.service && line.vote == null && line.end == null &&
			(ContainsSearchValidator.contains(query, line.text) || ContainsSearchValidator.contains(query, line.fileName))
	}
}

private fun groupLinks(lines: List<ChatLine>): List<GroupLink> = lines.asReversed().asSequence()
	.filterNot { line -> line.deleted || line.service }
	.flatMap { line ->
		val links = findWebLinks(line.text).toList()
		val description = StringBuilder(line.text).apply {
			links.asReversed().forEach { link -> delete(link.range.first, link.range.last + 1) }
		}.toString().trim().takeIf { text -> text.any(Char::isLetterOrDigit) }.orEmpty()
		links.map { link -> GroupLink(url = link.url, description = description) }
	}
	.distinctBy(GroupLink::url)
	.toList()

private fun savedFile(line: ChatLine): GroupFile? {
	if (line.deleted || line.fileId.isEmpty()) {
		return null
	}

	return GroupFile(id = line.fileId, name = line.fileName, type = line.fileType, sentAt = line.sentAt)
}
