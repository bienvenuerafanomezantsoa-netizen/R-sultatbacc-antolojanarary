package com.example.data.service

import com.example.config.AppConfig
import com.example.data.datasource.TestDataset2025
import com.example.data.model.Candidate
import com.example.data.model.SearchResultState
import kotlinx.coroutines.delay
import java.text.Normalizer

class ResultService(
    private var customDataset: List<Candidate>? = null
) {
    fun setCustomDataset(candidates: List<Candidate>?) {
        this.customDataset = candidates
    }

    private fun normalizeString(input: String): String {
        val normalized = Normalizer.normalize(input.trim().lowercase(), Normalizer.Form.NFD)
        return normalized.replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
            .replace("\\s+".toRegex(), " ")
    }

    /**
     * Look up student result.
     * Respects RESULTS_PUBLISHED and developer test mode.
     */
    suspend fun getStudentResult(
        candidateNumber: String,
        fullName: String,
        isTestModeOverride: Boolean = false
    ): SearchResultState {
        // Simulate quick network/verification latency for smooth UI response
        delay(400)

        val cleanNumber = candidateNumber.trim()
        val cleanName = fullName.trim()

        val isTestMode = isTestModeOverride || AppConfig.isDeveloperTestMode.value
        val isPublished = AppConfig.resultsPublished.value

        // RULE: If results are not published and not in developer test mode, NEVER disclose results
        if (!isPublished && !isTestMode) {
            GoogleSheetsLogger.logConsultation(
                candidateNumber = cleanNumber,
                fullName = cleanName,
                isFound = false,
                mode = "PUBLIC_UNPUBLISHED"
            )
            return SearchResultState.ResultsUnavailable
        }

        // Active dataset to search in (isolated to Lycée Antolojanahary)
        val dataset = customDataset ?: TestDataset2025.lyceeAntolojanaharyCandidates

        val normalizedSearchName = normalizeString(cleanName)
        val normalizedSearchNumber = cleanNumber.uppercase()

        val matchedCandidate = dataset.firstOrNull { candidate ->
            val matchNumber = candidate.candidateNumber.trim().equals(normalizedSearchNumber, ignoreCase = true)
            val candidateNormName = normalizeString(candidate.fullName)
            
            // Allow matching if number matches, and if name was supplied, check substring/words match
            val matchName = if (normalizedSearchName.isEmpty()) {
                true
            } else {
                candidateNormName.contains(normalizedSearchName) ||
                normalizedSearchName.contains(candidateNormName) ||
                // Check if any major name token matches
                normalizedSearchName.split(" ").filter { it.length > 2 }.any { token ->
                    candidateNormName.contains(token)
                }
            }

            matchNumber && matchName
        }

        val isFound = matchedCandidate != null
        GoogleSheetsLogger.logConsultation(
            candidateNumber = cleanNumber,
            fullName = cleanName,
            isFound = isFound,
            mode = if (isTestMode) "TEST_MODE_2025" else "PUBLIC_PUBLISHED"
        )

        return if (matchedCandidate != null) {
            SearchResultState.Success(candidate = matchedCandidate, isTestMode = isTestMode)
        } else {
            SearchResultState.NotFound(
                candidateNumber = cleanNumber,
                fullName = cleanName,
                isTestMode = isTestMode
            )
        }
    }
}
