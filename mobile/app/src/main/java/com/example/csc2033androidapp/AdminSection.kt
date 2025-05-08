package com.example.csc2033androidapp

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import io.ktor.client.call.*
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

// Data class to represent a single log entry from the server
@Serializable
data class LogEntry(
    val _id: String,
    val event_type: String,
    val timestamp: String,
    val message: String,
)

// Composable function for the Admin screen
@Composable
fun AdminScreen(navController: NavHostController) {
    // Mutable state to store the fetched log data
    var logData by remember { mutableStateOf<List<LogEntry>>(emptyList()) }
    val coroutineScope = rememberCoroutineScope()

    // Fetch logs as soon as the screen is launched
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                // Make a GET request to the backend to fetch logs
                val response: HttpResponse =
                    httpClient.get("http://ec2-54-165-7-140.compute-1.amazonaws.com/logs")

                // Convert the response body into a JSON array
                val fetchedLogs: JsonArray = response.body()

                // Parse the JSON array into a list of LogEntry objects
                logData = fetchedLogs.map { jsonElement ->
                    val logEntry = jsonElement.jsonObject
                    LogEntry(
                        _id = logEntry["_id"]?.jsonPrimitive?.content ?: "Unknown",
                        event_type = logEntry["event_type"]?.jsonPrimitive?.content ?: "Unknown",
                        timestamp = logEntry["timestamp"]?.jsonPrimitive?.content ?: "Unknown",
                        message = logEntry["message"]?.jsonPrimitive?.content ?: "No message",
                    )
                }

                // Debug log to confirm what we fetched
                Log.d("AdminScreen", "Fetched log data: $logData")

            } catch (e: Exception) {
                // logs error if one has occurred
                Log.e("AdminScreen", "Error fetching logs", e)
                logData = listOf(LogEntry("Error", "Error", "Error", "Failed to load logs"))
            }
        }
    }

    // Main layout container
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF87CEEB)) // light blue background
    ) {
        // Each log is contained in a card
        Surface(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFF5F5F5), // off-white
            tonalElevation = 2.dp,
        ) {
            Column(Modifier.padding(12.dp)) {

                Spacer(modifier = Modifier.height(30.dp)) // Space before return button

                // Return button to go back to previous screen
                Button(
                    onClick = {
                        navController.popBackStack() // Navigate back
                    },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .width(80.dp)
                        .height(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0x7E1D3849), // blue-grey colour
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Return",
                        style = TextStyle(fontSize = 18.sp)
                    )
                }

                Spacer(modifier = Modifier.height(30.dp)) // Space between button and title

                // Admin header
                Text(
                    "Admin",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp),
                    color = Color(0xFF333333) // dark gray colour
                )

                // List of logs displayed in a scrollable column
                LazyColumn {
                    items(logData) { logEntry ->
                        LogEntryItem(logEntry = logEntry) // Custom composable for each log
                    }
                }
            }
        }
    }
}


// Custom composable for each log entry
@Composable
fun LogEntryItem(logEntry: LogEntry) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            Modifier
                .padding(8.dp)
                .fillMaxWidth()
        ) {
            // Event type of log
            Text(
                text = "Event: ${logEntry.event_type}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4CAF50)
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Time stamp of log
            Text(
                text = "Time: ${logEntry.timestamp}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF757575)
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Message of log
            Text(
                text = "Message: ${logEntry.message}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF212121)
            )

            Spacer(modifier = Modifier.height(2.dp))

            // id of user in log
            Text(
                text = "ID: ${logEntry._id}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF212121)
            )
        }
    }
}