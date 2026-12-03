package com.nmichail.meridian.di

import android.app.Activity
import com.nmichail.meridian.MainActivity
import com.nmichail.meridian.features.calls.ring.presentation.RingViewModel
import dagger.BindsInstance
import dagger.Subcomponent

@ActivityScope
@Subcomponent
interface ActivityComponent {

	fun inject(activity: MainActivity)

	fun ringViewModel(): RingViewModel

	@Subcomponent.Factory
	interface Factory {

		fun create(@BindsInstance activity: Activity): ActivityComponent
	}
}