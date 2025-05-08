package com.example.csc2033androidapp

// ...existing imports...
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController

// Represents a single leaderboard entry.
data class LeaderboardEntry(
    val name: String,
    val score: Int,
    val profilePictureResId: Int
)

@Composable
fun LeaderboardScreen(navController: NavHostController) {
    // Generate sample leaderboard data.
    val leaderboardData = (1..20).map { i ->
        LeaderboardEntry(
            name = "Player$i",
            score = (21 - i) * 100,
            profilePictureResId = R.drawable.profile_icon
        )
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
                Divider(Modifier.padding(bottom = 8.dp))
                // Display each leaderboard entry.
                LazyColumn {
                    items(leaderboardData) { entry ->
                        LeaderboardItem(entry = entry)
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
fun LeaderboardItem(entry: LeaderboardEntry) {
    // Card to represent a single leaderboard item.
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
            // Display the profile picture with circular crop.
            Image(
                painter = painterResource(id = entry.profilePictureResId),
                contentDescription = "Profile Picture for ${entry.name}",
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(10.dp))

            // Display the player's name.
            Text(
                entry.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )

            Spacer(Modifier.width(16.dp))

            // Display the player's score.
            Text(
                entry.score.toString(),
                color = Color(0xFF000000),
            )
        }
    }
}
