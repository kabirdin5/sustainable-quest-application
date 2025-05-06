package com.example.csc2033androidapp

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class TestActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            // Set up a minimal NavHost with required routes
            NavHost(navController = navController, startDestination = "map_screen") {
                composable("map_screen") {
                    // Existing MapScreenWrapper composable
                    MapScreenWrapper(navController = navController)
                }
                composable("camera_screen") {
                    // Updated camera screen with clickable "Back to Map"
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(text = "Camera Screen")
                        Text(
                            text = "Back to Map",
                            modifier = Modifier.clickable { navController.navigate("map_screen") }
                        )
                    }
                }
                composable("profile_screen") {
                    // Updated profile screen with a Close button
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(text = "Profile Screen")
                        Text(
                            text = "Close",
                            modifier = Modifier
                                .clickable { navController.navigate("map_screen") }
                                .semantics { contentDescription = "Close" }
                        )
                    }
                }
                composable("leaderboard_screen") {
                    // Dummy leaderboard screen content
                    Box(modifier = Modifier.fillMaxSize()) {
                        Text(text = "Leaderboard Screen")
                    }
                }
            }
        }
    }
}
