package com.example.jobkottu

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(
    viewModel: JobViewModel,
    onJobClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val savedJobIds by viewModel.savedJobIds.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("⭐ Saved Jobs", fontWeight = FontWeight.Bold) }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            when (val state = uiState) {
                is UIState.Loading -> LoadingState()
                is UIState.Error -> ErrorState(state.message) { viewModel.fetchJobs() }
                is UIState.Success -> {
                    val savedJobs = state.jobs.filter { savedJobIds.contains(it.id) }
                    
                    if (savedJobs.isEmpty()) {
                        EmptyState("You haven't saved any jobs yet.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)
                        ) {
                            items(savedJobs, key = { it.id }) { job ->
                                JobCard(
                                    job = job,
                                    isSaved = true,
                                    onToggleSave = { viewModel.toggleSaveJob(job.id) },
                                    onClick = { onJobClick(job.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
