package com.example.recentreleasesamplse

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AppBarWithSearch
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * Defines where the unexpanded Search Bar anchor sits visually.
 */
enum class SearchBarMode {
    /** Sits as a floating/pill-shaped card inside the page layout content. */
    InlineCard,
    /** Integrates directly at the top of the page acting as a standard Top App Bar. */
    Toolbar
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDesignSystemSearchBar(
    modifier: Modifier = Modifier,
    mode: SearchBarMode = SearchBarMode.InlineCard,
    placeholderText: String = "Search...",
    recentSearches: List<String> = emptyList(),
    searchResults: List<String> = emptyList(),
    onSearchAction: (String) -> Unit = {},
    // Expose states to allow host screens to drive data loading if needed
    searchBarState: SearchBarState = rememberSearchBarState(),
    textFieldState: TextFieldState = rememberTextFieldState(),
    navigationIcon: @Composable () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var hasSearched by remember { mutableStateOf(false) }
    val currentQuery = textFieldState.text.toString()
    val isCollapsed = searchBarState.currentValue == SearchBarValue.Collapsed

    // Automatically reset search validation states if the input is emptied
    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text }.collect { text ->
            if (text.isEmpty()) hasSearched = false
        }
    }

    // Shared Input Field definition across all anchor placements
    val inputField = @Composable {
        SearchBarDefaults.InputField(
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            placeholder = { Text(placeholderText) },
            colors = SearchBarDefaults.inputFieldColors(
                cursorColor = if (isCollapsed) Color.Transparent else MaterialTheme.colorScheme.primary
            ),
            leadingIcon = {
                if (searchBarState.currentValue == SearchBarValue.Expanded) {
                    IconButton(onClick = { scope.launch { searchBarState.animateToCollapsed() } }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                } else {
                    Icon(Icons.Default.Search, contentDescription = "Search Icon")
                }
            },
            trailingIcon = {
                AnimatedVisibility(
                    visible = currentQuery.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    IconButton(onClick = {
                        textFieldState.clearText()
                        hasSearched = false
                    }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear")
                    }
                }
            },
            onSearch = {
                if (currentQuery.trim().length >= 3) {
                    hasSearched = true
                    onSearchAction(currentQuery)
                }
            }
        )
    }

    // Custom colors to strip out the native line divider underneath the input bar
    val customColors = SearchBarDefaults.colors(dividerColor = Color.Transparent)

    // Render the layout anchor structurally based on your chosen design mode
    when (mode) {
        SearchBarMode.InlineCard -> {
            SearchBar(
                state = searchBarState,
                inputField = inputField,
                modifier = modifier.fillMaxWidth()
            )
        }
        SearchBarMode.Toolbar -> {
            AppBarWithSearch(
                state = searchBarState,
                inputField = inputField,
                navigationIcon = navigationIcon,
                modifier = modifier
            )
        }
    }

    // Shared Expanded Overlay overlay logic (Identical content requirements across all features)
    ExpandedFullScreenSearchBar(
        state = searchBarState,
        inputField = inputField,
        colors = customColors
    ) {
        when {
            // Requirement 1: Typing indicator threshold check
            currentQuery.isNotEmpty() && currentQuery.length < 3 -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Type minimum 3 characters to start search",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Requirement 2: Explicit Search execution yields results block
            hasSearched && currentQuery.length >= 3 -> {
                if (searchResults.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No results found", style = MaterialTheme.typography.bodyLarge)
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(searchResults) { result ->
                            ListItem(
                                headlineContent = { Text(result) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Requirement 3: History display fallback
            currentQuery.isEmpty() && recentSearches.isNotEmpty() -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = "Recent Search",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    LazyColumn {
                        items(recentSearches) { historyItem ->
                            ListItem(
                                headlineContent = { Text(historyItem) },
                                leadingContent = { Icon(Icons.Default.History, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Requirement 4: Pure empty visual fallback base
            else -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }
}


