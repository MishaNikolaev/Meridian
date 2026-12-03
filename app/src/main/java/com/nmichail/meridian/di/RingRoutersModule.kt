package com.nmichail.meridian.di

import com.nmichail.meridian.features.calls.ring.RingRouter
import com.nmichail.meridian.navigation.router.ring.RingRouterImpl
import com.nmichail.meridian.shared.calls.domain.usecase.UpdateCallUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatUseCase
import dagger.Binds
import dagger.Module
import dagger.Provides

@Module
abstract class RingRoutersModule {

	companion object {

		@Provides
		@JvmStatic
		fun provideReadChatUseCase(): ReadChatUseCase =
			ReadChatUseCase(session().chatRepository())

		@Provides
		@JvmStatic
		fun provideUpdateCallUseCase(): UpdateCallUseCase =
			UpdateCallUseCase(session().phoneRepository())

		private fun session() = ChatSessionHolder.current() ?: throw CallSessionClosedException()
	}

	@Binds
	abstract fun bindRingRouter(impl: RingRouterImpl): RingRouter
}

class CallSessionClosedException : IllegalStateException()
