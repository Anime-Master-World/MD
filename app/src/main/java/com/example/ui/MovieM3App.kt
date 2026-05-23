@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.Movie

// Cinematic Palette
val ObsidianBg = Color(0xFF0C0C0E)
val CardSurface = Color(0xFF16161C)
val ImdbGold = Color(0xFFF5C518)
val RottenTomatoRed = Color(0xFFFF3E55)
val MetacriticGreen = Color(0xFF66CC33)
val LetterboxdOrange = Color(0xFFFF8200)
val ElectricBlue = Color(0xFF1E88E5)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieM3App(
    viewModel: MovieViewModel,
    modifier: Modifier = Modifier
) {
    val moviesState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val selectedPlatform by viewModel.selectedPlatform.collectAsStateWithLifecycle()
    val sortBy by viewModel.sortBy.collectAsStateWithLifecycle()
    val watchlistOnly by viewModel.watchlistOnly.collectAsStateWithLifecycle()
    val selectedMovie by viewModel.selectedMovie.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val aiSearchError by viewModel.aiSearchError.collectAsStateWithLifecycle()
    val customApiKey by viewModel.customApiKey.collectAsStateWithLifecycle()

    var showAddMovieDialog by remember { mutableStateOf(false) }
    var showApiKeyDialog by remember { mutableStateOf(false) }

    // Aggregate filters metadata directly from all movies to remain organic
    val languagesList = listOf("All", "English", "Hindi", "Tamil", "Telugu", "Kannada", "Malayalam", "Spanish", "French", "Japanese", "German")
    val platformsList = listOf("All", "Netflix", "Prime Video", "Disney+ Hotstar", "Max", "Apple TV", "SonyLIV", "ZEE5", "Paramount+")

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        topBar = {
            Column(
                modifier = Modifier
                    .background(ObsidianBg)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Header Brand Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ImdbGold)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "CINE",
                                color = ObsidianBg,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "DUBS",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.SansSerif
                        )
                    }

                    Row {
                        IconButton(
                            onClick = { showApiKeyDialog = true },
                            modifier = Modifier.testTag("key_settings_button")
                        ) {
                            Icon(
                                imageVector = if (customApiKey.isBlank()) Icons.Outlined.VpnKey else Icons.Filled.VpnKey,
                                contentDescription = "AI settings link",
                                tint = if (customApiKey.isBlank()) Color.Gray else ImdbGold
                            )
                        }
                        IconButton(
                            onClick = { showAddMovieDialog = true },
                            modifier = Modifier.testTag("add_custom_movie_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add custom record",
                                tint = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Search Box with dual search and AI triggers
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_field_movie"),
                    placeholder = { Text("Search catalog...", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ImdbGold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedLabelColor = ImdbGold,
                        unfocusedLabelColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search input logo",
                            tint = Color.Gray
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = { viewModel.searchAndAddMovieWithAi(searchQuery) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ImdbGold),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier
                                        .height(32.dp)
                                        .testTag("ai_globe_search_trigger"),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "AI search",
                                        tint = ObsidianBg,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("AI Find", color = ObsidianBg, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear inquiry text",
                                        tint = Color.Gray
                                    )
                                }
                            }
                        }
                    },
                    singleLine = true
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.toggleWatchlistOnly() },
                containerColor = if (watchlistOnly) ImdbGold else CardSurface,
                contentColor = if (watchlistOnly) ObsidianBg else Color.White,
                modifier = Modifier.testTag("watchlist_toggle_fab")
            ) {
                Icon(
                    imageVector = if (watchlistOnly) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Show Watchlist"
                )
            }
        }
    ) { contentPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
                .padding(contentPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                // Carousel or list selection titles
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (watchlistOnly) "⭐ MY WATCHLIST" else "🍿 POPULAR MOVIES",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    
                    if (moviesState.movies.isNotEmpty()) {
                        Text(
                            text = "${moviesState.movies.size} titles match",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                }

                // Filtering & Sorting Section (Horizontally Scrolling chips)
                FilterSection(
                    languages = languagesList,
                    selectedLanguage = selectedLanguage,
                    onLanguageSelected = { viewModel.selectLanguage(it) },
                    platforms = platformsList,
                    selectedPlatform = selectedPlatform,
                    onPlatformSelected = { viewModel.selectPlatform(it) },
                    sortByList = listOf("IMDb Score", "Letterboxd", "Metacritic", "Release Year", "Title (A-Z)"),
                    selectedSortBy = sortBy,
                    onSortBySelected = { viewModel.setSortBy(it) }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // AI Search loading frame
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSurface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = ImdbGold, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Gemini is scanning production databases...",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Assembling ratings, audio dub info, and official release dates",
                                    color = Color.Gray,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }

                // AI Custom search error visual status
                if (aiSearchError != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = RottenTomatoRed.copy(alpha = 0.15f)),
                        border = BorderStroke(1.dp, RottenTomatoRed),
                        shape = RoundedCornerShape(12.dp)
                      ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Error, "Error icon", tint = RottenTomatoRed)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("AI Lookup Notice", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.weight(1f))
                                IconButton(onClick = { viewModel.clearAiError() }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Close, "Dismiss Error", tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = aiSearchError ?: "",
                                color = Color.LightGray,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Double check your custom API Key is set by tapping the key icon in the header.",
                                color = ImdbGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Empty States handling
                if (moviesState.movies.isEmpty()) {
                    EmptyStateView(
                        isWatchlist = watchlistOnly,
                        queryActive = searchQuery.isNotBlank() || selectedLanguage != "All" || selectedPlatform != "All",
                        onClearFilters = {
                            viewModel.setSearchQuery("")
                            viewModel.selectLanguage("All")
                            viewModel.selectPlatform("All")
                        },
                        onAiSearch = { viewModel.searchAndAddMovieWithAi(searchQuery) },
                        searchQuery = searchQuery
                    )
                } else {
                    // Movies grid
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 155.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        contentPadding = PaddingValues(bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(moviesState.movies) { movie ->
                            MovieGridItem(
                                movie = movie,
                                onClick = { viewModel.selectMovie(movie) },
                                onWatchlistToggle = { viewModel.toggleWatchlist(movie) }
                            )
                        }
                    }
                }
            }

            // Animated Overlay Sheet for expanded single movie specs
            AnimatedVisibility(
                visible = selectedMovie != null,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(dampingRatio = 0.82f)
                ) + fadeIn(),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = spring(dampingRatio = 0.82f)
                ) + fadeOut(),
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding() // Keep clear of system gesture bars
            ) {
                selectedMovie?.let { movie ->
                    MovieDetailSheet(
                        movie = movie,
                        onClose = { viewModel.selectMovie(null) },
                        onWatchlistToggle = { viewModel.toggleWatchlist(movie) },
                        onDeleteMovie = {
                            viewModel.deleteMovie(movie)
                        }
                    )
                }
            }
        }
    }

    // Modal forms
    if (showAddMovieDialog) {
        AddMovieDialog(
            onDismiss = { showAddMovieDialog = false },
            onSubmit = { customMovie ->
                viewModel.insertManualMovie(customMovie)
                showAddMovieDialog = false
            }
        )
    }

    if (showApiKeyDialog) {
        ApiKeyDialog(
            currentKey = customApiKey,
            onDismiss = { showApiKeyDialog = false },
            onSave = { key ->
                viewModel.setCustomApiKey(key)
                showApiKeyDialog = false
            }
        )
    }
}

