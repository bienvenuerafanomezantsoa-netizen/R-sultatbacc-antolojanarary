package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Dataset
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.AppConfig
import com.example.data.datasource.CsvAnalysisReport
import com.example.data.datasource.TestDataset2025
import com.example.data.model.Candidate
import com.example.data.model.SearchConsultationLog
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AlertContainer
import com.example.ui.theme.AlertText
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedContainer
import com.example.ui.theme.OnPrimaryVioletContainer
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.PrimaryVioletContainer
import com.example.ui.theme.PrimaryVioletDark
import com.example.ui.theme.SecondarySlate
import com.example.ui.theme.SecondarySlateContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceSection
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningOrange
import com.example.ui.theme.WarningOrangeContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAndDatasetDrawer(
    isTestMode: Boolean,
    isPublished: Boolean,
    resultsYear: Int,
    googleAppsScriptUrl: String,
    recentLogs: List<SearchConsultationLog>,
    csvReport: CsvAnalysisReport?,
    onTestModeToggle: (Boolean) -> Unit,
    onPublishedToggle: (Boolean) -> Unit,
    onYearChange: (Int) -> Unit,
    onUrlChange: (String) -> Unit,
    onCandidateSelect: (Candidate) -> Unit,
    onLoadCsv: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("Configuration", "Jeu de test 2025", "Analyseur CSV", "Logs & API")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = modifier.testTag("admin_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PrimaryVioletContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = PrimaryViolet,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Centre de Contrôle & Test",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Gestion BACC & Architecture Système",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_admin_sheet_button")
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Navigation Tabs
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = SurfaceSection,
                contentColor = PrimaryViolet
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (selectedTab) {
                0 -> ConfigTab(
                    isTestMode = isTestMode,
                    isPublished = isPublished,
                    resultsYear = resultsYear,
                    onTestModeToggle = onTestModeToggle,
                    onPublishedToggle = onPublishedToggle,
                    onYearChange = onYearChange
                )
                1 -> TestDatasetTab(
                    onCandidateSelect = { candidate ->
                        onCandidateSelect(candidate)
                        onDismiss()
                    }
                )
                2 -> CsvAnalyzerTab(
                    csvReport = csvReport,
                    onLoadCsv = onLoadCsv
                )
                3 -> LogsAndApiTab(
                    googleAppsScriptUrl = googleAppsScriptUrl,
                    recentLogs = recentLogs,
                    onUrlChange = onUrlChange
                )
            }
        }
    }
}

