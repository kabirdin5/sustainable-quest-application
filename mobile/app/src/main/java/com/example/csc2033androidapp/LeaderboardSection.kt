package com.example.csc2033androidapp

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import io.ktor.client.call.*
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

// Represents a single leaderboard entry.  Added Serializable for network calls
@Serializable
data class LeaderboardEntry(
    val name: String,
    val score: Int,
    val profilePictureResId: Int = R.drawable.profile_icon // Default value
)

@Composable
fun LeaderboardScreen(navController: NavHostController) {
    // State to hold the leaderboard data.  Now it is a list of LeaderboardEntry
    var leaderboardData by remember { mutableStateOf<List<LeaderboardEntry>>(emptyList()) }
    val coroutineScope = rememberCoroutineScope()

    // Fetch leaderboard data from the server
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                // Perform a GET request to retrieve the leaderboard data
                val response: HttpResponse = httpClient.get("http://ec2-54-165-7-140.compute-1.amazonaws.com/leaderboard") // Corrected route
                val fetchedLeaderboard: JsonArray = response.body() // Change to JsonArray

                // Map the raw data to the LeaderboardEntry data class
                leaderboardData = fetchedLeaderboard.map { jsonElement ->
                    val entry = jsonElement.jsonObject
                    LeaderboardEntry(
                        name = entry["username"]?.jsonPrimitive?.content ?: "Unknown", // Handle null
                        score = entry["points"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0, // Handle null and non-numeric
                        // profilePictureResId is defaulted, you might need to add logic if your backend provides image URLs
                    )
                }
                Log.d("LeaderboardScreen", "Fetched leaderboard data: $leaderboardData")

            } catch (e: Exception) {
                // Handle errors, and update the UI to show the error.
                Log.e("LeaderboardScreen", "Failed to load leaderboard: ${e.message}", e)
                leaderboardData = listOf(LeaderboardEntry("Error", 0)) // Set a default error state
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF9CCFFF)) // Set background color for the leaderboard screen.
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 24.dp)
                .align(Alignment.Center)
                .fillMaxWidth(0.9f),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFD5E1FF),
            tonalElevation = 2.dp,
        ) {
            Column(Modifier.padding(16.dp)) {
                // Title section for the leaderboard.
                Text(
                    "Leaderboard",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                // Display each leaderboard entry.
                LazyColumn {
                    items(leaderboardData) { entry ->
                        LeaderboardEntryItem(entry = entry)
                    }
                }
            }
        }
        // Exit button positioned at the top right.
        IconButton(
            onClick = {
                // Navigate back to the map screen.
                navController.navigate(Routes.mapScreen)
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.dp, end = 8.dp)
                .size(48.dp)
                .background(Color(0xFFDEE7E4), shape = CircleShape)
                .padding(4.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.cross_circle),
                contentDescription = "Exit Button",
            )
        }
    }
}


@Composable
fun LeaderboardEntryItem(entry: LeaderboardEntry) {
    // A card to represent a single leaderboard item
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Displays the profile picture
            Image(
                painter = painterResource(id = entry.profilePictureResId),
                contentDescription = "Profile Picture for ${entry.name}",
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(10.dp))

            // Display the player's name
            Text(
                entry.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )

            Spacer(Modifier.width(16.dp))

            // Display the player's score
            Text(
                entry.score.toString(),
                color = Color(0xFF000000),
            )
        }
    }
}

