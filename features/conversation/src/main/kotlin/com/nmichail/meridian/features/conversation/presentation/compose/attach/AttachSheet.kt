package com.nmichail.meridian.features.conversation.presentation.compose.attach

import android.Manifest
import android.content.Context
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.R
import com.nmichail.meridian.features.conversation.presentation.compose.poll.rememberSheetHeight
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun AttachSheet(
	onDismiss: () -> Unit,
	onFile: (PickedFile) -> Unit,
	onPhotos: (List<PickedFile>, String) -> Unit,
	onPoll: () -> Unit,
) {
	val context = LocalContext.current
	val view = LocalView.current
	val focusManager = LocalFocusManager.current
	val keyboard = LocalSoftwareKeyboardController.current
	var photos by remember { mutableStateOf<List<RecentFile>>(emptyList()) }
	var docs by remember { mutableStateOf<List<RecentFile>>(emptyList()) }
	var chosen by remember { mutableStateOf<List<android.net.Uri>>(emptyList()) }
	val actions = rememberAttachActions(
		onFile = onFile,
		onChosen = onPhotos,
		onPhotos = { photos = it },
		onDocs = { docs = it },
	)

	LaunchedEffect(Unit) {
		focusManager.clearFocus(force = true)
		keyboard?.hide()
		val hidden = WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
		val mode = hidden or WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING
		(view.parent as? DialogWindowProvider)?.window?.setSoftInputMode(mode)
		if (actions.allowed(context)) {
			actions.reload()
		} else {
			actions.ask()
		}
	}

	Dialog(
		onDismissRequest = onDismiss,
		properties = DialogProperties(
			usePlatformDefaultWidth = false,
			decorFitsSystemWindows = false,
			dismissOnClickOutside = false,
		),
	) {
		AttachPanel(
			photos = photos,
			docs = docs,
			chosen = chosen,
			onDismiss = onDismiss,
			onToggle = { uri ->
				chosen = when {
					uri in chosen -> chosen.filterNot { item -> item == uri }
					chosen.size >= 10 -> chosen
					else -> chosen + uri
				}
			},
			onPhoto = actions.open,
			onCamera = actions.camera,
			onBrowse = actions.browse,
			onImages = actions.images,
			onAllow = actions.ask,
			onSend = { text -> actions.send(chosen, text) },
			onPoll = {
				onDismiss()
				onPoll()
			},
		)
	}
}

@Composable
@Suppress("MagicNumber")
private fun AttachPanel(
	photos: List<RecentFile>,
	docs: List<RecentFile>,
	chosen: List<android.net.Uri>,
	onDismiss: () -> Unit,
	onToggle: (android.net.Uri) -> Unit,
	onPhoto: (android.net.Uri) -> Unit,
	onCamera: () -> Unit,
	onBrowse: () -> Unit,
	onImages: () -> Unit,
	onAllow: () -> Unit,
	onSend: (String) -> Unit,
	onPoll: () -> Unit,
) {
	var tab by remember { mutableStateOf(AttachTab.Gallery) }
	val sheet = rememberSheetHeight()
	val scrim = remember { MutableInteractionSource() }
	val captioning = tab == AttachTab.Gallery && chosen.isNotEmpty()

	Box(
		modifier = Modifier.fillMaxSize(),
		contentAlignment = Alignment.BottomCenter,
	) {
		Box(
			modifier = Modifier
				.fillMaxSize()
				.clickable(interactionSource = scrim, indication = null, onClick = onDismiss),
		)
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.fillMaxHeight(sheet.fraction)
				.then(if (captioning) Modifier.imePadding() else Modifier)
				.clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
				.background(palette.page)
				.focusProperties { canFocus = false }
				.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
		) {
			AttachHandle()
			AttachHeader(
				tab = tab,
				onClose = onDismiss,
			)
			Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
				when (tab) {
					AttachTab.Gallery -> GalleryGrid(photos, chosen, onToggle, onCamera, onAllow, Modifier.fillMaxSize())
					AttachTab.Files -> FilePlaces(docs, onBrowse, onImages, onPhoto, onAllow, sheet, Modifier.fillMaxSize())
					AttachTab.Poll -> Unit
				}
			}
			if (captioning) {
				CaptionBar(onSend = onSend)
			} else {
				AttachNavBar(
					tab = tab,
					onTab = { next ->
						when (next) {
							AttachTab.Poll -> onPoll()
							else -> tab = next
						}
					},
				)
			}
		}
	}
}

@Composable
private fun GalleryGrid(
	photos: List<RecentFile>,
	chosen: List<android.net.Uri>,
	onToggle: (android.net.Uri) -> Unit,
	onCamera: () -> Unit,
	onAllow: () -> Unit,
	modifier: Modifier = Modifier,
) {
	if (photos.isEmpty()) {
		AllowLine(onAllow = onAllow, modifier = modifier)
		return
	}

	LazyVerticalGrid(
		columns = GridCells.Fixed(count = 3),
		modifier = modifier.fillMaxWidth(),
		contentPadding = PaddingValues(start = 2.dp, top = 2.dp, end = 2.dp, bottom = 8.dp),
		horizontalArrangement = Arrangement.spacedBy(2.dp),
		verticalArrangement = Arrangement.spacedBy(2.dp),
	) {
		item {
			Box(
				modifier = Modifier
					.aspectRatio(1f)
					.background(palette.field)
					.clickable(onClick = onCamera),
				contentAlignment = Alignment.Center,
			) {
				Image(
					painter = painterResource(R.drawable.ic_camera),
					contentDescription = null,
					colorFilter = ColorFilter.tint(palette.textSecondary),
					modifier = Modifier.size(28.dp),
				)
			}
		}
		items(items = photos, key = { file -> file.uri.toString() }) { file ->
			val index = chosen.indexOf(file.uri)
			MarkedPhoto(
				uri = file.uri,
				name = file.name,
				video = file.video,
				marked = index >= 0,
				mark = if (index >= 0) (index + 1).toString() else "",
				onClick = { onToggle(file.uri) },
			)
		}
	}
}

