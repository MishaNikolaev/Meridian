package com.nmichail.meridian.features.calls.conference.presentation

import com.nmichail.meridian.component.photopicker.domain.entity.PersonPhoto
import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.features.calls.conference.R
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceMedia
import com.nmichail.meridian.features.calls.conference.presentation.compose.media.ConferenceBinding
import com.nmichail.meridian.features.calls.conference.presentation.compose.media.ConferenceSession
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ConferenceViewModel @Inject constructor(
	private val conferenceBinding: ConferenceBinding,
	private val getUserIdUseCase: GetUserIdUseCase,
	private val loadPhotoUseCase: LoadPhotoUseCase,
	private val errorDelegate: ErrorDelegate,
	private val router: ConferenceRouter,
) : BaseViewModel<ConferenceState, ConferenceIntent, ConferenceEvent>() {

	private var conferenceJob: Job? = null
	private var session: ConferenceSession? = null
	private val pictures = Mutex()

	override fun initState(): ConferenceState = ConferenceState.Initial

	override fun applyIntent(intent: ConferenceIntent) {
		when (intent) {
			is ConferenceIntent.OpenMeeting      -> handleMeeting(
				title = intent.title,
				code = intent.code,
				photoId = intent.photoId,
			)
			is ConferenceIntent.JoinMeeting      -> handleJoin(intent.code)
			is ConferenceIntent.Restore          -> handleRestore()
			is ConferenceIntent.Connect          -> handleConnect(intent)
			is ConferenceIntent.ToggleMicrophone -> handleToggleMicrophone()
			is ConferenceIntent.ToggleCamera     -> handleToggleCamera()
			is ConferenceIntent.ToggleSpeaker    -> handleToggleSpeaker()
			is ConferenceIntent.Minimize         -> handleMinimize()
			is ConferenceIntent.End              -> handleEnd()
		}
	}

	private fun handleMeeting(title: String, code: String, photoId: String = "") {
		val named = title.trim().ifEmpty { handleSaveTitle(code) }
		val picture = photoId.ifBlank { keptPhoto(code) }
		conferenceJob?.cancel()
		conferenceJob = null
		session = null
		conferenceBinding.close()
		setState(
			ConferenceState.Loading(
				title = named,
				code = code,
				profile = null,
				participantProfiles = emptyMap(),
				minimized = false,
				photoId = picture,
			),
		)
		setEvent(ConferenceEvent.Permissions)
		launchTry {
			val userId = getUserIdUseCase()?.takeIf(String::isNotBlank) ?: return@launchTry
			val profile = loadPhotoUseCase(userId) ?: return@launchTry
			handleProfile(code, profile)
		} catch { error ->
			errorDelegate.processNonBlockingError(error)
		}
	}

	private fun handleJoin(code: String) {
		when (val current = state.value) {
			is ConferenceState.Loading -> if (current.code == code) {
				setState(current.copy(minimized = false))
				return
			}

			is ConferenceState.Content -> if (current.code == code) {
				setState(current.copy(minimized = false))
				return
			}

			else                       -> Unit
		}
		handleMeeting(title = "", code = code)
	}

	private fun handleRestore() {
		when (val current = state.value) {
			is ConferenceState.Loading -> {
				setState(current.copy(minimized = false))
				router.openConference(current.code)
			}

			is ConferenceState.Content -> {
				setState(current.copy(minimized = false))
				router.openConference(current.code)
			}

			else                       -> Unit
		}
	}

	private fun handleConnect(intent: ConferenceIntent.Connect) {
		val loading = state.value as? ConferenceState.Loading ?: return
		if (conferenceJob?.isActive == true) {
			return
		}
		val code = loading.code
		var opened: ConferenceSession? = null
		conferenceJob = launchTry {
			val current = conferenceBinding.open(microphone = intent.microphone, camera = intent.camera)
			opened = current
			session = current
			current.connect(
				code = code,
				microphone = intent.microphone,
				camera = intent.camera,
				title = loading.title,
				photo = loading.photoId,
			).collect { media ->
				handleMedia(code, media)
			}
		} catch { error ->
			if (session === opened) {
				session = null
				conferenceBinding.close()
			}
			when (val current = state.value) {
				is ConferenceState.Loading -> if (current.code == code) {
					setState(ConferenceState.Error(message = R.string.calls_conference_failed))
				}

				is ConferenceState.Content -> if (current.code == code) {
					setState(ConferenceState.Error(message = R.string.calls_conference_failed))
				}

				else                       -> Unit
			}
		}
	}

	private fun handleToggleMicrophone() {
		launchTry {
			session?.toggleMicrophone()
		} catch { error ->
			errorDelegate.processNonBlockingError(error)
		}
	}

	private fun handleToggleCamera() {
		launchTry {
			session?.toggleCamera()
		} catch { error ->
			errorDelegate.processNonBlockingError(error)
		}
	}

	private fun handleToggleSpeaker() {
		launchTry {
			session?.toggleSpeaker()
		} catch { error ->
			errorDelegate.processNonBlockingError(error)
		}
	}

	private fun handleMinimize() {
		val current = state.value as? ConferenceState.Content ?: return handleEnd()
		setState(current.copy(minimized = true))
		router.closeConference()
	}

	private fun handleEnd() {
		handleSaveFinished()
		conferenceJob?.cancel()
		conferenceJob = null
		session = null
		conferenceBinding.close()
		setState(ConferenceState.Initial)
		router.closeConference()
	}

	private fun handleSaveFinished() {
		if (state.value !is ConferenceState.Content) {
			return
		}
		setEvent(ConferenceEvent.Finished)
	}

	private fun keptPhoto(code: String): String = when (val current = state.value) {
		is ConferenceState.Loading -> if (current.code == code) current.photoId else ""
		is ConferenceState.Content -> if (current.code == code) current.photoId else ""
		else                       -> ""
	}

	private fun handleSaveTitle(code: String): String = when (val current = state.value) {
		is ConferenceState.Loading -> if (current.code == code) current.title else ""
		is ConferenceState.Content -> if (current.code == code) current.title else ""
		else                       -> ""
	}

	private suspend fun handleProfile(code: String, profile: PersonPhoto) {
		pictures.withLock {
			when (val current = state.value) {
				is ConferenceState.Loading -> if (current.code == code) {
					setState(current.copy(profile = profile))
				}

				is ConferenceState.Content -> if (current.code == code) {
					setState(current.copy(profile = profile))
				}

				else                       -> Unit
			}
		}
	}

	private suspend fun handleMedia(code: String, media: ConferenceMedia) {
		val extras = loadFaces(code, media)
		pictures.withLock {
			when (val current = state.value) {
				is ConferenceState.Loading -> if (current.code == code) {
					setState(
						ConferenceState.Content(
							title = current.title.ifBlank { media.title },
							photoId = current.photoId.ifBlank { media.photo },
							code = code,
							profile = current.profile,
							participantProfiles = current.participantProfiles + extras,
							media = media,
							minimized = current.minimized,
						),
					)
				}

				is ConferenceState.Content -> if (current.code == code) {
					setState(
						current.copy(
							title = current.title.ifBlank { media.title },
							photoId = current.photoId.ifBlank { media.photo },
							participantProfiles = current.participantProfiles + extras,
							media = media,
						),
					)
				}

				else                       -> Unit
			}
		}
	}

	private suspend fun loadFaces(code: String, media: ConferenceMedia): Map<String, PersonPhoto?> {
		val profiles = when (val current = state.value) {
			is ConferenceState.Loading -> if (current.code == code) {
				current.participantProfiles
			} else {
				return emptyMap()
			}

			is ConferenceState.Content -> if (current.code == code) {
				current.participantProfiles
			} else {
				return emptyMap()
			}

			else                       -> return emptyMap()
		}
		val missing = media.participants
			.map { participant -> participant.userId }
			.filterNot(profiles::containsKey)
		if (missing.isEmpty()) {
			return emptyMap()
		}
		return missing.associateWith { loadPhotoUseCase(it) }
	}
}