package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM movies ORDER BY timestamp DESC")
    fun getAllMovies(): Flow<List<Movie>>

    @Query("SELECT * FROM movies WHERE isOnWatchlist = 1 ORDER BY timestamp DESC")
    fun getWatchlistMovies(): Flow<List<Movie>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovie(movie: Movie)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMovies(movies: List<Movie>)

    @Query("UPDATE movies SET isOnWatchlist = :isOnWatchlist WHERE title = :title")
    suspend fun updateWatchlistStatus(title: String, isOnWatchlist: Boolean)

    @Query("SELECT * FROM movies WHERE title = :title LIMIT 1")
    suspend fun getMovieByTitle(title: String): Movie?

    @Delete
    suspend fun deleteMovie(movie: Movie)
}
