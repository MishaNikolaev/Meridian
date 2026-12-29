package com.nmichail.meridian.di

import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.features.calls.catalog.di.CallsComponentHolder
import com.nmichail.meridian.features.calls.catalog.di.callsFeatureDependencies
import com.nmichail.meridian.features.calls.catalog.presentation.CallsRouter
import com.nmichail.meridian.features.calls.personal.presentation.PersonalCallRouter
import com.nmichail.meridian.features.calls.conference.di.ConferenceComponentHolder
import com.nmichail.meridian.features.calls.personal.di.PersonalComponentHolder
import com.nmichail.meridian.features.calls.personal.di.personalFeatureDependencies
import com.nmichail.meridian.features.calls.conference.di.conferenceFeatureDependencies
import com.nmichail.meridian.features.calls.conference.presentation.ConferenceRouter
import com.nmichail.meridian.features.conversation.di.ConversationComponentHolder
import com.nmichail.meridian.features.conversation.di.conversationFeatureDependencies
import com.nmichail.meridian.features.conversation.presentation.ConversationRouter
import com.nmichail.meridian.features.chat.di.ChatComponentHolder
import com.nmichail.meridian.features.chat.di.chatFeatureDependencies
import com.nmichail.meridian.features.bots.di.BotsComponentHolder
import com.nmichail.meridian.features.bots.di.botsFeatureDependencies
import com.nmichail.meridian.features.bots.presentation.BotsRouter
import com.nmichail.meridian.features.bots.botcard.di.BotCardComponentHolder
import com.nmichail.meridian.features.bots.botcard.di.botCardFeatureDependencies
import com.nmichail.meridian.features.bots.botcard.presentation.BotCardRouter
import com.nmichail.meridian.features.chat.presentation.ChatRouter
import com.nmichail.meridian.features.contacts.di.ContactsComponentHolder
import com.nmichail.meridian.features.contacts.di.contactsFeatureDependencies
import com.nmichail.meridian.features.contacts.presentation.ContactsRouter
import com.nmichail.meridian.features.contacts.unregistered.di.UnregisteredAccountComponentHolder
import com.nmichail.meridian.features.contacts.unregistered.di.unregisteredAccountFeatureDependencies
import com.nmichail.meridian.features.contacts.unregistered.presentation.UnregisteredAccountRouter
import com.nmichail.meridian.features.groups.di.GroupComponentHolder
import com.nmichail.meridian.features.groups.info.di.GroupInfoComponentHolder
import com.nmichail.meridian.features.groups.info.di.groupInfoFeatureDependencies
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoRouter
import com.nmichail.meridian.features.groups.plan.di.PlanComponentHolder
import com.nmichail.meridian.features.groups.plan.di.planFeatureDependencies
import com.nmichail.meridian.features.groups.plan.presentation.PlanRouter
import com.nmichail.meridian.features.groups.di.groupFeatureDependencies
import com.nmichail.meridian.features.groups.presentation.GroupRouter
import com.nmichail.meridian.features.search.di.SearchComponentHolder
import com.nmichail.meridian.features.search.di.searchFeatureDependencies
import com.nmichail.meridian.features.search.presentation.SearchRouter
import com.nmichail.meridian.features.notifications.di.NotificationsComponentHolder
import com.nmichail.meridian.features.notifications.di.notificationsFeatureDependencies
import com.nmichail.meridian.features.notifications.presentation.NotificationsRouter
import com.nmichail.meridian.features.registration.di.RegistrationComponentHolder
import com.nmichail.meridian.features.registration.di.registrationFeatureDependencies
import com.nmichail.meridian.features.registration.presentation.RegistrationRouter
import com.nmichail.meridian.features.authorization.signin.di.SignInComponentHolder
import com.nmichail.meridian.features.authorization.signin.di.signInFeatureDependencies
import com.nmichail.meridian.features.authorization.signin.presentation.SignInRouter
import com.nmichail.meridian.features.authorization.splash.di.SplashComponentHolder
import com.nmichail.meridian.features.authorization.splash.di.splashFeatureDependencies
import com.nmichail.meridian.features.authorization.splash.presentation.SplashRouter
import com.nmichail.meridian.features.authorization.workspace.di.WorkspaceComponentHolder
import com.nmichail.meridian.features.authorization.workspace.di.workspaceFeatureDependencies
import com.nmichail.meridian.features.authorization.workspace.presentation.WorkspaceRouter
import com.nmichail.meridian.features.person.di.PersonComponentHolder
import com.nmichail.meridian.features.person.di.personFeatureDependencies
import com.nmichail.meridian.features.person.presentation.PersonRouter
import com.nmichail.meridian.features.dev.networkselection.di.NetworkSelectionComponentHolder
import com.nmichail.meridian.features.dev.networkselection.di.networkSelectionFeatureDependencies
import com.nmichail.meridian.features.dev.networkselection.presentation.NetworkSelectionRouter
import com.nmichail.meridian.features.profile.about.di.AboutComponentHolder
import com.nmichail.meridian.features.profile.busy.di.BusyComponentHolder
import com.nmichail.meridian.features.profile.busy.di.busyFeatureDependencies
import com.nmichail.meridian.features.profile.busy.presentation.BusyRouter
import com.nmichail.meridian.features.profile.about.di.aboutFeatureDependencies
import com.nmichail.meridian.features.profile.about.presentation.AboutRouter
import com.nmichail.meridian.features.profile.di.ProfileComponentHolder
import com.nmichail.meridian.features.profile.di.profileFeatureDependencies
import com.nmichail.meridian.features.mainhost.presentation.MainHostRouter
import com.nmichail.meridian.features.profile.presentation.ProfileRouter
import com.nmichail.meridian.navigation.router.host.MainHostRouterHolder
import com.nmichail.meridian.shared.chat.di.ChatRealtimeHolder
import com.nmichail.meridian.shared.push.di.PushApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeatureComponents @Inject constructor(
	private val chatRouter: ChatRouter,
	private val contactsRouter: ContactsRouter,
	private val unregisteredAccountRouter: UnregisteredAccountRouter,
	private val groupRouter: GroupRouter,
	private val groupInfoRouter: GroupInfoRouter,
	private val planRouter: PlanRouter,
	private val searchRouter: SearchRouter,
	private val notificationsRouter: NotificationsRouter,
	private val conversationRouter: ConversationRouter,
	private val registrationRouter: RegistrationRouter,
	private val signInRouter: SignInRouter,
	private val splashRouter: SplashRouter,
	private val workspaceRouter: WorkspaceRouter,
	private val profileRouter: ProfileRouter,
	private val aboutRouter: AboutRouter,
	private val busyRouter: BusyRouter,
	private val networkSelectionRouter: NetworkSelectionRouter,
	private val personRouter: PersonRouter,
	private val botsRouter: BotsRouter,
	private val botCardRouter: BotCardRouter,
	private val mainHostRouter: MainHostRouter,
	private val callsRouter: CallsRouter,
	private val personalCallRouter: PersonalCallRouter,
	private val conferenceRouter: ConferenceRouter,
) {

	private lateinit var core: CoreApi
	private lateinit var push: PushApi

	fun install(core: CoreApi, push: PushApi) {
		this.core = core
		this.push = push
		ChatSessionHolder.install(core)
		RegistrationComponentHolder.dependencyProvider = { registrationFeatureDependencies(core, registrationRouter) }
		WorkspaceComponentHolder.dependencyProvider = { workspaceFeatureDependencies(core, workspaceRouter) }
		SignInComponentHolder.dependencyProvider = { signInFeatureDependencies(core, signInRouter) }
		SplashComponentHolder.dependencyProvider = { splashFeatureDependencies(core, splashRouter) }
		ProfileComponentHolder.dependencyProvider = { profileFeatureDependencies(core, push, profileRouter) }
		AboutComponentHolder.dependencyProvider = { aboutFeatureDependencies(core, aboutRouter) }
		BusyComponentHolder.dependencyProvider = { busyFeatureDependencies(core, busyRouter) }
		NetworkSelectionComponentHolder.dependencyProvider = {
			networkSelectionFeatureDependencies(core, networkSelectionRouter)
		}
		MainHostRouterHolder.init(mainHostRouter)
	}

	fun openSession() {
		CallsComponentHolder.dependencyProvider = {
			val session = checkNotNull(ChatSessionHolder.current())
			callsFeatureDependencies(core, session, session, callsRouter)
		}
		PersonalComponentHolder.dependencyProvider = {
			val session = checkNotNull(ChatSessionHolder.current())
			personalFeatureDependencies(
				core,
				ChatRealtimeHolder.get(core),
				session,
				session,
				session,
				personalCallRouter,
			)
		}
		ConferenceComponentHolder.dependencyProvider = {
			val session = checkNotNull(ChatSessionHolder.current())
			conferenceFeatureDependencies(core, session, conferenceRouter)
		}
		ChatSessionHolder.open()
		ChatRealtimeHolder.get(core).chatRealtime().ensureStarted()
		openChat()
	}

	private fun openChat() {
		val session = checkNotNull(ChatSessionHolder.current())
		val realtime = ChatRealtimeHolder.get(core)
		ChatComponentHolder.dependencyProvider = {
			chatFeatureDependencies(core, realtime, session, push, chatRouter)
		}
		NotificationsComponentHolder.dependencyProvider = {
			notificationsFeatureDependencies(core, push, session, notificationsRouter)
		}
		ConversationComponentHolder.dependencyProvider = {
			conversationFeatureDependencies(core, realtime, session, conversationRouter)
		}
		GroupComponentHolder.dependencyProvider = {
			groupFeatureDependencies(core, session, session, groupRouter)
		}
		GroupInfoComponentHolder.dependencyProvider = {
			groupInfoFeatureDependencies(core, session, session, push, groupInfoRouter)
		}
		PlanComponentHolder.dependencyProvider = {
			planFeatureDependencies(core, session, planRouter)
		}
		PersonComponentHolder.dependencyProvider = {
			personFeatureDependencies(core, session, personRouter)
		}
		BotsComponentHolder.dependencyProvider = {
			botsFeatureDependencies(core, botsRouter)
		}
		BotCardComponentHolder.dependencyProvider = {
			botCardFeatureDependencies(core, botCardRouter)
		}
		ContactsComponentHolder.dependencyProvider = {
			contactsFeatureDependencies(core, session, contactsRouter)
		}
		SearchComponentHolder.dependencyProvider = { searchFeatureDependencies(core, session, searchRouter) }
		UnregisteredAccountComponentHolder.dependencyProvider = {
			unregisteredAccountFeatureDependencies(core, unregisteredAccountRouter)
		}
	}

	fun closeSession() {
		ChatRealtimeHolder.disconnect()
		ChatComponentHolder.clear()
		ConversationComponentHolder.clear()
		GroupComponentHolder.clear()
		GroupInfoComponentHolder.clear()
		PlanComponentHolder.clear()
		PersonComponentHolder.clear()
		BotsComponentHolder.clear()
		BotCardComponentHolder.clear()
		ContactsComponentHolder.clear()
		SearchComponentHolder.clear()
		NotificationsComponentHolder.clear()
		UnregisteredAccountComponentHolder.clear()
		CallsComponentHolder.clear()
		PersonalComponentHolder.clear()
		ConferenceComponentHolder.clear()
		ChatSessionHolder.reset()
	}
}