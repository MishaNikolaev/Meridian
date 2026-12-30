package com.nmichail.meridian

import android.app.Application
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.github.terrakok.cicerone.NavigatorHolder
import com.nmichail.meridian.core.navigation.di.FullScreen
import com.nmichail.meridian.core.navigation.navigator.ScreenNavigator
import com.nmichail.meridian.core.navigation.router.GlobalRouter
import com.nmichail.meridian.core.navigation.screen.getScreenFromIntent
import com.nmichail.meridian.core.network.session.SessionEvents
import com.nmichail.meridian.di.ActivityComponent
import com.nmichail.meridian.di.ChatSessionHolder
import com.nmichail.meridian.features.calls.ring.RingIncomingService
import com.nmichail.meridian.features.calls.ring.presentation.RingIntent
import com.nmichail.meridian.features.calls.ring.presentation.RingState
import com.nmichail.meridian.features.calls.ring.presentation.RingViewModel
import com.nmichail.meridian.features.push.di.PushFeatureHost
import com.nmichail.meridian.features.push.domain.entity.PushType
import com.nmichail.meridian.features.push.presentation.ui.PushExtras
import com.nmichail.meridian.navigation.router.main.MainRouter
import com.nmichail.meridian.push.applyPushDeepLink
import com.nmichail.meridian.shared.chat.di.ChatRealtimeHolder
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
	private companion object {

		val DEFERRED_ACTIONS = setOf(
			PushExtras.ACTION_PUSH_CLICK,
			RingIncomingService.ANSWER,
			RingIncomingService.DECLINE,
			RingIncomingService.OPEN,
		)
	}

	@Inject
	lateinit var router: MainRouter

	@Inject
	lateinit var globalRouter: GlobalRouter

	@Inject
	lateinit var sessionEvents: SessionEvents

	@Inject
	@FullScreen
	lateinit var navigatorHolder: NavigatorHolder

	private val navigator by lazy { ScreenNavigator(this, R.id.container) }

	private lateinit var activityComponent: ActivityComponent

	private val ringModel: RingViewModel by viewModels {
		viewModelFactory {
			initializer { activityComponent.ringViewModel() }
		}
	}

	private var rings: Job? = null

	private var pendingIncoming: Intent? = null

	override fun onCreate(savedInstanceState: Bundle?) {
		val appComponent = (application as MeridianApplication).component
		activityComponent = appComponent.activityComponent().create(activity = this)
		activityComponent.inject(this)

		val sessionOpen = ChatSessionHolder.current() != null

		super.onCreate(if (sessionOpen) savedInstanceState else null)
		enableEdgeToEdge()
		setContentView(R.layout.activity_main)

		if (!sessionOpen || savedInstanceState == null) {
			router.navigateToSplash(intent.getScreenFromIntent())
		}
		lifecycleScope.launch {
			sessionEvents.expired.collect {
				router.navigateToSignIn()
			}
		}
		watchRings()
		if (savedInstanceState == null || !sessionOpen) {
			applyIncoming(intent)
		}
	}

	override fun onNewIntent(intent: Intent) {
		super.onNewIntent(intent)
		setIntent(intent)
		applyIncoming(intent)
		val targetScreen = intent.getScreenFromIntent()
		if (targetScreen != null) {
			router.navigateToHome(targetScreen)
		}
	}

	override fun onResume() {
		super.onResume()
		navigatorHolder.setNavigator(navigator)
	}

	override fun onPause() {
		super.onPause()
		navigatorHolder.removeNavigator()
	}

	private fun watchRings() {
		val app = application as MeridianApplication
		rings = lifecycleScope.launch {
			ChatSessionHolder.session.collectLatest { session ->
				if (session == null) {
					return@collectLatest
				}
				pendingIncoming?.let { pending ->
					pendingIncoming = null
					applyIncoming(pending)
				}
				val realtime = ChatRealtimeHolder.get(app.component).chatRealtime()
				realtime.ensureStarted()
				coroutineScope {
					launch {
						realtime.calls.collect { notice ->
							ringModel.applyIntent(
								RingIntent.Update(
									callId = notice.callId,
									chatId = notice.chatId,
									phase = notice.phase,
									actorUserId = notice.actorUserId,
									media = notice.media,
								),
							)
						}
					}
					launch { showRing() }

					launch {
						repeatOnLifecycle(Lifecycle.State.RESUMED) {
							ringModel.state.collect { state ->
								val ringing = state as? RingState.Content ?: return@collect
								if (currentCallId() == ringing.callId) {
									return@collect
								}
								ringModel.applyIntent(
									RingIntent.Open(
										callId = ringing.callId,
										chatId = ringing.chatId,
										title = ringing.title,
										personId = ringing.personId,
										video = ringing.video,
										accepted = false,
									),
								)
							}
						}
					}
				}
			}
		}
	}

	private suspend fun showRing() {
		var ringingCallId: String? = null
		ringModel.state.collect { state ->
			val content = state as? RingState.Content
			if (content == null) {
				if (ringingCallId != null) {
					stopRing(ringingCallId)
				}
				ringingCallId = null
				return@collect
			}
			if (ringingCallId == content.callId) {
				return@collect
			}
			if (ringingCallId != null) {
				stopRing(ringingCallId)
			}
			startForegroundService(
				Intent(this, RingIncomingService::class.java)
					.setAction(RingIncomingService.SHOW)
					.putExtra("callId", content.callId)
					.putExtra("chatId", content.chatId)
					.putExtra("title", content.title)
					.putExtra("personId", content.personId)
					.putExtra("video", content.video),
			)
			ringingCallId = content.callId
		}
	}

	private fun stopRing(callId: String? = null) {
		startService(
			Intent(this, RingIncomingService::class.java)
				.setAction(RingIncomingService.STOP),
		)
		if (!callId.isNullOrBlank()) {
			cancelCallNotification(application, callId)
		}
	}

	private fun applyIncoming(intent: Intent?) {
		if (intent == null) {
			return
		}
		if (ChatSessionHolder.current() == null) {
			if (intent.action in DEFERRED_ACTIONS) {
				pendingIncoming = intent
			}
			return
		}
		if (intent.action == PushExtras.ACTION_PUSH_CLICK) {
			val callId = intent.getStringExtra(PushExtras.EXTRA_CALL_ID).orEmpty()
			val type = intent.getStringExtra(PushExtras.EXTRA_PUSH_TYPE).orEmpty()
			if (type == PushType.CALL.name && callId.isNotEmpty() && callId == currentCallId()) {
				cancelCallNotification(application, callId)
				return
			}
			applyPushDeepLink(
				intent = intent,
				globalRouter = globalRouter,
				ringModel = ringModel,
				openedCallId = currentCallId(),
			)
			return
		}
		applyRingIncoming(
			intent = intent,
			ringModel = ringModel,
			openedCallId = currentCallId(),
			cancelCallPush = { id -> cancelCallNotification(application, id) },
		)
	}

	private fun currentCallId(): String {
		val fragment = supportFragmentManager.findFragmentById(R.id.container)
		return fragment?.arguments?.getString("callId").orEmpty()
	}
}

