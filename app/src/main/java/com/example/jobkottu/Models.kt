package com.example.jobkottu

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class Category(
    @DocumentId
    val id: String = "",
    val name: String = ""
)

data class NotificationModel(
    @DocumentId
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: Timestamp? = null
)

data class News(
    @DocumentId
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val date: String = ""
)

data class AppConfig(
    val latestVersionCode: Int = 1,
    val minVersionCode: Int = 1,
    val updateUrl: String = "",
    val updateMessage: String = "A new version of JobKottu is available!"
)

data class UserProfile(
    val uid: String = "",
    val savedJobIds: List<String> = emptyList()
)
