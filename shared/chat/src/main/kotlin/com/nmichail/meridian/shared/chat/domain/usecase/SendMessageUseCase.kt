package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import javax.inject.Inject

class SendMessageUseCase @Inject constructor(
	private val repository: ChatRepository,
) {

	suspend operator fun invoke(
		chatId: String,
		text: String,
		replyAuthor: String,
		replyText: String,
		threadRoot: String,
		fileId: String,
		fileName: String,
		fileType: String,
		photoId: List<String>,
		forwardFrom: String,
		forwardPhotoId: String,
		pushPreview: String?,
	) {
		repository.sendMessage(
			chatId = chatId,
			text = text,
			replyAuthor = replyAuthor,
			replyText = replyText,
			threadRoot = threadRoot,
			fileId = fileId,
			fileName = fileName,
			fileType = fileType,
			photoId = photoId,
			forwardFrom = forwardFrom,
			forwardPhotoId = forwardPhotoId,
			pushPreview = pushPreview,
		)
	}
}