private fun cancelCallNotification(application: Application, callId: String) {
	(application as PushFeatureHost).pushFeatureApi().pushController().cancelCall(callId)
}

private fun applyRingIncoming(
	intent: Intent,
	ringModel: RingViewModel,
	openedCallId: String,
	cancelCallPush: (String) -> Unit,
) {
	val callId = intent.getStringExtra("callId").orEmpty()
	if (callId.isEmpty()) {
		return
	}
	val chatId = intent.getStringExtra("chatId").orEmpty()
	val title = intent.getStringExtra("title").orEmpty()
	val personId = intent.getStringExtra("personId").orEmpty()
	val video = intent.getBooleanExtra("video", false)
	when (intent.action) {
		RingIncomingService.ANSWER  -> {
			cancelCallPush(callId)
			ringModel.applyIntent(
				RingIntent.Answer(
					callId = callId,
					chatId = chatId,
					title = title,
					personId = personId,
					video = video,
				),
			)
			if (openedCallId != callId) {
				ringModel.applyIntent(
					RingIntent.Open(
						callId = callId,
						chatId = chatId,
						title = title,
						personId = personId,
						video = video,
						accepted = true,
					),
				)
			}
		}

		RingIncomingService.DECLINE -> {
			cancelCallPush(callId)
			ringModel.applyIntent(RingIntent.Decline(callId))
		}

		RingIncomingService.OPEN    -> {
			if (openedCallId == callId) {
				cancelCallPush(callId)
				return
			}
			ringModel.applyIntent(
				RingIntent.Open(
					callId = callId,
					chatId = chatId,
					title = title,
					personId = personId,
					video = video,
					accepted = false,
				),
			)
		}
	}
}
