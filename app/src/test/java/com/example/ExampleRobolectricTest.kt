package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.config.AppConfig
import com.example.data.datasource.CsvParser
import com.example.data.datasource.TestDataset2025
import com.example.data.model.SearchResultState
import com.example.data.service.ResultService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("BACC Antolojanahary", appName)
    }

    @Test
    fun `when results unpublished and test mode off returns ResultsUnavailable`() = runBlocking {
        AppConfig.setResultsPublished(false)
        AppConfig.setDeveloperTestMode(false)

        val service = ResultService()
        val result = service.getStudentResult("250101", "ANDRIANARISON")

        assertTrue(result is SearchResultState.ResultsUnavailable)
    }

    @Test
    fun `when in test mode returns student if found in Lycee Antolojanahary dataset`() = runBlocking {
        AppConfig.setResultsPublished(false)
        AppConfig.setDeveloperTestMode(true)

        val service = ResultService()
        val result = service.getStudentResult("2145043", "RAFANOMEZANTSOA")

        assertTrue(result is SearchResultState.Success)
        val success = result as SearchResultState.Success
        assertEquals("RAFANOMEZANTSOA Bienvenu Jean Ferdinand", success.candidate.fullName)
        assertTrue(success.candidate.school.contains("AKAMASOA", ignoreCase = true) || success.candidate.school.contains("Antolojanahary", ignoreCase = true))
        assertEquals("ADMIS", success.candidate.decision)
    }

    @Test
    fun `school isolation verifies other establishments are excluded from target school lookup`() = runBlocking {
        val candidates = TestDataset2025.lyceeAntolojanaharyCandidates
        val hasExternal = candidates.any { 
            !it.school.contains("AKAMASOA", ignoreCase = true) && !it.school.contains("Antolojanahary", ignoreCase = true)
        }
        assertEquals(false, hasExternal)
    }

    @Test
    fun `csv parser correctly detects columns and isolates Antolojanahary candidates`() {
        val csvData = """
            NUMERO,NOM,ETABLISSEMENT,SERIE,MOYENNE,DECISION,MENTION
            26001,RAKOTO Jean,Lycée Antolojanahary,Série D,14.5,ADMIS,Bien
            26002,RANDRIA Paul,Lycée Nanisana,Série C,12.0,ADMIS,Assez Bien
        """.trimIndent()

        val report = CsvParser.parseAndAnalyze(csvData)
        assertEquals(2, report.totalRows)
        assertEquals(1, report.targetSchoolRowCount)
        assertTrue(report.isTargetSchoolFound)
        assertEquals("RAKOTO Jean", report.targetSchoolCandidates.first().fullName)
    }
}
