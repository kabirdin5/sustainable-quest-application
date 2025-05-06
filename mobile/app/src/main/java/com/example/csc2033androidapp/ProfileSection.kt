package com.example.csc2033androidapp

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import io.ktor.client.call.*

// Data class representing the user's profile structure fetched from the backend API
@Serializable
data class UserProfile(
    val username: String,
    val dailyStreak: Int,
    val points: Int,
    val totalCompletedTasks: Int,
    val registrationDate: String
)

@SuppressLint("Range")
@Composable
fun ProfileScreen(navController: NavController) {
    // Variables contain user profile data. Initially stored as "Loading..." before actual data is fetched
    var profileName by remember { mutableStateOf("Loading...") }
    var dailyStreak by remember { mutableStateOf("Loading...") }
    var totalPoints by remember { mutableStateOf("Loading...") }
    var tasksCompleted by remember { mutableStateOf("Loading...") }
    var startDate by remember { mutableStateOf("Loading...") }

    // Calculate level and progress using points, with fixed level cap
    val totalPointsInt = totalPoints.toIntOrNull() ?: 0
    val levelCap = 20
    val currentLevel = (totalPointsInt / levelCap) + 1
    val levelProgress = (totalPointsInt % levelCap).toFloat() / levelCap.toFloat()

    // Coroutine scope for launching background operations
    val coroutineScope = rememberCoroutineScope()

    // Fetch user profile
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            val userId = UserManager.userId
            if (userId != null) {
                try {
                    // HTTP GET request to retrieve user profile data
                    val response: HttpResponse = httpClient.get("http://ec2-98-82-3-82.compute-1.amazonaws.com/user/$userId")
                    val userProfile = response.body<UserProfile>()

                    // Update state variables with retrieved user data
                    profileName = userProfile.username
                    dailyStreak = userProfile.dailyStreak.toString()
                    totalPoints = userProfile.points.toString()
                    tasksCompleted = userProfile.totalCompletedTasks.toString()
                    startDate = userProfile.registrationDate
                } catch (e: Exception) {
                    // If API fails, log error messages and set error values
                    Log.e("ProfileScreen", "Failed to load profile", e)
                    profileName = "Error loading profile"
                    dailyStreak = "Error"
                    totalPoints = "Error"
                    tasksCompleted = "Error"
                    startDate = "Error"
                }
            }
        }
    }

    // UI Layout - Main Profile Screen
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF87CEEB)) // Sky blue background
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        // Display username
        Text(
            profileName,
            modifier = Modifier.padding(top = 20.dp),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 37.sp,
                fontWeight = FontWeight.Bold
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Display profile picture
        Image(
            painter = painterResource(id = R.drawable.profile_icon),
            contentDescription = "Profile Picture",
            modifier = Modifier
                .size(250.dp)
                .clip(RoundedCornerShape(50.dp))
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Edit Map and Logout button row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            // Navigate to Edit Map screen
            Button(
                onClick = {
                    navController.navigate(Routes.editMapScreen)
                },
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .width(100.dp)
                    .height(40.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0x7E1D3849),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Edit Map",
                    style = TextStyle(fontSize = 15.sp)
                )
            }

            Spacer(modifier = Modifier.width(20.dp))

            // Logout button that clears user session and navigates to starting screen
            Button(
                onClick = {
                    UserManager.userId = null
                    navController.navigate(Routes.startingScreen) {
                        popUpTo(0) // Navigation stack clears
                    }
                },
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .width(100.dp)
                    .height(40.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0x7E1D3849),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Logout",
                    style = TextStyle(fontSize = 15.sp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Column for user stats and level progress
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = 20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Display calculated level
            Text(
                text = "Level $currentLevel",
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .offset(x = (7).dp),
                fontSize = 24.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Bold
            )

            // Visual bar to show level progress
            LinearProgressIndicator(
                progress = { levelProgress },
                modifier = Modifier
                    .width(250.dp)
                    .height(16.dp)
                    .offset(x = (0).dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.LightGray),
                color = Color(0xFFDAA520), // Gold colour for bar
                trackColor = Color.Transparent
            )

            Spacer(modifier = Modifier.height(5.dp))

            // Line divider
            HorizontalDivider(
                modifier = Modifier
                    .padding(vertical = 16.dp)
                    .offset(x = (-18).dp)
                    .fillMaxWidth(1.2f),
                thickness = 1.dp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(5.dp))

            // Daily Streak Display with icon
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.fire_icon),
                    contentDescription = "Daily Streak",
                    tint = Color.Black,
                    modifier = Modifier.size(27.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(text = "Daily Streak: $dailyStreak", fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Total Points Display with icon
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.points_icon),
                    contentDescription = "Total Points",
                    tint = Color.Black,
                    modifier = Modifier.size(27.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(text = "Total Points: $totalPoints", fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Tasks Completed Display with icon
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.clipboard_icon),
                    contentDescription = "Tasks Completed",
                    tint = Color.Black,
                    modifier = Modifier.size(27.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(text = "Tasks Completed: $tasksCompleted", fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.height(7.dp))

            // Registration Date Display with icon
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.calendar_icon),
                    contentDescription = "Start Date",
                    tint = Color.Black,
                    modifier = Modifier.size(27.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Start Date: $startDate", fontSize = 22.sp)
            }
        }
    }
}
