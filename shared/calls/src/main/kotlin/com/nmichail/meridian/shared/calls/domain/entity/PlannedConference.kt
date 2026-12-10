package com.nmichail.meridian.shared.calls.domain.entity

data class PlannedConference(
	val code: String,
	val title: String,
	val details: String,
	val photoId: String,
	val organizerId: String,
	val guests: List<PlannedGuest>,
	val startsAt: Long,
	val endsAt: Long,
)

fun List<PlannedConference>.upcoming(now: Long): List<PlannedConference> =
	filter { conference -> conference.endsAt == 0L || conference.endsAt > now }

fun List<PlannedConference>.passed(now: Long): List<PlannedConference> =
	filter { conference -> conference.endsAt > 0L && conference.endsAt <= now }

fun PlannedConference.asFinished(): FinishedConference = FinishedConference(
	code = code,
	title = title,
	participants = guests.size + 1,
	startedAt = startsAt.takeIf { start -> start > 0L && start < endsAt } ?: endsAt,
	endedAt = endsAt,
	photoId = photoId,
	faces = emptyList(),
)

fun List<FinishedConference>.plusPassed(passed: List<PlannedConference>): List<FinishedConference> {
	val known = map { conference -> conference.code }.filter { code -> code.isNotEmpty() }.toSet()
	val fresh = passed.filter { conference -> conference.code !in known }.map { conference -> conference.asFinished() }
	return fresh + this
}