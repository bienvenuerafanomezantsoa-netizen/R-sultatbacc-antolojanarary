package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.config.AppConfig
import com.example.data.datasource.CsvAnalysisReport
import com.example.data.datasource.CsvParser
import com.example.data.datasource.TestDataset2025
import com.example.data.model.Candidate
import com.example.data.model.SearchConsultationLog
import com.example.data.model.SearchResultState
import com.example.data.service.GoogleSheetsLogger
import com.example.data.service.ResultService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BaccViewModel : ViewModel() {
    private val resultService = ResultService()

    private val _candidateNumberInput = MutableStateFlow("")
    val candidateNumberInput: StateFlow<String> = _candidateNumberInput.asStateFlow()

    private val _fullNameInput = MutableStateFlow("")
    val fullNameInput: StateFlow<String> = _fullNameInput.asStateFlow()

    private val _searchState = MutableStateFlow<SearchResultState>(SearchResultState.Idle)
    val searchState: StateFlow<SearchResultState> = _searchState.asStateFlow()

    private val _showUnavailableDialog = MutableStateFlow(false)
    val showUnavailableDialog: StateFlow<Boolean> = _showUnavailableDialog.asStateFlow()

    private val _showAdminDrawer = MutableStateFlow(false)
    val showAdminDrawer: StateFlow<Boolean> = _showAdminDrawer.asStateFlow()

    private val _csvAnalysis = MutableStateFlow<CsvAnalysisReport?>(null)
    val csvAnalysis: StateFlow<CsvAnalysisReport?> = _csvAnalysis.asStateFlow()

    val isDeveloperTestMode: StateFlow<Boolean> = AppConfig.isDeveloperTestMode
    val resultsPublished: StateFlow<Boolean> = AppConfig.resultsPublished
    val resultsYear: StateFlow<Int> = AppConfig.resultsYear
    val googleAppsScriptUrl: StateFlow<String> = AppConfig.googleAppsScriptUrl
    val recentLogs: StateFlow<List<SearchConsultationLog>> = GoogleSheetsLogger.recentLogs

    init {
        // Run initial analysis on the embedded 2025 dataset for reporting
        val sampleCsv = buildString {
            appendLine("NUMERO,NOM_PRENOM,ETABLISSEMENT,SERIE,MOYENNE,DECISION,MENTION")
            TestDataset2025.allRawCandidates.forEach { c ->
                appendLine("${c.candidateNumber},\"${c.fullName}\",\"${c.school}\",\"${c.series}\",${c.average ?: ""},${c.decision},\"${c.mention}\"")
            }
        }
        _csvAnalysis.value = CsvParser.parseAndAnalyze(sampleCsv)
    }

    fun onCandidateNumberChange(value: String) {
        _candidateNumberInput.value = value
    }

    fun onFullNameChange(value: String) {
        _fullNameInput.value = value
    }

    fun searchResult() {
        val number = _candidateNumberInput.value.trim()
        val name = _fullNameInput.value.trim()

        if (number.isEmpty() && name.isEmpty()) {
            _searchState.value = SearchResultState.Error("Veuillez saisir votre numéro de candidat ou votre nom complet.")
            return
        }

        viewModelScope.launch {
            _searchState.value = SearchResultState.Loading
            val result = resultService.getStudentResult(
                candidateNumber = number,
                fullName = name
            )
            _searchState.value = result

            if (result is SearchResultState.ResultsUnavailable) {
                _showUnavailableDialog.value = true
            }
        }
    }

    fun resetSearch() {
        _candidateNumberInput.value = ""
        _fullNameInput.value = ""
        _searchState.value = SearchResultState.Idle
        _showUnavailableDialog.value = false
    }

    fun dismissUnavailableDialog() {
        _showUnavailableDialog.value = false
    }

    fun setDeveloperTestMode(enabled: Boolean) {
        AppConfig.setDeveloperTestMode(enabled)
        _searchState.value = SearchResultState.Idle
    }

    fun setResultsPublished(published: Boolean) {
        AppConfig.setResultsPublished(published)
        _searchState.value = SearchResultState.Idle
    }

    fun setResultsYear(year: Int) {
        AppConfig.setResultsYear(year)
    }

    fun setGoogleAppsScriptUrl(url: String) {
        AppConfig.setGoogleAppsScriptUrl(url)
    }

    fun toggleAdminDrawer(show: Boolean) {
        _showAdminDrawer.value = show
    }

    fun fillSampleCandidate(candidate: Candidate) {
        _candidateNumberInput.value = candidate.candidateNumber
        _fullNameInput.value = candidate.fullName
        _searchState.value = SearchResultState.Idle
    }

    fun analyzeAndLoadCustomCsv(rawText: String) {
        val report = CsvParser.parseAndAnalyze(rawText)
        _csvAnalysis.value = report
        if (report.targetSchoolCandidates.isNotEmpty()) {
            resultService.setCustomDataset(report.targetSchoolCandidates)
        }
    }
}
