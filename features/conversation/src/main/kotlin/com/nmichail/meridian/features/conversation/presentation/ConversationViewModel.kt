package com.nmichail.meridian.features.conversation.presentation

import com.nmichail.meridian.component.photopicker.domain.usecase.DownloadPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.ReadChatPhotoUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.UploadPhotoUseCase
import com.nmichail.meridian.shared.voice.domain.usecase.ReadVoiceLoudnessUseCase
import com.nmichail.meridian.shared.voice.domain.usecase.ReadVoiceTranscriptUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.NoteFacesUseCase
import com.nmichail.meridian.core.network.error.presentation.DefaultErrorEvent
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.presentation.NonBlockingErrorProcessResult
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.core.validation.shortname.ShortNameUseCase
import com.nmichail.meridian.core.validation.mention.ApplyMentionUseCase
import com.nmichail.meridian.core.validation.mention.EveryoneMentionUseCase
import com.nmichail.meridian.core.validation.mention.MatchMentionUseCase
import com.nmichail.meridian.core.validation.mention.MentionQueryUseCase
import com.nmichail.meridian.shared.chat.presentation.asFile
import com.nmichail.meridian.shared.chat.presentation.markedFile
import com.nmichail.meridian.shared.chat.presentation.mediaType
import com.nmichail.meridian.features.conversation.presentation.compose.component.days
import com.nmichail.meridian.features.conversation.presentation.compose.message.faceIds
import com.nmichail.meridian.shared.chat.domain.entity.Poll
import com.nmichail.meridian.shared.chat.domain.entity.PollEnd
import com.nmichail.meridian.shared.chat.domain.entity.Vote
import com.nmichail.meridian.features.conversation.presentation.compose.component.keepingEdits
import com.nmichail.meridian.features.conversation.presentation.compose.message.mergeViewers
import com.nmichail.meridian.features.conversation.presentation.compose.message.mineReaction
import com.nmichail.meridian.features.conversation.presentation.compose.message.reactionEmoji
import com.nmichail.meridian.features.conversation.presentation.compose.message.reactionEmojis
import com.nmichail.meridian.features.conversation.presentation.compose.message.usedReaction
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.chat.domain.entity.ChatThread
import com.nmichail.meridian.shared.chat.domain.realtime.ChatRealtime
import com.nmichail.meridian.shared.chat.domain.usecase.DeleteMessageUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.LoadMessagesUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.LoadStatusUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatsUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadCachedMessagesUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.MarkReadUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReactUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadReactionsUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.SaveReactionUseCase
import com.nmichail.meridian.shared.chat.domain.entity.ForwardDraft
import com.nmichail.meridian.shared.chat.domain.entity.ForwardItem
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.usecase.ClearForwardDraftUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadForwardDraftUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.SendMessageUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.SendPollEndUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.SendPollUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.SendVoteUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.SaveForwardDraftUseCase
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import java.time.Instant
import javax.inject.Inject

