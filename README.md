<img width="1049" height="512" alt="telegram-cloud-document-2-5226979541443979799" src="https://github.com/user-attachments/assets/eb55f819-dd52-4bd5-93d6-5bb1882b234b" />

# Meridian

Чаты, обсуждения, звонки, конференции и планы спринтов. 

Чаты делятся на корпоративные и внешние. Внутри есть личные диалоги, каналы, группы и боты. 

## Стек
Kotlin, Jetpack Compose, MVI, Cicerone, Dagger2, Coroutines.

## Обработка ошибок на presentation

Используется паттерн MVI (возможно, в дальнейшем будет переход на MVIKotlin).

Ошибки обрабатываются на этом слое. `launchTry` запускает корутину и отдаёт обычное исключение в `catch`. `CancellationException` пробрасывается дальше, чтобы отмена scope не стала ошибкой экрана.

```kotlin
protected fun launchTry(tryBlock: suspend CoroutineScope.() -> Unit): LaunchBuilder =
    LaunchBuilder(tryBlock, viewModelScope)

infix fun catch(catchBlock: (Exception) -> Unit): Job =
    scope.launch {
        try {
            tryBlock()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            catchBlock(exception)
        }
    }
```

Пойманное исключение уходит в `handleFailure`. `ErrorDelegate` пишет его в лог и сам закрывает сессию. Если делегат вернул `Handled`, экран ничего не показывает. Иначе состояние становится ошибкой с текстом для пользователя.

```kotlin
launchTry {
    val code = createChatInviteUseCase(chatId)

    setEvent(someEvent)
} catch ::handleFailure

private fun handleFailure(error: Exception) {
    if (errorDelegate.processNonBlockingError(error) is NonBlockingErrorProcessResult.Handled) {
        return
    }
    setState(PersonalCallState.Error(message = error.userMessage()))
}
```

## Cicerone

Навигация спрятана за интерфейсом роутера фичи, роутеры фич легко тестить.

```kotlin
interface SignInRouter {
    fun navigateToHome()
    fun navigateToRegistration()
    fun navigateToWorkspace()
    fun navigateBack()
}

// Имплиментация роутера в app модуле
class SignInRouterImpl @Inject constructor(
    private val router: GlobalRouter,
) : SignInRouter {

    override fun navigateToRegistration() {
        router.navigateTo(getRegistrationScreen())
    }
}
```

Схема команд из [статьи про Cicerone](https://habr.com/ru/companies/mobileup/articles/314838/).


```kotlin
@Provides
@Singleton
@FullScreen
fun provideFullScreenCicerone(): Cicerone<Router> = Cicerone.create()
```

## Dagger2

Помимо стандартного Dagger2 реализован Component Holder с ленивой инициализацией. 
```kotlin
@PerFeature
@Component(
    dependencies = [CoreApi::class, ChatSessionApi::class, PhoneSessionApi::class, SignalSessionApi::class],
    modules = [CallsFeatureModule::class, ViewModelModule::class],
)
internal interface CallsComponent : CallsFeatureApi
```

Наружу фича отдаёт `FeatureApi`: только геттеры, без Dagger. Внутрь она просит `FeatureDependencies`. 

```kotlin
interface CallsFeatureDependencies : FeatureDependencies {

    fun core(): CoreApi

    fun session(): ChatSessionApi

    fun phone(): PhoneSessionApi

    fun signal(): SignalSessionApi
}
```

Склеиваются модули в app.

```kotlin
override fun onCreate() {
    component = DaggerAppComponent.factory().create(this)
    component.inject(this)
    featureComponents.install(component)
}

fun install(core: CoreApi) {
    this.core = core
    SignInComponentHolder.dependencyProvider = { signInFeatureDependencies(core, signInRouter) }
}

fun openSession() {
    ChatComponentHolder.dependencyProvider = {
        chatFeatureDependencies(
            core,
            ChatRealtimeHolder.get(core),
            checkNotNull(ChatSessionHolder.current()),
            chatRouter,
        )
    }
}
```
