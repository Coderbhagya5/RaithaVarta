package com.example.raithavarta

data class Market(
    val cropName: String,
    val price: String,
    val trend: String, // e.g. "+2.5%" or "-1.2%"
    val isUp: Boolean,
    val marketLocation: String
)