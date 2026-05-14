package com.example.arogyanidhi.data

data class Hospital(
    val id: Int,
    val name: String,
    val district: String,
    val type: String, // Government, Private
    val contact: String,
    val address: String,
    val schemesAccepted: List<String>
)