@Composable
private fun AllowLine(onAllow: () -> Unit, modifier: Modifier = Modifier) {
	Text(
		text = stringResource(R.string.conversation_attach_allow),
		style = MeridianType.bodyDefault,
		color = palette.accentPrimary,
		modifier = modifier
			.fillMaxWidth()
			.clickable(onClick = onAllow)
			.padding(24.dp),
	)
}

@Composable
private fun CaptionBar(onSend: (String) -> Unit, modifier: Modifier = Modifier) {
	var text by remember { mutableStateOf("") }

	Row(
		modifier = modifier
			.fillMaxWidth()
			.background(palette.surface)
			.navigationBarsPadding()
			.padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(8.dp),
	) {
		BasicTextField(
			value = text,
			onValueChange = { text = it },
			singleLine = true,
			textStyle = MeridianType.bodyDefault.copy(color = palette.textPrimary),
			modifier = Modifier
				.weight(1f)
				.clip(RoundedCornerShape(22.dp))
				.background(palette.field)
				.padding(horizontal = 16.dp, vertical = 12.dp),
			decorationBox = { inner ->
				Box {
					if (text.isEmpty()) {
						Text(
							text = stringResource(R.string.conversation_message),
							style = MeridianType.bodyDefault,
							color = palette.textSecondary,
						)
					}
					inner()
				}
			},
		)
		Box(
			modifier = Modifier
				.size(44.dp)
				.clip(CircleShape)
				.background(palette.accentPrimary)
				.clickable { onSend(text.trim()) },
			contentAlignment = Alignment.Center,
		) {
			Image(
				painter = painterResource(R.drawable.ic_send),
				contentDescription = null,
				colorFilter = ColorFilter.tint(Color.White),
				modifier = Modifier.size(width = 16.dp, height = 14.dp),
			)
		}
	}
}

@Composable
private fun rememberAttachActions(
	onFile: (PickedFile) -> Unit,
	onChosen: (List<PickedFile>, String) -> Unit,
	onPhotos: (List<RecentFile>) -> Unit,
	onDocs: (List<RecentFile>) -> Unit,
): AttachActions {
	val context = LocalContext.current
	val scope = rememberCoroutineScope()
	val permissions = remember { mediaPermissions() }
	val ask = rememberLauncherForActivityResult(RequestMultiplePermissions()) { answer ->
		if (answer.values.any { granted -> granted }) {
			scope.launch { onPhotos(withContext(Dispatchers.IO) { context.recentFiles(images = true) }) }
			scope.launch { onDocs(withContext(Dispatchers.IO) { context.recentFiles(images = false) }) }
		}
	}
	val storage = rememberStorage(onFile)
	var cameraUri by remember { mutableStateOf<android.net.Uri?>(null) }
	val camera = rememberLauncherForActivityResult(TakePicture()) { saved ->
		val uri = cameraUri
		if (!saved || uri == null) return@rememberLauncherForActivityResult
		scope.launch {
			val picked = withContext(Dispatchers.IO) { context.readPickedFile(uri) } ?: return@launch
			onFile(picked.copy(name = "photo.jpg", type = "image/jpeg"))
		}
	}

	return AttachActions(
		ask = { ask.launch(permissions) },
		reload = {
			scope.launch { onPhotos(withContext(Dispatchers.IO) { context.recentFiles(images = true) }) }
			scope.launch { onDocs(withContext(Dispatchers.IO) { context.recentFiles(images = false) }) }
		},
		camera = {
			val uri = context.cameraUri()
			cameraUri = uri
			camera.launch(uri)
		},
		browse = storage.first,
		images = storage.second,
		open = { uri ->
			scope.launch {
				val picked = withContext(Dispatchers.IO) { context.readPickedFile(uri) } ?: return@launch
				onFile(picked.copy(document = true))
			}
		},
		send = { uris, caption ->
			scope.launch {
				val picked = withContext(Dispatchers.IO) { uris.mapNotNull { uri -> context.readPickedFile(uri) } }
				if (picked.isNotEmpty()) {
					onChosen(picked, caption)
				}
			}
		},
		allowed = { host ->
			permissions.any { permission ->
				host.checkSelfPermission(permission) == android.content.pm.PackageManager.PERMISSION_GRANTED
			}
		},
	)
}

private fun mediaPermissions(): Array<String> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
	val visual = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
		arrayOf(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
	} else {
		emptyArray()
	}
	arrayOf(
		Manifest.permission.READ_MEDIA_IMAGES,
		Manifest.permission.READ_MEDIA_VIDEO,
		Manifest.permission.READ_MEDIA_AUDIO,
	) + visual
} else {
	arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
}

private fun Context.cameraUri(): android.net.Uri {
	val file = File(File(cacheDir, "files").apply { mkdirs() }, "camera.jpg")
	file.delete()
	file.createNewFile()
	return FileProvider.getUriForFile(this, "$packageName.files", file)
}