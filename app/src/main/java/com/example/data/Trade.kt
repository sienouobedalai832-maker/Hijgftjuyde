package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trades")
data class Trade(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // format yyyy-MM-dd
    val time: String, // format HH:mm
    val pair: String, // e.g., EURUSD
    val position: String, // Buy / Sell
    val timeframe: String, // M1, M5, ...
    val chartImagesUris: List<String>, // List of image URIs
    val setups: String,
    val strategy: String,
    val isValidated: Boolean // Yes / No / undefined initially - wait, user says "Coché si la position est validé Oui ou Non", boolean is fine. Let's make it a Boolean? null means pending? Let's use an Int or String ("YES", "NO", "PENDING"). Let's use Boolean? nullable
)
