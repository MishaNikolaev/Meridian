package com.nmichail.meridian.features.groups.info.di

import com.nmichail.meridian.core.di.PerFeature
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.core.presentation.di.ViewModelModule
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoRouter
import com.nmichail.meridian.shared.chat.di.ChatSessionApi
import com.nmichail.meridian.shared.group.di.GroupSessionApi
import com.nmichail.meridian.shared.push.di.PushApi
import dagger.BindsInstance
import dagger.Component

@PerFeature
@Component(
	dependencies = [CoreApi::class, ChatSessionApi::class, GroupSessionApi::class, PushApi::class],
	modules = [GroupInfoFeatureModule::class, ViewModelModule::class],
)
internal interface GroupInfoComponent : GroupInfoFeatureApi {

	@Component.Factory
	interface Factory {

		fun create(
			core: CoreApi,
			session: ChatSessionApi,
			groups: GroupSessionApi,
			push: PushApi,
			@BindsInstance router: GroupInfoRouter,
		): GroupInfoComponent
	}
}