package com.example.arogyanidhi.data

data class Scheme(
    val id: Int,
    val name: String,
    val description: String,
    val incomeLimit: Int,
    val needsBPL: Boolean,
    val documents: List<String>
)