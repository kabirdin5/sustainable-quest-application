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
                val url = URL("http://ec2-54-165-7-140.compute-1.amazonaws.com/validate")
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
                    fun writeFormField(name: String, value: String) {
                        outputStream.writeBytes(twoHyphens + boundary + lineEnd)
                        outputStream.writeBytes("Content-Disposition: form-data; name=\"$name\"$lineEnd$lineEnd")
                        outputStream.writeBytes(value + lineEnd)
                    }

                    writeFormField("user_id", userId)
                    val videoLength = getVideoLength(videoFile)
                    writeFormField("video_length", videoLength.toString())
                    writeFormField("video_format", "mp4")
                    writeFormField("video_timestamp", java.time.Instant.now().toString())

                    val latitude = currentLocation?.latitude ?: 0.0
                    val longitude = currentLocation?.longitude ?: 0.0
                    writeFormField("latitude", latitude.toString())
                    writeFormField("longitude", longitude.toString())

                    outputStream.writeBytes(twoHyphens + boundary + lineEnd)
                    outputStream.writeBytes("Content-Disposition: form-data; name=\"video\"; filename=\"${videoFile.name}\"$lineEnd")
                    outputStream.writeBytes("Content-Type: video/mp4$lineEnd$lineEnd")
                    FileInputStream(videoFile).use { it.copyTo(outputStream) }
                    outputStream.writeBytes(lineEnd)
                    outputStream.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd)
                    outputStream.flush()
                }

                val code = connection.responseCode
                val validationResult: ValidationResult = if (code == HttpURLConnection.HTTP_OK) {
                    val responseBody = connection.inputStream.bufferedReader().use { it.readText() }
                    try {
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

            withContext(Dispatchers.Main) {
                onUploadComplete(result)
            }
        } catch (e: Exception) {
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

    private fun getVideoLength(videoFile: File): Long {
        return try {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(videoFile.absolutePath)
            val time = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            retriever.release()
            time?.toLong() ?: 0L
        } catch (e: Exception) {
            Log.e("VideoUploader", "Failed to retrieve video duration", e)
            0L
        }
    }
}