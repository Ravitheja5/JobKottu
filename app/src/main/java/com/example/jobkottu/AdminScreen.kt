package com.example.jobkottu
import com.google.gson.Gson
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Timestamp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    viewModel: JobViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val newsState by viewModel.newsState.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val categories by viewModel.categories.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Dashboard", "Jobs", "News", "Alerts")

    var showJobDialog by remember { mutableStateOf(false) }
    var showJsonDialog by remember { mutableStateOf(false) }
    var jobToEdit by remember { mutableStateOf<Job?>(null) }

    var showNewsDialog by remember { mutableStateOf(false) }
    var newsToEdit by remember { mutableStateOf<News?>(null) }

    var showNotifDialog by remember { mutableStateOf(false) }
    var notifToEdit by remember { mutableStateOf<NotificationModel?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Panel") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab != 0) {
                FloatingActionButton(
                    onClick = {
                        when (selectedTab) {
                            1 -> showJsonDialog = true
                            2 -> showNewsDialog = true
                            3 -> showNotifDialog = true
                        }

                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Item")
                }
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                when (selectedTab) {
                    0 -> DashboardView(uiState, newsState, notifications, categories)
                    1 -> JobsManagementView(uiState, onEdit = { jobToEdit = it }, onDelete = { viewModel.deleteJob(it) })
                    2 -> NewsManagementView(newsState, onEdit = { newsToEdit = it }, onDelete = { viewModel.deleteNews(it) })
                    3 -> NotifManagementView(notifications, onEdit = { notifToEdit = it }, onDelete = { viewModel.deleteNotification(it) })
                }
            }
        }

        if (showJobDialog || jobToEdit != null) {
            AddJobDialog(
                job = jobToEdit,
                categories = categories.map { it.name },
                onDismiss = { showJobDialog = false; jobToEdit = null },
                onConfirm = { job ->
                    if (jobToEdit == null) viewModel.addJob(job) else viewModel.updateJob(job)
                    showJobDialog = false; jobToEdit = null
                }
            )
        }

        if (showNewsDialog || newsToEdit != null) {
            NewsDialog(
                news = newsToEdit,
                onDismiss = { showNewsDialog = false; newsToEdit = null },
                onConfirm = { news ->
                    if (newsToEdit == null) viewModel.addNews(news) else viewModel.updateNews(news)
                    showNewsDialog = false; newsToEdit = null
                }
            )
        }

        if (showNotifDialog || notifToEdit != null) {
            NotifDialog(
                notif = notifToEdit,
                onDismiss = { showNotifDialog = false; notifToEdit = null },
                onConfirm = { notif ->
                    if (notifToEdit == null) viewModel.addNotification(notif) else viewModel.updateNotification(notif)
                    showNotifDialog = false; notifToEdit = null
                }
            )
        }

        if (showJsonDialog) {
            JsonImportDialog(
                onDismiss = {
                    showJsonDialog = false
                },
                onImport = { jobs ->
                    viewModel.addJobsBulk(jobs)
                    showJsonDialog = false
                }
            )
        }

    }
}
@Composable
fun AddJobDialog(
    job: Job?,
    categories: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (Job) -> Unit
) {
    var title by remember { mutableStateOf(job?.title ?: "") }
    var department by remember { mutableStateOf(job?.department ?: "") }
    var qualification by remember { mutableStateOf(job?.qualification ?: "") }
    var vacancies by remember { mutableStateOf(job?.vacancies ?: "") }
    var lastDate by remember { mutableStateOf(job?.lastDate ?: "") }
    var applyLink by remember { mutableStateOf(job?.applyLink ?: "") }
    var pdfLink by remember { mutableStateOf(job?.pdfLink ?: "") }
    var category by remember {
        mutableStateOf(
            job?.category ?: if (categories.isNotEmpty()) categories[0] else "General"
        )
    }
    var isNew by remember {
        mutableStateOf(job?.isNew ?: true)
    }
    var isUpcoming by remember {
        mutableStateOf(job?.isUpcoming ?: false)
    }

    var salary by remember { mutableStateOf(job?.salary ?: "") }
    var location by remember { mutableStateOf(job?.location ?: "") }
    var postedDate by remember { mutableStateOf(job?.postedDate ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (job == null) "Add Job"
                else "Edit Job"
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Job Title") }
                )

                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text("Department") }
                )

                OutlinedTextField(
                    value = qualification,
                    onValueChange = { qualification = it },
                    label = { Text("Qualification") }
                )

                OutlinedTextField(
                    value = vacancies,
                    onValueChange = { vacancies = it },
                    label = { Text("Vacancies") }
                )

                OutlinedTextField(
                    value = lastDate,
                    onValueChange = { lastDate = it },
                    label = { Text("Last Date") }
                )

                OutlinedTextField(
                    value = applyLink,
                    onValueChange = { applyLink = it },
                    label = { Text("Apply Link") }
                )

                OutlinedTextField(
                    value = pdfLink,
                    onValueChange = { pdfLink = it },
                    label = { Text("PDF Link") }
                )
                OutlinedTextField(
                    value = salary,
                    onValueChange = { salary = it },
                    label = { Text("Salary") }
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") }
                )

                OutlinedTextField(
                    value = postedDate,
                    onValueChange = { postedDate = it },
                    label = { Text("Posted Date") }
                )

                Text(
                    text = "Category",
                    fontWeight = FontWeight.Bold
                )

                categories.forEach { cat ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = category == cat,
                            onClick = { category = cat }
                        )
                        Text(cat)
                    }

                }
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isUpcoming,
                        onCheckedChange = { isUpcoming = it }
                    )

                    Text("Upcoming Job")
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isNew,
                        onCheckedChange = { isNew = it }
                    )

                    Text("Show NEW Badge")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        Job(
                            id = job?.id ?: "",
                            title = title,
                            department = department,
                            qualification = qualification,
                            vacancies = vacancies,
                            lastDate = lastDate,
                            applyLink = applyLink,
                            pdfLink = pdfLink,
                            category = category,
                            salary = salary,
                            location = location,
                            postedDate = postedDate,
                            isNew = isNew,
                            isUpcoming = isUpcoming

                        )
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
@Composable
fun DashboardView(uiState: UIState, newsState: List<News>, notifications: List<NotificationModel>, categories: List<Category>) {
    val totalJobs = if (uiState is UIState.Success) uiState.jobs.size else 0
    
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Analytics Dashboard", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Total Jobs", totalJobs.toString(), Modifier.weight(1f))
            StatCard("Total News", newsState.size.toString(), Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Alerts", notifications.size.toString(), Modifier.weight(1f))
            StatCard("Categories", categories.size.toString(), Modifier.weight(1f))
        }
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = value, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            Text(text = label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun JobsManagementView(state: UIState, onEdit: (Job) -> Unit, onDelete: (String) -> Unit) {
    if (state is UIState.Success) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.jobs) { job ->
                AdminItemCard(title = job.title, subtitle = job.department, onEdit = { onEdit(job) }, onDelete = { onDelete(job.id) })
            }
        }
    } else {
        CircularProgressIndicator()
    }
}

