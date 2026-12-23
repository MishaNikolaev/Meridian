package com.nmichail.meridian.shared.bots.atlassian.data.repository

import com.nmichail.meridian.shared.bots.atlassian.data.api.JiraApi
import com.nmichail.meridian.shared.bots.atlassian.data.dto.JiraIssueDto
import com.nmichail.meridian.shared.bots.atlassian.domain.entity.JiraIssue
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class JiraPlanRepositoryImplTest {

	private val api: JiraApi = mock()
	private val repository = JiraPlanRepositoryImpl(api)
	private val title = "JAS-0001 Регистрация в мобильном приложении"
	private val epicKey = "JAS-1"
	private val epicDto = JiraIssueDto(
		key = "JAS-1",
		summary = "Регистрация в мобильном приложении",
		status = "To Do",
		type = "Epic",
		assignee = "Николаев Михаил Юрьевич",
		epicKey = "JAS-1",
		epicName = "Регистрация в мобильном приложении",
		start = "2026-12-01",
		due = "2026-12-31",
		url = "https://meridian-dev.atlassian.net/browse/JAS-1",
		blockedBy = emptyList(),
		avatarUrl = "",
		sprint = "Sprint 1",
		sprintStart = "2026-12-01",
		sprintEnd = "2026-12-14",
	)
	private val taskDto = JiraIssueDto(
		key = "JAS-2",
		summary = "Экран регистрации",
		status = "In Progress",
		type = "Story",
		assignee = "Иванов Иван Иванович",
		epicKey = "JAS-1",
		epicName = "Регистрация в мобильном приложении",
		start = "2026-12-01",
		due = "2026-12-07",
		url = "https://meridian-dev.atlassian.net/browse/JAS-2",
		blockedBy = listOf("JAS-3"),
		avatarUrl = "https://example.com/avatar.png",
		sprint = "Sprint 1",
		sprintStart = "2026-12-01",
		sprintEnd = "2026-12-14",
	)
	private val epic = JiraIssue(
		key = "JAS-1",
		summary = "Регистрация в мобильном приложении",
		status = "To Do",
		type = "Epic",
		assignee = "Николаев Михаил Юрьевич",
		epicKey = "JAS-1",
		epicName = "Регистрация в мобильном приложении",
		start = "2026-12-01",
		due = "2026-12-31",
		url = "https://meridian-dev.atlassian.net/browse/JAS-1",
		blockedBy = emptyList(),
		avatarUrl = "",
		sprint = "Sprint 1",
		sprintStart = "2026-12-01",
		sprintEnd = "2026-12-14",
	)
	private val task = JiraIssue(
		key = "JAS-2",
		summary = "Экран регистрации",
		status = "In Progress",
		type = "Story",
		assignee = "Иванов Иван Иванович",
		epicKey = "JAS-1",
		epicName = "Регистрация в мобильном приложении",
		start = "2026-12-01",
		due = "2026-12-07",
		url = "https://meridian-dev.atlassian.net/browse/JAS-2",
		blockedBy = listOf("JAS-3"),
		avatarUrl = "https://example.com/avatar.png",
		sprint = "Sprint 1",
		sprintStart = "2026-12-01",
		sprintEnd = "2026-12-14",
	)

	@Test
	fun `match group epic EXPECT first mapped issue`() = runTest {
		whenever(api.matchGroupEpic(title)) doReturn listOf(epicDto, taskDto)

		val actual = repository.matchGroupEpic(title)

		assertEquals(epic, actual)
	}

	@Test
	fun `match missing epic EXPECT null`() = runTest {
		whenever(api.matchGroupEpic(title)) doReturn emptyList()

		val actual = repository.matchGroupEpic(title)

		assertEquals(null, actual)
	}

	@Test
	fun `epic plan EXPECT mapped issues`() = runTest {
		whenever(api.getEpicPlan(epicKey)) doReturn listOf(taskDto)

		val actual = repository.getEpicPlan(epicKey)

		assertEquals(listOf(task), actual)
	}
}