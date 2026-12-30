package com.nmichail.meridian.core.network.okhttp

import com.nmichail.meridian.core.fakenetwork.FakeServerInterceptor
import com.nmichail.meridian.core.fakenetwork.providers.fakeProvideOkHttpClient
import com.nmichail.meridian.core.network.config.NetworkConfig
import dagger.Lazy
import javax.inject.Inject
import javax.inject.Singleton
import okhttp3.Interceptor
import okhttp3.OkHttpClient

@Singleton
class NetworkTransport @Inject constructor(
	private val config: NetworkConfig,
	private val fakeServer: Lazy<FakeServerInterceptor>,
) {

	internal fun createFakeClient(interceptors: List<Interceptor>): OkHttpClient? =
		if (config.fakeNetwork) {
			fakeProvideOkHttpClient(interceptors + fakeServer.get())
		} else {
			null
		}
}
