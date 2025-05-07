// Kotlin
package com.example.csc2033androidapp

import android.Manifest
import android.location.Location
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.util.Log
import android.view.MotionEvent
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

// Utility function to retrieve the length of a video file in milliseconds
fun getVideoLength(context: android.content.Context, videoFile: File): Long {
    val retriever = MediaMetadataRetriever()
    // Set the data source from the video file URI
    retriever.setDataSource(context, Uri.fromFile(videoFile))
    // Retrieve the video duration metadata
    val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
    val duration = durationStr?.toLongOrNull() ?: 0L
    retriever.release()
    // Return duration in milliseconds
    return duration
}

// Composable function for the Camera Screen.
// This function handles camera permissions, video recording, and uploading.
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CameraScreen(navController: NavHostController) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val videoUploader = remember { VideoUploader(context) }

    // State variables for UI control.
    var showReminderDialog by remember { mutableStateOf(true) }
    var hasCameraPermission by remember { mutableStateOf(false) }
    var hasAudioPermission by remember { mutableStateOf(false) }
    var recordingStartTime by remember { mutableStateOf(0L) }
    val MAX_RECORDING_DURATION = 30000L
    val MIN_RECORDING_DURATION = 1000L
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var currentRecording by remember { mutableStateOf<Recording?>(null) }
    var showRecordingIndicator by remember { mutableStateOf(false) }
    var recordedVideoFile by remember { mutableStateOf<File?>(null) }
    var isUploading by remember { mutableStateOf(false) }
    var currentLocation by remember { mutableStateOf<Location?>(null) }
    var progress by remember { mutableFloatStateOf(0f) }

    // Popup state variables for upload success or failure messages.
    var showPopup by remember { mutableStateOf(false) }
    var popupTitle by remember { mutableStateOf("") }
    var popupMessage by remember { mutableStateOf("") }

    // Launcher for requesting multiple permissions (camera and audio).
    val multiplePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            hasCameraPermission = permissions[Manifest.permission.CAMERA] ?: false
            hasAudioPermission = permissions[Manifest.permission.RECORD_AUDIO] ?: false
        }
    )

    // Launch permission request on first composition.
    LaunchedEffect(true) {
        multiplePermissionLauncher.launch(
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO
            )
        )
    }

    // Update progress for recording indicator during ongoing recording.
    LaunchedEffect(showRecordingIndicator, currentRecording) {
        if (showRecordingIndicator || currentRecording != null) {
            while (showRecordingIndicator || currentRecording != null) {
                val elapsed = System.currentTimeMillis() - recordingStartTime
                progress = (elapsed / MAX_RECORDING_DURATION.toFloat()).coerceIn(0f, 1f)
                delay(16)
            }
        } else {
            progress = 0f
        }
    }

    // Only show camera preview and controls if permissions are granted.
    if (hasCameraPermission && hasAudioPermission) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Show a reminder dialog before recording.
            if (showReminderDialog) {
                AlertDialog(
                    onDismissRequest = { },
                    title = { Text(text = "Reminder") },
                    text = { Text("Remember to record the litter as you pick it up.") },
                    confirmButton = {
                        Button(onClick = { showReminderDialog = false }) {
                            Text("Got It")
                        }
                    }
                )
            }

            // Display the camera preview using AndroidView with PreviewView.
            androidx.compose.ui.viewinterop.AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PreviewView(ctx).also { previewView ->
                        // Configure preview view settings.
                        previewView.scaleType = PreviewView.ScaleType.FILL_CENTER
                        previewView.isClickable = false
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            // Build camera preview use case.
                            val preview = Preview.Builder().build().apply {
                                setSurfaceProvider(previewView.surfaceProvider)
                            }
                            // Build recorder and video capture use case.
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

            // Back Button to return to the map screen.
            Button(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .zIndex(3f),
                onClick = { navController.navigate(Routes.mapScreen) }
            ) {
                Text("Back to Map")
            }

            // Test Video Button to load a test video from resources.
            IconButton(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .zIndex(3f),
                onClick = {
                    // Copy test video from raw resources to cache directory.
                    val inputStream = context.resources.openRawResource(R.raw.test_video)
                    val tempFile = File(context.cacheDir, "test_video.mp4")
                    inputStream.use { input ->
                        FileOutputStream(tempFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                    recordedVideoFile = tempFile
                }
            ) {
                Icon(Icons.Filled.Build, contentDescription = "Test Video")
            }

            // Recording Button - shows when no video has been recorded.
            if (recordedVideoFile == null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .size(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Draw circular progress indicator around the recording button.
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
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    // Circular button changes appearance when recording.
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
                                    // Start recording when button is pressed down.
                                    MotionEvent.ACTION_DOWN -> {
                                        recordingStartTime = System.currentTimeMillis()
                                        videoCapture?.let { vc ->
                                            val videoFile =
                                                File(context.externalCacheDir, "recorded_video.mp4")
                                            val outputOptions =
                                                FileOutputOptions.Builder(videoFile).build()
                                            try {
                                                currentRecording = vc.output
                                                    .prepareRecording(context, outputOptions)
                                                    .start(ContextCompat.getMainExecutor(context)) { event: VideoRecordEvent ->
                                                        when (event) {
                                                            is VideoRecordEvent.Finalize -> {
                                                                showRecordingIndicator = false
                                                                currentRecording = null
                                                                if (event.hasError()) {
                                                                    // Handle error if needed.
                                                                } else if (videoFile.exists()) {
                                                                    val duration =
                                                                        System.currentTimeMillis() - recordingStartTime
                                                                    // Delete video if recording is too short.
                                                                    if (duration < MIN_RECORDING_DURATION) {
                                                                        videoFile.delete()
                                                                    } else {
                                                                        recordedVideoFile = videoFile
                                                                    }
                                                                }
                                                            }
                                                            is VideoRecordEvent.Status -> {
                                                                // Automatically stop recording if max duration is reached.
                                                                val duration =
                                                                    System.currentTimeMillis() - recordingStartTime
                                                                if (duration >= MAX_RECORDING_DURATION) {
                                                                    currentRecording?.stop()
                                                                }
                                                            }
                                                        }
                                                    }
                                            } catch (e: Exception) {
                                                Log.e("CameraScreen", "Failed to start recording", e)
                                            }
                                        }
                                        showRecordingIndicator = true
                                        true
                                    }
                                    // Stop recording when button is released.
                                    MotionEvent.ACTION_UP -> {
                                        currentRecording?.stop()
                                        currentRecording = null
                                        coroutineScope.launch {
                                            delay(1000)
                                            showRecordingIndicator = false
                                        }
                                        true
                                    }
                                    else -> false
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) { }
                }
            }

            // Show video preview and control buttons once a video is recorded.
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
                            // Display recorded video within a Card.
                            androidx.compose.material3.Card(
                                shape = RoundedCornerShape(24.dp),
                                elevation = androidx.compose.material3.CardDefaults.cardElevation(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .aspectRatio(9f / 16f)
                            ) {
                                // Use AndroidView to play video with VideoView.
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
                            // Buttons for retaking or submitting the video.
                            Row(
                                modifier = Modifier.padding(top = 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Button(onClick = {
                                    // Delete the video and allow retake.
                                    if (videoFile.exists()) {
                                        videoFile.delete()
                                    }
                                    recordedVideoFile = null
                                }) {
                                    Text("Retake")
                                }
                                Button(
                                    onClick = {
                                        coroutineScope.launch {
                                            isUploading = true
                                            recordedVideoFile?.let { vf ->
                                                videoUploader.uploadVideo(
                                                    videoFile = vf,
                                                    userId = UserManager.userId ?: "",
                                                    currentLocation = currentLocation
                                                ) { result ->
                                                    recordedVideoFile = null
                                                    popupTitle = if (result.success) "Upload Successful" else "Upload Failed"
                                                    popupMessage = if (result.success && result.taskCompleted) {
                                                        "You earned ${result.pointsAwarded} points for disposing of ${result.trashType}!"
                                                    } else {
                                                        result.message
                                                    }
                                                    showPopup = true
                                                }
                                            }
                                            isUploading = false
                                        }
                                    }
                                ) {
                                    // Show progress indicator while uploading.
                                    if (isUploading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            color = Color.White
                                        )
                                    } else {
                                        Text("Submit")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Display custom popup as a profile card style if needed.
            if (showPopup) {
                CustomPopupProfileStyle(
                    title = popupTitle,
                    message = popupMessage,
                    onDismiss = { showPopup = false }
                )
            }
        }
    }
}

// Custom Popup styled as a profile card that displays the title and message.
// A green check icon is shown if title is "Upload Successful"; otherwise, a red cross is shown.
@Composable
fun CustomPopupProfileStyle(
    title: String,
    message: String,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.3f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        // Card container for the popup.
        androidx.compose.material3.Card(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .wrapContentHeight()
                .border(1.5.dp, Color.Black, shape = RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(12.dp),
            colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color(0xFF87CEEB))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Row shows title with status icon (check or cross) beside it.
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    if (title == "Upload Successful") {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Task Completed",
                            tint = Color.Green,
                            modifier = Modifier.size(27.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Task Not Completed",
                            tint = Color.Red,
                            modifier = Modifier.size(27.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.size(16.dp))
                // Display the message.
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.size(24.dp))
                // OK Button dismisses the popup.
                Button(onClick = onDismiss) {
                    Text("OK")
                }
            }
        }
    }
}

data class ValidationResult(
    val success: Boolean,
    val message: String,
    val taskCompleted: Boolean,
    val pointsAwarded: Int = 0,
    val trashType: String = ""
)