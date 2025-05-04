package com.example.csc2033androidapp

import io.ktor.client.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

// Create a Ktor HttpClient
var httpClient = HttpClient(OkHttp) {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
}


@Serializable
data class UserRegistration(
    val username: String,
    val email: String,
    val password: String,
    val role: String = "user",
    val totalCompletedTasks: Int = 0,
    val points: Int = 0,
    val dailyStreak: Int = 0,
    val profilePic: String? = null,
    val registrationDate: String? = null
)

suspend fun registerUser(username: String, email: String, password: String): Boolean {
    val currentDateTimeUtc = Clock.System.now().toLocalDateTime(TimeZone.UTC).toString()

    val user = UserRegistration(
        username = username,
        email = email,
        password = password,
        registrationDate = currentDateTimeUtc
    )

    return try {
        val response = httpClient.post("http://ec2-98-82-3-82.compute-1.amazonaws.com/register") {
            contentType(ContentType.Application.Json)
            setBody(user)
        }
        response.status == HttpStatusCode.Created
    } catch (e: Exception) {
        false
    }
}


// Function to perform login
suspend fun loginUser(usernameEmail: String, password: String): Boolean {
    return try {
        val response = httpClient.post("http://ec2-98-82-3-82.compute-1.amazonaws.com/login") {
            contentType(ContentType.Application.Json)
            setBody(
                mapOf(
                    "usernameEmail" to usernameEmail,
                    "password" to password
                )
            )
        }
        response.status == HttpStatusCode.OK
    } catch (e: Exception) {
        false
    }
}
