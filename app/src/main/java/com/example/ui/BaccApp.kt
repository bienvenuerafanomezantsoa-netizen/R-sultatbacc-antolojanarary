package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.SearchResultState
import com.example.ui.components.AboutSection
import com.example.ui.components.AdminAndDatasetDrawer
import com.example.ui.components.AppFooter
import com.example.ui.components.AppHeader
import com.example.ui.components.DeveloperCredit
import com.example.ui.components.HeroSection
import com.example.ui.components.ResultCard
import com.example.ui.components.ResultNotFoundCard
import com.example.ui.components.ResultSearchForm
import com.example.ui.components.UnavailableResultsDialog
import com.example.ui.viewmodel.BaccViewModel

@Composable
fun BaccApp(
    viewModel: BaccViewModel = viewModel()
) {
    val candidateNumber by viewModel.candidateNumberInput.collectAsState()
    val fullName by viewModel.fullNameInput.collectAsState()
    val searchState by viewModel.searchState.collectAsState()
    val isTestMode by viewModel.isDeveloperTestMode.collectAsState()
    val isPublished by viewModel.resultsPublished.collectAsState()
    val resultsYear by viewModel.resultsYear.collectAsState()
    val showUnavailableDialog by viewModel.showUnavailableDialog.collectAsState()
    val showAdminDrawer by viewModel.showAdminDrawer.collectAsState()
    val googleAppsScriptUrl by viewModel.googleAppsScriptUrl.collectAsState()
    val recentLogs by viewModel.recentLogs.collectAsState()
    val csvAnalysis by viewModel.csvAnalysis.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    Scaffold(
        topBar = {
            AppHeader(
                isTestMode = isTestMode,
                isPublished = isPublished,
                resultsYear = resultsYear,
                onAdminClick = { viewModel.toggleAdminDrawer(true) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxSize()
            .testTag("bacc_app_screen")
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp)
                    .navigationBarsPadding()
            ) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    HeroSection(
                        isTestMode = isTestMode,
                        resultsYear = resultsYear,
                        isPublished = isPublished
                    )
                }

                item {
                    AnimatedContent(
                        targetState = searchState,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "search_content_transition"
                    ) { state ->
                        when (state) {
                            is SearchResultState.Success -> {
                                ResultCard(
                                    candidate = state.candidate,
                                    isTestMode = state.isTestMode,
                                    onNewSearch = { viewModel.resetSearch() }
                                )
                            }
                            is SearchResultState.NotFound -> {
                                ResultNotFoundCard(
                                    candidateNumber = state.candidateNumber,
                                    fullName = state.fullName,
                                    isTestMode = state.isTestMode,
                                    onNewSearch = { viewModel.resetSearch() }
                                )
                            }
                            else -> {
                                val errorMessage = (state as? SearchResultState.Error)?.message
                                ResultSearchForm(
                                    candidateNumber = candidateNumber,
                                    fullName = fullName,
                                    isLoading = state is SearchResultState.Loading,
                                    errorMessage = errorMessage,
                                    onCandidateNumberChange = viewModel::onCandidateNumberChange,
                                    onFullNameChange = viewModel::onFullNameChange,
                                    onSearchClick = viewModel::searchResult
                                )
                            }
                        }
                    }
                }

                item {
                    AboutSection()
                }

                item {
                    DeveloperCredit()
                }

                item {
                    AppFooter()
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        // Dialog for results unavailable
        if (showUnavailableDialog) {
            UnavailableResultsDialog(
                onDismiss = { viewModel.dismissUnavailableDialog() }
            )
        }

        // Admin & Developer Control Drawer
        if (showAdminDrawer) {
            AdminAndDatasetDrawer(
                isTestMode = isTestMode,
                isPublished = isPublished,
                resultsYear = resultsYear,
                googleAppsScriptUrl = googleAppsScriptUrl,
                recentLogs = recentLogs,
                csvReport = csvAnalysis,
                onTestModeToggle = viewModel::setDeveloperTestMode,
                onPublishedToggle = viewModel::setResultsPublished,
                onYearChange = viewModel::setResultsYear,
                onUrlChange = viewModel::setGoogleAppsScriptUrl,
                onCandidateSelect = viewModel::fillSampleCandidate,
                onLoadCsv = viewModel::analyzeAndLoadCustomCsv,
                onDismiss = { viewModel.toggleAdminDrawer(false) }
            )
        }
    }
}
