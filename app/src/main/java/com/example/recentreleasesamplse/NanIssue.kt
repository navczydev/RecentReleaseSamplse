package com.example.recentreleasesamplse

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun MyCustomCard(
    modifier: Modifier = Modifier,
    // Innocent default parameter backed by Float.NaN
    cardWidth: Dp = Dp.Unspecified
) {
    SideEffect {
        Log.d("ComposeTracker", "MyCustomCard recomposed!")
    }

    Box(
        modifier = modifier
            .background(Color.LightGray)
            .padding(16.dp)
            .then(if (cardWidth != Dp.Unspecified) Modifier.width(cardWidth) else Modifier)
    ) {
        Text("I am a static card component")
    }
}


@Preview
@Composable
fun ParentProfileScreen() {
    var username by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Typing here forces this parent screen block to recompose
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Enter Username") }
        )

        Text("Typed: $username")

        // 2. We pass the default argument implicitly.
        // On Compose <= 1.12.1, this call site fails its structural check
        // every time you type a letter, completely dropping its skipping optimization!
        MyCustomCard(cardWidth = Dp.Unspecified)
    }
}
