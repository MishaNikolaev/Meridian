package com.nmichail.meridian.features.conversation.presentation.compose.poll

import androidx.compose.runtime.staticCompositionLocalOf
import com.nmichail.meridian.features.conversation.presentation.PollVotes

internal val LocalPollVotes = staticCompositionLocalOf<Map<String, PollVotes>> { emptyMap() }