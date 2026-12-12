package com.nmichail.meridian.features.search.domain.repository

interface SearchRepository {

	fun readSearchQueries(): List<String>

	fun saveSearchQueries(queries: List<String>)
}