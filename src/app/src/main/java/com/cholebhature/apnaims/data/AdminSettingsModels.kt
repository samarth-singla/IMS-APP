package com.cholebhature.apnaims.data

data class AdminSettings(
    val gradingSystem: String = "Percentage",
    val autoGenerateUniqueId: Boolean = true,
    val currency: String = "USD ($)",
    val timeZone: String = "GMT +05:30",
    val country: String = "United States",
    val courses: List<String> = listOf("Computer Science", "Business Administration", "Engineering"),
    val batches: List<String> = listOf("2023-2027", "2024-2028", "Morning"),
    val subjects: List<String> = listOf("Mathematics", "Physics", "Chemistry"),
    val includeElectives: Boolean = false,
    val studentCategories: List<String> = listOf("Regular", "Scholarship", "International")
)
