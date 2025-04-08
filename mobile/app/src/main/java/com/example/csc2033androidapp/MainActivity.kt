package com.example.csc2033androidapp


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.csc2033androidapp.ui.theme.CSC2033AndroidAppTheme
import com.google.android.gms.location.LocationServices
import androidx.navigation.compose.rememberNavController


/*class MainActivity : ComponentActivity() {
    private val locationClient by lazy {
        LocationServices.getFusedLocationProviderClient(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CSC2033AndroidAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LocationPermissionHandler(
                        onPermissionGranted = { },
                        content = {
                            MapScreen(
                                modifier = Modifier.padding(innerPadding),
                                locationClient = locationClient
                            )
                        }
                    )
                }
            }

        }
    }
}*/

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = Routes.startingScreen, builder = {
                composable(Routes.startingScreen,) {
                    StartingScreen(navController)
                }

                composable(Routes.registrationScreen,) {
                    RegistrationScreen(navController)
                }

                composable(Routes.loginScreen,) {
                    LoginScreen(navController)
                }

                composable(Routes.mapScreen) {
                    MapScreenWrapper()
                }

            })
        }
    }
}

