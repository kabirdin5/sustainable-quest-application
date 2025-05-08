package com.example.csc2033androidapp

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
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

// Data class representing the user's profile structure returned from the backend API
// Marked with @Serializable so it can be easily parsed using Kotlinx Serialization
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
    // UI states variables to hold the profile data after it is fetched from the backend.
    var profileName by remember { mutableStateOf("Loading...") }
    var dailyStreak by remember { mutableStateOf("") }
    var totalPoints by remember { mutableStateOf("") }
    var tasksCompleted by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }

    // Used to calculate user level and level-up progress visually.
    val totalPointsInt = totalPoints.toIntOrNull() ?: 0
    val levelCap = 20 // Points needed to level up (fixed cap for simplicity)
    val currentLevel = (totalPointsInt / levelCap) + 1 // Derive current level
    val levelProgress = (totalPointsInt % levelCap).toFloat() / levelCap.toFloat() // modulus progress in current level

    // Create a coroutine scope tied to the Compatible's lifecycle
    val coroutineScope = rememberCoroutineScope()

    // Fetch user profile information from the server once this Composable is composed
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            val userId = UserManager.userId // Retrieve the current user ID from a global session manager
            if (userId != null) {
                try {
                    // Perform a GET request to retrieve the user's profile
                    val response: HttpResponse = httpClient.get("http://ec2-54-165-7-140.compute-1.amazonaws.com/user/$userId")

                    val userProfile = response.body<UserProfile>()

                    // Update the UI state with fetched values
                    profileName = userProfile.username
                    dailyStreak = userProfile.dailyStreak.toString()
                    totalPoints = userProfile.points.toString()
                    tasksCompleted = userProfile.totalCompletedTasks.toString()
                    startDate = userProfile.registrationDate
                } catch (e: Exception) {
                    // Shows error messages in UI and log the exception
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

    // ----------- UI SECTION ------------
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF87CEEB)) // Sets background to sky blue
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x=(-35).dp, y=(-37).dp),
            horizontalArrangement = Arrangement.Absolute.Left
        ) {
            IconButton(
                onClick = {
                    navController.navigate(Routes.informationScreen)
                }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.info_icon),
                    contentDescription = "Information Icon"
                )
            }
        }

            // Display the user's name at the top
            Text(
                profileName,
                modifier = Modifier.offset(y=(-50).dp),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 37.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            //Spacer(modifier = Modifier.height(10.dp))

            // User profile picture
            Image(
                painter = painterResource(id = ProfilePictureState.currentPicture),
                contentDescription = "Profile Picture",
                modifier = Modifier
                    .size(225.dp)
                    .clip(RoundedCornerShape(50.dp)) // Rounded edges for a circular effect
            )

        Spacer(modifier = Modifier.height(10.dp))

        // Row containing "Edit Map" and "Logout" buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            // Navigates to a screen where user can change map styles
            Button(
                onClick = {
                    navController.navigate(Routes.editMapScreen)
                },
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .width(70.dp)
                    .height(40.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0x7E1D3849), // Transparent dark blue
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Edit Map",
                    style = TextStyle(fontSize = 15.sp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = {
                    navController.navigate(Routes.editProfileScreen)
                },
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .width(80.dp)
                    .height(40.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0x7E1D3849), // Transparent dark blue
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Edit Profile",
                    style = TextStyle(fontSize = 15.sp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Logs out the user by clearing the stored ID and navigating back to the starting screen
            Button(
                onClick = {
                    UserManager.userId = null // Clears session
                    navController.navigate(Routes.startingScreen) {
                        popUpTo(0) // Clears the navigation stack
                    }
                },
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .width(70.dp)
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

        // ------------------ STATS SECTION ---------------------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = 20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Show the current level based on points
            Text(
                text = "Level $currentLevel",
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .offset(x = (7).dp),
                fontSize = 24.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Bold
            )

            // Level progress bar showing user’s progress toward the next level
            LinearProgressIndicator(
                progress = { levelProgress },
                modifier = Modifier
                    .width(250.dp)
                    .height(16.dp)
                    .offset(x = (0).dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.LightGray),
                color = Color(0xFFDAA520), // Golden progress bar
                trackColor = Color.Transparent
            )

            Spacer(modifier = Modifier.height(5.dp))

            // Visual divider between level and stats
            HorizontalDivider(
                modifier = Modifier
                    .padding(vertical = 16.dp)
                    .offset(x = (-18).dp)
                    .fillMaxWidth(1.2f),
                thickness = 1.dp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(5.dp))

            // Daily streak indicator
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

            // Show total points gained by user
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

            // Number of tasks completed by the user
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

            // Registration date to when the user created their account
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

object ProfilePictureState {
    var currentPicture by mutableStateOf(R.drawable.profile_icon)
}

@Composable
fun EditProfileScreen(
    navController: NavController,
) {
    // Section for selecting profile picture styles.
    val scrollState = rememberScrollState()

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFFFF))
            .verticalScroll(scrollState)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        // Button to return to the map screen.
        Button(
            onClick = {
                navController.popBackStack()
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
                text = "Return",
                style = TextStyle(fontSize = 25.sp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        // Profile pics options row (first group).
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .clickable {
                        ProfilePictureState.currentPicture = R.drawable.pfp1
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.pfp1),
                    contentDescription = "Profile 1",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Profile 1",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(30.dp))

            Column(
                modifier = Modifier
                    .clickable {
                        ProfilePictureState.currentPicture = R.drawable.pfp2
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.pfp2),
                    contentDescription = "Profile 2",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Profile 2",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        // Profile pics options row (second group).
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .clickable {
                        ProfilePictureState.currentPicture = R.drawable.pfp3
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.pfp3),
                    contentDescription = "Profile 3",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Profile 3",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(30.dp))

            Column(
                modifier = Modifier
                    .clickable {
                        ProfilePictureState.currentPicture = R.drawable.pfp4
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.pfp4),
                    contentDescription = "Profile 4",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Profile 4",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        // Profile pics options row (second group).
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .clickable {
                        ProfilePictureState.currentPicture = R.drawable.pfp5
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.pfp5),
                    contentDescription = "Profile 5",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Profile 5",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(30.dp))

            Column(
                modifier = Modifier
                    .clickable {
                        ProfilePictureState.currentPicture = R.drawable.pfp6
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.pfp6),
                    contentDescription = "Profile 6",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Profile 6",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        // Profile pics options row (second group).
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .clickable {
                        ProfilePictureState.currentPicture = R.drawable.pfp7
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.pfp7),
                    contentDescription = "Profile 7",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Profile 7",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(30.dp))

            Column(
                modifier = Modifier
                    .clickable {
                        ProfilePictureState.currentPicture = R.drawable.pfp8
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.pfp8),
                    contentDescription = "Profile 8",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Profile 8",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        // Profile pics options row (second group).
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .clickable {
                        ProfilePictureState.currentPicture = R.drawable.pfp9
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.pfp9),
                    contentDescription = "Profile 9",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Profile 9",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }
        }
    }
}