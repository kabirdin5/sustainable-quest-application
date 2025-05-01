package com.example.csc2033androidapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.*
import com.example.csc2033androidapp.ui.theme.CSC2033AndroidAppTheme

object MapStyleState {
    var currentStyle by mutableStateOf(R.raw.map_style)
}

@Composable
fun MapScreenWrapper(navController: NavHostController) {
    val context = LocalContext.current
    val locationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    var showProfileCard by remember { mutableStateOf(false) }
    var showLeaderboardCard by remember { mutableStateOf(false) }


    CSC2033AndroidAppTheme {
        Box(modifier = Modifier.fillMaxSize()) {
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

            IconButton(
                onClick = { showProfileCard = true },
                modifier = Modifier
                    .size(80.dp)
                    .offset(x = (40).dp, y = (60).dp)
                    .align(Alignment.TopStart)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.profile_icon),
                    contentDescription = "Profile Icon",
                )
            }

            Surface(
                onClick = { navController.navigate(Routes.cameraScreen) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 40.dp)
                    .size(85.dp),
                color = Color.Transparent
            ) {
                Image(
                    painter = painterResource(id = R.drawable.camera_icon),
                    contentDescription = "Camera Icon",
                )
            }

            IconButton(
                onClick = { showLeaderboardCard = true },
                modifier = Modifier
                    .size(90.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = (-40).dp, y = (60).dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.trophy_icon),
                    contentDescription = "Trophy Icon",
                )
            }

            if (showProfileCard) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                        .clickable { showProfileCard = false }
                )
                IconButton(
                    onClick = { showProfileCard = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-15).dp, y = 80.dp)
                        .size(60.dp)
                        .background(Color.Red, shape = CircleShape)
                        .border(2.dp, Color.Black, CircleShape)
                        .zIndex(2f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.Black,
                        modifier = Modifier.size(50.dp),
                    )
                }
                Card(
                    Modifier
                        .offset(y = 70.dp)
                        .padding(24.dp)
                        .fillMaxWidth()
                        .height(720.dp)
                        .border(1.5.dp, Color.Black, shape = RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF87CEEB)
                    )
                ) {
                    Box(
                        Modifier
                            .padding(16.dp)
                            .clickable(enabled = false) {}
                    ) {
                        ProfileScreen(navController)
                    }
                }
            }

            if (showLeaderboardCard) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                        .clickable { showLeaderboardCard = false }
                )
                Card(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth()
                        .heightIn(min = 300.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(12.dp)
                ) {
                    Box(
                        Modifier
                            .padding(16.dp)
                            .clickable(enabled = false) {}
                    ) {
                        LeaderboardScreen(navController)
                    }
                }
            }
        }
    }
}

@Composable
fun LocationPermissionHandler(
    onPermissionGranted: () -> Unit,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    var showPermissionDialog by remember { mutableStateOf(false) }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.all { it }) {
            onPermissionGranted()
        } else {
            showPermissionDialog = true
        }
    }

    DisposableEffect(Unit) {
        val hasLocationPermissions = REQUIRED_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (!hasLocationPermissions) {
            showPermissionDialog = true
        } else {
            onPermissionGranted()
        }
        onDispose { }
    }

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = true },
            title = { Text("Location Permission Required") },
            text = { Text("This app needs location permission to show your position on the map. Please grant the permission to continue.") },
            confirmButton = {
                Button(onClick = {
                    showPermissionDialog = false
                    requestPermissionLauncher.launch(REQUIRED_PERMISSIONS)
                }) {
                    Text("Grant Permission")
                }
            },
            dismissButton = {
                Button(onClick = {
                    Toast.makeText(context, "Location permission is required to use the map", Toast.LENGTH_LONG).show()
                }) {
                    Text("Cancel")
                }
            }
        )
    }

    content()
}

@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    locationClient: FusedLocationProviderClient,
) {
    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    val cameraPositionState = rememberCameraPositionState()
    val context = LocalContext.current
    var hasLocationPermission by remember { mutableStateOf(false) }

    val mapStyle = MapStyleState.currentStyle


    LaunchedEffect(Unit) {
        hasLocationPermission = REQUIRED_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            try {
                val locationRequest = LocationRequest.Builder(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    1000
                ).setMinUpdateDistanceMeters(1f).
                build()

                locationClient.requestLocationUpdates(
                    locationRequest,
                    object : LocationCallback() {
                        override fun onLocationResult(result: LocationResult) {
                            result.lastLocation?.let { location ->
                                userLocation = LatLng(location.latitude, location.longitude)
                                cameraPositionState.position = CameraPosition.fromLatLngZoom(
                                    userLocation!!, 15f
                                )
                            }
                        }
                    },
                    Looper.getMainLooper()
                )
            } catch (e: SecurityException) {
                Toast.makeText(context, "Location permission denied", Toast.LENGTH_LONG).show()
            }
        }
    }

    GoogleMap(
        modifier = modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        uiSettings = MapUiSettings(
            scrollGesturesEnabled = false,
            zoomGesturesEnabled = true,
            tiltGesturesEnabled = false,
            rotationGesturesEnabled = false,
            myLocationButtonEnabled = false,
            zoomControlsEnabled = false,
            scrollGesturesEnabledDuringRotateOrZoom = false,
            compassEnabled = false,
            mapToolbarEnabled = false
        ),
        properties = MapProperties(
            mapType = MapType.NORMAL,
            isMyLocationEnabled = hasLocationPermission,
            maxZoomPreference = 20f,
            minZoomPreference = 20f,
            mapStyleOptions = MapStyleOptions.loadRawResourceStyle(context, mapStyle)
        )
    )
}

private val REQUIRED_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)


@Composable
fun EditMapScreen(navController: NavController) {
    val context = LocalContext.current
    val locationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    var mapStyle by remember { mutableStateOf(R.raw.map_style) }

    Column(modifier = Modifier.fillMaxSize()) {
        MapScreen(
            modifier = Modifier.weight(1f),
            locationClient = locationClient,
        )

        EditMapSection(
            navController = navController,
            onStyleChange = { newStyle: Int -> mapStyle = newStyle }
        )
    }
}

@Composable
fun EditMapSection(
    navController: NavController,
    onStyleChange: (Int) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFFFF))
            .padding(20.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top,
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {
                navController.popBackStack()
            },
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .width(100.dp)
                .offset(x = (300).dp, y = (10).dp)
                .height(40.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0x7E1D3849),
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Exit",
                style = TextStyle(fontSize = 15.sp)
            )
        }
        Button(
            onClick = {
                MapStyleState.currentStyle = R.raw.map_style
            },
            modifier = Modifier
                .width(100.dp)
                .offset(x = (20).dp, y = (40).dp)
                .height(40.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0x7E1D3849),
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Map 1",
                style = TextStyle(fontSize = 15.sp)
            )
        }

        Button(
            onClick = {
                MapStyleState.currentStyle = R.raw.map_style_greyscale
            },
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .width(100.dp)
                .offset(x = (20).dp, y = (60).dp)
                .height(40.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0x7E1D3849),
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Map 2",
                style = TextStyle(fontSize = 15.sp)
            )
        }
    }
}