package com.nmichail.meridian.features.groups.plan.presentation

import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.component.photopicker.domain.entity.PersonPhoto
import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.core.network.R as NetworkR
import com.nmichail.meridian.features.groups.plan.R
import com.nmichail.meridian.shared.bots.atlassian.domain.entity.JiraIssue
import com.nmichail.meridian.shared.bots.atlassian.domain.usecase.LoadEpicPlanUseCase
import com.nmichail.meridian.shared.bots.atlassian.domain.usecase.MatchGroupEpicUseCase
import com.nmichail.meridian.shared.chat.domain.entity.ChatPerson
import com.nmichail.meridian.shared.chat.domain.entity.ChatProfile
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.group.domain.usecase.ReadChatProfileUseCase
import com.nmichail.meridian.testutils.TestCoroutineExtension
import com.nmichail.meridian.testutils.doThrowSafe
import com.nmichail.meridian.testutils.thenNeverAnswer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
@OptIn(ExperimentalCoroutinesApi::class)
class PlanViewModelTest {

	private val matchGroupEpicUseCase: MatchGroupEpicUseCase = mock()
	private val loadEpicPlanUseCase: LoadEpicPlanUseCase = mock()
	private val readChatProfileUseCase: ReadChatProfileUseCase = mock()
	private val loadPhotoUseCase: LoadPhotoUseCase = mock()
	private val router: PlanRouter = mock()
	private val viewModel = PlanViewModel(
		storeFactory = PlanStoreFactory(
			storeFactory = DefaultStoreFactory(),
			matchGroupEpicUseCase = matchGroupEpicUseCase,
			loadEpicPlanUseCase = loadEpicPlanUseCase,
			readChatProfileUseCase = readChatProfileUseCase,
			loadPhotoUseCase = loadPhotoUseCase,
		),
		router = router,
	)
	private val groupTitle = "JAS-0007 Интеграция платежей на главной"
	private val epic = JiraIssue(
		key = "JAS-7",
		summary = "JAS-0007 Интеграция платежей на главной",
		status = "В процессе проверки",
		type = "Эпик",
		assignee = "nmichail",
		epicKey = "JAS-7",
		epicName = "JAS-0007 Интеграция платежей на главной",
		start = "2026-12-15",
		due = "2026-12-28",
		url = "https://meridian-dev.atlassian.net/browse/JAS-7",
		blockedBy = emptyList(),
		avatarUrl = "",
		sprint = "Спринт 37",
		sprintStart = "2026-12-15",
		sprintEnd = "2026-12-28",
	)
	private val task = JiraIssue(
		key = "JAS-9",
		summary = "Запрос списка платежей для главной",
		status = "В работе",
		type = "Задача",
		assignee = "nmichail",
		epicKey = "JAS-7",
		epicName = "JAS-0007 Интеграция платежей на главной",
		start = "2026-12-17",
		due = "2026-12-22",
		url = "https://meridian-dev.atlassian.net/browse/JAS-9",
		blockedBy = listOf("JAS-8"),
		avatarUrl = "",
		sprint = "Спринт 37",
		sprintStart = "2026-12-15",
		sprintEnd = "2026-12-28",
	)
	private val member = ChatPerson(
		userId = "2",
		username = "nmichail",
		displayName = "nmichail",
		role = "MEMBER",
		photoId = "member-photo",
	)
	private val emptyProfile = ChatProfile(
		title = groupTitle,
		description = "",
		owner = "",
		members = emptyList(),
		selfId = "self",
		photoId = "",
		type = ChatType.GROUP,
	)
	private val memberProfile = emptyProfile.copy(members = listOf(member))

