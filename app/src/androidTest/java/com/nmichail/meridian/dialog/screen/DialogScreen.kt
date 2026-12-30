package com.nmichail.meridian.dialog.screen

import com.nmichail.meridian.component.ui.dialog.DialogTags
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

object DialogScreen : ComposeScreen<DialogScreen>(
	viewBuilderAction = { hasTestTag(DialogTags.ROOT) },
) {

	val title: KNode = child { hasTestTag(DialogTags.TITLE) }

	val cancel: KNode = child { hasTestTag(DialogTags.CANCEL) }

	val confirm: KNode = child { hasTestTag(DialogTags.CONFIRM) }
}