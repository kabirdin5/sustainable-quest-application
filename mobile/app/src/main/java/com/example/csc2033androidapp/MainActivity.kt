package com.example.csc2033androidapp


import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController



class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = Routes.startingScreen, builder = {
                composable(Routes.startingScreen) {
                    StartingScreen(navController)
                }
                composable(Routes.mapScreen) {
                    MapScreenWrapper(navController)
                }
                composable(Routes.profileScreen) {
                    ProfileScreen(navController)
                }
                composable(Routes.leaderboardScreen) {
                    LeaderboardScreen(navController)
                }
                composable(Routes.cameraScreen) {
                    CameraScreen(navController)
                }
                composable(Routes.editMapScreen) {
                    EditMapScreen(navController)
                }
                composable(Routes.editProfileScreen) {
                    EditProfileScreen(navController)
                }
                composable(Routes.informationScreen) {
                    InformationScreen(navController)
                }
                composable(Routes.adminScreen) {
                    AdminScreen(navController)
                }
            }
            )
        }
    }
}