@Composable
fun NewsManagementView(news: List<News>, onEdit: (News) -> Unit, onDelete: (String) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(news) { item ->
            AdminItemCard(title = item.title, subtitle = item.date, onEdit = { onEdit(item) }, onDelete = { onDelete(item.id) })
        }
    }
}

@Composable
fun NotifManagementView(notifs: List<NotificationModel>, onEdit: (NotificationModel) -> Unit, onDelete: (String) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(notifs) { item ->
            AdminItemCard(title = item.title, subtitle = item.message, onEdit = { onEdit(item) }, onDelete = { onDelete(item.id) })
        }
    }
}

@Composable
fun AdminItemCard(title: String, subtitle: String, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit") }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red) }
        }
    }
}

@Composable
fun NewsDialog(news: News?, onDismiss: () -> Unit, onConfirm: (News) -> Unit) {
    var title by remember { mutableStateOf(news?.title ?: "") }
    var description by remember { mutableStateOf(news?.description ?: "") }
    var imageUrl by remember { mutableStateOf(news?.imageUrl ?: "") }
    var date by remember { mutableStateOf(news?.date ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (news == null) "Add News" else "Edit News") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Image URL") })
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (e.g. 25 Oct 2024)") })
            }
        },
        confirmButton = { Button(onClick = { onConfirm(News(news?.id ?: "", title, description, imageUrl, date)) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun NotifDialog(notif: NotificationModel?, onDismiss: () -> Unit, onConfirm: (NotificationModel) -> Unit) {
    var title by remember { mutableStateOf(notif?.title ?: "") }
    var message by remember { mutableStateOf(notif?.message ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (notif == null) "Add Notification" else "Edit Notification") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message") })
            }
        },
        confirmButton = { Button(onClick = { onConfirm(NotificationModel(notif?.id ?: "", title, message, Timestamp.now())) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }

    )
}
@Composable
fun JsonImportDialog(

    onDismiss: () -> Unit,
    onImport: (List<Job>) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var jsonText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import JSON") },
        text = {
            OutlinedTextField(
                value = jsonText,
                onValueChange = { jsonText = it },
                label = { Text("Paste JSON Here") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    try {
                        val jobs = Gson()
                            .fromJson(jsonText, Array<Job>::class.java)
                            .toList()

                        onImport(jobs)

                        android.widget.Toast.makeText(
                            context,
                            "${jobs.size} Jobs Imported Successfully",
                            android.widget.Toast.LENGTH_LONG
                        ).show()

                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            ) {
                Text("Import")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}