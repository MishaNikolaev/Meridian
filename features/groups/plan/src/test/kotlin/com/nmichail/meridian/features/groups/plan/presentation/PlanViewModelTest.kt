package com.nmichail.meridian.features.groups.plan.presentation

import androidx.lifecycle.Observer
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
import com.nmichail.meridian.testutils.InstantExecutorExtension
import com.nmichail.meridian.testutils.TestCoroutineExtension
import com.nmichail.meridian.testutils.doThrowSafe
import com.nmichail.meridian.testutils.thenNeverAnswer
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class, InstantExecutorExtension::class)
class PlanViewModelTest {

	private val matchGroupEpicUseCase: MatchGroupEpicUseCase = mock()
	private val loadEpicPlanUseCase: LoadEpicPlanUseCase = mock()
	private val readChatProfileUseCase: ReadChatProfileUseCase = mock()
	private val loadPhotoUseCase: LoadPhotoUseCase = mock()
	private val router: PlanRouter = mock()
	private val eventObserver: Observer<PlanEvent> = mock()
	private val viewModel = PlanViewModel(
		matchGroupEpicUseCase,
		loadEpicPlanUseCase,
		readChatProfileUseCase,
		loadPhotoUseCase,
		router,
	)
	private val loadPlan = PlanIntent.Load(
		chatId = "chat",
		groupTitle = "JAS-0007 Интеграция платежей на главной",
		corporate = true,
	)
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
		title = loadPlan.groupTitle,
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
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)).thenNeverAnswer()

		viewModel.applyIntent(loadPlan)

		assertEquals(PlanState.Loading, viewModel.state.value)
	}

	@Test
	fun `load payment group EXPECT payments epic key`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)

		viewModel.applyIntent(loadPlan)

		assertEquals("JAS-7", (viewModel.state.value as PlanState.Content).epicKey)
	}

	@Test
	fun `load payment group EXPECT child task`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)

		viewModel.applyIntent(loadPlan)

		assertEquals(listOf(task), (viewModel.state.value as PlanState.Content).tasks)
	}

	@Test
	fun `load epic plan EXPECT only epic sprint tasks`() = runTest {
		val otherSprint = task.copy(key = "JAS-8", sprint = "Спринт 36")
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task, otherSprint)

		viewModel.applyIntent(loadPlan)

		assertEquals(listOf(task), (viewModel.state.value as PlanState.Content).tasks)
	}

	@Test
	fun `load payment group EXPECT sprint`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)

		viewModel.applyIntent(loadPlan)

		assertEquals("Спринт 37", (viewModel.state.value as PlanState.Content).sprint)
	}

	@Test
	fun `load unknown group EXPECT no epic error`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doReturn null

		viewModel.applyIntent(loadPlan)

		assertEquals(PlanState.Error(message = R.string.plan_no_epic), viewModel.state.value)
	}

	@Test
	fun `load failed EXPECT error`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doThrowSafe RuntimeException()

		viewModel.applyIntent(loadPlan)

		assertEquals(PlanState.Error(message = NetworkR.string.error_unknown), viewModel.state.value)
	}

	@Test
	fun `load without members EXPECT jira assignee`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		whenever(readChatProfileUseCase.invoke("chat")) doReturn emptyProfile

		viewModel.applyIntent(loadPlan)

		assertEquals(task.assignee, (viewModel.state.value as PlanState.Content).owners.getValue(task.key).name)
	}

	@Test
	fun `load with member EXPECT member name`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		whenever(readChatProfileUseCase.invoke("chat")) doReturn memberProfile

		viewModel.applyIntent(loadPlan)

		assertEquals(member.displayName, (viewModel.state.value as PlanState.Content).owners.getValue(task.key).name)
	}

	@Test
	fun `load with member EXPECT member photo`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		whenever(readChatProfileUseCase.invoke("chat")) doReturn memberProfile
		whenever(loadPhotoUseCase.invoke(member.userId)) doReturn PersonPhoto(
			name = member.displayName,
			photoId = "profile-photo",
		)

		viewModel.applyIntent(loadPlan)

		assertEquals("profile-photo", (viewModel.state.value as PlanState.Content).owners.getValue(task.key).photoId)
	}

	@Test
	fun `load assignee with patronymic EXPECT member photo`() = runTest {
		val named = task.copy(assignee = "Николаев Михаил")
		val nikolaev = member.copy(displayName = "Николаев Михаил Юрьевич", username = "nmichail154")
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, named)
		whenever(readChatProfileUseCase.invoke("chat")) doReturn memberProfile.copy(members = listOf(nikolaev))
		whenever(loadPhotoUseCase.invoke(nikolaev.userId)) doReturn PersonPhoto(
			name = nikolaev.displayName,
			photoId = "nikolaev-photo",
		)

		viewModel.applyIntent(loadPlan)

		assertEquals("nikolaev-photo", (viewModel.state.value as PlanState.Content).owners.getValue(named.key).photoId)
	}

	@Test
	fun `load with member without photo EXPECT loaded photo`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		whenever(readChatProfileUseCase.invoke("chat")) doReturn memberProfile.copy(
			members = listOf(member.copy(photoId = "")),
		)
		whenever(loadPhotoUseCase.invoke(member.userId)) doReturn PersonPhoto(
			name = member.displayName,
			photoId = "loaded-photo",
		)

		viewModel.applyIntent(loadPlan)

		assertEquals("loaded-photo", (viewModel.state.value as PlanState.Content).owners.getValue(task.key).photoId)
	}

	@Test
	fun `scale week EXPECT week`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		viewModel.applyIntent(loadPlan)

		viewModel.applyIntent(PlanIntent.Scale(scale = PlanScale.Week))

		assertEquals(PlanScale.Week, (viewModel.state.value as PlanState.Content).scale)
	}

	@Test
	fun `today EXPECT focus`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		viewModel.applyIntent(loadPlan)

		viewModel.applyIntent(PlanIntent.Today)

		assertEquals(1, (viewModel.state.value as PlanState.Content).focusToday)
	}

	@Test
	fun `open task EXPECT opened`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		viewModel.applyIntent(loadPlan)

		viewModel.applyIntent(PlanIntent.OpenTask(key = task.key))

		assertEquals(task, (viewModel.state.value as PlanState.Content).opened)
	}

	@Test
	fun `close task EXPECT closed`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		viewModel.applyIntent(loadPlan)
		viewModel.applyIntent(PlanIntent.OpenTask(key = task.key))

		viewModel.applyIntent(PlanIntent.CloseTask)

		assertEquals(null, (viewModel.state.value as PlanState.Content).opened)
	}

	@Test
	fun `back EXPECT navigation back`() = runTest {
		viewModel.applyIntent(PlanIntent.Back)

		verify(router).navigateBack()
	}

	@Test
	fun `discuss EXPECT conversation`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		viewModel.applyIntent(loadPlan)

		viewModel.applyIntent(PlanIntent.Discuss)

		verify(router).navigateToConversation(
			chatId = loadPlan.chatId,
			title = loadPlan.groupTitle,
			corporate = loadPlan.corporate,
		)
	}

	@Test
	fun `open epic EXPECT jira url`() = runTest {
		whenever(matchGroupEpicUseCase.invoke(loadPlan.groupTitle)) doReturn epic
		whenever(loadEpicPlanUseCase.invoke("JAS-7")) doReturn listOf(epic, task)
		viewModel.applyIntent(loadPlan)
		viewModel.event.observeForever(eventObserver)

		viewModel.applyIntent(PlanIntent.OpenEpic)

		verify(eventObserver).onChanged(PlanEvent.OpenUrl(epic.url))
	}

	@Test
	fun `open issue EXPECT issue url`() = runTest {
		viewModel.event.observeForever(eventObserver)

		viewModel.applyIntent(PlanIntent.OpenIssue(url = task.url))

		verify(eventObserver).onChanged(PlanEvent.OpenUrl(task.url))
	}
}