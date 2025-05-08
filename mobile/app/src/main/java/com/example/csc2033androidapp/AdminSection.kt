package com.example.csc2033androidapp

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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


@Serializable
data class LogEntry(
    val _id: String,
    val event_type: String,
    val timestamp: String,
    val message: String,
)

@Composable
fun AdminScreen(navController: NavHostController) {
    var logData by remember { mutableStateOf<List<LogEntry>>(emptyList()) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                val response: HttpResponse = httpClient.get("http://ec2-98-82-3-82.compute-1.amazonaws.com/logs")
                val fetchedLogs: JsonArray = response.body()

                logData = fetchedLogs.map { jsonElement ->
                    val logEntry = jsonElement.jsonObject
                    LogEntry(
                        _id = logEntry["_id"]?.jsonPrimitive?.content ?: "Unknown",
                        event_type = logEntry["event_type"]?.jsonPrimitive?.content ?: "Unknown",
                        timestamp = logEntry["timestamp"]?.jsonPrimitive?.content ?: "Unknown",
                        message = logEntry["message"]?.jsonPrimitive?.content ?: "No message",
                    )
                }
                Log.d("AdminScreen", "Fetched log data: $logData")

            } catch (e: Exception) {
                null
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE0E0E0))
    ) {
        Surface(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFF5F5F5),
            tonalElevation = 2.dp,
        ) {
            Column(Modifier.padding(12.dp)) {

                Spacer(modifier = Modifier.height(30.dp))

                Button(
                    onClick = {
                        navController.popBackStack()
                    },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .width(80.dp)
                        .height(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0x7E1D3849),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Return",
                        style = TextStyle(fontSize = 18.sp)
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))

                Text(
                    "Admin",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp),
                    color = Color(0xFF333333)
                )

                LazyColumn {
                    items(logData) { logEntry ->
                        LogEntryItem(logEntry = logEntry)
                    }
                }
            }
        }
    }
}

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
            Text(
                text = "Event: ${logEntry.event_type}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4CAF50)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Time: ${logEntry.timestamp}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF757575)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Message: ${logEntry.message}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF212121)
            )
            Text(
                text = "ID: ${logEntry._id}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF212121)
            )
        }
    }
}