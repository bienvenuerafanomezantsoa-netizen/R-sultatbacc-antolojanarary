package com.example.data.model

data class Candidate(
    val candidateNumber: String,
    val fullName: String,
    val school: String,
    val series: String,
    val average: Double? = null,
    val decision: String,
    val mention: String = "",
    val year: Int = 2025,
    val centerExam: String = "Centre d'Examen Antolojanahary",
    val subjects: Map<String, Double> = emptyMap()
)

data class SearchConsultationLog(
    val candidateNumber: String,
    val fullName: String,
    val timestamp: String,
    val isFound: Boolean,
    val mode: String // "PUBLIC" or "TEST_MODE"
)

sealed class SearchResultState {
    object Idle : SearchResultState()
    object Loading : SearchResultState()
    object ResultsUnavailable : SearchResultState()
    data class Success(val candidate: Candidate, val isTestMode: Boolean) : SearchResultState()
    data class NotFound(val candidateNumber: String, val fullName: String, val isTestMode: Boolean) : SearchResultState()
    data class Error(val message: String) : SearchResultState()
}
