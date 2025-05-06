package com.example.csc2033androidapp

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

data class LeaderboardEntry(
    val name: String,
    val score: Int,
    val profilePictureResId: Int
)

@Composable
fun LeaderboardScreen(navController: NavHostController) {
    // Modified sample data to include profile picture resource ID (ensure a valid resource is used)
    val leaderboardData = (1..20).map { i ->
        LeaderboardEntry(
            name = "Player$i",
            score = (21 - i) * 100,
            profilePictureResId = R.drawable.profile_icon // Example: Use a default picture or replace with actual resources
        )
    } // to be modified for back end functionality

    Box( // Use Box as the main container in LeaderboardScreen
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF9CCFFF)) // Apply background to the Box
    ) {
        // Leaderboard content (Surface) as one child of the Box
        Surface(
            modifier = Modifier
                // Adjusted padding to reduce the visible blue border
                .padding(horizontal = 8.dp, vertical = 24.dp) // Less horizontal, slightly more vertical padding
                .align(Alignment.Center) // Keep aligning the leaderboard to the center
                .fillMaxWidth(0.9f), // Make the leaderboard card take up 90% of the width
            // You could also use fillMaxHeight() or weight to control height
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFD5E1FF),
            tonalElevation = 2.dp,
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "Leaderboard",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Divider(Modifier.padding(bottom = 8.dp))
                LazyColumn {
                    items(leaderboardData) { entry ->
                        LeaderboardItem(entry = entry)
                    }
                }
            }
        }

        // IconButton as another child of the Box, aligned to top-end
        IconButton(
            onClick = {
                navController.navigate(Routes.mapScreen)
            },
            modifier = Modifier
                .align(Alignment.TopEnd) // Align to the top-right of the parent Box (LeaderboardScreen)
                .padding(top = 8.dp, end = 8.dp) // Adjusted padding slightly for better look with background
                .size(48.dp) // Increased size slightly to accommodate background
                .background(Color(0xFFDEE7E4), shape = CircleShape) // Add white background with CircleShape
                .padding(4.dp) // Add some padding inside the button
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
            Image(
                painter = painterResource(id = entry.profilePictureResId),
                contentDescription = "Profile Picture for ${entry.name}",
                modifier = Modifier
                    .size(40.dp) // Set size of the profile picture
                    .clip(CircleShape), // Clip to a circle
                contentScale = ContentScale.Crop // Scale the image
            )
            Spacer(Modifier.width(10.dp)) // Space between picture and name

            Text(
                entry.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f) // Give the name text weight
            )

            Spacer(Modifier.width(16.dp)) // Space between name and score

            Text(
                entry.score.toString(),
                //style = MaterialTheme.typography.titleMedium, // Commented out as in original
                //fontWeight = FontWeight.SemiBold, // Commented out as in original
                color = Color(0xFF000000),
            )
        }
    }
}