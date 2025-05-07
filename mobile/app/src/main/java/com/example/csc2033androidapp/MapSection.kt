package com.example.csc2033androidapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.example.csc2033androidapp.HeatmapData
import com.example.csc2033androidapp.ui.theme.CSC2033AndroidAppTheme
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.TileOverlay
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch

object MapStyleState {
    var currentStyle by mutableStateOf(R.raw.map_style_original)
}

@RequiresApi(Build.VERSION_CODES.O)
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
                        .clickable { showLeaderboardCard = false },
                )
                Card(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(0.8f)
                        .fillMaxHeight(0.8f),
                    shape = RoundedCornerShape(8.dp),
                    CardDefaults.cardColors(containerColor = Color(0xFF9CCFFF)),
                    elevation = CardDefaults.cardElevation(12.dp)
                ) {
                    Box(
                        Modifier
                            .padding(8.dp)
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

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    locationClient: FusedLocationProviderClient,
) {
    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    val cameraPositionState = rememberCameraPositionState()
    val context = LocalContext.current
    var hasLocationPermission by remember { mutableStateOf(false) }
    var heatmapData by remember { mutableStateOf<List<HeatmapData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var showHeatmap by remember { mutableStateOf(true) }

    val heatmapService = remember { HeatmapService() }
    val coroutineScope = rememberCoroutineScope()

    val mapStyle = MapStyleState.currentStyle

    LaunchedEffect(Unit) {
        hasLocationPermission = REQUIRED_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }

        // Fetch heatmap data when component is first loaded
        isLoading = true
        try {
            // Try to fetch data from the backend first
            val backendData = heatmapService.fetchHeatmapData()

            if (backendData.isNotEmpty()) {
                // Use real data if available
                heatmapData = backendData
                Log.d("MapScreen", "Using real backend data: ${backendData.size} points")
            } else {
                // Use mock data for testing if no real data exists
                // Wait until we have the user's location before generating mock data
                if (userLocation != null) {
                    heatmapData = HeatmapUtils.generateMockHeatmapData(
                        center = userLocation!!,
                        count = 100,  // Generate 100 random points
                        radiusInKm = 2.0  // Within a 2km radius
                    )
                    Log.d("MapScreen", "Using mock data: ${heatmapData.size} points")
                }
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Using test data for heatmap", Toast.LENGTH_SHORT).show()
            Log.e("MapScreen", "Error loading heatmap data, using mock data", e)

            // Use mock data in case of error too
            if (userLocation != null) {
                heatmapData = HeatmapUtils.generateMockHeatmapData(
                    center = userLocation!!,
                    count = 100,
                    radiusInKm = 2.0
                )
            }
        } finally {
            isLoading = false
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

                                // Generate mock data if no real data exists yet
                                if (heatmapData.isEmpty()) {
                                    heatmapData = HeatmapUtils.generateMockHeatmapData(
                                        center = userLocation!!,
                                        count = 100,
                                        radiusInKm = 2.0
                                    )
                                    Log.d("MapScreen", "Generated mock data after location update: ${heatmapData.size} points")
                                }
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

    Box(modifier = Modifier.fillMaxSize()) {

        // GoogleMap as background layer with content description for testing
        GoogleMap(
            modifier = modifier
                .fillMaxSize()
                .semantics { contentDescription = "Google Map" },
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
                maxZoomPreference = 17f,
                minZoomPreference = 17f,
                mapStyleOptions = MapStyleOptions.loadRawResourceStyle(context, mapStyle)
            )
        ) {
            if (showHeatmap && heatmapData.isNotEmpty()) {
                val heatmapProvider = HeatmapUtils.createHeatmapTileProvider(
                    heatmapData = heatmapData,
                    radius = 50,
                    opacity = 0.7
                )
                heatmapProvider?.let { provider ->
                    TileOverlay(
                        tileProvider = provider,
                        transparency = 0.5f,
                        fadeIn = true
                    )
                }
            }
        }

        // Overlay heatmap controls row on top of the map
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp, start = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    if (userLocation != null) {
                        isLoading = true
                        heatmapData = HeatmapUtils.generateMockHeatmapData(
                            center = userLocation!!,
                            count = 100,
                            radiusInKm = 2.0
                        )
                        isLoading = false
                        Toast.makeText(context, "Generated new test data", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Waiting for location...", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.padding(start = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50)
                )
            ) {
                Text("Test Data")
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Switch(
                    checked = showHeatmap,
                    onCheckedChange = { showHeatmap = it },
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = "Heatmap",
                    color = Color.Black,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
    }

    // Loading indicator and ...existing code...
    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

private val REQUIRED_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)



@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun EditMapScreen(navController: NavController) {
    val context = LocalContext.current
    val locationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }
    var showEdit by remember { mutableStateOf(true) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Show the full-screen map
        MapScreen(
            modifier = Modifier.fillMaxSize(),
            locationClient = locationClient
        )

        // Overlay the edit section above the map when visible
        if (showEdit) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
            ) {
                EditMapSection(
                    navController = navController,
                    onClose = { showEdit = false }
                )
            }
        }
    }
}


@Composable
fun EditMapSection(
    navController: NavController,
    onClose: () -> Unit
) {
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .clickable {
                        MapStyleState.currentStyle = R.raw.map_style_original
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.original_map),
                    contentDescription = "Original Style",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Original Style",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(30.dp))

            Column(
                modifier = Modifier
                    .clickable {
                        MapStyleState.currentStyle = R.raw.map_style_greyscale
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.grayscale_map),
                    contentDescription = "Grayscale Map Style",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Grayscale Style",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .clickable {
                        MapStyleState.currentStyle = R.raw.map_style_dark
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.dark_map),
                    contentDescription = "Dark Map Style",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Dark Style",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(30.dp))

            Column(
                modifier = Modifier
                    .clickable {
                        MapStyleState.currentStyle = R.raw.map_style_blue
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.blue_map),
                    contentDescription = "Blue Map Style",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Blue Style",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .clickable {
                        MapStyleState.currentStyle = R.raw.map_style_golden
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.golden_map),
                    contentDescription = "Golden Map Style",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Golden Style",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(30.dp))

            Column(
                modifier = Modifier
                    .clickable {
                        MapStyleState.currentStyle = R.raw.map_style_red
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.red_map),
                    contentDescription = "Red Map Style",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Red Style",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .clickable {
                        MapStyleState.currentStyle = R.raw.map_style_retro
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.retro_map),
                    contentDescription = "Retro Map Style",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Retro Style",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(30.dp))

            Column(
                modifier = Modifier
                    .clickable {
                        MapStyleState.currentStyle = R.raw.map_style_crazy
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.crazy_map),
                    contentDescription = "Crazy Map Style",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Crazy Style",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .clickable {
                        MapStyleState.currentStyle = R.raw.map_style_gta5
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.gta5_map),
                    contentDescription = "GTA 5 Map Style",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "GTA5 Style",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(30.dp))

            Column(
                modifier = Modifier
                    .clickable {
                        MapStyleState.currentStyle = R.raw.map_style_minimalistic
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.minimalistic_map),
                    contentDescription = "Minimalistic Map Style",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Minimalistic Style",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .clickable {
                        MapStyleState.currentStyle = R.raw.map_style_purple
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.purple_map),
                    contentDescription = "Purple Map Style",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Purple Style",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(30.dp))

            Column(
                modifier = Modifier
                    .clickable {
                        MapStyleState.currentStyle = R.raw.map_style_winter
                        navController.navigate(Routes.mapScreen)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.winter_map),
                    contentDescription = "Winter Map Style",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Winter Style",
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }
        }
    }

}

