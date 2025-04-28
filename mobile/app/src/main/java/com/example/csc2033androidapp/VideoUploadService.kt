package com.example.csc2033androidapp

import android.content.Context
import android.location.Location
import android.util.Log
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class VideoUploader(private val context: Context) {
    suspend fun uploadVideo(
        videoFile: File,
        userId: String,
        currentLocation: Location? = null,
        onUploadComplete: () -> Unit
    ) {
        try {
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
                        onUploadComplete()
                    }
                    else -> {
                        Toast.makeText(context, "Upload failed: $responseCode", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("VideoUploader", "Upload failed", e)
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Upload failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}