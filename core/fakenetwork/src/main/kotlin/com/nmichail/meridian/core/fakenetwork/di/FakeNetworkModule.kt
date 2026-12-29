package com.nmichail.meridian.core.fakenetwork.di

import android.content.Context
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.core.fakenetwork.FakeServerInterceptor
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
object FakeNetworkModule {

	@Provides
	@Singleton
	@JvmStatic
	fun provideFakeServerInterceptor(
		@ApplicationContext context: Context,
	): FakeServerInterceptor = FakeServerInterceptor(context)
}