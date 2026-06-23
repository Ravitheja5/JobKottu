package com.example.jobkottu

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: JobViewModel,
    onJobClick: (String) -> Unit,
    onNotificationClick: () -> Unit
) {

    val uiState by viewModel.uiState.collectAsState()
    val savedJobIds by viewModel.savedJobIds.collectAsState()
    
    var searchText by remember { mutableStateOf("") }
    var statusExpanded by remember { mutableStateOf(false) }
    var govtExpanded by remember { mutableStateOf(false) }
    var selectedStatus by remember {
        mutableStateOf("Active Jobs")
    }

    var selectedGovt by remember {
        mutableStateOf("All")
    }


    val categories = listOf(
        "AP Govt",
        "TG Govt",
        "Central Govt",
        "Active Jobs",
        "Upcoming Jobs"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🔥 JobKottu", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onNotificationClick) {
                        Icon(Icons.Default.Notifications, contentDescription = "Alerts")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // Dashboard Banner
            if (uiState is UIState.Success) {
                val newJobsCount = (uiState as UIState.Success).jobs.count { it.isNew }

            }


            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text("Search APPSC, Police, DSC...") },

                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
            
            // AdMob Banner can be placed here if BannerAd is implemented
             ///BannerAd()

            var statusExpanded by remember { mutableStateOf(false) }
            var govtExpanded by remember { mutableStateOf(false) }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                ExposedDropdownMenuBox(
                    expanded = statusExpanded,
                    onExpandedChange = { statusExpanded = !statusExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedStatus,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = statusExpanded,
                        onDismissRequest = { statusExpanded = false }
                    ) {
                        listOf("Active Jobs", "Upcoming Jobs").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    selectedStatus = option
                                    statusExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = govtExpanded,
                    onExpandedChange = { govtExpanded = !govtExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedGovt,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = govtExpanded)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = govtExpanded,
                        onDismissRequest = { govtExpanded = false }
                    ) {
                        listOf("All", "AP", "TG", "Central").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    selectedGovt = option
                                    govtExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))



            Spacer(modifier = Modifier.height(8.dp))

            Spacer(modifier = Modifier.height(8.dp))

            Spacer(modifier = Modifier.height(12.dp))

            when (val state = uiState) {
                is UIState.Loading -> LoadingState()
                is UIState.Error -> ErrorState(state.message) { viewModel.fetchJobs() }
                is UIState.Success -> {

                    val filteredJobs = state.jobs.filter { job ->

                        val matchesSearch =
                            job.title.contains(searchText, true) ||
                                    job.department.contains(searchText, true)

                        val matchesStatus =
                            when (selectedStatus) {
                                "Active Jobs" -> !job.isUpcoming
                                "Upcoming Jobs" -> job.isUpcoming
                                else -> true
                            }

                        val matchesGovt =
                            when (selectedGovt) {
                                "All" -> true
                                "AP" -> job.category.contains("AP", true)
                                "TG" -> job.category.contains("TG", true)
                                "Central" -> job.category.contains("Central", true)
                                else -> true
                            }

                        matchesSearch &&
                                matchesStatus &&
                                matchesGovt
                    }

                    if (filteredJobs.isEmpty()) {
                        EmptyState("No jobs found for this search/category")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(filteredJobs, key = { it.id }) { job ->
                                JobCard(
                                    job = job,
                                    isSaved = savedJobIds.contains(job.id),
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
