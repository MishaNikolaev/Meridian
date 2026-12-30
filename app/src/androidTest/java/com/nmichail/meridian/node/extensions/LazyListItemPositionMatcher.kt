package com.nmichail.meridian.node.extensions

import androidx.compose.ui.test.SemanticsMatcher
import com.nmichail.meridian.component.ui.ext.LazyListItemPosition

fun lazyListItemPositionMatcher(position: Int): SemanticsMatcher =
	SemanticsMatcher.expectValue(LazyListItemPosition, position)