package com.example.data

import com.example.BuildConfig
import com.example.data.api.GeminiContent
import com.example.data.api.GeminiGenerationConfig
import com.example.data.api.GeminiPart
import com.example.data.api.GeminiRequest
import com.example.data.api.RetrofitClient
import com.squareup.moshi.Moshi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.io.IOException

class MovieRepository(private val movieDao: MovieDao) {

    val allMovies: Flow<List<Movie>> = movieDao.getAllMovies()
    val watchlistMovies: Flow<List<Movie>> = movieDao.getWatchlistMovies()

    suspend fun insertMovie(movie: Movie) {
        movieDao.insertMovie(movie)
    }

    suspend fun deleteMovie(movie: Movie) {
        movieDao.deleteMovie(movie)
    }

    suspend fun toggleWatchlist(title: String, currentStatus: Boolean) {
        movieDao.updateWatchlistStatus(title, !currentStatus)
    }

    /**
     * Seeds the database with curated real popular movies to show off the app's features immediately.
     */
    suspend fun populateDefaults() {
        val defaultMovies = listOf(
            Movie(
                title = "Dune: Part Two",
                year = 2024,
                synopsis = "Paul Atreides unites with Chani and the Fremen while seeking revenge against the conspirators who destroyed his family. Facing a choice between the love of his life and the fate of the universe, he endeavors to prevent a terrible future.",
                posterUrl = "https://image.tmdb.org/t/p/w500/1pdf7vjiZ19g9qn96gB66FIgZfA.jpg",
                theatricalReleaseDate = "March 1, 2024",
                ottReleaseDate = "April 16, 2024",
                ottPlatforms = "Max, Prime Video, Apple TV",
                languages = "English, Hindi, Tamil, Telugu, Spanish, French, German",
                ratingImdb = 8.6,
                ratingRottenTomatoes = "92%",
                ratingMetacritic = 79,
                ratingLetterboxd = 4.5,
                isUserCreated = false,
                isOnWatchlist = false
            ),
            Movie(
                title = "Oppenheimer",
                year = 2023,
                synopsis = "The story of American scientist J. Robert Oppenheimer and his role in the development of the atomic bomb during World War II, tracing the historical achievements and personal struggles.",
                posterUrl = "https://image.tmdb.org/t/p/w500/8Gxv2gSjdh4RH7m9vhp779601v3.jpg",
                theatricalReleaseDate = "July 21, 2023",
                ottReleaseDate = "November 21, 2023",
                ottPlatforms = "Prime Video, JioCinema, Apple TV",
                languages = "English, Hindi, Spanish, French, German, Italian",
                ratingImdb = 8.4,
                ratingRottenTomatoes = "93%",
                ratingMetacritic = 90,
                ratingLetterboxd = 4.4,
                isUserCreated = false,
                isOnWatchlist = false
            ),
            Movie(
                title = "RRR",
                year = 2022,
                synopsis = "A fearless warrior and a visionary revolutionary on a collision course during British occupied India, forming an incredible bond of friendship before they realize each other's true identities.",
                posterUrl = "https://image.tmdb.org/t/p/w500/w7vII96pS6t6rC46098t80869d7.jpg",
                theatricalReleaseDate = "March 25, 2022",
                ottReleaseDate = "May 20, 2022",
                ottPlatforms = "Netflix, ZEE5, Disney+ Hotstar",
                languages = "Telugu, Tamil, Hindi, Malayalam, Kannada, English, Japanese, Spanish",
                ratingImdb = 7.8,
                ratingRottenTomatoes = "95%",
                ratingMetacritic = 83,
                ratingLetterboxd = 4.1,
                isUserCreated = false,
                isOnWatchlist = false
            ),
            Movie(
                title = "Spider-Man: Across the Spider-Verse",
                year = 2023,
                synopsis = "Miles Morales catapults across the Multiverse, where he encounters a team of Spider-People charged with protecting its very existence. When the heroes clash on how to handle a new threat, Miles must redefine what it means to be a hero.",
                posterUrl = "https://image.tmdb.org/t/p/w500/8VtB7v97o26X7u9vRLv6zGg66mg.jpg",
                theatricalReleaseDate = "June 2, 2023",
                ottReleaseDate = "August 8, 2023",
                ottPlatforms = "Netflix, SonyLIV, Apple TV",
                languages = "English, Hindi, Tamil, Telugu, Spanish, Japanese, French, Dutch",
                ratingImdb = 8.6,
                ratingRottenTomatoes = "95%",
                ratingMetacritic = 86,
                ratingLetterboxd = 4.5,
                isUserCreated = false,
                isOnWatchlist = false
            ),
            Movie(
                title = "Kalki 2898 AD",
                year = 2024,
                synopsis = "A modern avatar of the Hindu god Vishnu, believed to have descended to Earth to protect the world from evil forces in a futuristic, dystopian landscape of Kasi.",
                posterUrl = "https://image.tmdb.org/t/p/w500/caSp8Wwspg04g65xYqIu509L8V.jpg",
                theatricalReleaseDate = "June 27, 2024",
                ottReleaseDate = "August 22, 2024",
                ottPlatforms = "Netflix, Prime Video",
                languages = "Telugu, Tamil, Hindi, Kannada, Malayalam, English",
                ratingImdb = 7.1,
                ratingRottenTomatoes = "80%",
                ratingMetacritic = 65,
                ratingLetterboxd = 3.5,
                isUserCreated = false,
                isOnWatchlist = false
            ),
            Movie(
                title = "Everything Everywhere All at Once",
                year = 2022,
                synopsis = "A middle-aged Chinese immigrant is swept up in an insane adventure, in which she alone can save the world by exploring other universes connecting with the lives she could have led.",
                posterUrl = "https://image.tmdb.org/t/p/w500/73AnEON8966mE6Ssc6979A8ID6v.jpg",
                theatricalReleaseDate = "March 25, 2022",
                ottReleaseDate = "June 7, 2022",
                ottPlatforms = "SonyLIV, Prime Video, Apple TV",
                languages = "English, Hindi, Spanish, French, German, Mandarin, Cantonese",
                ratingImdb = 7.8,
                ratingRottenTomatoes = "93%",
                ratingMetacritic = 81,
                ratingLetterboxd = 4.3,
                isUserCreated = false,
                isOnWatchlist = false
            ),
            Movie(
                title = "Avatar: The Way of Water",
                year = 2022,
                synopsis = "Jake Sully lives with his newfound family formed on the extrasolar moon Pandora. Once a familiar threat returns to finish what was previously started, Jake must work with Neytiri and the army of the Na'vi race to protect their home.",
                posterUrl = "https://image.tmdb.org/t/p/w500/t6S6767O96tIu6Xg6CeyKfxu3OA.jpg",
                theatricalReleaseDate = "December 16, 2022",
                ottReleaseDate = "June 7, 2023",
                ottPlatforms = "Disney+ Hotstar, Apple TV",
                languages = "English, Hindi, Tamil, Telugu, Malayalam, Kannada, Spanish, Japanese, French",
                ratingImdb = 7.5,
                ratingRottenTomatoes = "76%",
                ratingMetacritic = 67,
                ratingLetterboxd = 3.7,
                isUserCreated = false,
                isOnWatchlist = false
            ),
            Movie(
                title = "Interstellar",
                year = 2014,
                synopsis = "A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival on a dying, dusty Earth in search of a hospitable planetary home.",
                posterUrl = "https://image.tmdb.org/t/p/w500/gEU2Qv6vtzvDG7Z2dfAs3jY6gIw.jpg",
                theatricalReleaseDate = "November 7, 2014",
                ottReleaseDate = "March 17, 2015",
                ottPlatforms = "Prime Video, Paramount+, Apple TV",
                languages = "English, Hindi, Spanish, French, German, Russian, Japanese",
                ratingImdb = 8.7,
                ratingRottenTomatoes = "73%",
                ratingMetacritic = 74,
                ratingLetterboxd = 4.6,
                isUserCreated = false,
                isOnWatchlist = false
            )
        )
        movieDao.insertMovies(defaultMovies)
    }

