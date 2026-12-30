package com.nmichail.meridian.node

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import com.nmichail.meridian.component.ui.field.TextInputFieldTags
import io.github.kakaocup.compose.node.builder.NodeMatcher
import io.github.kakaocup.compose.node.core.BaseNode
import io.github.kakaocup.compose.node.element.KNode

class TextInputFieldNode(
	semanticsProvider: SemanticsNodeInteractionsProvider?,
	nodeMatcher: NodeMatcher,
	parentNode: BaseNode<*>? = null,
) : BaseNode<TextInputFieldNode>(semanticsProvider, nodeMatcher, parentNode) {

	val input: KNode = child { hasTestTag(TextInputFieldTags.INPUT) }
}