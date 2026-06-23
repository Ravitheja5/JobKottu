package com.example.jobkottu.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "jobs_table")
data class JobEntity(
    @PrimaryKey val id: String,
    val title: String,
    val department: String,
    val category: String,
    val qualification: String,
    val vacancies: String,
    val lastDate: String,

    val salary: String,
    val location: String,

    val applyLink: String,
    val pdfLink: String,

    val postedDate: String,
    val isNew: Boolean,
    val isUpcoming: Boolean

)
