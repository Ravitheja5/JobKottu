package com.example.jobkottu

import com.google.firebase.firestore.DocumentId
data class Job(
    @DocumentId
    val id: String = "",
    val title: String = "",
    val department: String = "",
    val qualification: String = "",
    val vacancies: String = "",
    val lastDate: String = "",
    val category: String = "",

    val salary: String = "",
    val location: String = "",
    val applyLink: String = "",
    val pdfLink: String = "",
    val postedDate: String = "",

    val isNew: Boolean = true,
    val isUpcoming: Boolean = false
)