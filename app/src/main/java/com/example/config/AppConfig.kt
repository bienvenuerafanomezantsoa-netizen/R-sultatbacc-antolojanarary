package com.example.config

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object AppConfig {
    const val SCHOOL_NAME = "Lycée Antolojanahary"
    const val DEFAULT_RESULTS_YEAR = 2025
    const val DEFAULT_RESULTS_PUBLISHED = true
    const val DEFAULT_GOOGLE_APPS_SCRIPT_URL = "https://script.google.com/macros/s/AKfycbx_antolojanahary_bacc_logs/exec"
    const val DEVELOPER_NAME = "RAFANOMEZANTSOA Bienvenu Jean Ferdinand"
    const val DEVELOPER_ROLE = "Développeur Full-Stack & Ingénieur Logiciel"
    const val DEVELOPER_EMAIL = "bienvenue.rafanomezantsoa@student.passerellesnumeriques.org"

    // Mutable state for runtime simulation and testing
    private val _resultsPublished = MutableStateFlow(DEFAULT_RESULTS_PUBLISHED)
    val resultsPublished = _resultsPublished.asStateFlow()

    private val _resultsYear = MutableStateFlow(DEFAULT_RESULTS_YEAR)
    val resultsYear = _resultsYear.asStateFlow()

    private val _isDeveloperTestMode = MutableStateFlow(false)
    val isDeveloperTestMode = _isDeveloperTestMode.asStateFlow()

    private val _googleAppsScriptUrl = MutableStateFlow(DEFAULT_GOOGLE_APPS_SCRIPT_URL)
    val googleAppsScriptUrl = _googleAppsScriptUrl.asStateFlow()

    fun setResultsPublished(published: Boolean) {
        _resultsPublished.value = published
    }

    fun setResultsYear(year: Int) {
        _resultsYear.value = year
    }

    fun setDeveloperTestMode(enabled: Boolean) {
        _isDeveloperTestMode.value = enabled
    }

    fun setGoogleAppsScriptUrl(url: String) {
        _googleAppsScriptUrl.value = url
    }
}
