package com.example.data.service

import com.example.config.AppConfig
import com.example.data.model.SearchConsultationLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object GoogleSheetsLogger {
    private val _recentLogs = MutableStateFlow<List<SearchConsultationLog>>(emptyList())
    val recentLogs = _recentLogs.asStateFlow()

    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    /**
     * Logs consultation request to Google Apps Script / Google Sheets endpoint asynchronously.
     * Keeps local audit trail in memory.
     */
    fun logConsultation(candidateNumber: String, fullName: String, isFound: Boolean, mode: String) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val timestamp = dateFormat.format(Date())

        val entry = SearchConsultationLog(
            candidateNumber = candidateNumber.trim(),
            fullName = fullName.trim(),
            timestamp = timestamp,
            isFound = isFound,
            mode = mode
        )

        // Store in local audit stream
        _recentLogs.value = listOf(entry) + _recentLogs.value.take(49)

        // Dispatch to Google Apps Script Web App endpoint if configured
        coroutineScope.launch {
            try {
                val endpoint = AppConfig.googleAppsScriptUrl.value
                if (endpoint.isBlank() || endpoint.contains("placeholder")) {
                    return@launch
                }

                val url = URL(endpoint)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json; utf-8")
                connection.setRequestProperty("Accept", "application/json")
                connection.doOutput = true
                connection.connectTimeout = 5000
                connection.readTimeout = 5000

                val payload = JSONObject().apply {
                    put("candidateNumber", candidateNumber)
                    put("fullName", fullName)
                    put("timestamp", timestamp)
                    put("school", AppConfig.SCHOOL_NAME)
                    put("isFound", isFound)
                    put("mode", mode)
                    put("year", AppConfig.resultsYear.value)
                }

                OutputStreamWriter(connection.outputStream).use { writer ->
                    writer.write(payload.toString())
                    writer.flush()
                }

                val responseCode = connection.responseCode
                connection.disconnect()
            } catch (e: Exception) {
                // Non-blocking logging failure is captured gracefully
            }
        }
    }
}
