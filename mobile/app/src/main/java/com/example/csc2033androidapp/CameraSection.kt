package com.example.csc2033androidapp

import android.Manifest
import android.location.Location
import android.media.MediaMetadataRetriever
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
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.mutableFloatStateOf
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
import java.io.FileInputStream
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun getVideoLength(context: android.content.Context, videoFile: File): Long {
    val retriever = MediaMetadataRetriever()
    retriever.setDataSource(context, Uri.fromFile(videoFile))
    val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
    val duration = durationStr?.toLongOrNull() ?: 0L
    retriever.release()
    return duration
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CameraScreen(navController: NavHostController) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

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
                delay(16)
            }
        } else {
            progress = 0f
        }
    }

    fun uploadVideo(videoFile: File, userId: String) {
        coroutineScope.launch {
            try {
                isUploading = true
                val responseCode = withContext(Dispatchers.IO) {
                    val url = URL("http://ec2-98-82-3-82.compute-1.amazonaws.com:5000/validate")
                    val connection = url.openConnection() as HttpURLConnection
                    connection.apply {
                        requestMethod = "POST"
                        doOutput = true
                        connectTimeout = 60000  // 60 seconds
                        readTimeout = 60000     // 60 seconds
                        useCaches = false
                        defaultUseCaches = false
                    }

                    try {
                        val boundary = "*****"
                        connection.setRequestProperty("Content-Type", "multipart/form-data;boundary=$boundary")

                        connection.outputStream.use { outputStream ->
                            val writer = OutputStreamWriter(outputStream)

                            // Write video file
                            writer.apply {
                                append("--$boundary\r\n")
                                append("Content-Disposition: form-data; name=\"video\"; filename=\"${videoFile.name}\"\r\n")
                                append("Content-Type: video/mp4\r\n\r\n")
                                flush()
                            }

                            FileInputStream(videoFile).use { it.copyTo(outputStream) }
                            outputStream.flush()

                            // Write user ID
                            writer.apply {
                                append("\r\n--$boundary\r\n")
                                append("Content-Disposition: form-data; name=\"user_id\"\r\n\r\n")
                                append(userId)
                            }

                            // Write video length
                            val videoLength = getVideoLength(context, videoFile)
                            writer.apply {
                                append("\r\n--$boundary\r\n")
                                append("Content-Disposition: form-data; name=\"video_length\"\r\n\r\n")
                                append(videoLength.toString())
                            }

                            // Write video format
                            writer.apply {
                                append("\r\n--$boundary\r\n")
                                append("Content-Disposition: form-data; name=\"video_format\"\r\n\r\n")
                                append("mp4")
                            }

                            // Write location if available
                            currentLocation?.let { location ->
                                writer.apply {
                                    append("\r\n--$boundary\r\n")
                                    append("Content-Disposition: form-data; name=\"latitude\"\r\n\r\n")
                                    append(location.latitude.toString())
                                    append("\r\n--$boundary\r\n")
                                    append("Content-Disposition: form-data; name=\"longitude\"\r\n\r\n")
                                    append(location.longitude.toString())
                                }
                            }

                            writer.apply {
                                append("\r\n--$boundary--\r\n")
                                flush()
                            }
                        }

                        connection.responseCode
                    } finally {
                        connection.disconnect()
                    }
                }

                withContext(Dispatchers.Main) {
                    when (responseCode) {
                        HttpURLConnection.HTTP_OK -> {
                            Toast.makeText(context, "Upload successful", Toast.LENGTH_SHORT).show()
                            recordedVideoFile = null
                        }
                        else -> {
                            Toast.makeText(context, "Upload failed: $responseCode", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("CameraScreen", "Upload failed", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Upload failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } finally {
                isUploading = false
            }
        }
    }

    if (hasCameraPermission && hasAudioPermission) {
        Box(modifier = Modifier.fillMaxSize()) {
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
            androidx.compose.ui.viewinterop.AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PreviewView(ctx).also { previewView ->
                        previewView.scaleType = PreviewView.ScaleType.FILL_CENTER
                        previewView.isClickable = false
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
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
            Button(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .zIndex(3f),
                onClick = { navController.navigate(Routes.mapScreen) }
            ) {
                Text("Back to Map")
            }
            if (recordedVideoFile == null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .size(80.dp),
                    contentAlignment = Alignment.Center
                ) {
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
                                                        when (event) {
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
                                        Log.d("CameraScreen", "Button released")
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
                    ) {

                    }
                }
            }
            recordedVideoFile?.let { videoFile ->
                if (videoFile.exists()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.8f))
                            .zIndex(4f)
                    ) {
                        androidx.compose.ui.viewinterop.AndroidView(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp)
                                .fillMaxSize(),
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
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Button(onClick = {
                                if (videoFile.exists()) {
                                    videoFile.delete()
                                }
                                recordedVideoFile = null
                            }) {
                                Text("Cancel")
                            }
                            Button(onClick = {
                                isUploading = true
                                coroutineScope.launch {
                                    recordedVideoFile?.let { vf ->
                                        uploadVideo(vf, "user123")
                                    }
                                    isUploading = false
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