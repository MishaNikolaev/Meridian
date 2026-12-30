package com.nmichail.meridian.testutils

import java.lang.reflect.Constructor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.extension.AfterEachCallback
import org.junit.jupiter.api.extension.BeforeEachCallback
import org.junit.jupiter.api.extension.ExtensionContext
import org.junit.jupiter.api.extension.InvocationInterceptor
import org.junit.jupiter.api.extension.ReflectiveInvocationContext

@OptIn(ExperimentalCoroutinesApi::class)
class TestCoroutineExtension : BeforeEachCallback, AfterEachCallback, InvocationInterceptor {

	private var dispatcher: TestDispatcher = UnconfinedTestDispatcher()

	override fun <T : Any> interceptTestClassConstructor(
		invocation: InvocationInterceptor.Invocation<T>,
		invocationContext: ReflectiveInvocationContext<Constructor<T>>,
		extensionContext: ExtensionContext,
	): T {
		dispatcher = UnconfinedTestDispatcher()
		Dispatchers.setMain(dispatcher)

		return invocation.proceed()
	}

	override fun beforeEach(context: ExtensionContext?) {
		Dispatchers.setMain(dispatcher)
	}

	override fun afterEach(context: ExtensionContext?) {
		Dispatchers.resetMain()
	}
}