@Composable
fun FilterSection(
    languages: List<String>,
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit,
    platforms: List<String>,
    selectedPlatform: String,
    onPlatformSelected: (String) -> Unit,
    sortByList: List<String>,
    selectedSortBy: String,
    onSortBySelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        // Languages Row
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Translate, "Dub filter icon", tint = Color.Gray, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Audio Dub:", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(languages) { lang ->
                    FilterChip(
                        selected = selectedLanguage == lang,
                        onClick = { onLanguageSelected(lang) },
                        label = { Text(lang, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ImdbGold,
                            selectedLabelColor = ObsidianBg,
                            containerColor = CardSurface,
                            labelColor = Color.LightGray
                        ),
                        border = if (selectedLanguage == lang) null else BorderStroke(1.dp, Color.DarkGray)
                    )
                }
            }
        }

        // Platforms Row
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Tv, "OTT filter icon", tint = Color.Gray, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("OTT Host:", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(platforms) { plat ->
                    FilterChip(
                        selected = selectedPlatform == plat,
                        onClick = { onPlatformSelected(plat) },
                        label = { Text(plat, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = Color.White,
                            containerColor = CardSurface,
                            labelColor = Color.LightGray
                        ),
                        border = if (selectedPlatform == plat) null else BorderStroke(1.dp, Color.DarkGray)
                    )
                }
            }
        }

        // Sort Selection Row
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.TrendingUp, "Sorting index icon", tint = Color.Gray, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Sort By:", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(sortByList) { sort ->
                    FilterChip(
                        selected = selectedSortBy == sort,
                        onClick = { onSortBySelected(sort) },
                        label = { Text(sort, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color.DarkGray,
                            selectedLabelColor = ImdbGold,
                            containerColor = CardSurface,
                            labelColor = Color.LightGray
                        ),
                        border = if (selectedSortBy == sort) null else BorderStroke(1.dp, Color.DarkGray)
                    )
                }
            }
        }
    }
}

