package com.nmichail.meridian.shared.bots.atlassian.domain.usecase

import com.nmichail.meridian.shared.bots.atlassian.domain.entity.JiraIssue
import com.nmichail.meridian.shared.bots.atlassian.domain.repository.JiraPlanRepository
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class MatchGroupEpicUseCaseTest {

	private val repository: JiraPlanRepository = mock()
	private val useCase = MatchGroupEpicUseCase(repository)
	private val title = "JAS-0001 Регистрация в мобильном приложении"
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

	@Test
	fun `invoke EXPECT repository epic`() = runTest {
		whenever(repository.matchGroupEpic(title)) doReturn epic

		val actual = useCase(title)

		assertEquals(epic, actual)
	}

	@Test
	fun `missing epic EXPECT null`() = runTest {
		whenever(repository.matchGroupEpic(title)) doReturn null

		val actual = useCase(title)

		assertEquals(null, actual)
	}
}