package com.example.mynotesapp.domain.model

import java.util.Date

data class Note(
    val id: Long = 0,
    val title: String,
    val content: String,
    val imageUri: String? = null,
    val createdAt: Date,
    val updatedAt: Date
)
