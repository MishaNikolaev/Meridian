package com.nmichail.meridian.features.groups.info.presentation

import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.features.groups.info.R
import com.nmichail.meridian.shared.bots.atlassian.domain.entity.JiraIssue
import com.nmichail.meridian.shared.bots.atlassian.domain.usecase.LoadEpicPlanUseCase
import com.nmichail.meridian.shared.bots.atlassian.domain.usecase.MatchGroupEpicUseCase
import com.nmichail.meridian.shared.chat.domain.entity.ChatPerson
import com.nmichail.meridian.shared.group.domain.usecase.ReadChatProfileUseCase
import javax.inject.Inject

class PlanViewModel @Inject constructor(
	private val matchGroupEpicUseCase: MatchGroupEpicUseCase,
	private val loadEpicPlanUseCase: LoadEpicPlanUseCase,
	private val readChatProfileUseCase: ReadChatProfileUseCase,
	private val loadPhotoUseCase: LoadPhotoUseCase,
	private val router: GroupInfoRouter,
) : BaseViewModel<PlanState, PlanIntent, PlanEvent>() {

	override fun initState(): PlanState = PlanState.Initial

	override fun applyIntent(intent: PlanIntent) {
		when (intent) {
			is PlanIntent.Load      -> handleLoad(intent)
			is PlanIntent.Back      -> handleNavigateBack()
			is PlanIntent.Scale     -> handleScale(intent.scale)
			is PlanIntent.Today     -> handleToday()
			is PlanIntent.OpenTask  -> handleOpenTask(intent.key)
			is PlanIntent.CloseTask -> handleCloseTask()
			is PlanIntent.OpenEpic  -> handleOpenEpic()
			is PlanIntent.OpenIssue -> handleOpenIssue(intent.url)
			is PlanIntent.Discuss   -> handleDiscuss()
		}
	}

	private fun handleLoad(intent: PlanIntent.Load) {
		if (state.value is PlanState.Loading || state.value is PlanState.Content) {
			return
		}

		setState(PlanState.Loading)

		launchTry {
			val epic = matchGroupEpicUseCase(intent.groupTitle)
			if (epic == null) {
				setState(PlanState.Error(R.string.plan_no_epic))
				return@launchTry
			}

			val plan = loadEpicPlanUseCase(epic.key)
			val tasks = plan.filter { task ->
				task.key != epic.key && (epic.sprint.isBlank() || task.sprint == epic.sprint)
			}.sortedBy { it.start }

			setState(
				PlanState.Content(
					chatId = intent.chatId,
					groupTitle = intent.groupTitle,
					corporate = intent.corporate,
					epicKey = epic.key,
					epicName = epic.summary,
					epicUrl = epic.url,
					sprint = epic.sprint.ifBlank { tasks.firstOrNull()?.sprint.orEmpty() },
					tasks = tasks,
					owners = handleLoadOwners(intent.chatId, tasks),
					scale = PlanScale.Sprint,
					opened = null,
					focusToday = 0,
				),
			)
		} catch { error ->
			setState(PlanState.Error(error.userMessage()))
		}
	}

	private fun handleNavigateBack() {
		router.navigateBack()
	}

	private fun handleScale(scale: PlanScale) {
		val current = state.value as? PlanState.Content ?: return
		setState(current.copy(scale = scale))
	}

	private fun handleToday() {
		val current = state.value as? PlanState.Content ?: return
		setState(current.copy(focusToday = current.focusToday + 1))
	}

	private fun handleOpenTask(key: String) {
		val current = state.value as? PlanState.Content ?: return
		setState(current.copy(opened = current.tasks.firstOrNull { it.key == key }))
	}

	private fun handleCloseTask() {
		val current = state.value as? PlanState.Content ?: return
		setState(current.copy(opened = null))
	}

	private fun handleOpenEpic() {
		val current = state.value as? PlanState.Content ?: return
		if (current.epicUrl.isNotBlank()) {
			setEvent(PlanEvent.OpenUrl(current.epicUrl))
		}
	}

	private fun handleOpenIssue(url: String) {
		setEvent(PlanEvent.OpenUrl(url))
	}

	private fun handleDiscuss() {
		val current = state.value as? PlanState.Content ?: return
		if (current.chatId.isBlank()) {
			return
		}

		router.navigateToConversation(current.chatId, current.groupTitle, current.corporate)
	}

	private suspend fun handleLoadOwners(
		chatId: String,
		tasks: List<JiraIssue>
	): Map<String, PlanOwner> {
		val people = handleLoadMembers(chatId)

		return tasks.associate { task ->
			val person = people.firstOrNull { member ->
				samePerson(task.assignee, member)
			}

			if (person == null) {
				task.key to PlanOwner(task.assignee, "", "")
			} else {
				val photoId = loadPhotoUseCase(person.userId)?.photoId.orEmpty().ifBlank { person.photoId }

				task.key to PlanOwner(
					name = person.displayName.ifBlank { person.username },
					photoId = photoId,
					photoUri = "",
				)
			}
		}
	}

	private fun samePerson(assignee: String, person: ChatPerson): Boolean {
		val wanted = assignee.trim().lowercase()
		if (wanted.isEmpty()) {
			return false
		}

		val names = listOf(person.displayName, person.username).map { name ->
			name.trim().lowercase()
		}

		return names.any { name ->
			name == wanted || name.startsWith("$wanted ") || wanted.startsWith("$name ")
		}
	}

	private suspend fun handleLoadMembers(chatId: String): List<ChatPerson> {
		if (chatId.isBlank()) {
			return emptyList()
		}

		return try {
			readChatProfileUseCase(chatId).members
		} catch (_: Exception) {
			emptyList()
		}
	}
}