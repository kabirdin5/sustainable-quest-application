package com.example.csc2033androidapp

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.io.File
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import org.junit.Assert.assertEquals
class UploadVideoTest {

    // ...existing code...
    lateinit var mockWebServer: MockWebServer

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }
    
    // Extracted upload function for testability.
    fun uploadVideoForTest(videoFile: File, userId: String, uploadUrl: String, recordingStartTime: Long): Int {
        // ...existing code...
        val url = URL(uploadUrl)
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.doOutput = true
        val boundary = "*****"
        connection.setRequestProperty("Content-Type", "multipart/form-data;boundary=$boundary")

        val outputStream = connection.outputStream
        val writer = OutputStreamWriter(outputStream)
        writer.apply {
            append("--$boundary\r\n")
            append("Content-Disposition: form-data; name=\"video\"; filename=\"${videoFile.name}\"\r\n")
            append("Content-Type: video/mp4\r\n\r\n")
            flush()
        }
        videoFile.inputStream().copyTo(outputStream)
        outputStream.flush()

        writer.apply {
            append("\r\n--$boundary\r\n")
            append("Content-Disposition: form-data; name=\"user_id\"\r\n\r\n")
            append(userId)
            append("\r\n")
            append("--$boundary\r\n")
            append("Content-Disposition: form-data; name=\"videoTimestamp\"\r\n\r\n")
            append(recordingStartTime.toString())
            append("\r\n--$boundary--\r\n")
            flush()
        }

        val responseCode = connection.responseCode
        connection.disconnect()
        return responseCode
    }

    @Test
    fun testUploadVideo() {
        // Set the mock response to simulate a backend success.
        mockWebServer.enqueue(MockResponse().setResponseCode(HttpURLConnection.HTTP_OK))
        val url = mockWebServer.url("/validate").toString()
        
        // Create a temporary file to simulate a video file.
        val tempFile = File.createTempFile("test_video", ".mp4")
        tempFile.writeBytes("dummy content".toByteArray())

        // Call the extracted upload function.
        val responseCode = uploadVideoForTest(tempFile, "user123", url, 123456789L)
        
        // Verify the response.
        assertEquals(HttpURLConnection.HTTP_OK, responseCode)
        
        // Optionally, inspect the received request.
        val recordedRequest = mockWebServer.takeRequest()
        // Assert some parts of the request, e.g. Content-Disposition.
        assert(recordedRequest.body.readUtf8().contains("Content-Disposition"))
        
        tempFile.delete()
    }
    // ...existing code...
}
