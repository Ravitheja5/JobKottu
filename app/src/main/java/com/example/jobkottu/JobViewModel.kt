package com.example.jobkottu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class UIState {
    object Loading : UIState()
    data class Success(val jobs: List<Job>) : UIState()
    data class Error(val message: String) : UIState()
}

class JobViewModel(
    private val repository: JobRepository
) : ViewModel() {

    val uiState: StateFlow<UIState> =
        repository.getJobs()
            .map<List<Job>, UIState> {
                UIState.Success(it)
            }
            .onStart {
                emit(UIState.Loading)
            }
            .catch {
                emit(UIState.Error(it.message ?: "Unknown Error"))
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                UIState.Loading
            )

    val newsState: StateFlow<List<News>> =
        repository.getNews()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    val notifications: StateFlow<List<NotificationModel>> =
        repository.getNotifications()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    private val _categories =
        MutableStateFlow<List<Category>>(emptyList())

    val categories: StateFlow<List<Category>> =
        _categories.asStateFlow()

    val savedJobIds: StateFlow<List<String>> =
        repository.getSavedJobIds()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    private val _isAdminLoggedIn =
        MutableStateFlow(repository.isAdminLoggedIn())

    val isAdminLoggedIn: StateFlow<Boolean> =
        _isAdminLoggedIn.asStateFlow()

    private val _themeMode =
        MutableStateFlow("System")

    val themeMode: StateFlow<String> =
        _themeMode.asStateFlow()

    private val _appConfig = MutableStateFlow<AppConfig?>(null)
    val appConfig: StateFlow<AppConfig?> = _appConfig.asStateFlow()

    init {
        loadDummyCategories()
        syncData()
        checkUpdates()
    }

    private fun syncData() {
        viewModelScope.launch {
            repository.syncJobsFromFirestore()
        }
    }

    private fun checkUpdates() {
        viewModelScope.launch {
            _appConfig.value = repository.getAppConfig()
        }
    }

    private fun loadDummyCategories() {
        _categories.value = listOf(










            Category(name = "AP Govt"),
                    Category(name = "TG Govt"),
                    Category(name = "Central Govt")
        )
    }

    fun toggleSaveJob(jobId: String) {
        viewModelScope.launch {
            repository.toggleSaveJob(jobId)
        }
    }

    fun addJobsBulk(jobs: List<Job>) {
        viewModelScope.launch {
            repository.addJobsBulk(jobs)
        }
    }

    // Admin Job Management
    fun addJob(job: Job) {
        viewModelScope.launch {
            repository.addJob(job)
        }
    }

    fun updateJob(job: Job) {
        viewModelScope.launch {
            repository.updateJob(job)
        }
    }

    fun deleteJob(jobId: String) {
        viewModelScope.launch {
            repository.deleteJob(jobId)
        }
    }

    // Admin News Management
    fun addNews(news: News) {
        viewModelScope.launch {
            repository.addNews(news)
        }
    }

    fun updateNews(news: News) {
        viewModelScope.launch {
            repository.updateNews(news)
        }
    }

    fun deleteNews(newsId: String) {
        viewModelScope.launch {
            repository.deleteNews(newsId)
        }
    }

    // Admin Notification Management
    fun addNotification(notification: NotificationModel) {
        viewModelScope.launch {
            repository.addNotification(notification)
        }
    }

    fun updateNotification(notification: NotificationModel) {
        viewModelScope.launch {
            repository.updateNotification(notification)
        }
    }

    fun deleteNotification(notificationId: String) {
        viewModelScope.launch {
            repository.deleteNotification(notificationId)
        }
    }

    fun loginAdmin(
        email: String,
        pass: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.loginUser(email, pass)
                _isAdminLoggedIn.value = true
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Login Failed")
            }
        }
    }

    fun resetPassword(
        email: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.resetPassword(email)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Failed")
            }
        }
    }

    fun loginUser(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.loginUser(
                    email,
                    password
                )
                onSuccess()
            } catch (e: Exception) {
                onError(
                    e.message ?: "Login Failed"
                )
            }
        }
    }


    fun registerUser(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.registerUser(
                    email,
                    password
                )
                onSuccess()
            } catch (e: Exception) {
                onError(
                    e.message ?: "Registration Failed"
                )
            }
        }
    }

    fun logout() {
        repository.logout()
        _isAdminLoggedIn.value = false
    }

    fun setTheme(mode: String) {
        _themeMode.value = mode
    }

    fun fetchJobs() {
        syncData()
    }
}