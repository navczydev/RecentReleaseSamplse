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
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun M3FloatingSearchBarScreen(
    recentSearches: List<String>,
    searchResults: List<String>,
    onSearchAction: (String) -> Unit
) {
    val searchBarState = rememberSearchBarState()
    val textFieldState = rememberTextFieldState()
    val scope = rememberCoroutineScope()

    val isCollapsed = searchBarState.currentValue == SearchBarValue.Collapsed

    var hasSearched by remember { mutableStateOf(false) }
    val currentQuery = textFieldState.text.toString()

    // 1. Completely hide the default M3 divider line under the expanded text block
    val customColors = SearchBarDefaults.colors(
        dividerColor = Color.Transparent
    )

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text }.collect { text ->
            if (text.isEmpty()) hasSearched = false
        }
    }

    // 2. Build the shared InputField configuration
    val inputField = @Composable {
        SearchBarDefaults.InputField(
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            // Customize text colors to hide the blinking cursor dynamically
            colors = SearchBarDefaults.inputFieldColors(
                cursorColor = if (isCollapsed) Color.Transparent else MaterialTheme.colorScheme.primary,
            ),
            placeholder = { Text("Search...") },
            leadingIcon = {
                // Smoothly switch from Search magnifying glass to a Back Arrow when expanded
                if (searchBarState.currentValue == SearchBarValue.Expanded) {
                    IconButton(
                        onClick =
                            {
                                scope.launch {
                                    textFieldState.clearText()
                                    searchBarState.animateToCollapsed()
                                }
                            }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back Navigation"
                        )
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
                    IconButton(
                        onClick = {
                            textFieldState.clearText()
                            hasSearched = false
                        }
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search text")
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

    // Your Screen Base Layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        // --- 1ST PAGE EMBEDDED SURFACE SEARCH BAR ---
        // This component acts like a stylish button on your 1st page content area
        SearchBar(
            state = searchBarState,
            inputField = inputField,
            modifier = Modifier.fillMaxWidth()
        )

        // The regular main body of your 1st page goes below this line
        Text(
            text = "Welcome to the home feed. The search bar above behaves like a native component entry point.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 16.dp)
        )
    }

    // --- OVERLAY FULLSCREEN SEARCH STATE CONTAINER ---
    // When searchBarState expands, this component mounts full-screen over the base layout
    ExpandedFullScreenSearchBar(
        state = searchBarState,
        inputField = inputField,
        colors = customColors
    ) {
        // --- CONDITIONAL VIEW CONTENT ---
        when {
            // Requirement A: Typing but under 3 characters
            currentQuery.isNotEmpty() && currentQuery.length < 3 -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Type minimum 3 characters to start search",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Requirement B: Search explicit hit via keyboard action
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

            // Requirement C: Empty string input with existing history items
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
                                leadingContent = {
                                    Icon(
                                        Icons.Default.History,
                                        contentDescription = null
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Requirement D: Empty string input with NO history items (Default state)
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
