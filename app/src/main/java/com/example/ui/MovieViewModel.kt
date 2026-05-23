package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Movie
import com.example.data.MovieRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MovieViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MovieRepository

    init {
        val movieDao = AppDatabase.getDatabase(application).movieDao()
        repository = MovieRepository(movieDao)
        // Populate default movies on start if DB table is empty
        viewModelScope.launch {
            repository.allMovies.firstOrNull()?.let { list ->
                if (list.isEmpty()) {
                    repository.populateDefaults()
                }
            }
        }
    }

    // Filters and sorting state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedLanguage = MutableStateFlow("All")
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    private val _selectedPlatform = MutableStateFlow("All")
    val selectedPlatform: StateFlow<String> = _selectedPlatform.asStateFlow()

    private val _sortBy = MutableStateFlow("IMDb Score")
    val sortBy: StateFlow<String> = _sortBy.asStateFlow()

    private val _watchlistOnly = MutableStateFlow(false)
    val watchlistOnly: StateFlow<Boolean> = _watchlistOnly.asStateFlow()

    private val _selectedMovie = MutableStateFlow<Movie?>(null)
    val selectedMovie: StateFlow<Movie?> = _selectedMovie.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _aiSearchError = MutableStateFlow<String?>(null)
    val aiSearchError: StateFlow<String?> = _aiSearchError.asStateFlow()

    private val _customApiKey = MutableStateFlow("")
    val customApiKey: StateFlow<String> = _customApiKey.asStateFlow()

    // Movie filters structure
    private val filterFlow = combine(
        _searchQuery,
        _selectedLanguage,
        _selectedPlatform,
        _sortBy,
        _watchlistOnly
    ) { query, lang, platform, sorting, watchlistOnly ->
        MovieFilter(query, lang, platform, sorting, watchlistOnly)
    }

    // Fully combined state flow for filtered, searched, and sorted list
    val uiState: StateFlow<MovieUiState> = combine(
        repository.allMovies,
        filterFlow
    ) { movies, filter ->
        // Direct watchlist flow swap on watchlist toggle change
        val baseList = if (filter.watchlistOnly) {
            movies.filter { it.isOnWatchlist }
        } else {
            movies
        }

        val filtered = baseList.filter { movie ->
            val matchQuery = movie.title.contains(filter.query, ignoreCase = true) ||
                    movie.synopsis.contains(filter.query, ignoreCase = true)
            
            val matchLanguage = if (filter.lang == "All") {
                true
            } else {
                movie.languages.split(",").map { it.trim().lowercase() }
                    .contains(filter.lang.lowercase())
            }

            val matchPlatform = if (filter.platform == "All") {
                true
            } else {
                movie.ottPlatforms.split(",").map { it.trim().lowercase() }
                    .contains(filter.platform.lowercase())
            }

            matchQuery && matchLanguage && matchPlatform
        }

        val sorted = when (filter.sorting) {
            "IMDb Score" -> filtered.sortedByDescending { it.ratingImdb }
            "Letterboxd" -> filtered.sortedByDescending { it.ratingLetterboxd }
            "Metacritic" -> filtered.sortedByDescending { it.ratingMetacritic }
            "Release Year" -> filtered.sortedByDescending { it.year }
            "Title (A-Z)" -> filtered.sortedBy { it.title.lowercase() }
            else -> filtered
        }

        MovieUiState(movies = sorted)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MovieUiState()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectLanguage(lang: String) {
        _selectedLanguage.value = lang
    }

    fun selectPlatform(platform: String) {
        _selectedPlatform.value = platform
    }

    fun setSortBy(sorting: String) {
        _sortBy.value = sorting
    }

    fun toggleWatchlistOnly() {
        _watchlistOnly.value = !_watchlistOnly.value
    }

    fun selectMovie(movie: Movie?) {
        _selectedMovie.value = movie
    }

    fun clearAiError() {
        _aiSearchError.value = null
    }

    fun setCustomApiKey(key: String) {
        _customApiKey.value = key
    }

    fun toggleWatchlist(movie: Movie) {
        viewModelScope.launch {
            repository.toggleWatchlist(movie.title, movie.isOnWatchlist)
            // Keep selected movie references synchronized in active views
            if (_selectedMovie.value?.title == movie.title) {
                _selectedMovie.value = _selectedMovie.value?.copy(isOnWatchlist = !movie.isOnWatchlist)
            }
        }
    }

    fun insertManualMovie(movie: Movie) {
        viewModelScope.launch {
            repository.insertMovie(movie)
        }
    }

    fun deleteMovie(movie: Movie) {
        viewModelScope.launch {
            repository.deleteMovie(movie)
            if (_selectedMovie.value?.title == movie.title) {
                _selectedMovie.value = null
            }
        }
    }

    fun searchAndAddMovieWithAi(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            _isLoading.value = true
            _aiSearchError.value = null
            try {
                val apiKeyOverride = _customApiKey.value.trim().ifBlank { null }
                val movie = repository.searchMovieWithGemini(title, apiKeyOverride)
                _selectedMovie.value = movie
                _searchQuery.value = "" // clear search, focus on generated detail
            } catch (e: Exception) {
                _aiSearchError.value = e.localizedMessage ?: "Failed to retrieve or parse movie data."
            } finally {
                _isLoading.value = false
            }
        }
    }
}

data class MovieUiState(
    val movies: List<Movie> = emptyList()
)

data class MovieFilter(
    val query: String,
    val lang: String,
    val platform: String,
    val sorting: String,
    val watchlistOnly: Boolean
)