@Suppress("LargeClass")
class ConversationViewModel @Inject constructor(
	private val loadMessagesUseCase: LoadMessagesUseCase,
	private val readCachedMessagesUseCase: ReadCachedMessagesUseCase,
	private val readChatsUseCase: ReadChatsUseCase,
	private val sendMessageUseCase: SendMessageUseCase,
	private val sendPollUseCase: SendPollUseCase,
	private val sendVoteUseCase: SendVoteUseCase,
	private val sendPollEndUseCase: SendPollEndUseCase,
	private val markReadUseCase: MarkReadUseCase,
	private val readReactionsUseCase: ReadReactionsUseCase,
	private val saveReactionUseCase: SaveReactionUseCase,
	private val reactUseCase: ReactUseCase,
	private val deleteMessageUseCase: DeleteMessageUseCase,
	private val mentionQueryUseCase: MentionQueryUseCase,
	private val applyMentionUseCase: ApplyMentionUseCase,
	private val matchMentionUseCase: MatchMentionUseCase,
	private val everyoneMentionUseCase: EveryoneMentionUseCase,
	private val shortNameUseCase: ShortNameUseCase,
	private val realtime: ChatRealtime,
	private val errorDelegate: ErrorDelegate,
	private val router: ConversationRouter,
	private val getUserIdUseCase: GetUserIdUseCase,
	private val uploadPhotoUseCase: UploadPhotoUseCase,
	private val downloadPhotoUseCase: DownloadPhotoUseCase,
	private val readVoiceTranscriptUseCase: ReadVoiceTranscriptUseCase,
	private val readVoiceLoudnessUseCase: ReadVoiceLoudnessUseCase,
	private val readChatPhotoUseCase: ReadChatPhotoUseCase,
	private val noteFacesUseCase: NoteFacesUseCase,
	private val readForwardDraftUseCase: ReadForwardDraftUseCase,
	private val saveForwardDraftUseCase: SaveForwardDraftUseCase,
	private val clearForwardDraftUseCase: ClearForwardDraftUseCase,
	private val loadStatusUseCase: LoadStatusUseCase,
	) : BaseViewModel<ConversationState, ConversationIntent, ConversationEvent>() {
	private companion object {
		const val PREVIEW_LIMIT = 140
	}

	override fun initState(): ConversationState = ConversationState.Initial

	override fun applyIntent(intent: ConversationIntent) {
		when (intent) {
			is ConversationIntent.LoadInitialData    -> handleLoadInitialData(intent)
			is ConversationIntent.ChangeDraft        -> handleChangeDraft(intent.draft)
			is ConversationIntent.PickMention        -> handlePickMention(intent.token)
			is ConversationIntent.BeginEdit          -> handleBeginEdit(intent.message)
			is ConversationIntent.CancelEdit         -> handleCancelEdit()
			is ConversationIntent.StartReply         -> handleStartReply(intent.author, intent.text)
			is ConversationIntent.CancelReply        -> handleCancelReply()
			is ConversationIntent.AttachFile         -> handleAttach(intent.name, intent.type, intent.bytes, intent.document)
			is ConversationIntent.AttachPhotos       -> handleAttachPhotos(intent.files)
			is ConversationIntent.SendPoll           -> handleSendPoll(intent)
			is ConversationIntent.Vote               -> handleSendVote(
				Vote(intent.pollId, intent.option, intent.question),
			)
			is ConversationIntent.FinishPoll         -> handleSendPollEnd(
				PollEnd(intent.pollId),
			)
			is ConversationIntent.OpenPollVotes      -> handleOpenPollVotes(intent.pollId)
			is ConversationIntent.DismissPollVotes   -> handleDismissPollVotes()
			is ConversationIntent.ComposePoll        -> handleComposePoll()
			is ConversationIntent.DismissComposePoll -> handleDismissComposePoll()
			is ConversationIntent.ClearFile          -> handleClearFile()
			is ConversationIntent.OpenFile           -> handleOpenFile(intent.fileId, intent.fileName, intent.fileType)
			is ConversationIntent.ReadVoice          -> handleReadVoice(intent.fileId)
			is ConversationIntent.PlayFile           -> handleDownloadFile(intent.fileId, intent.fileName, intent.fileType)
			is ConversationIntent.Send               -> handleSendDraft()
			is ConversationIntent.NavigateBack       -> handleNavigateBack()
			is ConversationIntent.SyncTitles         -> handleSyncTitles()
			is ConversationIntent.OpenPerson         -> handleOpenPerson()
			is ConversationIntent.StartCall          -> handleStartCall()
			is ConversationIntent.OpenLink           -> handleOpenLink(intent.url)
			is ConversationIntent.OpenMessage        -> handleOpenMessage(intent.lineId)
			is ConversationIntent.DismissMessageMenu -> handleDismissMessageMenu()
			is ConversationIntent.PickReaction       -> handlePickReaction(intent.lineId, intent.reaction)
			is ConversationIntent.Pin                -> handlePin(intent.lineId)
			is ConversationIntent.PinSelection       -> handlePinSelection()
			is ConversationIntent.StartDiscussion    -> handleStartDiscussion(intent.lineId)
			is ConversationIntent.StartSelection     -> handleStartSelection(intent.lineId)
			is ConversationIntent.ClearSelection     -> handleClearSelection()
			is ConversationIntent.DeleteSelection    -> handleDeleteSelection()
			is ConversationIntent.StartForward       -> handleStartForward(intent.lineId)
			is ConversationIntent.ApplyForward       -> handleApplyForward()
			is ConversationIntent.CancelForward      -> handleCancelForward()
		}
	}

	private fun handleLoadInitialData(load: ConversationIntent.LoadInitialData) {
		if (state.value != ConversationState.Initial) {
			return
		}

		val bot = load.chatId.startsWith("bot:")
		setState(initialContent(load, bot))

		if (readForwardDraftUseCase() != null) {
			handleApplyForward()
		}

		if (bot) {
			handleOpenBot()
		} else {
			handleOpenChat()
		}
	}

	private fun initialContent(
		load: ConversationIntent.LoadInitialData,
		bot: Boolean,
	) = ConversationState.Content(
		title = load.title,
		lines = emptyList(),
		days = emptyMap(),
		pollVotes = emptyMap(),
		votesPollId = null,
		composePoll = false,
		members = 0,
		people = emptyList(),
		selfName = "",
		chatId = load.chatId.removePrefix("bot:"),
		bot = bot,
		draft = "",
		mentionQuery = null,
		mentions = emptyList(),
		mentionEveryone = false,
		editingId = null,
		editingText = "",
		sending = false,
		menuLineId = null,
		pinnedId = emptyList(),
		selectedId = emptySet(),
		forwardFrom = "",
		forwardContent = ForwardContent.None,
		forwardPhotoId = "",
		forwardItems = emptyList(),
		reactions = emptyMap(),
		reactionViewers = emptyMap(),
		usedReactions = emptyList(),
		corporate = load.corporate,
		replyAuthor = "",
		replyName = "",
		replyText = "",
		rootId = load.rootId,
		personId = load.personId,
		barPhoto = "",
		description = "",
		statusOnline = false,
		statusLastSeen = "",
		files = emptyList(),
		fileName = "",
		previews = emptyList(),
		photo = "",
		voiceText = emptyMap(),
		voiceReading = emptySet(),
		markedReadId = null,
		writable = true,
		type = null,
	)

	private fun handleOpenBot() {
		val current = state.value as? ConversationState.Content ?: return

		launchTry {
			handlePublish(helloThread(current.title))
		} catch ::handleRefreshFailure
	}

	private fun handleOpenChat() {
		val current = state.value as? ConversationState.Content ?: return

		val thread = readCachedMessagesUseCase(current.chatId)
			?: ChatThread(
				lines = emptyList(),
				members = 0,
				readUpTo = null,
				reactions = emptyMap(),
				reactionViewers = emptyMap(),
				people = emptyList(),
				selfName = "",
				description = "",
				photoId = "",
				writable = true,
				type = null,
			)

		launchTry {
			handlePublish(thread)
		} catch ::handleRefreshFailure
		handleListen()
		handleLoadMessages()
		handleLoadStatus()
	}

	private fun handleLoadStatus() {
		val current = state.value as? ConversationState.Content ?: return

		if (current.personId.isEmpty()) {
			return
		}

		launchTry {
			val status = loadStatusUseCase(current.personId)
			val shown = state.value as? ConversationState.Content ?: return@launchTry

			if (shown.personId != current.personId) {
				return@launchTry
			}

			setState(
				shown.copy(
					statusOnline = status.online,
					statusLastSeen = status.lastSeenAt,
				),
			)
		} catch { ignored ->
		}
	}

	private fun handleListen() {
		realtime.ensureStarted()

		launchTry {
			realtime.chatIds.collect { changed ->
				val current = state.value as? ConversationState.Content ?: return@collect

				if (changed == current.chatId) {
					handleLoadMessages()
				}
			}
		} catch ::handleRefreshFailure
	}

	private fun handleChangeDraft(value: String) {
		handleDraft(value)
	}

	private fun handlePickMention(token: String) {
		val currentState = state.value as? ConversationState.Content ?: return

		val next = applyMentionUseCase(
			draft = currentState.draft,
			token = token,
		)

		handleDraft(next)
	}

	private fun handleBeginEdit(message: ChatLine) {
		if (!message.mine || message.deleted) {
			return
		}

		val currentState = state.value as? ConversationState.Content ?: return

		setState(
			currentState.copy(
				menuLineId = null,
				editingId = message.id,
				editingText = message.text,
				replyAuthor = "",
				replyName = "",
				replyText = "",
			),
		)

		handleDraft(message.text)
	}

	private fun handleCancelEdit() {
		val currentState = state.value as? ConversationState.Content ?: return

		setState(
			currentState.copy(
				editingId = null,
				editingText = "",
			),
		)

		handleDraft("")
	}

	private fun handleStartReply(author: String, text: String) {
		val currentState = state.value as? ConversationState.Content ?: return

		setState(
			currentState.copy(
				menuLineId = null,
				replyAuthor = author,
				replyName = shortNameUseCase(author),
				replyText = text,
				editingId = null,
				editingText = "",
			)
		)
	}

	private fun handleCancelReply() {
		val current = state.value as? ConversationState.Content ?: return

		setState(current.copy(replyAuthor = "", replyName = "", replyText = ""))
	}

	private fun handleAttach(name: String, type: String, bytes: ByteArray, document: Boolean) {
		val currentState = state.value as? ConversationState.Content ?: return
		val file = DraftFile(name = name, type = type, bytes = bytes, document = document)

		if (!file.accepted()) {
			setEvent(ConversationEvent.FileRejected)

			return
		}

		val files = listOf(file)
		setState(currentState.copy(files = files, fileName = files.attachedName(), previews = files.previews()))
	}

	private fun handleAttachPhotos(picked: List<DraftFile>) {
		val currentState = state.value as? ConversationState.Content ?: return
		val accepted = picked.filter { file -> file.accepted() }.take(n = 10)

		if (accepted.isEmpty()) {
			setEvent(ConversationEvent.FileRejected)

			return
		}

		setState(currentState.copy(files = accepted, fileName = accepted.attachedName(), previews = accepted.previews()))

		if (accepted.size < picked.size) {
			setEvent(ConversationEvent.FileRejected)
		}
	}

	private fun handleClearFile() {
		val current = state.value as? ConversationState.Content ?: return

		setState(current.copy(files = emptyList(), fileName = "", previews = emptyList()))
	}

	private fun handleOpenFile(fileId: String, fileName: String, fileType: String) {
		val current = state.value as? ConversationState.Content
		val kind = fileType.mediaType()
		val picture = !fileType.asFile() && (kind.startsWith("image/") || kind.startsWith("video/"))

		if (current != null && picture) {
			setState(current.copy(photo = fileId))
		} else {
			handleDownloadFile(fileId, fileName, fileType)
		}
	}

	private fun handleOpenLink(url: String) {
		val code = conferenceCode(url)
		if (code != null) {
			router.navigateToConference(code, conferenceTitle(url), conferenceQuery(url, "photo"))
		} else if (url.startsWith("https://", ignoreCase = true) || url.startsWith("http://", ignoreCase = true)) {
			router.openWebLink(url)
		}
	}

	private fun handleStartCall() {
		val current = state.value as? ConversationState.Content ?: return
		if (current.bot || current.type == null || current.type == ChatType.CHANNEL) {
			return
		}
		val currentUserId = getUserIdUseCase().orEmpty()
		if (currentUserId.isNotEmpty() && current.personId == currentUserId) {
			setEvent(ConversationEvent.CannotCallSelf)
			return
		}
		router.navigateToCall(current.chatId, current.title, current.personId, video = false)
	}

	private fun handleNavigateBack() {
		val current = state.value as? ConversationState.Content

		if (current != null && current.photo.isNotEmpty()) {
			setState(current.copy(photo = ""))
		} else {
			router.navigateBack()
		}
	}

	private fun handleReadVoice(fileId: String) {
		val currentState = state.value as? ConversationState.Content ?: return

		if (fileId.isEmpty() || fileId in currentState.voiceReading) {
			return
		}

		if (fileId in currentState.voiceText) {
			setState(currentState.copy(voiceText = currentState.voiceText - fileId))
			return
		}

		setState(currentState.copy(voiceReading = currentState.voiceReading + fileId))
		launchTry {
			val text = readVoiceTranscriptUseCase(fileId)
			val content = state.value as? ConversationState.Content ?: return@launchTry

			setState(
				content.copy(
					voiceText = content.voiceText + (fileId to text),
					voiceReading = content.voiceReading - fileId,
				),
			)
		} catch { error ->
			val content = state.value as? ConversationState.Content

			if (content != null) {
				setState(content.copy(voiceReading = content.voiceReading - fileId))
			}

			handleRefreshFailure(error)
		}
	}

	private fun handleDownloadFile(fileId: String, fileName: String, fileType: String) = launchTry {
		setEvent(ConversationEvent.OpenedFile(fileName, fileType, downloadPhotoUseCase(fileId), fileId))
	} catch ::handleRefreshFailure

	private fun handleSendDraft() {
		val currentState = state.value as? ConversationState.Content ?: return
		val files = currentState.files
		val draft = currentState.draft.trim()
		val text = when {
			draft.isNotEmpty()                                                     -> draft
			files.any { file -> file.document || !file.type.startsWith("image/") } -> files.spokenName()
			files.isNotEmpty()                                                     -> ""
			else                                                                   -> ""
		}
		val forwardItems = currentState.forwardItems
		val empty = text.isEmpty() && files.isEmpty() && forwardItems.isEmpty()

		if (empty || currentState.sending) {
			return
		}

		if (currentState.editingId != null) {
			handleApplyEdit(text)

			return
		}

		if (currentState.bot) {
			handleSendBot(text, currentState.replyAuthor, currentState.replyText)

			return
		}

		handleSendMessage(currentState, text, forwardItems)
	}

	private fun handleSendMessage(
		currentState: ConversationState.Content,
		text: String,
		forwardItems: List<ForwardItem>,
	) {
		val files = currentState.files
		val forwardFrom = currentState.forwardFrom
		val forwardPhotoId = currentState.forwardPhotoId

		clearForwardDraftUseCase()
		setState(
			currentState.copy(
				sending = true,
				replyAuthor = "",
				replyName = "",
				replyText = "",
				forwardFrom = "",
				forwardContent = ForwardContent.None,
				forwardPhotoId = "",
				forwardItems = emptyList(),
				fileName = "",
				previews = emptyList(),
			),
		)
		handleDraft("")

		launchTry {
			forwardItems.forEach { item ->
				val photos = if (item.fileId.isNotEmpty()) listOf(item.fileId) else emptyList()
				sendMessageUseCase(
					chatId = currentState.chatId,
					text = item.text,
					replyAuthor = "",
					replyText = "",
					threadRoot = currentState.rootId.orEmpty(),
					fileId = item.fileId,
					fileName = item.fileName,
					fileType = item.fileType,
					photoId = photos,
					forwardFrom = forwardFrom,
					forwardPhotoId = forwardPhotoId,
					pushPreview = handlePushPreview(item.text, photos, item.fileId, item.fileName),
				)
			}

			if (text.isNotEmpty() || files.isNotEmpty()) {
				handleUpload(currentState, text, files)
			}

			val sent = state.value as? ConversationState.Content ?: return@launchTry

			setState(sent.copy(sending = false, files = emptyList()))
			handleLoadMessages()
		} catch { error ->
			handleRestoreForwardAfterSendFailure(
				currentState = currentState,
				forwardItems = forwardItems,
				forwardFrom = forwardFrom,
				forwardPhotoId = forwardPhotoId,
			)
			handleSendFailure(error)
		}
	}

	private fun handleRestoreForwardAfterSendFailure(
		currentState: ConversationState.Content,
		forwardItems: List<ForwardItem>,
		forwardFrom: String,
		forwardPhotoId: String,
	) {
		val current = state.value as? ConversationState.Content ?: return
		if (forwardItems.isEmpty()) {
			setState(
				current.copy(
					fileName = current.files.attachedName(),
					previews = current.files.previews(),
				),
			)
			return
		}

		saveForwardDraftUseCase(
			ForwardDraft(
				from = forwardFrom,
				photoId = forwardPhotoId,
				items = forwardItems,
			),
		)
		setState(
			current.copy(
				fileName = current.files.attachedName(),
				previews = current.files.previews(),
				forwardFrom = forwardFrom,
				forwardContent = currentState.forwardContent,
				forwardPhotoId = forwardPhotoId,
				forwardItems = forwardItems,
			),
		)
	}

	private suspend fun handleUpload(currentState: ConversationState.Content, text: String, files: List<DraftFile>) {
		val chatId = currentState.chatId
		val replyAuthor = currentState.replyAuthor
		val replyText = currentState.replyText
		val threadRoot = currentState.rootId.orEmpty()

		if (files.isEmpty()) {
			sendMessageUseCase(
				chatId = chatId,
				text = text,
				replyAuthor = replyAuthor,
				replyText = replyText,
				threadRoot = threadRoot,
				fileId = "",
				fileName = "",
				fileType = "",
				photoId = emptyList(),
				forwardFrom = "",
				forwardPhotoId = "",
				pushPreview = handlePushPreview(text, emptyList(), "", ""),
			)
			return
		}

		files.forEachIndexed { index, file ->
			val photoId = uploadPhotoUseCase(file.bytes, file.type)
			val image = file.type.startsWith("image/") && !file.document
			val caption = when {
				index != 0        -> if (image) "" else file.name
				text.isNotEmpty() -> text
				image             -> ""
				else              -> file.name
			}
			val sentAsFile = file.document || file.type.startsWith("video/")
			val fileType = if (sentAsFile) file.type.markedFile(file.bytes.size) else file.type
			val photos = listOf(photoId)

			sendMessageUseCase(
				chatId = chatId,
				text = caption,
				replyAuthor = if (index == 0) replyAuthor else "",
				replyText = if (index == 0) replyText else "",
				threadRoot = threadRoot,
				fileId = photoId,
				fileName = file.name,
				fileType = fileType,
				photoId = photos,
				forwardFrom = "",
				forwardPhotoId = "",
				pushPreview = handlePushPreview(caption, photos, photoId, file.name),
			)
		}
	}

	private fun handlePushPreview(
		text: String,
		photoId: List<String>,
		fileId: String,
		fileName: String,
	): String? = when {
		handleVoiceFileName(text) || handleVoiceFileName(fileName) -> "Голосовое сообщение"

		text.isNotBlank() -> text.take(PREVIEW_LIMIT)
		photoId.isNotEmpty() -> "Фото"
		fileId.isNotBlank() -> fileName.ifBlank { "Файл" }
		else -> null
	}

	private fun handleVoiceFileName(value: String): Boolean =
		value.startsWith("voice-") && value.endsWith(".m4a")

	private fun handleSendBot(text: String, replyAuthor: String, replyText: String) {
		val currentState = state.value as? ConversationState.Content ?: return

		setState(currentState.withBotMessage(text, replyAuthor, replyText))
		handleDraft("")
	}

	private fun handleSyncTitles() {
		if (state.value !is ConversationState.Content) {
			return
		}

		launchTry {
			val chatId = (state.value as? ConversationState.Content)?.chatId ?: return@launchTry
			val next = readChatsUseCase()?.firstOrNull { chat -> chat.id == chatId }?.title
			val current = state.value as? ConversationState.Content ?: return@launchTry

			if (next.isNullOrEmpty() || next == current.title) {
				return@launchTry
			}

			setState(current.copy(title = next))
		} catch ::handleRefreshFailure
	}

	private fun handleOpenPerson() {
		val current = state.value as? ConversationState.Content ?: return

		if (current.personId.isEmpty()) {
			if (!current.bot) {
				router.navigateToGroup(
					chatId = current.chatId,
					title = current.title,
					members = current.people.map { person -> person.displayName.ifBlank { person.username } },
					corporate = current.corporate,
				)
			}

			return
		}

		router.navigateToPerson(userId = current.personId, corporate = current.corporate)
	}

	private fun handleOpenMessage(lineId: String) {
		val currentState = state.value as? ConversationState.Content ?: return

		if (currentState.selectedId.isNotEmpty()) {
			handleToggleSelection(lineId)

			return
		}

		setState(currentState.copy(menuLineId = lineId))
	}

	private fun handleDismissMessageMenu() {
		val currentState = state.value as? ConversationState.Content ?: return

		setState(currentState.copy(menuLineId = null))
	}

	private fun handlePickReaction(lineId: String, reaction: String) {
		val currentState = state.value as? ConversationState.Content ?: return

		val emoji = reactionEmoji(reaction)
		val chosen = currentState.reactions[lineId].orEmpty()
		val active = emoji !in chosen
		val next = if (active) {
			chosen + emoji
		} else {
			chosen - emoji
		}
		val selfUserId = getUserIdUseCase().orEmpty()
		val selfPhotoId = currentState.people
			.firstOrNull { person -> person.userId == selfUserId }
			?.photoId
			.orEmpty()
			.ifEmpty {
				currentState.lines.firstOrNull { line -> line.mine && line.authorPhoto.isNotEmpty() }
					?.authorPhoto
					.orEmpty()
			}
			.ifEmpty {
				currentState.reactionViewers.values.flatten()
					.firstOrNull { viewer -> viewer.mine && viewer.photoId.isNotEmpty() }
					?.photoId
					.orEmpty()
			}

		setState(
			currentState.copy(
				reactions = currentState.reactions + (lineId to next),
				reactionViewers = currentState.reactionViewers + (
					lineId to currentState.reactionViewers[lineId].orEmpty().mineReaction(
						emoji = emoji,
						sentAt = Instant.now().toString(),
						selfName = currentState.selfName,
						selfUserId = selfUserId,
						selfPhotoId = selfPhotoId,
					)
					),
				usedReactions = currentState.usedReactions.usedReaction(emoji = emoji, active = active),
				menuLineId = null,
			),
		)

		saveReactionUseCase(lineId, next)

		if (currentState.bot) {
			return
		}

		launchTry {
			reactUseCase(lineId, emoji, active)
		} catch ::handleRefreshFailure
	}

	private fun handlePin(lineId: String) {
		val currentState = state.value as? ConversationState.Content ?: return
		val pinnedId = if (lineId in currentState.pinnedId) {
			currentState.pinnedId.filter { id -> id != lineId }
		} else {
			currentState.pinnedId + lineId
		}

		setState(
			currentState.copy(
				menuLineId = null,
				selectedId = emptySet(),
				pinnedId = pinnedId,
			),
		)
	}

	private fun handlePinSelection() {
		val currentState = state.value as? ConversationState.Content ?: return
		val selected = currentState.selectedId
		val allPinned = selected.isNotEmpty() && selected.all { id -> id in currentState.pinnedId }
		val pinnedId = if (allPinned) {
			currentState.pinnedId.filter { id -> id !in selected }
		} else {
			currentState.pinnedId + selected.filter { id -> id !in currentState.pinnedId }
		}

		setState(
			currentState.copy(
				menuLineId = null,
				selectedId = emptySet(),
				pinnedId = pinnedId,
			),
		)
	}

	private fun handleStartForward(lineId: String?) {
		val currentState = state.value as? ConversationState.Content ?: return
		val selectedMessageIds = when {
			!lineId.isNullOrBlank()              -> setOf(lineId)
			currentState.selectedId.isNotEmpty() -> currentState.selectedId
			else                                 -> return
		}
		val lines = currentState.lines.filter { line -> line.id in selectedMessageIds }
		if (lines.isEmpty()) {
			return
		}

		val items = lines.map { line ->
			ForwardItem(
				text = line.poll?.question?.takeIf { it.isNotBlank() }
					?: line.text.trim().ifEmpty { line.fileName },
				author = line.author?.takeIf { it.isNotBlank() }
					?: currentState.selfName.ifBlank { currentState.title },
				fileId = line.fileId,
				fileName = line.fileName,
				fileType = line.fileType,
			)
		}

		saveForwardDraftUseCase(
			ForwardDraft(
				from = currentState.title,
				photoId = currentState.barPhoto,
				items = items,
			),
		)
		setState(currentState.copy(menuLineId = null, selectedId = emptySet()))
		router.navigateToForward()
	}

	private fun handleApplyForward() {
		val currentState = state.value as? ConversationState.Content ?: return
		val draft = readForwardDraftUseCase() ?: return

		setState(
			currentState.copy(
				forwardFrom = draft.from,
				forwardContent = handleForwardContent(draft.items),
				forwardPhotoId = draft.photoId,
				forwardItems = draft.items,
				replyAuthor = "",
				replyName = "",
				replyText = "",
			),
		)
	}

	private fun handleCancelForward() {
		val currentState = state.value as? ConversationState.Content ?: return
		clearForwardDraftUseCase()
		setState(
			currentState.copy(
				forwardFrom = "",
				forwardContent = ForwardContent.None,
				forwardPhotoId = "",
				forwardItems = emptyList(),
			),
		)
	}

	private fun handleForwardContent(items: List<ForwardItem>): ForwardContent {
		if (items.isEmpty()) {
			return ForwardContent.None
		}

		if (items.size > 1) {
			return ForwardContent.Many(count = items.size)
		}

		val item = items.first()
		val image = item.fileType.startsWith("image/") && item.fileId.isNotEmpty()
		return when {
			image                    -> ForwardContent.Photo
			item.fileId.isNotEmpty() -> ForwardContent.File
			else                     -> ForwardContent.Text(value = item.text)
		}
	}

	private fun handleStartDiscussion(lineId: String) {
		val currentState = state.value as? ConversationState.Content ?: return

		setState(currentState.copy(menuLineId = null))

		val screenId = if (currentState.bot) "bot:${currentState.chatId}" else currentState.chatId

		router.navigateToDiscussion(
			chatId = screenId,
			title = currentState.title,
			corporate = currentState.corporate,
			messageId = lineId,
			personId = currentState.personId,
		)
	}

	private fun handleStartSelection(lineId: String) {
		val currentState = state.value as? ConversationState.Content ?: return

		setState(currentState.copy(menuLineId = null, selectedId = setOf(lineId)))
	}

	private fun handleToggleSelection(lineId: String) {
		val currentState = state.value as? ConversationState.Content ?: return

		val next = if (lineId in currentState.selectedId) {
			currentState.selectedId - lineId
		} else {
			currentState.selectedId + lineId
		}

		setState(currentState.copy(selectedId = next))
	}

	private fun handleClearSelection() {
		val currentState = state.value as? ConversationState.Content ?: return

		setState(currentState.copy(selectedId = emptySet()))
	}

	private fun handleDeleteSelection() {
		val currentState = state.value as? ConversationState.Content ?: return
		val selectedMessageIds = currentState.selectedId

		setState(currentState.without(selectedMessageIds))

		if (currentState.bot) {
			return
		}

		launchTry {
			selectedMessageIds.forEach { messageId -> deleteMessageUseCase(messageId) }
			handleLoadMessages()
		} catch { error ->
			handleDeleteFailure(error)
		}
	}

	private fun handleApplyEdit(text: String) {
		val currentState = state.value as? ConversationState.Content ?: return

		val editing = currentState.editingId ?: return

		val lines = currentState.lines.map { line ->
			if (line.id == editing) {
				line.copy(text = text, edited = line.edited || text != line.text)
			} else {
				line
			}
		}

		setState(
			currentState.copy(
				editingId = null,
				editingText = "",
				lines = lines,
				days = lines.days(),
				pollVotes = handlePollVotes(lines),
			),
		)

		handleDraft("")
	}

	private fun handleLoadMessages(keepDeleted: Boolean = true) {
		val current = state.value as? ConversationState.Content ?: return

		launchTry {
			val thread = loadMessagesUseCase(current.chatId)

			handlePublish(thread, keepDeleted = keepDeleted)
			handleMarkRead(thread.readUpTo)
		} catch ::handleRefreshFailure
	}

	private fun handleMarkRead(messageId: String?) {
		val current = state.value as? ConversationState.Content ?: return
		if (messageId == null || messageId == current.markedReadId) {
			return
		}

		setState(current.copy(markedReadId = messageId))
		launchTry {
			markReadUseCase(messageId)
		} catch { error ->
			val content = state.value as? ConversationState.Content
			if (content != null) {
				setState(content.copy(markedReadId = null))
			}
			handleRefreshFailure(error)
		}
	}

	private fun handleOpenPollVotes(pollId: String) {
		val current = state.value as? ConversationState.Content ?: return
		setState(current.copy(votesPollId = pollId))
	}

	private fun handleDismissPollVotes() {
		val current = state.value as? ConversationState.Content ?: return
		setState(current.copy(votesPollId = null))
	}

	private fun handleComposePoll() {
		val current = state.value as? ConversationState.Content ?: return
		setState(current.copy(composePoll = true))
	}

	private fun handleDismissComposePoll() {
		val current = state.value as? ConversationState.Content ?: return
		setState(current.copy(composePoll = false))
	}

	private fun handleSendPoll(intent: ConversationIntent.SendPoll) = handleSendNote {
		sendPollUseCase(
			it.chatId,
			it.rootId.orEmpty(),
			Poll(
				question = intent.question,
				description = intent.description,
				options = intent.options,
				correct = intent.correct,
				solution = intent.solution,
				anonymous = intent.anonymous,
				revote = intent.revote,
			),
		)
		val content = state.value as? ConversationState.Content
		if (content != null) {
			setState(content.copy(composePoll = false))
		}
	}

	private fun handleSendVote(vote: Vote) = handleSendNote {
		sendVoteUseCase(it.chatId, vote)
	}

	private fun handleSendPollEnd(end: PollEnd) = handleSendNote {
		sendPollEndUseCase(it.chatId, end)
		val content = state.value as? ConversationState.Content
		if (content != null) {
			setState(content.copy(votesPollId = null))
		}
	}

	private fun handleSendNote(block: suspend (ConversationState.Content) -> Unit) {
		val current = state.value as? ConversationState.Content ?: return
		if (current.sending || current.bot) {
			return
		}

		setState(current.copy(sending = true))

		launchTry {
			block(current)
			val content = state.value as? ConversationState.Content ?: return@launchTry
			setState(content.copy(sending = false))
			handleLoadMessages()
		} catch ::handleSendFailure
	}

	private fun handleSendFailure(error: Exception) {
		(state.value as? ConversationState.Content)?.let { current -> setState(current.copy(sending = false)) }

		handleRefreshFailure(error)
	}

	private fun handleDeleteFailure(error: Exception) {
		handleRefreshFailure(error)

		(state.value as? ConversationState.Content)?.let { handleLoadMessages(keepDeleted = false) }
	}

	private fun handleRefreshFailure(error: Exception) {
		val result = errorDelegate.processNonBlockingError(error)

		val recommended = (result as? NonBlockingErrorProcessResult.NotHandled)?.recommended ?: return

		setEvent(
			when (recommended) {
				DefaultErrorEvent.NoConnection -> ConversationEvent.NoConnection
				DefaultErrorEvent.Default      -> ConversationEvent.Error
			},
		)
	}

	private suspend fun handlePublish(thread: ChatThread, keepDeleted: Boolean = true) {
		val current = state.value as? ConversationState.Content ?: return
		val memory = readReactionsUseCase()
		val reactions = reactionEmojis(thread.reactions) + reactionEmojis(memory.chosen)
		val deletedMessageIds = if (keepDeleted) {
			current.lines.filter { line -> line.deleted }.map { line -> line.id }.toSet()
		} else {
			emptySet()
		}
		val lines = thread.lines.keepingEdits(current.lines).map { line ->
			val kept = if (line.id in deletedMessageIds && !line.deleted) line.asDeleted() else line
			handleLoadVoiceLoudness(kept)
		}
		val selfName = thread.selfName.ifBlank { current.selfName }
		val personPhoto = thread.people.firstOrNull { person -> person.userId == current.personId }?.photoId.orEmpty()
		val barPhoto = personPhoto
			.ifEmpty { thread.photoId }
			.ifEmpty { readChatPhotoUseCase(current.chatId) }

		setState(
			current.copy(
				barPhoto = barPhoto,
				description = thread.description.ifBlank { current.description },
				lines = lines,
				days = lines.days(),
				pollVotes = handlePollVotes(lines),
				members = thread.members,
				people = thread.people,
				selfName = selfName,
				writable = thread.writable,
				type = thread.type,
				reactions = reactions,
				reactionViewers = thread.reactionViewers.mergeViewers(current.reactionViewers, selfName),
				usedReactions = current.usedReactions.ifEmpty { memory.used },
			),
		)
		handleDraft(current.draft)
		handleLoadStatus()

		launchTry {
			applyFaces(noteFacesUseCase(thread.faceIds()))
		} catch ::handleRefreshFailure
	}

	private fun applyFaces(faces: Map<String, String>) {
		if (faces.isEmpty()) {
			return
		}

		val current = state.value as? ConversationState.Content ?: return
		val lines = current.lines.map { line ->
			val photo = faces[line.authorId].orEmpty()
			if (photo.isEmpty() || photo == line.authorPhoto) {
				line
			} else {
				line.copy(authorPhoto = photo)
			}
		}
		val reactionViewers = current.reactionViewers.mapValues { (_, viewers) ->
			viewers.map { viewer ->
				val photo = faces[viewer.userId].orEmpty()
				if (photo.isEmpty() || photo == viewer.photoId) {
					viewer
				} else {
					viewer.copy(photoId = photo)
				}
			}
		}
		val people = current.people.map { person ->
			val photo = faces[person.userId].orEmpty()
			if (photo.isEmpty() || photo == person.photoId) {
				person
			} else {
				person.copy(photoId = photo)
			}
		}
		val personPhoto = people
			.firstOrNull { person -> person.userId == current.personId }
			?.photoId
			.orEmpty()
			.ifEmpty { faces[current.personId].orEmpty() }

		setState(
			current.copy(
				barPhoto = personPhoto.ifEmpty { current.barPhoto },
				lines = lines,
				days = lines.days(),
				pollVotes = handlePollVotes(lines),
				people = people,
				reactionViewers = reactionViewers,
			),
		)
	}

	private fun handlePollVotes(lines: List<ChatLine>): Map<String, PollVotes> {
		val closed = lines.mapNotNull { line -> line.end?.pollId }.toSet()
		val grouped = lines.mapNotNull { line ->
			val vote = line.vote ?: return@mapNotNull null

			vote.pollId to (vote.option to line)
		}.groupBy { vote -> vote.first }

		val voted = grouped.mapValues { (_, votes) ->
			val latest = votes.map { vote -> vote.second }.groupBy { vote -> vote.second.authorId }.map { (_, items) -> items.last() }
			val counts = MutableList(latest.maxOf { vote -> vote.first } + 1) { 0 }

			latest.forEach { vote -> counts[vote.first] = counts[vote.first] + 1 }

			PollVotes(
				counts = counts,
				picked = latest.lastOrNull { vote -> vote.second.mine }?.first ?: -1,
				voters = latest.map { vote ->
					val line = vote.second
					val who = line.author?.takeIf { name -> name.isNotBlank() } ?: if (line.mine) "Вы" else ""
					PollVoter(
						option = vote.first,
						name = who,
						userId = line.authorId,
						photoId = line.authorPhoto,
						sentAt = line.sentAt.orEmpty(),
					)
				},
				closed = false,
			)
		}

		return (voted.keys + closed).associateWith { pollId ->
			val votes = voted[pollId]
			PollVotes(
				counts = votes?.counts.orEmpty(),
				picked = votes?.picked ?: -1,
				voters = votes?.voters.orEmpty(),
				closed = pollId in closed,
			)
		}
	}

	private suspend fun handleLoadVoiceLoudness(line: ChatLine): ChatLine {
		if (line.deleted || line.loudness.isNotEmpty()) {
			return line
		}

		val fileId = line.fileId
		if (fileId.isEmpty() || !line.fileName.startsWith("voice")) {
			return line
		}
		val loudness = readVoiceLoudnessUseCase(fileId) { downloadPhotoUseCase(fileId) }

		return line.copy(loudness = loudness)
	}

	private fun handleDraft(value: String) {
		val current = state.value as? ConversationState.Content ?: return
		val query = mentionQueryUseCase(value)
		val mentions = if (query == null) {
			emptyList()
		} else {
			current.people.filter { person ->
				matchMentionUseCase(name = person.displayName, username = person.username, query = query)
			}
		}

		setState(
			current.copy(
				draft = value,
				mentionQuery = query,
				mentions = mentions,
				mentionEveryone = query != null && everyoneMentionUseCase(query),
			),
		)
	}
}
