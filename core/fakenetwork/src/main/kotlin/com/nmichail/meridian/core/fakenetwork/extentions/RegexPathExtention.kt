@file:Suppress("Filename")

package com.nmichail.meridian.core.fakenetwork.extentions

internal class RegexPath(val path: Regex) {

	constructor(path: String) : this(path.toRegex())

	fun matches(value: String): Boolean = path.matches(value)
}

internal fun String.toRegexPath() = RegexPath(this)