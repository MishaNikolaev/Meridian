package com.nmichail.meridian.shared.group.data.api

import com.nmichail.meridian.shared.group.data.dto.GroupDetailsDto
import com.nmichail.meridian.shared.group.data.dto.GroupInviteDto
import com.nmichail.meridian.shared.group.data.dto.GroupMemberDto
import com.nmichail.meridian.shared.group.data.dto.GroupPatchDto
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.DELETE
import de.jensklingenberg.ktorfit.http.PATCH
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Path

interface GroupApi {
	@PATCH("api/gateway/chats/{chatId}")
	suspend fun patchChat(@Path("chatId") chatId: String, @Body body: GroupPatchDto): GroupDetailsDto

	@POST("api/gateway/chats/{chatId}/members")
	suspend fun addMember(@Path("chatId") chatId: String, @Body body: GroupMemberDto)

	@POST("api/gateway/chats/{chatId}/invites")
	suspend fun invite(@Path("chatId") chatId: String): GroupInviteDto

	@POST("api/gateway/chat-invites/{code}/accept")
	suspend fun accept(@Path("code") code: String): GroupDetailsDto

	@POST("api/gateway/chats/{chatId}/leave")
	suspend fun leave(@Path("chatId") chatId: String)

	@DELETE("api/gateway/chats/{chatId}/members/{userId}")
	suspend fun removeMember(@Path("chatId") chatId: String, @Path("userId") userId: String)

	@POST("api/gateway/chats/{chatId}/transfer")
	suspend fun transfer(@Path("chatId") chatId: String, @Body body: GroupMemberDto)

	@POST("api/gateway/chats/{chatId}/admins")
	suspend fun promote(@Path("chatId") chatId: String, @Body body: GroupMemberDto)
}
