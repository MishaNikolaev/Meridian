package com.nmichail.meridian.core.network.okhttp

import javax.inject.Inject
import javax.inject.Singleton
import okhttp3.Interceptor
import okhttp3.OkHttpClient

@Singleton
class NetworkTransport @Inject constructor() {
	@Suppress("UnusedParameter", "FunctionOnlyReturningConstant")
	internal fun createFakeClient(interceptors: List<Interceptor>): OkHttpClient? = null
}
