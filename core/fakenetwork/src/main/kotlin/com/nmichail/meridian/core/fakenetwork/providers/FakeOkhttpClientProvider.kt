package com.nmichail.meridian.core.fakenetwork.providers

import okhttp3.Interceptor
import okhttp3.OkHttpClient

fun fakeProvideOkHttpClient(interceptors: List<Interceptor>): OkHttpClient =
	OkHttpClient.Builder()
		.apply {
			interceptors.forEach(::addInterceptor)
		}
		.build()