	@Test
	fun `load EXPECT loading`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(groupTitle)).thenNeverAnswer()

		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)

		assertEquals(PlanStore.State.Loading, viewModel.state.value)
	}

	@Test
	fun `load payment group EXPECT payments epic key`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)

		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)

		assertEquals("JAS-7", (viewModel.state.value as PlanStore.State.Content).epicKey)
	}

	@Test
	fun `load payment group EXPECT child task`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)

		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)

		assertEquals(listOf(task), (viewModel.state.value as PlanStore.State.Content).tasks)
	}

	@Test
	fun `load epic plan EXPECT only epic sprint tasks`() = runTest {
		val otherSprint = task.copy(key = "JAS-8", sprint = "Спринт 36")
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task, otherSprint)

		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)

		assertEquals(listOf(task), (viewModel.state.value as PlanStore.State.Content).tasks)
	}

	@Test
	fun `load payment group EXPECT sprint`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)

		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)

		assertEquals("Спринт 37", (viewModel.state.value as PlanStore.State.Content).sprint)
	}

	@Test
	fun `load unknown group EXPECT no epic error`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doReturn null

		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)

		assertEquals(
			PlanStore.State.Error(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
				message = R.string.plan_no_epic,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `load failed EXPECT error`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doThrowSafe RuntimeException()

		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)

		assertEquals(
			PlanStore.State.Error(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
				message = NetworkR.string.error_unknown,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `load without members EXPECT jira assignee`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		whenever(readChatProfileUseCase.invoke("chat")) doReturn emptyProfile

		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)

		assertEquals(task.assignee, (viewModel.state.value as PlanStore.State.Content).owners.getValue(task.key))
	}

	@Test
	fun `load with member EXPECT member name`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		whenever(readChatProfileUseCase.invoke("chat")) doReturn memberProfile

		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)

		assertEquals(member.displayName, (viewModel.state.value as PlanStore.State.Content).owners.getValue(task.key))
	}

	@Test
	fun `load with member EXPECT member photo`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		whenever(readChatProfileUseCase.invoke("chat")) doReturn memberProfile
		whenever(loadPhotoUseCase.invoke(member.userId)) doReturn PersonPhoto(
			name = member.displayName,
			photoId = "profile-photo",
		)

		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)

		assertEquals("profile-photo", (viewModel.state.value as PlanStore.State.Content).photos.getValue(task.key))
	}

	@Test
	fun `load assignee with patronymic EXPECT member photo`() = runTest {
		val named = task.copy(assignee = "Николаев Михаил")
		val nikolaev = member.copy(displayName = "Николаев Михаил Юрьевич", username = "nmichail154")
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, named)
		whenever(readChatProfileUseCase.invoke("chat")) doReturn memberProfile.copy(members = listOf(nikolaev))
		whenever(loadPhotoUseCase.invoke(nikolaev.userId)) doReturn PersonPhoto(
			name = nikolaev.displayName,
			photoId = "nikolaev-photo",
		)

		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)

		assertEquals("nikolaev-photo", (viewModel.state.value as PlanStore.State.Content).photos.getValue(named.key))
	}

	@Test
	fun `load with member without photo EXPECT loaded photo`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		whenever(readChatProfileUseCase.invoke("chat")) doReturn memberProfile.copy(
			members = listOf(member.copy(photoId = "")),
		)
		whenever(loadPhotoUseCase.invoke(member.userId)) doReturn PersonPhoto(
			name = member.displayName,
			photoId = "loaded-photo",
		)

		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)

		assertEquals("loaded-photo", (viewModel.state.value as PlanStore.State.Content).photos.getValue(task.key))
	}

	@Test
	fun `scale week EXPECT week`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)

		viewModel.accept(PlanStore.Intent.Scale(scale = PlanScale.Week))

		assertEquals(PlanScale.Week, (viewModel.state.value as PlanStore.State.Content).scale)
	}

	@Test
	fun `today EXPECT focus`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)

		viewModel.accept(PlanStore.Intent.Today)

		assertEquals(1, (viewModel.state.value as PlanStore.State.Content).focusToday)
	}

	@Test
	fun `open task EXPECT opened`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)

		viewModel.accept(PlanStore.Intent.OpenTask(key = task.key))

		assertEquals(task, (viewModel.state.value as PlanStore.State.Content).opened)
	}

	@Test
	fun `close task EXPECT closed`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)
		viewModel.accept(PlanStore.Intent.OpenTask(key = task.key))

		viewModel.accept(PlanStore.Intent.CloseTask)

		assertEquals(null, (viewModel.state.value as PlanStore.State.Content).opened)
	}

	@Test
	fun `back EXPECT navigation back`() = runTest {
		viewModel.accept(PlanStore.Intent.Back)

		verify(router).navigateBack()
	}

	@Test
	fun `discuss EXPECT conversation`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)

		viewModel.accept(PlanStore.Intent.Discuss)

		verify(router).navigateToConversation(
			chatId = "chat",
			title = groupTitle,
			corporate = true,
		)
	}

	@Test
	fun `open epic EXPECT jira url`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		viewModel.accept(
			PlanStore.Intent.Load(
				chatId = "chat",
				groupTitle = groupTitle,
				corporate = true,
			),
		)
		val labels = mutableListOf<PlanStore.Label>()
		val job = launch {
			viewModel.store.labels.collect { label ->
				labels += label
			}
		}
		runCurrent()

		viewModel.accept(PlanStore.Intent.OpenEpic)
		runCurrent()

		assertEquals(listOf(PlanStore.Label.OpenUrl(epic.url)), labels)
		job.cancel()
	}

	@Test
	fun `open issue EXPECT issue url`() = runTest {
		val labels = mutableListOf<PlanStore.Label>()
		val job = launch {
			viewModel.store.labels.collect { label ->
				labels += label
			}
		}
		runCurrent()

		viewModel.accept(PlanStore.Intent.OpenIssue(url = task.url))
		runCurrent()

		assertEquals(listOf(PlanStore.Label.OpenUrl(task.url)), labels)
		job.cancel()
	}
}
