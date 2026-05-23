package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class Movie(
    @PrimaryKey val title: String, // Treat title as unique key or can combine title + year
    val year: Int,
    val synopsis: String,
    val posterUrl: String,
    val theatricalReleaseDate: String,
    val ottReleaseDate: String,
    val ottPlatforms: String, // Comma-separated (e.g., "Netflix, Prime Video")
    val languages: String, // Comma-separated (e.g., "English, Hindi, Tamil, Telugu")
    val ratingImdb: Double, // Double (e.g. 8.6)
    val ratingRottenTomatoes: String, // String (e.g. "93%")
    val ratingMetacritic: Int, // Int (e.g. 90)
    val ratingLetterboxd: Double, // Double (e.g. 4.4)
    val isUserCreated: Boolean = false,
    val isOnWatchlist: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
