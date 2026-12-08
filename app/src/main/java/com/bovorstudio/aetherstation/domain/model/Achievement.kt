package com.bovorstudio.aetherstation.domain.model

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val badgeCode: String,
    val accentHex: Long
)
