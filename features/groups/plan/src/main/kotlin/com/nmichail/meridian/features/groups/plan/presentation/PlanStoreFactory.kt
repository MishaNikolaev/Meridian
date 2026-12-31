package com.nmichail.meridian.features.groups.plan.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.logging.store.LoggingStoreFactory
import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseExecutor
import com.nmichail.meridian.features.groups.plan.R
import com.nmichail.meridian.features.groups.plan.presentation.PlanStore.Intent
import com.nmichail.meridian.features.groups.plan.presentation.PlanStore.Label
import com.nmichail.meridian.features.groups.plan.presentation.PlanStore.State
import com.nmichail.meridian.shared.bots.atlassian.domain.entity.JiraIssue
import com.nmichail.meridian.shared.bots.atlassian.domain.usecase.LoadEpicPlanUseCase
import com.nmichail.meridian.shared.bots.atlassian.domain.usecase.MatchGroupEpicUseCase
import com.nmichail.meridian.shared.chat.domain.entity.ChatPerson
import com.nmichail.meridian.shared.group.domain.usecase.ReadChatProfileUseCase
import javax.inject.Inject

class PlanStoreFactory @Inject constructor(
	private val storeFactory: StoreFactory,
	private val matchGroupEpicUseCase: MatchGroupEpicUseCase,
	private val loadEpicPlanUseCase: LoadEpicPlanUseCase,
	private val readChatProfileUseCase: ReadChatProfileUseCase,
	private val loadPhotoUseCase: LoadPhotoUseCase,
) {

	internal fun create(): PlanStore =
		object : PlanStore, Store<Intent, State, Label> by LoggingStoreFactory(storeFactory).create(
			name = "PlanStore",
			initialState = State.Initial,
			executorFactory = {
				ExecutorImpl(
					matchGroupEpicUseCase = matchGroupEpicUseCase,
					loadEpicPlanUseCase = loadEpicPlanUseCase,
					readChatProfileUseCase = readChatProfileUseCase,
					loadPhotoUseCase = loadPhotoUseCase,
				)
			},
			reducer = ReducerImpl,
		) {}

	private sealed interface Action

	private sealed interface Msg {
		data object LoadStarted : Msg

		data class Loaded(
			val chatId: String,
			val groupTitle: String,
			val corporate: Boolean,
			val epicKey: String,
			val epicName: String,
			val epicUrl: String,
			val sprint: String,
			val tasks: List<JiraIssue>,
			val owners: Map<String, String>,
			val photos: Map<String, String>,
		) : Msg

		data class LoadFailed(
			val chatId: String,
			val groupTitle: String,
			val corporate: Boolean,
			val message: Int,
		) : Msg

		data class ScaleChanged(
			val scale: PlanScale,
		) : Msg

		data object TodayFocused : Msg

		data class TaskOpened(
			val task: JiraIssue?,
		) : Msg

		data object TaskClosed : Msg
	}

	private class ExecutorImpl(
		private val matchGroupEpicUseCase: MatchGroupEpicUseCase,
		private val loadEpicPlanUseCase: LoadEpicPlanUseCase,
		private val readChatProfileUseCase: ReadChatProfileUseCase,
		private val loadPhotoUseCase: LoadPhotoUseCase,
	) : BaseExecutor<Intent, Action, State, Msg, Label>() {

		override fun executeIntent(intent: Intent) {
			when (intent) {
				is Intent.Load      -> handleLoad(intent)
				is Intent.Back      -> handleNavigateBack()
				is Intent.Scale     -> handleScale(intent.scale)
				is Intent.Today     -> handleToday()
				is Intent.OpenTask  -> handleOpenTask(intent.key)
				is Intent.CloseTask -> handleCloseTask()
				is Intent.OpenEpic  -> handleOpenEpic()
				is Intent.OpenIssue -> handleOpenIssue(intent.url)
				is Intent.Discuss   -> handleDiscuss()
			}
		}

		private fun handleLoad(intent: Intent.Load) {
			if (state() is State.Loading || state() is State.Content) {
				return
			}

			dispatch(Msg.LoadStarted)

			launchSafe {
				val epic = matchGroupEpicUseCase(intent.groupTitle)
				if (epic == null) {
					dispatch(
						Msg.LoadFailed(
							chatId = intent.chatId,
							groupTitle = intent.groupTitle,
							corporate = intent.corporate,
							message = R.string.plan_no_epic,
						),
					)
					return@launchSafe
				}

				val plan = loadEpicPlanUseCase(epic.key)
				val tasks = plan.filter { task ->
					task.key != epic.key && (epic.sprint.isBlank() || task.sprint == epic.sprint)
				}.sortedBy { task -> task.start }
				val owners = handleLoadOwners(intent.chatId, tasks)

				dispatch(
					Msg.Loaded(
						chatId = intent.chatId,
						groupTitle = intent.groupTitle,
						corporate = intent.corporate,
						epicKey = epic.key,
						epicName = epic.summary,
						epicUrl = epic.url,
						sprint = epic.sprint.ifBlank { tasks.firstOrNull()?.sprint.orEmpty() },
						tasks = tasks,
						owners = owners.first,
						photos = owners.second,
					),
				)
			} catch { error ->
				handleFailure(intent, error)
			}
		}

		private fun handleFailure(intent: Intent.Load, error: Exception) {
			dispatch(
				Msg.LoadFailed(
					chatId = intent.chatId,
					groupTitle = intent.groupTitle,
					corporate = intent.corporate,
					message = error.userMessage(),
				),
			)
		}

		private fun handleNavigateBack() {
			publish(Label.NavigateBack)
		}

		private fun handleScale(scale: PlanScale) {
			if (state() !is State.Content) {
				return
			}

			dispatch(Msg.ScaleChanged(scale = scale))
		}

		private fun handleToday() {
			if (state() !is State.Content) {
				return
			}

			dispatch(Msg.TodayFocused)
		}

		private fun handleOpenTask(key: String) {
			val content = state() as? State.Content ?: return
			dispatch(Msg.TaskOpened(task = content.tasks.firstOrNull { task -> task.key == key }
			))
		}

		private fun handleCloseTask() {
			if (state() !is State.Content) {
				return
			}

			dispatch(Msg.TaskClosed)
		}

		private fun handleOpenEpic() {
			val content = state() as? State.Content ?: return
			if (content.epicUrl.isNotBlank()) {
				publish(Label.OpenUrl(url = content.epicUrl))
			}
		}

		private fun handleOpenIssue(url: String) {
			publish(Label.OpenUrl(url = url))
		}

		private fun handleDiscuss() {
			val content = state() as? State.Content ?: return
			if (content.chatId.isBlank()) {
				return
			}

			publish(
				Label.NavigateToConversation(
					chatId = content.chatId,
					title = content.groupTitle,
					corporate = content.corporate,
				),
			)
		}

		private suspend fun handleLoadOwners(
			chatId: String,
			tasks: List<JiraIssue>,
		): Pair<Map<String, String>, Map<String, String>> {
			val people = handleLoadMembers(chatId)
			val owners = mutableMapOf<String, String>()
			val photos = mutableMapOf<String, String>()

			tasks.forEach { task ->
				val person = people.firstOrNull { member ->
					handleSamePerson(task.assignee, member)
				}

				if (person == null) {
					owners[task.key] = task.assignee
					photos[task.key] = ""
				} else {
					owners[task.key] = person.displayName.ifBlank { person.username }
					photos[task.key] = loadPhotoUseCase(person.userId)?.photoId.orEmpty().ifBlank {
						person.photoId
					}
				}
			}

			return owners to photos
		}

		private fun handleSamePerson(assignee: String, person: ChatPerson): Boolean {
			val wanted = assignee.trim().lowercase()
			if (wanted.isEmpty()) {
				return false
			}

			val names = listOf(person.displayName, person.username).map { name ->
				name.trim().lowercase()
			}

			return names.any { name ->
				name == wanted ||
					name.startsWith("$wanted ") ||
					wanted.startsWith("$name ")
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

	private object ReducerImpl : Reducer<State, Msg> {

		@Suppress("CyclomaticComplexMethod")
		override fun State.reduce(msg: Msg): State =
			when (msg) {
				is Msg.LoadStarted  -> State.Loading

				is Msg.Loaded       -> State.Content(
					chatId = msg.chatId,
					groupTitle = msg.groupTitle,
					corporate = msg.corporate,
					epicKey = msg.epicKey,
					epicName = msg.epicName,
					epicUrl = msg.epicUrl,
					sprint = msg.sprint,
					tasks = msg.tasks,
					owners = msg.owners,
					photos = msg.photos,
					scale = PlanScale.Sprint,
					opened = null,
					focusToday = 0,
				)

				is Msg.LoadFailed   -> State.Error(
					chatId = msg.chatId,
					groupTitle = msg.groupTitle,
					corporate = msg.corporate,
					message = msg.message,
				)

				is Msg.ScaleChanged -> if (this is State.Content) {
					copy(scale = msg.scale)
				} else {
					this
				}

				is Msg.TodayFocused -> if (this is State.Content) {
					copy(focusToday = focusToday + 1)
				} else {
					this
				}

				is Msg.TaskOpened   -> if (this is State.Content) {
					copy(opened = msg.task)
				} else {
					this
				}

				is Msg.TaskClosed   -> if (this is State.Content) {
					copy(opened = null)
				} else {
					this
				}
			}
	}
}