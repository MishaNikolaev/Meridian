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
class LoadEpicPlanUseCaseTest {

	private val repository: JiraPlanRepository = mock()
	private val useCase = LoadEpicPlanUseCase(repository)
	private val epicKey = "JAS-1"
	private val plan = listOf(
		JiraIssue(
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
			blockedBy = emptyList(),
			avatarUrl = "",
			sprint = "Sprint 1",
			sprintStart = "2026-12-01",
			sprintEnd = "2026-12-14",
		),
	)

	@Test
	fun `invoke EXPECT repository plan`() = runTest {
		whenever(repository.getEpicPlan(epicKey)) doReturn plan

		val actual = useCase(epicKey)

		assertEquals(plan, actual)
	}
}