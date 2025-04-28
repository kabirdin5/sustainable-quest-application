package com.example.csc2033androidapp.network

import io.ktor.client.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

// Create a Ktor HttpClient
val httpClient = HttpClient(OkHttp) {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
}

// Function to perform registration
suspend fun registerUser(username: String, email: String, password: String): Boolean {
    return try {
        val response = httpClient.post("https://ec2-98-82-3-82.compute-1.amazonaws.com/register") {
            contentType(ContentType.Application.Json)
            setBody(
                mapOf(
                    "username" to username,
                    "email" to email,
                    "password" to password
                )
            )
        }
        response.status == HttpStatusCode.Created
    } catch (e: Exception) {
        false
    }
}

// Function to perform login
suspend fun loginUser(usernameEmail: String, password: String): Boolean {
    return try {
        val response = httpClient.post("https://ec2-98-82-3-82.compute-1.amazonaws.com/login") {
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
