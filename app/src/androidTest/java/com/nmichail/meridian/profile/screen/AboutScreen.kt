package com.nmichail.meridian.profile.screen

import com.nmichail.meridian.features.profile.about.presentation.compose.AboutTags
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

object AboutScreen : ComposeScreen<AboutScreen>(
	viewBuilderAction = { hasTestTag(AboutTags.ROOT) },
) {

	val name: KNode = child { hasTestTag(AboutTags.NAME) }
}