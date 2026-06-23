package com.example.jobkottu

import com.example.jobkottu.db.JobDao
import com.example.jobkottu.db.JobEntity
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.tasks.await

class JobRepository(private val jobDao: JobDao) {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // Jobs with Offline Cache
    fun getJobs(): Flow<List<Job>> = jobDao.getAllJobs().map { entities ->
        entities.map { it.toJob() }
    }

    suspend fun syncJobsFromFirestore() {
        try {
            val snapshot = firestore.collection("jobs").get().await()

            val jobs = snapshot.documents.map { doc ->
                Job(
                    id = doc.id,
                    title = doc.getString("title") ?: "",
                    department = doc.getString("department") ?: "",
                    qualification = doc.getString("qualification") ?: "",
                    vacancies = doc.getString("vacancies") ?: "",
                    lastDate = doc.getString("lastDate") ?: "",
                    category = doc.getString("category") ?: "",
                    salary = doc.getString("salary") ?: "",
                    location = doc.getString("location") ?: "",
                    applyLink = doc.getString("applyLink") ?: "",
                    pdfLink = doc.getString("pdfLink") ?: "",
                    postedDate = doc.getString("postedDate") ?: "",
                    isNew = doc.getBoolean("isNew")
                        ?: doc.getBoolean("new")
                        ?: true,

                    isUpcoming = doc.getBoolean("isUpcoming")
                        ?: doc.getBoolean("upcoming")
                        ?: false
                )
            }

            jobDao.clearAll()
            jobDao.insertJobs(jobs.map { it.toEntity() })

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }



    fun getNews(): Flow<List<News>> = callbackFlow {
        val listener = firestore.collection("news")
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    trySend(snapshot.toObjects(News::class.java))
                }
            }
        awaitClose { listener.remove() }
    }

    fun getNotifications(): Flow<List<NotificationModel>> = callbackFlow {
        val listener = firestore.collection("notifications")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    trySend(snapshot.toObjects(NotificationModel::class.java))
                }
            }
        awaitClose { listener.remove() }
    }

    fun getCategories(): Flow<List<Category>> = callbackFlow {
        val listener = firestore.collection("categories")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    trySend(snapshot.toObjects(Category::class.java))
                }
            }
        awaitClose { listener.remove() }
    }

    fun getSavedJobIds(): Flow<List<String>> = callbackFlow {
        val user = auth.currentUser
        if (user == null) {
            trySend(emptyList())
            awaitClose()
        } else {
            val listener = firestore.collection("users").document(user.uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener
                    val ids = snapshot?.get("savedJobIds") as? List<String> ?: emptyList()
                    trySend(ids)
                }
            awaitClose { listener.remove() }
        }
    }

    suspend fun toggleSaveJob(jobId: String) {
        val user = auth.currentUser ?: return
        val docRef = firestore.collection("users").document(user.uid)
        val snapshot = docRef.get().await()
        
        val currentIds = if (snapshot.exists()) {
            snapshot.get("savedJobIds") as? List<String> ?: emptyList()
        } else {
            emptyList()
        }
        
        val newIds = if (currentIds.contains(jobId)) {
            currentIds - jobId
        } else {
            currentIds + jobId
        }
        
        docRef.set(mapOf("savedJobIds" to newIds)).await()
    }

    suspend fun getAppConfig(): AppConfig? {
        return try {
            val snapshot = firestore.collection("config").document("app_config").get().await()
            snapshot.toObject(AppConfig::class.java)
        } catch (e: Exception) {
            null
        }
    }

    // Admin Job Management
    suspend fun addJob(job: Job) {
        firestore.collection("jobs").add(job).await()
        
        // Auto Notification on New Job
        val notification = NotificationModel(
            title = "🔥 New Job Alert",
            message = "${job.title} - ${job.department}",
            timestamp = Timestamp.now()
        )
        addNotification(notification)
        
        syncJobsFromFirestore()
    }

    suspend fun updateJob(job: Job) {
        println("UPDATE ID = ${job.id}")
        firestore.collection("jobs")
            .document(job.id)
            .set(job)
            .await()

        syncJobsFromFirestore()
    }

    suspend fun deleteJob(jobId: String) {
        try {
            println("DELETE ID = $jobId")
            firestore.collection("jobs").document(jobId).delete().await()
            syncJobsFromFirestore()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Admin News Management
    suspend fun addNews(news: News) {
        firestore.collection("news").add(news).await()
    }

    suspend fun addJobsBulk(jobs: List<Job>) {
        val batch = firestore.batch()

        jobs.forEach { job ->
            val docRef = firestore.collection("jobs").document()
            batch.set(docRef, job)
        }

        batch.commit().await()
        syncJobsFromFirestore()
    }

    suspend fun resetPassword(email: String) {
        auth.sendPasswordResetEmail(email).await()
    }

    suspend fun updateNews(news: News) {
        firestore.collection("news").document(news.id).set(news).await()
    }

    suspend fun deleteNews(newsId: String) {
        firestore.collection("news").document(newsId).delete().await()
    }

    // Admin Notification Management
    suspend fun addNotification(notification: NotificationModel) {
        firestore.collection("notifications").add(notification).await()
    }

    suspend fun updateNotification(notification: NotificationModel) {
        firestore.collection("notifications").document(notification.id).set(notification).await()
    }

    suspend fun deleteNotification(notificationId: String) {
        firestore.collection("notifications").document(notificationId).delete().await()
    }

    fun isAdminLoggedIn(): Boolean = auth.currentUser != null

    suspend fun loginUser(email: String, pass: String) {
        auth.signInWithEmailAndPassword(email, pass).await()
    }
    suspend fun registerUser(
        email: String,
        password: String
    ) {
        auth.createUserWithEmailAndPassword(
            email,
            password
        ).await()
    }

    fun logout() {
        auth.signOut()
    }

    fun getToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                // Save token to user_tokens for generic push
                firestore.collection("user_tokens").document(token).set(
                    mapOf("token" to token, "updatedAt" to Timestamp.now())
                )
            }
        }
    }
}

fun Job.toEntity() = JobEntity(
    id,
    title,
    department,
    category,
    qualification,
    vacancies,
    lastDate,
    salary,
    location,
    applyLink,
    pdfLink,
    postedDate,
    isNew,
    isUpcoming
)

fun JobEntity.toJob() = Job(
    id = id,
    title = title,
    department = department,
    qualification = qualification,
    vacancies = vacancies,
    lastDate = lastDate,
    category = category,
    salary = salary,
    location = location,
    applyLink = applyLink,
    pdfLink = pdfLink,
    postedDate = postedDate,
    isNew = isNew,
    isUpcoming = isUpcoming

)