    /**
     * Searches for a movie using Gemini API. Parses response into a Movie object.
     */
    suspend fun searchMovieWithGemini(movieTitle: String, customApiKey: String? = null): Movie {
        val apiKey = when {
            !customApiKey.isNullOrBlank() -> customApiKey
            BuildConfig.GEMINI_API_KEY.isNotEmpty() && BuildConfig.GEMINI_API_KEY != "MY_GEMINI_API_KEY" -> BuildConfig.GEMINI_API_KEY
            else -> throw IllegalStateException("GEMINI_API_KEY is not set. Please set it in AI Studio secrets or enter a key directly.")
        }

        val prompt = """
            Search for the movie "$movieTitle" and return detailed specifications in valid JSON format.
            Ensure keys are strictly named as shown below and types match. Use complete double quotes on keys:
            
            {
              "title": "Movie Name",
              "year": 2024,
              "synopsis": "A quick 2-3 sentence overview of the plot.",
              "posterUrl": "Locate an official poster cover URL or highly stable TMDB poster endpoint (e.g. https://image.tmdb.org/t/p/w500/... or fallback to unspash image / empty string).",
              "theatricalReleaseDate": "Theatrical release date, e.g. July 26, 2024",
              "ottReleaseDate": "OTT release date, e.g. October 22, 2024",
              "ottPlatforms": "Comma-separated platforms where available, e.g. Disney+ Hotstar, Prime Video, Netflix",
              "languages": "Comma-separated list of widely available dub languages, e.g., English, Hindi, Tamil, Telugu, Spanish",
              "ratingImdb": 8.1,
              "ratingRottenTomatoes": "92%",
              "ratingMetacritic": 84,
              "ratingLetterboxd": 4.1
            }
            
            Return ONLY the valid JSON block without any starting/ending markdown syntax like ```json, headers, or surrounding greetings. Ensure it is fully parseable.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
            generationConfig = GeminiGenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.2f
            )
        )

        val response = RetrofitClient.service.generateContent(apiKey, request)
        val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: throw IOException("No movie details could be compiled by the AI.")

        // Parse generated JSON using Moshi
        val cleanJson = responseText.trim().removeSurrounding("```json", "```").trim()
        val adapter = RetrofitClient.moshiInstance.adapter(MovieResponseDto::class.java)
        val dto = adapter.fromJson(cleanJson) ?: throw IOException("Could not parse AI response output.")

        val movie = Movie(
            title = dto.title ?: movieTitle,
            year = dto.year ?: 2024,
            synopsis = dto.synopsis ?: "No summary available.",
            posterUrl = dto.posterUrl ?: "",
            theatricalReleaseDate = dto.theatricalReleaseDate ?: "Unknown",
            ottReleaseDate = dto.ottReleaseDate ?: "Unknown",
            ottPlatforms = dto.ottPlatforms ?: "Unavailable",
            languages = dto.languages ?: "English",
            ratingImdb = dto.ratingImdb ?: 0.0,
            ratingRottenTomatoes = dto.ratingRottenTomatoes ?: "N/A",
            ratingMetacritic = dto.ratingMetacritic ?: 0,
            ratingLetterboxd = dto.ratingLetterboxd ?: 0.0,
            isUserCreated = true,
            isOnWatchlist = false
        )

        // Store searched movie immediately in our Room database cache!
        movieDao.insertMovie(movie)
        return movie
    }
}

/**
 * Intermediate Dto for parsing the JSON schema.
 */
@com.squareup.moshi.JsonClass(generateAdapter = true)
data class MovieResponseDto(
    val title: String?,
    val year: Int?,
    val synopsis: String?,
    val posterUrl: String?,
    val theatricalReleaseDate: String?,
    val ottReleaseDate: String?,
    val ottPlatforms: String?,
    val languages: String?,
    val ratingImdb: Double?,
    val ratingRottenTomatoes: String?,
    val ratingMetacritic: Int?,
    val ratingLetterboxd: Double?
)
