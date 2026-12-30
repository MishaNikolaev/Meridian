package com.nmichail.meridian.profile.screen

import com.nmichail.meridian.features.profile.busy.presentation.compose.BusyTags
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

object BusyScreen : ComposeScreen<BusyScreen>(
	viewBuilderAction = { hasTestTag(BusyTags.ROOT) },
) {

	val title: KNode = child { hasTestTag(BusyTags.TITLE) }
}