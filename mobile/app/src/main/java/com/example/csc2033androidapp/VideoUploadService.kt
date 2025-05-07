package com.example.csc2033androidapp

import android.content.Context
import android.location.Location
import android.media.MediaMetadataRetriever
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.*
import java.net.HttpURLConnection
import java.net.URL

// Class responsible for uploading a video and handling the response.
class VideoUploader(private val context: Context) {

    // Uploads the video using a POST multipart HTTP request.
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun uploadVideo(
        videoFile: File,
        userId: String,
        currentLocation: Location? = null,
        onUploadComplete: (ValidationResult) -> Unit
    ) {
        try {
            // Perform network operation using IO dispatcher
            val result = withContext(Dispatchers.IO) {
                // Configure HTTP connection to the specified URL.
                val url = URL("http://ec2-54-165-7-140.compute-1.amazonaws.com/validate")
                val connection = url.openConnection() as HttpURLConnection

                // Generate unique boundary for multipart/form-data.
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

                // Create output stream for the multipart form data.
                DataOutputStream(connection.outputStream).use { outputStream ->
                    // Helper function to write a text form field.
                    fun writeFormField(name: String, value: String) {
                        outputStream.writeBytes(twoHyphens + boundary + lineEnd)
                        outputStream.writeBytes("Content-Disposition: form-data; name=\"$name\"$lineEnd$lineEnd")
                        outputStream.writeBytes(value + lineEnd)
                    }

                    // Write the required form fields.
                    writeFormField("user_id", userId)
                    val videoLength = getVideoLength(videoFile)
                    writeFormField("video_length", videoLength.toString())
                    writeFormField("video_format", "mp4")
                    writeFormField("video_timestamp", java.time.Instant.now().toString())

                    // Write the optional geolocation fields.
                    val latitude = currentLocation?.latitude ?: 0.0
                    val longitude = currentLocation?.longitude ?: 0.0
                    writeFormField("latitude", latitude.toString())
                    writeFormField("longitude", longitude.toString())

                    // Write the video file field.
                    outputStream.writeBytes(twoHyphens + boundary + lineEnd)
                    outputStream.writeBytes("Content-Disposition: form-data; name=\"video\"; filename=\"${videoFile.name}\"$lineEnd")
                    outputStream.writeBytes("Content-Type: video/mp4$lineEnd$lineEnd")
                    // Copy the file's contents to the output stream.
                    FileInputStream(videoFile).use { it.copyTo(outputStream) }
                    outputStream.writeBytes(lineEnd)
                    outputStream.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd)
                    outputStream.flush()
                }

                // Process the response from the server.
                val code = connection.responseCode
                val validationResult: ValidationResult = if (code == HttpURLConnection.HTTP_OK) {
                    val responseBody = connection.inputStream.bufferedReader().use { it.readText() }
                    try {
                        // Parse JSON response to extract validation information.
                        val jsonResponse = JSONObject(responseBody)
                        val responseMessage = jsonResponse.optString("validation_result", "Unknown response")
                        val taskCompleted = responseMessage.contains("Task Completed", ignoreCase = true)
                        val pointsAwarded = jsonResponse.optInt("points_awarded", 0)
                        val trashType = jsonResponse.optString("trash_type", "")
                        ValidationResult(
                            success = true,
                            message = responseMessage,
                            taskCompleted = taskCompleted,
                            pointsAwarded = pointsAwarded,
                            trashType = trashType
                        )
                    } catch (e: Exception) {
                        Log.e("VideoUploader", "Failed to parse JSON response: $responseBody", e)
                        ValidationResult(
                            success = false,
                            message = "Response parsing error: ${e.message}",
                            taskCompleted = false
                        )
                    }
                } else {
                    // Handle non-200 HTTP responses.
                    val errorMsg = connection.errorStream?.bufferedReader()?.readText() ?: "Unknown error"
                    Log.e("VideoUploader", "Upload failed: $code, error: $errorMsg")
                    ValidationResult(
                        success = false,
                        message = errorMsg,
                        taskCompleted = false
                    )
                }
                connection.disconnect()
                validationResult
            }

            // Return the result on the Main thread.
            withContext(Dispatchers.Main) {
                onUploadComplete(result)
            }
        } catch (e: Exception) {
            // Log and handle any exceptions during the upload.
            Log.e("VideoUploader", "Upload failed", e)
            withContext(Dispatchers.Main) {
                onUploadComplete(
                    ValidationResult(
                        success = false,
                        message = "Error: ${e.message}",
                        taskCompleted = false
                    )
                )
            }
        }
    }

    // Retrieves the duration of the video file in milliseconds.
    private fun getVideoLength(videoFile: File): Long {
        return try {
            // Use MediaMetadataRetriever to extract video duration.
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(videoFile.absolutePath)
            val time = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            retriever.release()
            time?.toLong() ?: 0L
        } catch (e: Exception) {
            // Log and return 0 if unable to get duration.
            Log.e("VideoUploader", "Failed to retrieve video duration", e)
            0L
        }
    }
}