@Composable
fun MovieGridItem(
    movie: Movie,
    onClick: () -> Unit,
    onWatchlistToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(290.dp)
            .clickable { onClick() }
            .testTag("movie_item_card_${movie.title.replace(" ", "_")}"),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top fraction: original production thumbnail poster
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.8f)
                        .background(Color.Black)
                ) {
                    if (movie.posterUrl.isNotBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(movie.posterUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = "${movie.title} original poster",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            error = painterResource(id = android.R.drawable.ic_menu_report_image)
                        )
                    } else {
                        // High fidelity gradient placeholder if missing thumbnail
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .drawBehind {
                                    drawRect(
                                        Brush.verticalGradient(
                                            colors = listOf(ElectricBlue.copy(alpha = 0.4f), ObsidianBg)
                                        )
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Movie, "No poster icon", tint = Color.Gray, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    movie.title,
                                    color = Color.LightGray,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                        }
                    }

                    // Floating Mini IMDb star rating badge on poster
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Black.copy(alpha = 0.75f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating symbol",
                            tint = ImdbGold,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (movie.ratingImdb > 0) movie.ratingImdb.toString() else "N/A",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Bottom fraction: specifications info
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.2f)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = movie.title,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = movie.year.toString(),
                                color = Color.Gray,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color.DarkGray)
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = movie.theatricalReleaseDate.split(",").lastOrNull()?.trim() ?: "Theatrical",
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Available audio dubs summary block
                    Column {
                        Text(
                            text = "AUDIO DUBS:",
                            color = ImdbGold,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = movie.languages,
                            color = Color.LightGray,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Platforms indicator log
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (movie.ottPlatforms.contains("Netflix", ignoreCase = true)) "Netflix"
                                else if (movie.ottPlatforms.contains("Prime", ignoreCase = true)) "Prime"
                                else if (movie.ottPlatforms.contains("Disney", ignoreCase = true)) "Disney+"
                                else movie.ottPlatforms.split(",").firstOrNull() ?: "OTT",
                            color = Color.Gray,
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(0.7f)
                        )
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(ElectricBlue.copy(alpha = 0.15f))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "OTT: " + (movie.ottReleaseDate.split(",").lastOrNull()?.trim() ?: "Ready"),
                                color = ElectricBlue,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Top-Right bookmark option
            IconButton(
                onClick = { onWatchlistToggle() },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .testTag("bookmark_toggle_${movie.title.replace(" ", "_")}")
            ) {
                Icon(
                    imageVector = if (movie.isOnWatchlist) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Save to watchlist logo",
                    tint = if (movie.isOnWatchlist) ImdbGold else Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun MovieDetailSheet(
    movie: Movie,
    onClose: () -> Unit,
    onWatchlistToggle: () -> Unit,
    onDeleteMovie: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.91f)
            .testTag("movie_detail_sheet_overlay"),
        color = ObsidianBg,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        border = BorderStroke(1.dp, Color.DarkGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Drag handle visually centering slate
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp, 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.DarkGray)
                )
            }

            // Top Hero Image section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(Color.Black)
            ) {
                if (movie.posterUrl.isNotBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(movie.posterUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Full width poster banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                    )
                }

                // Cinematic bottom alpha gradient shade
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, ObsidianBg)
                            )
                        )
                )

                // Floating Action controllers over sheet
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.ArrowBack, "Back Arrow button", tint = Color.White)
                    }

                    Row {
                        IconButton(
                            onClick = onWatchlistToggle,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.Black.copy(alpha = 0.6f))
                                .testTag("details_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (movie.isOnWatchlist) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Watchlist save",
                                tint = if (movie.isOnWatchlist) ImdbGold else Color.White
                            )
                        }
                        
                        // Show Delete option only for custom/user created AI movies
                        if (movie.isUserCreated) {
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = onDeleteMovie,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.Black.copy(alpha = 0.6f))
                            ) {
                                Icon(Icons.Default.Delete, "Remove movie info", tint = RottenTomatoRed)
                            }
                        }
                    }
                }

                // Floating Title over banner edge
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(ImdbGold)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "MOVIE",
                                color = ObsidianBg,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = movie.year.toString(),
                            color = Color.LightGray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = movie.title,
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 32.sp
                    )
                }
            }

            // Core Layout specifications
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Synopsis Card section
                Text(
                    text = "SYNOPSIS",
                    color = ImdbGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = movie.synopsis,
                    color = Color.LightGray,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                Divider(modifier = Modifier.padding(vertical = 16.dp), color = Color.DarkGray)

                // Famous Ratings Panel (IMDb, RT, Metacritic, Letterboxd)
                Text(
                    text = "FAMOUS RATING MARKS",
                    color = ImdbGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // IMDb Rating
                    RatingBlock(
                        logo = {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(ImdbGold)
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text("IMDb", color = ObsidianBg, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        },
                        scoreStr = "${movie.ratingImdb}/10",
                        label = "Famous IMDb Score"
                    )

                    // Rotten Tomatoes
                    RatingBlock(
                        logo = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🍅", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("RT", color = RottenTomatoRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        },
                        scoreStr = movie.ratingRottenTomatoes,
                        label = "Tomatometer"
                    )

                    // Metacritic
                    RatingBlock(
                        logo = {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(
                                        if (movie.ratingMetacritic >= 61) MetacriticGreen
                                        else if (movie.ratingMetacritic >= 40) Color.Yellow
                                        else Color.Red
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "M",
                                    color = Color.Black,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        scoreStr = "${movie.ratingMetacritic}/100",
                        label = "Metascore"
                    )

                    // Letterboxd
                    RatingBlock(
                        logo = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🟢", fontSize = 10.sp, color = LetterboxdOrange)
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("LB", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        },
                        scoreStr = "${movie.ratingLetterboxd}/5",
                        label = "Letterboxd"
                    )
                }

                Divider(modifier = Modifier.padding(vertical = 16.dp), color = Color.DarkGray)

                // Availability Audio Dub channels
                Text(
                    text = "AVAILABLE AUDIO DUBS",
                    color = ImdbGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    movie.languages.split(",").map { it.trim() }.forEach { lang ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CardSurface)
                                .border(1.dp, Color.DarkGray, RoundedCornerShape(6.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Speaker sound wave logo icon",
                                    tint = ImdbGold,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = lang, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 16.dp), color = Color.DarkGray)

                // Release Matrix
                Text(
                    text = "RELEASE MATRIX & STREAM HOSTS",
                    color = ImdbGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Theatrical Panel
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Icon(Icons.Default.ConfirmationNumber, "Theatrical film stamp logo icon", tint = ImdbGold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Theatrical Release", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(movie.theatricalReleaseDate, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    // OTT Panel
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Icon(Icons.Default.LiveTv, "Stream smart casting signal icon", tint = ElectricBlue)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("OTT Platform Release", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(movie.ottReleaseDate, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Streaming platforms list cards details
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ElectricBlue.copy(alpha = 0.15f))
                                .padding(8.dp)
                        ) {
                            Icon(Icons.Default.Tv, "Television", tint = ElectricBlue)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("STREAM CHANNELS (OTT):", color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = movie.ottPlatforms,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun RatingBlock(
    logo: @Composable () -> Unit,
    scoreStr: String,
    label: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color.DarkGray)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            logo()
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = scoreStr,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                color = Color.Gray,
                fontSize = 8.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun EmptyStateView(
    isWatchlist: Boolean,
    queryActive: Boolean,
    onClearFilters: () -> Unit,
    onAiSearch: () -> Unit,
    searchQuery: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isWatchlist) Icons.Outlined.BookmarkBorder else Icons.Outlined.MovieFilter,
                contentDescription = "Nothing found icon logo background representation",
                tint = Color.DarkGray,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isWatchlist) "Your Watchlist is Empty" else "No matching movies found",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isWatchlist) "Bookmark movies using the ribbon icon to track their dub releases!"
                       else "Try adjusting your dub search keywords or filters.",
                color = Color.Gray,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            
            if (queryActive) {
                Spacer(modifier = Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onClearFilters,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                    ) {
                        Text("Reset Filters")
                    }
                    
                    if (searchQuery.isNotBlank()) {
                        Button(
                            onClick = onAiSearch,
                            colors = ButtonDefaults.buttonColors(containerColor = ImdbGold)
                        ) {
                            Icon(Icons.Default.AutoAwesome, "AI", tint = ObsidianBg, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ask Gemini: \"$searchQuery\"", color = ObsidianBg)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable FlowRowScope.() -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement,
        content = content
    )
}

// User-Defined dialog models
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMovieDialog(
    onDismiss: () -> Unit,
    onSubmit: (Movie) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var yearStr by remember { mutableStateOf("") }
    var synopsis by remember { mutableStateOf("") }
    var posterUrl by remember { mutableStateOf("") }
    var theatricalReleaseDate by remember { mutableStateOf("") }
    var ottReleaseDate by remember { mutableStateOf("") }
    var ottPlatforms by remember { mutableStateOf("") }
    var languages by remember { mutableStateOf("") }
    var ratingImdb by remember { mutableStateOf("") }
    var ratingRottenTomatoes by remember { mutableStateOf("") }
    var ratingMetacritic by remember { mutableStateOf("") }
    var ratingLetterboxd by remember { mutableStateOf("") }
    
    var validationError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(16.dp),
            color = CardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Text(
                    text = "Add Custom Movie Record",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Create an active listing with custom ratings and audio formats.",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (validationError) {
                    Text("Please input Title, Year, and valid Dub formats.", color = RottenTomatoRed, fontSize = 11.sp, modifier = Modifier.padding(bottom = 6.dp))
                }

                val textFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ImdbGold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedLabelColor = ImdbGold,
                    unfocusedLabelColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )

                // Title & Year Row
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Movie Title (Required)") },
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = yearStr,
                        onValueChange = { yearStr = it },
                        label = { Text("Year") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = textFieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ratingImdb,
                        onValueChange = { ratingImdb = it },
                        label = { Text("IMDb (0-10)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = textFieldColors,
                        modifier = Modifier.weight(1.2f)
                    )
                }
                
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = synopsis,
                    onValueChange = { synopsis = it },
                    label = { Text("Plot Summary") },
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = posterUrl,
                    onValueChange = { posterUrl = it },
                    label = { Text("Original Poster URL (Thumbnail)") },
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = languages,
                    onValueChange = { languages = it },
                    label = { Text("Available Dubs (e.g. English, Hindi, Tamil)") },
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))

                // Theatrical vs OTT release and host
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = theatricalReleaseDate,
                        onValueChange = { theatricalReleaseDate = it },
                        label = { Text("Theater Date") },
                        colors = textFieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ottReleaseDate,
                        onValueChange = { ottReleaseDate = it },
                        label = { Text("OTT Date") },
                        colors = textFieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = ottPlatforms,
                    onValueChange = { ottPlatforms = it },
                    label = { Text("OTT Hosts (e.g. Netflix, Prime Video)") },
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(6.dp))

                // Famous Ratings additions (Rotten Tomatoes, Metascore, Letterboxd)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = ratingRottenTomatoes,
                        onValueChange = { ratingRottenTomatoes = it },
                        label = { Text("RT %") },
                        colors = textFieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ratingMetacritic,
                        onValueChange = { ratingMetacritic = it },
                        label = { Text("Meta %") },
                        colors = textFieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ratingLetterboxd,
                        onValueChange = { ratingLetterboxd = it },
                        label = { Text("LB Score") },
                        colors = textFieldColors,
                        modifier = Modifier.weight(1.2f)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val parsedYear = yearStr.toIntOrNull() ?: 2024
                            val dubFormats = languages.ifBlank { "English" }
                            if (title.isBlank()) {
                                validationError = true
                            } else {
                                val movie = Movie(
                                    title = title,
                                    year = parsedYear,
                                    synopsis = synopsis.ifBlank { "No synopsis added." },
                                    posterUrl = posterUrl,
                                    theatricalReleaseDate = theatricalReleaseDate.ifBlank { "Unknown" },
                                    ottReleaseDate = ottReleaseDate.ifBlank { "Unknown" },
                                    ottPlatforms = ottPlatforms.ifBlank { "Unavailable" },
                                    languages = dubFormats,
                                    ratingImdb = ratingImdb.toDoubleOrNull() ?: 0.0,
                                    ratingRottenTomatoes = if (ratingRottenTomatoes.contains("%")) ratingRottenTomatoes else "$ratingRottenTomatoes%",
                                    ratingMetacritic = ratingMetacritic.toIntOrNull() ?: 0,
                                    ratingLetterboxd = ratingLetterboxd.toDoubleOrNull() ?: 0.0,
                                    isUserCreated = true,
                                    isOnWatchlist = false
                                )
                                onSubmit(movie)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ImdbGold)
                    ) {
                        Text("Add Cinema", color = ObsidianBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Api Key injection dialog
@Composable
fun ApiKeyDialog(
    currentKey: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var keyText by remember { mutableStateOf(currentKey) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, "AI Settings", tint = ImdbGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Gemini AI Search Configuration", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Insert your Google Gemini API Key below to scan online movie repositories. This ensures you can dynamically pull dub tracks and dates for ANY movie not cached locally!",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = keyText,
                    onValueChange = { keyText = it },
                    placeholder = { Text("AI Studio Gemini Key", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ImdbGold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedLabelColor = ImdbGold,
                        unfocusedLabelColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = { onSave(keyText) },
                        colors = ButtonDefaults.buttonColors(containerColor = ImdbGold)
                    ) {
                        Text("Save Access config", color = ObsidianBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
