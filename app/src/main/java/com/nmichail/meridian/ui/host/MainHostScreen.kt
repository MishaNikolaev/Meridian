package com.nmichail.meridian.ui.host

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nmichail.meridian.component.ui.bar.MUiBottomBar
import com.nmichail.meridian.component.ui.bar.model.MUiBottomDestination
import com.nmichail.meridian.component.ui.theme.palette

@Composable
fun MainHostScreen(
	selected: MUiBottomDestination,
	onSelect: (MUiBottomDestination) -> Unit,
	home: @Composable () -> Unit,
	contacts: @Composable () -> Unit,
	calls: @Composable () -> Unit,
	profile: @Composable () -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		Box(
			modifier = Modifier
				.weight(1f)
				.fillMaxWidth()
				.windowInsetsPadding(WindowInsets.statusBars),
		) {
			when (selected) {
				MUiBottomDestination.HOME -> home()
				MUiBottomDestination.CONTACTS -> contacts()
				MUiBottomDestination.CALLS -> calls()
				MUiBottomDestination.PROFILE -> profile()
			}
		}
		MUiBottomBar(
			selected = selected,
			onSelect = onSelect,
		)
	}
}