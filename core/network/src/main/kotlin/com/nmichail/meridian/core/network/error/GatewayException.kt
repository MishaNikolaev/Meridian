package com.nmichail.meridian.core.network.error

import com.nmichail.meridian.core.network.R
import java.util.concurrent.CancellationException

open class GatewayException(
	val code: GatewayCode,
	message: String = code.name,
	val httpStatus: Int? = null,
) : Exception(message)

fun Throwable.userMessage(): Int {
	if (this is CancellationException) {
		throw this
	}
	val state = (this as? Exception)?.let(ErrorStateConverter()::convert)
	return state.messageIdOrNull() ?: R.string.error_unknown
}

fun GatewayException.displayMessage(): Int =
	if (httpStatus != null && httpStatus >= StatusCodes.INTERNAL_SERVER_ERROR.statusCode) {
		R.string.error_server
	} else {
		code.message
	}