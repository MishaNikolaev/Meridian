package com.nmichail.meridian.features.calls.conference.presentation

import com.nmichail.meridian.component.photopicker.domain.entity.PersonPhoto
import com.nmichail.meridian.component.photopicker.domain.usecase.LoadPhotoUseCase
import com.nmichail.meridian.core.network.error.ForbiddenException
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.features.calls.conference.R
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceMedia
import com.nmichail.meridian.features.calls.conference.domain.usecase.ReadConferenceRecordUseCase
import com.nmichail.meridian.features.calls.conference.domain.usecase.ReadPlannedRecordUseCase
import com.nmichail.meridian.features.calls.conference.domain.usecase.StartConferenceRecordUseCase
import com.nmichail.meridian.features.calls.conference.domain.usecase.StopConferenceRecordUseCase
import com.nmichail.meridian.features.calls.conference.presentation.compose.media.ConferenceBinding
import com.nmichail.meridian.features.calls.conference.presentation.compose.media.ConferenceSession
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ConferenceViewModel @Inject constructor(
	private val conferenceBinding: ConferenceBinding,
	private val readConferenceRecordUseCase: ReadConferenceRecordUseCase,
	private val startConferenceRecordUseCase: StartConferenceRecordUseCase,
	private val stopConferenceRecordUseCase: StopConferenceRecordUseCase,
	private val readPlannedRecordUseCase: ReadPlannedRecordUseCase,
	private val getUserIdUseCase: GetUserIdUseCase,
	private val loadPhotoUseCase: LoadPhotoUseCase,
	private val errorDelegate: ErrorDelegate,
	private val router: ConferenceRouter,
) : BaseViewModel<ConferenceState, ConferenceIntent, ConferenceEvent>() {
	private companion object {
		const val RECORD_REFRESH_MS = 5_000L
	}

	private var conferenceJob: Job? = null
	private var session: ConferenceSession? = null
	private var recordCheckedAt = 0L
	private var autoRecordChecked = false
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
			is ConferenceIntent.ToggleRecord     -> handleToggleRecord()
			is ConferenceIntent.Minimize         -> handleMinimize()
			is ConferenceIntent.End              -> handleEnd()
		}
	}

	private fun handleMeeting(title: String, code: String, photoId: String = "") {
		when (val current = state.value) {
			is ConferenceState.Loading -> if (current.code == code) {
				setState(current.copy(minimized = false))
				if (conferenceJob?.isActive != true) {
					setEvent(ConferenceEvent.Permissions)
				}
				return
			}

			is ConferenceState.Content -> if (current.code == code) {
				setState(current.copy(minimized = false))
				return
			}

			else                       -> Unit
		}
		val named = title.trim().ifEmpty { handleSaveTitle(code) }
		val picture = photoId.ifBlank { keptPhoto(code) }
		conferenceJob?.cancel()
		conferenceJob = null
		session = null
		autoRecordChecked = false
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
				if (conferenceJob?.isActive != true) {
					setEvent(ConferenceEvent.Permissions)
				}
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
			val message = if (error is ForbiddenException) {
				R.string.calls_conference_wait
			} else {
				R.string.calls_conference_failed
			}
			when (val current = state.value) {
				is ConferenceState.Loading -> if (current.code == code) {
					setState(ConferenceState.Error(message = message))
				}

				is ConferenceState.Content -> if (current.code == code) {
					setState(ConferenceState.Error(message = message))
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

	private fun handleToggleRecord() {
		val current = state.value as? ConferenceState.Content ?: return
		launchTry {
			val status = if (current.recording) {
				stopConferenceRecordUseCase(current.code)
			} else {
				startConferenceRecordUseCase(current.code, current.title)
			}
			val content = state.value as? ConferenceState.Content ?: return@launchTry
			if (content.code == current.code) {
				setState(content.copy(recording = status.recording))
			}
		} catch { error ->
			errorDelegate.processNonBlockingError(error)
		}
	}

	private fun handleMinimize() {
		when (val current = state.value) {
			is ConferenceState.Loading -> {
				setState(current.copy(minimized = true))
				router.closeConference()
			}

			is ConferenceState.Content -> {
				setState(current.copy(minimized = true))
				router.closeConference()
			}

			else                       -> handleEnd()
		}
	}

	private fun handleEnd() {
		handleSaveFinished()
		setState(ConferenceState.Initial)
		conferenceJob?.cancel()
		conferenceJob = null
		session = null
		conferenceBinding.close()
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
							recording = false,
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
		handleRecord(code)
	}

	private suspend fun handleRecord(code: String) {
		val started = handleAutoRecord(code)
		val now = System.currentTimeMillis()
		if (started || now - recordCheckedAt < RECORD_REFRESH_MS) {
			return
		}
		recordCheckedAt = now
		val status = try {
			readConferenceRecordUseCase(code)
		} catch (error: CancellationException) {
			throw error
		} catch (_: Exception) {
			return
		}
		val content = state.value as? ConferenceState.Content ?: return
		if (content.code == code && content.recording != status.recording) {
			setState(content.copy(recording = status.recording))
		}
	}

	private suspend fun handleAutoRecord(code: String): Boolean {
		if (autoRecordChecked) {
			return false
		}
		val content = state.value as? ConferenceState.Content ?: return false
		if (content.code != code) {
			return false
		}
		val wanted = try {
			readPlannedRecordUseCase(code)
		} catch (error: CancellationException) {
			throw error
		} catch (_: Exception) {
			return false
		}
		if (!wanted || content.recording) {
			autoRecordChecked = true
			return false
		}
		val status = try {
			startConferenceRecordUseCase(code, content.title)
		} catch (error: CancellationException) {
			throw error
		} catch (error: Exception) {
			errorDelegate.processNonBlockingError(error)
			return false
		}
		autoRecordChecked = true
		val current = state.value as? ConferenceState.Content ?: return true
		if (current.code == code) {
			setState(current.copy(recording = status.recording))
		}
		return true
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
