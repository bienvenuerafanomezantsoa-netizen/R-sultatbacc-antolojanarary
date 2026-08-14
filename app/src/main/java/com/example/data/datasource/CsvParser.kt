package com.example.data.datasource

import com.example.data.model.Candidate

data class CsvAnalysisReport(
    val fileType: String,
    val totalRows: Int,
    val totalColumns: Int,
    val detectedColumns: List<String>,
    val uniqueSchools: List<String>,
    val targetSchoolRowCount: Int,
    val targetSchoolCandidates: List<Candidate>,
    val isTargetSchoolFound: Boolean,
    val seriesDistribution: Map<String, Int>,
    val decisionsDistribution: Map<String, Int>
)

object CsvParser {
    /**
     * Parses CSV or TSV data, detects column headers dynamically,
     * normalizes records, and isolates Lycée Antolojanahary candidates.
     */
    fun parseAndAnalyze(rawContent: String, targetSchoolKeyword: String = "Antolojanahary"): CsvAnalysisReport {
        val lines = rawContent.lines().filter { it.trim().isNotEmpty() }
        if (lines.isEmpty()) {
            return CsvAnalysisReport(
                fileType = "Vide / Inconnu",
                totalRows = 0,
                totalColumns = 0,
                detectedColumns = emptyList(),
                uniqueSchools = emptyList(),
                targetSchoolRowCount = 0,
                targetSchoolCandidates = emptyList(),
                isTargetSchoolFound = false,
                seriesDistribution = emptyMap(),
                decisionsDistribution = emptyMap()
            )
        }

        // Determine separator: comma, semicolon, tab
        val headerLine = lines.first()
        val delimiter = when {
            headerLine.contains("\t") -> "\t"
            headerLine.contains(";") -> ";"
            else -> ","
        }

        val rawHeaders = headerLine.split(delimiter).map { it.trim().removeSurrounding("\"") }
        val headerMap = mutableMapOf<String, Int>()
        rawHeaders.forEachIndexed { index, header ->
            headerMap[header.uppercase()] = index
        }

        fun findColumnIndex(vararg potentialNames: String): Int {
            for (name in potentialNames) {
                val upper = name.uppercase()
                for ((k, v) in headerMap) {
                    if (k.contains(upper)) return v
                }
            }
            return -1
        }

        val colNum = findColumnIndex("NUMERO", "NUM", "CANDIDAT", "MATRICULE", "CODE")
        val colNom = findColumnIndex("NOM", "FULLNAME", "PRENOM", "ELEVE", "CANDIDAT_NOM")
        val colPrenom = findColumnIndex("PRENOM", "PRENOMS")
        val colEcole = findColumnIndex("ETABLISSEMENT", "ECOLE", "LYCEE", "SCHOOL", "CENTRE")
        val colSerie = findColumnIndex("SERIE", "FILIERE", "SECTION")
        val colMoyenne = findColumnIndex("MOYENNE", "MOY", "TOTAL", "NOTE", "AVERAGE")
        val colDecision = findColumnIndex("DECISION", "RESULTAT", "STATUT", "ADMIS")
        val colMention = findColumnIndex("MENTION", "OBSERVATION")

        val parsedCandidates = mutableListOf<Candidate>()
        val uniqueSchools = mutableSetOf<String>()

        for (i in 1 until lines.size) {
            val line = lines[i].trim()
            if (line.isEmpty()) continue
            val tokens = line.split(delimiter).map { it.trim().removeSurrounding("\"") }
            if (tokens.size < 2) continue

            fun getToken(idx: Int, fallback: String = ""): String {
                return if (idx in tokens.indices) tokens[idx] else fallback
            }

            val num = if (colNum != -1) getToken(colNum) else tokens.getOrNull(0) ?: "CAND-$i"
            val nom = if (colNom != -1) getToken(colNom) else tokens.getOrNull(1) ?: "Candidat $i"
            val prenom = if (colPrenom != -1 && colPrenom != colNom) " " + getToken(colPrenom) else ""
            val fullCandidateName = (nom + prenom).trim()

            val ecole = if (colEcole != -1) getToken(colEcole, "Lycée Antolojanahary") else "Lycée Antolojanahary"
            val serie = if (colSerie != -1) getToken(colSerie, "Série Générale") else "Série Générale"
            val moyStr = if (colMoyenne != -1) getToken(colMoyenne).replace(",", ".") else ""
            val moyenne = moyStr.toDoubleOrNull()
            val decision = if (colDecision != -1) getToken(colDecision, "ADMIS") else if ((moyenne ?: 10.0) >= 10.0) "ADMIS" else "AJOURNÉ"
            val mention = if (colMention != -1) getToken(colMention, "") else when {
                (moyenne ?: 0.0) >= 16.0 -> "Très Bien"
                (moyenne ?: 0.0) >= 14.0 -> "Bien"
                (moyenne ?: 0.0) >= 12.0 -> "Assez Bien"
                (moyenne ?: 0.0) >= 10.0 -> "Passable"
                else -> ""
            }

            uniqueSchools.add(ecole)

            parsedCandidates.add(
                Candidate(
                    candidateNumber = num,
                    fullName = fullCandidateName,
                    school = ecole,
                    series = serie,
                    average = moyenne,
                    decision = decision.uppercase(),
                    mention = mention,
                    year = 2025
                )
            )
        }

        val targetCandidates = parsedCandidates.filter { candidate ->
            candidate.school.contains(targetSchoolKeyword, ignoreCase = true)
        }

        val seriesDist = targetCandidates.groupingBy { it.series }.eachCount()
        val decisionDist = targetCandidates.groupingBy { it.decision }.eachCount()

        return CsvAnalysisReport(
            fileType = if (delimiter == "\t") "TSV / Tab-Separated" else "CSV (Délimiteur: '$delimiter')",
            totalRows = parsedCandidates.size,
            totalColumns = rawHeaders.size,
            detectedColumns = rawHeaders,
            uniqueSchools = uniqueSchools.toList(),
            targetSchoolRowCount = targetCandidates.size,
            targetSchoolCandidates = if (targetCandidates.isNotEmpty()) targetCandidates else parsedCandidates,
            isTargetSchoolFound = targetCandidates.isNotEmpty(),
            seriesDistribution = seriesDist,
            decisionsDistribution = decisionDist
        )
    }
}
