package com.nmichail.meridian.shared.chat.data.mapper

import com.nmichail.meridian.shared.chat.domain.entity.Poll
import com.nmichail.meridian.shared.chat.domain.entity.PollEnd
import com.nmichail.meridian.shared.chat.domain.entity.Vote

internal fun pollText(poll: Poll): String {
	val clean = poll.options.map { option -> option.trim().replace("\n", " ") }.filter { option -> option.isNotEmpty() }
	val asked = poll.question.trim().replace("\n", " ")
	val about = poll.description.trim().replace("\n", " ").replace("\t", " ")
	val head = buildString {
		append("poll\n")
		append(asked)
		if (about.isNotEmpty()) {
			append("\ndesc\t")
			append(about)
		}
		if (poll.anonymous) {
			append("\nanon")
		}
		if (poll.revote) {
			append("\nrevote")
		}
		append("\n")
		append(clean.joinToString(separator = "\n"))
	}

	if (poll.correct < 0) {
		return head
	}

	val note = poll.solution.trim().replace("\n", " ").replace("\t", " ")

	return "$head\nquiz\t${poll.correct}\t$note"
}

internal fun voteText(vote: Vote): String {
	val asked = vote.question.trim().replace("\n", " ")
	val head = "vote\n${vote.pollId}\n${vote.option}"

	if (asked.isEmpty()) {
		return head
	}

	return "$head\n$asked"
}

internal fun pollEndText(end: PollEnd): String = "end\n${end.pollId}"

internal fun pollOf(text: String): Poll? {
	if (!text.startsWith("poll\n")) {
		return null
	}

	val pollLines = text.removePrefix("poll\n").lines()
	val marker = pollLines.indexOfFirst { line -> line.startsWith("quiz\t") }
	val lines = (if (marker < 0) pollLines else pollLines.take(marker)).filter { line -> line.isNotBlank() }

	if (lines.size <= 2) {
		return null
	}

	val quiz = if (marker < 0) emptyList() else pollLines[marker].split('\t')
	val body = lines.toMutableList()
	val description = if (body.size > 1 && body[1].startsWith("desc\t")) {
		body.removeAt(1).removePrefix("desc\t")
	} else {
		""
	}
	val anonymous = body.removeAll { line -> line == "anon" }
	val revote = body.removeAll { line -> line == "revote" }

	if (body.size <= 2) {
		return null
	}

	return Poll(
		question = body.first(),
		description = description,
		options = body.drop(1),
		correct = quiz.getOrNull(1)?.toIntOrNull() ?: -1,
		solution = quiz.drop(2).joinToString("\t"),
		anonymous = anonymous,
		revote = revote,
	)
}

internal fun voteOf(text: String): Vote? {
	if (!text.startsWith("vote\n")) {
		return null
	}

	val parts = text.removePrefix("vote\n").lines()
	val pollId = parts.firstOrNull().orEmpty()
	val option = parts.getOrNull(1)?.toIntOrNull() ?: return null

	if (pollId.isEmpty() || option < 0) {
		return null
	}

	return Vote(
		pollId = pollId,
		option = option,
		question = parts.getOrNull(2).orEmpty(),
	)
}

internal fun pollEndOf(text: String): PollEnd? {
	if (!text.startsWith("end\n")) {
		return null
	}

	val pollId = text.removePrefix("end\n").lines().firstOrNull().orEmpty()
	if (pollId.isEmpty()) {
		return null
	}

	return PollEnd(pollId = pollId)
}