@Composable
private fun ConfigTab(
    isTestMode: Boolean,
    isPublished: Boolean,
    resultsYear: Int,
    onTestModeToggle: (Boolean) -> Unit,
    onPublishedToggle: (Boolean) -> Unit,
    onYearChange: (Int) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceSection,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Statut de Publication (RESULTS_PUBLISHED)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Par défaut désactivé (false). Empêche toute publication prématurée de résultats officiels.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isPublished) "Résultats PUBLIÉS (Actif)" else "Résultats NON DISPONIBLES",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isPublished) SuccessGreen else ErrorRed
                            )
                        )

                        Switch(
                            checked = isPublished,
                            onCheckedChange = onPublishedToggle,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SuccessGreen
                            ),
                            modifier = Modifier.testTag("toggle_published_switch")
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceSection,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Mode Développeur / Test (BACC 2025)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Permet de vérifier le fonctionnement de la recherche sur le dataset 2025 avec le bandeau d'avertissement.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isTestMode) "Mode Test 2025 ACTIF" else "Mode Test Inactif",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isTestMode) PrimaryViolet else TextPrimary
                            )
                        )

                        Switch(
                            checked = isTestMode,
                            onCheckedChange = onTestModeToggle,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrimaryViolet
                            ),
                            modifier = Modifier.testTag("toggle_test_mode_switch")
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceSection,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Année Active (RESULTS_YEAR)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Permet de basculer facilement entre la session test 2025 et les sessions futures 2026/2027.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(2025, 2026, 2027).forEach { yr ->
                            FilterChip(
                                selected = resultsYear == yr,
                                onClick = { onYearChange(yr) },
                                label = { Text("Session $yr") },
                                leadingIcon = if (resultsYear == yr) {
                                    { Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryViolet,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TestDatasetTab(
    onCandidateSelect: (Candidate) -> Unit
) {
    val candidates = TestDataset2025.allRawCandidates
    val lyceeCount = candidates.count { it.school.contains("Antolojanahary", ignoreCase = true) }
    val externalCount = candidates.size - lyceeCount

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PrimaryVioletContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Vérification Isolation Établissement",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = OnPrimaryVioletContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "• Candidats Lycée Antolojanahary : $lyceeCount\n• Établissements externes filtrés : $externalCount (Lycée Nanisana, Lycée Mixte)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
        }

        item {
            Text(
                text = "Touchez un candidat pour pré-remplir le formulaire de test :",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary
            )
        }

        items(candidates) { candidate ->
            val isTargetSchool = candidate.school.contains("Antolojanahary", ignoreCase = true)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isTargetSchool) SurfaceCard else SurfaceSubtle,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                shadowElevation = if (isTargetSchool) 1.dp else 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onCandidateSelect(candidate) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = candidate.candidateNumber,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryViolet
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            if (!isTargetSchool) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = AlertContainer
                                ) {
                                    Text(
                                        text = "Autre Lycée",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = AlertText,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = candidate.fullName,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = TextPrimary
                        )

                        Text(
                            text = "${candidate.school} • ${candidate.series}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (candidate.decision.contains("ADMIS")) SuccessGreenContainer else ErrorRedContainer
                        ) {
                            Text(
                                text = candidate.decision,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = if (candidate.decision.contains("ADMIS")) SuccessGreen else ErrorRed,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CsvAnalyzerTab(
    csvReport: CsvAnalysisReport?,
    onLoadCsv: (String) -> Unit
) {
    var rawInput by remember { mutableStateOf("") }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Traitement & Normalisation de Fichiers BACC",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Collez des lignes CSV/TSV ou un dump de résultats pour analyse dynamique et isolation du Lycée Antolojanahary.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        item {
            OutlinedTextField(
                value = rawInput,
                onValueChange = { rawInput = it },
                label = { Text("Données CSV / TSV brutes") },
                placeholder = { Text("NUMERO,NOM,ETABLISSEMENT,SERIE,MOYENNE,DECISION,MENTION\n260001,\"ANDRIANINA Eric\",\"Lycée Antolojanahary\",\"Série D\",15.2,ADMIS,\"Bien\"") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryViolet,
                    unfocusedBorderColor = BorderSubtle
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Button(
                onClick = {
                    if (rawInput.isNotBlank()) {
                        onLoadCsv(rawInput)
                    }
                },
                enabled = rawInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(imageVector = Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Analyser et Charger les Données", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }

        if (csvReport != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceSection,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Rapport d'Analyse Automatique",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryViolet
                        )
                        HorizontalDivider(color = BorderLight)

                        Text("• Type de fichier : ${csvReport.fileType}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Text("• Lignes analysées : ${csvReport.totalRows}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Text("• Colonnes détectées (${csvReport.totalColumns}) : ${csvReport.detectedColumns.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Text("• Établissements trouvés : ${csvReport.uniqueSchools.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Text(
                            text = "• Candidats Lycée Antolojanahary isolés : ${csvReport.targetSchoolRowCount}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (csvReport.isTargetSchoolFound) SuccessGreen else ErrorRed
                            )
                        )

                        if (csvReport.seriesDistribution.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Répartition par Série :",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            csvReport.seriesDistribution.forEach { (serie, count) ->
                                Text("   - $serie : $count élève(s)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LogsAndApiTab(
    googleAppsScriptUrl: String,
    recentLogs: List<SearchConsultationLog>,
    onUrlChange: (String) -> Unit
) {
    var urlInput by remember { mutableStateOf(googleAppsScriptUrl) }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Endpoint Google Apps Script / Google Sheets",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Enregistre automatiquement les demandes de consultation (numéro, nom, date, heure) sans exposer de clé frontend.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = urlInput,
                onValueChange = {
                    urlInput = it
                    onUrlChange(it)
                },
                label = { Text("GOOGLE_APPS_SCRIPT_URL") },
                placeholder = { Text("https://script.google.com/macros/s/.../exec") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryViolet,
                    unfocusedBorderColor = BorderSubtle
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Journal des Consultations Récentes (${recentLogs.size})",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
        }

        if (recentLogs.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceSection,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Aucune consultation enregistrée pour l'instant.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(14.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(recentLogs) { log ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${log.candidateNumber} • ${log.fullName.ifBlank { "(Nom non renseigné)" }}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "${log.timestamp} • Mode: ${log.mode}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (log.isFound) SuccessGreenContainer else AlertContainer
                        ) {
                            Text(
                                text = if (log.isFound) "TROUVÉ" else "LOGGÉ",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                ),
                                color = if (log.isFound) SuccessGreen else AlertText,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

