package com.nmichail.meridian.tool.application

@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION)
annotation class TestCase(
	val id: String,
	val title: String,
)