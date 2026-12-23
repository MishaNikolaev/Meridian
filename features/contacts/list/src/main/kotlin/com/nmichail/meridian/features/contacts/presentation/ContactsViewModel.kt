package com.nmichail.meridian.features.contacts.presentation

import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.features.contacts.domain.entity.Contact
import com.nmichail.meridian.features.contacts.domain.usecase.FilterContactsUseCase
import com.nmichail.meridian.features.contacts.domain.usecase.LoadContactsUseCase
import com.nmichail.meridian.features.contacts.domain.usecase.MatchContactsUseCase
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.usecase.CreateChatUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatsUseCase
import com.nmichail.meridian.shared.organization.domain.usecase.ReadOrganizationMembersUseCase
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import javax.inject.Inject

class ContactsViewModel @Inject constructor(
	private val loadContactsUseCase: LoadContactsUseCase,
	private val loadPhotoUseCase: LoadPhotoUseCase,
	private val readOrganizationMembersUseCase: ReadOrganizationMembersUseCase,
	private val matchContactsUseCase: MatchContactsUseCase,
	private val filterContactsUseCase: FilterContactsUseCase,
	private val readChatsUseCase: ReadChatsUseCase,
	private val createChatUseCase: CreateChatUseCase,
	private val getUserIdUseCase: GetUserIdUseCase,
	private val router: ContactsRouter,
) : BaseViewModel<ContactsState, ContactsIntent, ContactsEvent>() {

	override fun initState(): ContactsState = ContactsState.Initial

	override fun applyIntent(intent: ContactsIntent) {
		when (intent) {
			is ContactsIntent.Load        -> handleLoad()
			is ContactsIntent.LoadPhoto   -> handleLoadPhoto(intent.userId)
			is ContactsIntent.ChangeQuery -> handleChangeQuery(intent.query)
			is ContactsIntent.OpenChat    -> handleOpenChat(intent.contact)
			is ContactsIntent.OpenPerson  -> handleOpenPerson(intent.contact)
		}
	}

	private fun handleLoad() {
		if (state.value is ContactsState.Loading) {
			return
		}

		if (state.value is ContactsState.Content) {
			handleReloadPhotos()
			return
		}

		setState(ContactsState.Loading)

		launchTry {
			val contacts = matchContactsUseCase(
				contacts = loadContactsUseCase(),
				members = readOrganizationMembersUseCase(),
			)

			val found = filterContactsUseCase(contacts, "")

			setState(
				ContactsState.Content(
					query = "",
					contacts = contacts,
					corporate = found.filter { contact -> contact.corporate },
					external = found.filter { contact -> !contact.corporate },
					photoId = emptyMap(),
				),
			)
		} catch { error ->
			setState(ContactsState.Error(message = error.userMessage()))
		}
	}

	private fun handleReloadPhotos() {
		val current = state.value as? ContactsState.Content ?: return
		current.corporate
			.map { contact -> contact.userId }
			.filter { userId -> userId.isNotEmpty() && current.photoId[userId].isNullOrEmpty() }
			.forEach(::handleLoadPhoto)
	}

	private fun handleLoadPhoto(userId: String) {
		val current = state.value as? ContactsState.Content ?: return
		if (!current.photoId[userId].isNullOrEmpty()) {
			return
		}

		setState(current.copy(photoId = current.photoId + (userId to "")))
		launchTry {
			handlePhotoResult(userId, loadPhotoUseCase(userId)?.photoId)
		} catch {
			handlePhotoResult(userId, null)
		}
	}

	private fun handlePhotoResult(userId: String, photoId: String?) {
		val current = state.value as? ContactsState.Content ?: return
		val photos = if (photoId == null) current.photoId - userId else current.photoId + (userId to photoId)
		setState(current.copy(photoId = photos))
	}

	private fun handleChangeQuery(value: String) {
		val current = state.value as? ContactsState.Content ?: return
		val found = filterContactsUseCase(current.contacts, value)
		setState(
			current.copy(
				query = value,
				corporate = found.filter { contact -> contact.corporate },
				external = found.filter { contact -> !contact.corporate },
			),
		)
	}

	private fun handleOpenPerson(contact: Contact) {
		if (contact.userId.isEmpty()) {
			router.navigateToAccount(
				id = contact.id,
				name = contact.name,
				phone = contact.phone,
				photo = contact.photo,
			)
			return
		}

		router.navigateToPerson(
			userId = contact.userId,
			corporate = contact.corporate,
		)
	}

	private fun handleOpenChat(contact: Contact) {
		if (contact.userId.isEmpty()) {
			return
		}

		if (contact.userId == getUserIdUseCase().orEmpty()) {
			setEvent(ContactsEvent.CannotWriteSelf)
			return
		}

		launchTry {
			openChat(contact)
		} catch { error ->
			setEvent(ContactsEvent.CannotOpenChat(message = error.userMessage()))
		}
	}

	private suspend fun openChat(contact: Contact) {
		val existing = readChatsUseCase()?.firstOrNull { chat ->
			chat.personId == contact.userId && chat.type == ChatType.DIRECT
		}

		if (existing != null) {
			router.navigateToConversation(
				chatId = existing.id,
				title = existing.title.ifBlank { contact.name },
				corporate = existing.corporate,
				personId = contact.userId,
			)
			return
		}

		val created = createChatUseCase(ChatType.DIRECT, "", listOf(contact.userId))

		router.navigateToConversation(
			chatId = created.id,
			title = created.title.ifBlank { contact.name },
			corporate = created.corporate,
			personId = contact.userId,
		)
	}
}