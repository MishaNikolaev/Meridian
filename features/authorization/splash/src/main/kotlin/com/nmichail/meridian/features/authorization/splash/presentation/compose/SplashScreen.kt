package com.nmichail.meridian.features.authorization.splash.presentation.compose

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nmichail.meridian.component.ui.text.MUiBaseText
import com.nmichail.meridian.component.ui.theme.MeridianSystemBars
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.core.navigation.screen.Screen
import com.nmichail.meridian.features.authorization.splash.R
import com.nmichail.meridian.features.authorization.splash.presentation.SplashIntent

@Composable
fun SplashScreen(
	targetScreen: Screen?,
	onIntent: (SplashIntent) -> Unit,
) {
	LaunchedEffect(Unit) {
		onIntent(SplashIntent.LoadInitialData(targetScreen = targetScreen))
	}

	MeridianSystemBars(
		color = palette.splashBackground,
		lightIcons = false,
	)

	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(color = palette.splashBackground),
	) {
		SplashIdentity(
			modifier = Modifier.align(Alignment.Center),
		)

		MUiBaseText(
			text = stringResource(R.string.splash_version,
				LocalContext.current.appVersion()
			),
			style = MeridianType.captionSmall,
			color = palette.splashVersion,
			textAlign = TextAlign.Center,
			modifier = Modifier
				.align(Alignment.BottomCenter)
				.navigationBarsPadding()
				.padding(bottom = 20.dp),
		)
	}
}

@Composable
private fun SplashIdentity(
	modifier: Modifier = Modifier,
) {
	Column(
		modifier = modifier,
		horizontalAlignment = Alignment.CenterHorizontally,
	) {
		Image(
			painter = painterResource(R.drawable.ic_splash_mark),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.splashMark),
			modifier = Modifier.size(width = 108.dp, height = 81.dp),
		)

		Spacer(modifier = Modifier.height(30.dp))

		MUiBaseText(
			text = stringResource(R.string.splash_title),
			style = MeridianType.displayAuth.copy(
				fontSize = 34.sp,
				lineHeight = 41.sp,
			),
			color = palette.splashTitle,
			textAlign = TextAlign.Center,
		)

		Spacer(modifier = Modifier.height(8.dp))

		MUiBaseText(
			text = stringResource(R.string.splash_subtitle),
			style = MeridianType.bodyRegular,
			color = palette.splashSubtitle,
			textAlign = TextAlign.Center,
		)
	}
}

private fun Context.appVersion(): String {
	val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
		packageManager.getPackageInfo(
			packageName,
			PackageManager.PackageInfoFlags.of(0),
		)
	} else {
		@Suppress("DEPRECATION")
		packageManager.getPackageInfo(packageName, 0)
	}

	return info.versionName.orEmpty()
}
