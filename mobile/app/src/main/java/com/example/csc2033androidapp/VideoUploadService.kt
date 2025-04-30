package com.example.csc2033androidapp

import android.content.Context
import android.location.Location
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.*
import java.net.HttpURLConnection
import java.net.URL

data class ValidationResult(
    val success: Boolean,
    val message: String,
    val taskCompleted: Boolean
)

class VideoUploader(private val context: Context) {
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun uploadVideo(
        videoFile: File,
        userId: String,
        currentLocation: Location? = null,
        onUploadComplete: (ValidationResult) -> Unit
    ) {
        try {
            val result = withContext(Dispatchers.IO) {
                val url = URL("http://ec2-98-82-3-82.compute-1.amazonaws.com/validate")
                val connection = url.openConnection() as HttpURLConnection

                val boundary = "Boundary-${System.currentTimeMillis()}"
                val lineEnd = "\r\n"
                val twoHyphens = "--"

                connection.apply {
                    requestMethod = "POST"
                    doOutput = true
                    connectTimeout = 60000
                    readTimeout = 60000
                    useCaches = false
                    setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
                }

                DataOutputStream(connection.outputStream).use { outputStream ->
                    // Helper to write a form field
                    fun writeFormField(name: String, value: String) {
                        outputStream.writeBytes(twoHyphens + boundary + lineEnd)
                        outputStream.writeBytes("Content-Disposition: form-data; name=\"$name\"$lineEnd$lineEnd")
                        outputStream.writeBytes(value + lineEnd)
                    }

                    // Write user_id
                    writeFormField("user_id", userId)

                    // Write video_length
                    val videoLength = getVideoLength(context, videoFile)
                    writeFormField("video_length", videoLength.toString())

                    // Write video_format
                    writeFormField("video_format", "mp4")

                    // Write video_timestamp (ISO string)
                    writeFormField("video_timestamp", java.time.Instant.now().toString())

                    // Write latitude/longitude (send as 0.0 if not available)
                    val latitude = currentLocation?.latitude ?: 0.0
                    val longitude = currentLocation?.longitude ?: 0.0
                    writeFormField("latitude", latitude.toString())
                    writeFormField("longitude", longitude.toString())

                    // Write video file
                    outputStream.writeBytes(twoHyphens + boundary + lineEnd)
                    outputStream.writeBytes("Content-Disposition: form-data; name=\"video\"; filename=\"${videoFile.name}\"$lineEnd")
                    outputStream.writeBytes("Content-Type: video/mp4$lineEnd$lineEnd")
                    FileInputStream(videoFile).use { it.copyTo(outputStream) }
                    outputStream.writeBytes(lineEnd)

                    // End boundary
                    outputStream.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd)
                    outputStream.flush()
                }

                val code = connection.responseCode
                var responseMessage = ""
                var taskCompleted = false

                if (code == HttpURLConnection.HTTP_OK) {
                    val responseBody = connection.inputStream.bufferedReader().use { it.readText() }
                    try {
                        val jsonResponse = JSONObject(responseBody)
                        responseMessage = jsonResponse.optString("validation_result", "Unknown response")
                        taskCompleted = responseMessage.contains("Task Completed", ignoreCase = true)
                    } catch (e: Exception) {
                        Log.e("VideoUploader", "Failed to parse JSON response: $responseBody", e)
                        responseMessage = "Response parsing error: ${e.message}"
                    }
                } else {
                    val errorMsg = connection.errorStream?.bufferedReader()?.readText() ?: "Unknown error"
                    Log.e("VideoUploader", "Upload failed: $code, error: $errorMsg")
                    responseMessage = "Upload failed: $errorMsg"
                }

                connection.disconnect()
                ValidationResult(
                    success = code == HttpURLConnection.HTTP_OK,
                    message = responseMessage,
                    taskCompleted = taskCompleted
                )
            }

            withContext(Dispatchers.Main) {
                if (result.success) {
                    if (result.taskCompleted) {
                        Toast.makeText(context, "Upload successful: " + result.message, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Upload successful, but: " + result.message, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
                }
                onUploadComplete(result)
            }
        } catch (e: Exception) {
            Log.e("VideoUploader", "Upload failed", e)
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Upload failed: ${e.message}", Toast.LENGTH_SHORT).show()
                onUploadComplete(ValidationResult(
                    success = false,
                    message = "Error: ${e.message}",
                    taskCompleted = false
                ))
            }
        }
    }

    // Replace with your actual implementation
    private fun getVideoLength(context: Context, videoFile: File): Long {
        return 30L // Dummy value, replace with real duration
    }
}