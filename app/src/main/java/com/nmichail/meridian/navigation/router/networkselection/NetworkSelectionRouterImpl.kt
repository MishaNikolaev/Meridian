package com.nmichail.meridian.navigation.router.networkselection

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.core.navigation.router.GlobalRouter
import com.nmichail.meridian.features.dev.networkselection.presentation.NetworkSelectionRouter
import javax.inject.Inject
import kotlin.system.exitProcess

class NetworkSelectionRouterImpl @Inject constructor(
	private val router: GlobalRouter,
	@ApplicationContext private val context: Context,
) : NetworkSelectionRouter {

	private companion object {

		const val RELOAD_APP_TIME = 500L
		const val CODE_EXIT_PROCESS = 0
	}

	override fun navigateBack() {
		router.navigateBack()
	}

	override fun restartApp() {
		context.packageManager.getLaunchIntentForPackage(context.packageName)?.let { intent ->
			val restartIntent = Intent.makeRestartActivityTask(intent.component)
			Handler(Looper.getMainLooper()).postDelayed(
				{
					context.startActivity(restartIntent)
					exitProcess(CODE_EXIT_PROCESS)
				},
				RELOAD_APP_TIME,
			)
		}
	}
}
