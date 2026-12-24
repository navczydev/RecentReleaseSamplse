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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.recentreleasesamplse.ui.theme.RecentReleaseSamplseTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun M3ExpandedSearchBarScreen(
    recentSearches: List<String>,
    searchResults: List<String>,
    onSearchAction: (String) -> Unit
) {
    val searchBarState = rememberSearchBarState()
    val textFieldState = rememberTextFieldState()
    val scope = rememberCoroutineScope()

    // Track whether a search was explicitly triggered via keyboard Action
    var hasSearched by remember { mutableStateOf(false) }
    val currentQuery = textFieldState.text.toString()

    // Reset search result state if the user completely clears the text field
    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text }.collect { text ->
            if (text.isEmpty()) {
                hasSearched = false
            }
        }
    }

    // Define the shared InputField used by both collapsed and expanded states
    val inputField = @Composable {
        SearchBarDefaults.InputField(
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            placeholder = { Text("Search...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
            trailingIcon = {
                // Dynamically show the close button only if there is text in the search bar
                AnimatedVisibility(
                    visible = currentQuery.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    IconButton(
                        onClick = {
                            textFieldState.clearText()
                            hasSearched = false // Instantly resets back to initial content state
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search text"
                        )
                    }
                }
            },
            onSearch = {
                if (currentQuery.trim().length >= 3) {
                    hasSearched = true
                    onSearchAction(currentQuery)
                    // Optional: Close the search view if desired
//                     scope.launch { searchBarState.animateToCollapsed() }
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
           // .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        // 1. The collapsed bar anchor sitting on the base page layout
        SearchBar(
            state = searchBarState,
            inputField = inputField
        )

        // 2. The explicit fullscreen expansion overlay
        ExpandedFullScreenSearchBar(
            state = searchBarState,
            inputField = inputField
        ) {
            // --- EXPANDED SEARCH VIEW CONTENT ---
            when {
                // Scenario 1: User is actively typing but hasn't reached 3 characters
                currentQuery.isNotEmpty() && currentQuery.length < 3 -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Type minimum 3 characters to start search",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Scenario 2: Search was triggered via Keyboard Action and we have results
                hasSearched && currentQuery.length >= 3 -> {
                    if (searchResults.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No results found", style = MaterialTheme.typography.bodyLarge)
                        }
                    } else {
                        Surface(modifier =
                            Modifier.padding(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                        ) {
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
                }

                // Scenario 3: Query is empty and Recent Searches exist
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

                // Scenario 4: Query is empty and NO Recent Searches exist (Default Empty View)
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
}


@Preview
@Composable
private fun SearchBarPreview() {
    RecentReleaseSamplseTheme {
        M3ExpandedSearchBarScreen(
            recentSearches = listOf("Recent Search 1", "Recent Search 2", "Recent Search 3"),
            searchResults = listOf("Search Result 1", "Search Result 2", "Search Result 3"),
            onSearchAction = {}
        )
    }

}