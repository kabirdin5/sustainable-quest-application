// Kotlin
package com.example.csc2033androidapp

import android.Manifest
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import android.view.MotionEvent
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.video.Recording
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke


@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CameraScreen(navController: NavHostController) {
    // Get context and lifecycle owner from Compose environment.
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    // Mutable state for the reminder dialog.
    var showReminderDialog by remember { mutableStateOf(true) }

    // Mutable states to track permissions and recording state.
    var hasCameraPermission by remember { mutableStateOf(false) }
    var hasAudioPermission by remember { mutableStateOf(false) }
    var recordingStartTime by remember { mutableStateOf(0L) }
    val MAX_RECORDING_DURATION = 30000L // Maximum recording duration (30 seconds)
    val MIN_RECORDING_DURATION = 1000L  // Minimum recording duration (1 second)
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var currentRecording by remember { mutableStateOf<Recording?>(null) }
    var showRecordingIndicator by remember { mutableStateOf(false) }
    var recordedVideoFile by remember { mutableStateOf<File?>(null) }
    var isUploading by remember { mutableStateOf(false) }

    var progress by remember { mutableFloatStateOf(0f) }

    // Launcher for requesting camera and audio permissions.
    val multiplePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            hasCameraPermission = permissions[Manifest.permission.CAMERA] ?: false
            hasAudioPermission = permissions[Manifest.permission.RECORD_AUDIO] ?: false
            if (!hasCameraPermission || !hasAudioPermission) {
                Toast.makeText(
                    context,
                    "Camera and audio permissions are required",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    )

    // Request permissions on first launch.
    LaunchedEffect(true) {
        multiplePermissionLauncher.launch(
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO
            )
        )
    }

    LaunchedEffect(showRecordingIndicator, currentRecording) {
        if (showRecordingIndicator || currentRecording != null) {
            while (showRecordingIndicator || currentRecording != null) {
                val elapsed = System.currentTimeMillis() - recordingStartTime
                progress = (elapsed / MAX_RECORDING_DURATION.toFloat()).coerceIn(0f, 1f)
                delay(16) // ~60fps
            }
        } else {
            progress = 0f
        }
    }

    // If permissions granted, display camera preview and recording controls.
    if (hasCameraPermission && hasAudioPermission) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Display reminder popup when the screen is opened.
            if (showReminderDialog) {
                AlertDialog(
                    onDismissRequest = { /* Prevent dismiss */ },
                    title = { Text(text = "Reminder") },
                    text = { Text("Remember to record the litter as you pick it up.") },
                    confirmButton = {
                        Button(onClick = { showReminderDialog = false }) {
                            Text("Got It")
                        }
                    }
                )
            }
            // Setup CameraX live preview using AndroidView interoperability.
            androidx.compose.ui.viewinterop.AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PreviewView(ctx).also { previewView ->
                        previewView.scaleType = PreviewView.ScaleType.FILL_CENTER
                        previewView.isClickable = false
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            // Set up camera preview and video capture.
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().apply {
                                setSurfaceProvider(previewView.surfaceProvider)
                            }
                            val recorder = Recorder.Builder()
                                .setQualitySelector(QualitySelector.from(Quality.HIGHEST))
                                .build()
                            videoCapture = VideoCapture.withOutput(recorder)
                            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                            try {
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview,
                                    videoCapture
                                )
                            } catch (exc: Exception) {
                                Log.e("CameraScreen", "Use case binding failed", exc)
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                    }
                }
            )
            // Back button to navigate back to the map screen.
            Button(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(20f.dp)
                    .zIndex(5f),
                onClick = { navController.navigate(Routes.mapScreen) }
            ) {
                Text("Back")
            }
            // Render Record button if no video is recorded yet.
            if (recordedVideoFile == null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .size(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Draw the ring using the state variable 'progress'
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawArc(
                            color = Color.LightGray,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = Color.Red,
                            startAngle = -90f,
                            sweepAngle = 360f * progress, // Use the state variable here
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // The record button
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(
                                if (showRecordingIndicator || currentRecording != null)
                                    Color.Red.copy(alpha = 0.6f)
                                else
                                    Color.Red
                            )
                            .pointerInteropFilter { motionEvent ->
                                when (motionEvent.action) {
                                    MotionEvent.ACTION_DOWN -> {
                                        recordingStartTime = System.currentTimeMillis()
                                        Log.d("RecordButton", "Button pressed")
                                        videoCapture?.let { vc ->
                                            val videoFile = File(context.externalCacheDir, "recorded_video.mp4")
                                            val outputOptions = FileOutputOptions.Builder(videoFile).build()
                                            try {
                                                currentRecording = vc.output
                                                    .prepareRecording(context, outputOptions)
                                                    .start(ContextCompat.getMainExecutor(context)) { event: VideoRecordEvent ->
                                                        when(event) {
                                                            is VideoRecordEvent.Finalize -> {
                                                                showRecordingIndicator = false
                                                                currentRecording = null
                                                                if (event.hasError()) {
                                                                    Toast.makeText(
                                                                        context,
                                                                        "Error recording video: ${event.cause?.message}",
                                                                        Toast.LENGTH_LONG
                                                                    ).show()
                                                                } else if (videoFile.exists()) {
                                                                    val duration = System.currentTimeMillis() - recordingStartTime
                                                                    if (duration < MIN_RECORDING_DURATION) {
                                                                        videoFile.delete()
                                                                        Toast.makeText(
                                                                            context,
                                                                            "Recording too short, please hold longer",
                                                                            Toast.LENGTH_SHORT
                                                                        ).show()
                                                                    } else {
                                                                        recordedVideoFile = videoFile
                                                                    }
                                                                }
                                                            }
                                                            is VideoRecordEvent.Status -> {
                                                                val duration = System.currentTimeMillis() - recordingStartTime
                                                                if (duration >= MAX_RECORDING_DURATION) {
                                                                    currentRecording?.stop()
                                                                }
                                                            }
                                                        }
                                                    }
                                            } catch (e: Exception) {
                                                Log.e("CameraScreen", "Failed to start recording", e)
                                                Toast.makeText(context, "Failed to start recording", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        showRecordingIndicator = true
                                        true
                                    }
                                    MotionEvent.ACTION_UP -> {
                                        Log.d("RecordButton", "Button released")
                                        currentRecording?.stop()
                                        true
                                    }
                                    else -> false
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                    }
                }
            }            // Display recorded video preview overlay if a video file exists.
            recordedVideoFile?.let { videoFile ->
                if (videoFile.exists()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.8f))
                            .zIndex(4f)
                    ) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            androidx.compose.material3.Card(
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                                elevation = androidx.compose.material3.CardDefaults.cardElevation(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .aspectRatio(9f / 16f)
                            ) {
                                androidx.compose.ui.viewinterop.AndroidView(
                                    modifier = Modifier.fillMaxSize(),
                                    factory = { ctx ->
                                        VideoView(ctx).apply {
                                            setVideoPath(videoFile.absolutePath)
                                            setOnPreparedListener { mp: MediaPlayer ->
                                                mp.isLooping = true
                                                start()
                                            }
                                        }
                                    }
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .padding(top = 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Button(onClick = {
                                    if (videoFile.exists()) {
                                        videoFile.delete()
                                    }
                                    recordedVideoFile = null
                                }) {
                                    Text("Retake")
                                }
                                Button(onClick = {
                                    isUploading = true
                                    coroutineScope.launch {
                                        delay(2000)
                                        isUploading = false
                                        recordedVideoFile = null
                                        Log.i("Upload", "Video approved and uploaded")
                                    }
                                }) {
                                    if (isUploading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            color = Color.White
                                        )
                                    } else {
                                        Text("Approve")
                                    }
                                }
                            }
                        }
                        if (isUploading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.5f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "Uploading...", color = Color.White)
                            }
                        }
                    }
                } else {
                    Log.e("CameraScreen", "Recorded video file does not exist")
                }
            }
            if (showRecordingIndicator || currentRecording != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color.Red)
                        )
                    }
                }
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            Text(text = "Requesting camera permission...")
        }
    }
}

