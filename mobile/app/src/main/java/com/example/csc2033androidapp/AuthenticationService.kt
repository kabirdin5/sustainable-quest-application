package com.example.csc2033androidapp

import android.util.Log
import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.bodyAsText
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive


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

@Serializable
data class RegistrationResponse(
    val message: String? = null,
    val error: String? = null
)

object UserManager {
    var userId: String? = null
}

suspend fun registerUser(username: String, email: String, password: String): Pair<Boolean, String> {

    val user = UserRegistration(
        username = username,
        email = email,
        password = password,
    )

    return try {
        val response = httpClient.post("http://ec2-54-165-7-140.compute-1.amazonaws.com/register") {
            contentType(ContentType.Application.Json)
            setBody(user)
        }
<<<<<<< Updated upstream

=======
        //response.status == HttpStatusCode.Created
>>>>>>> Stashed changes
        val body = response.body<RegistrationResponse>()
        if (response.status == HttpStatusCode.Created) {
            // Always use this message if registration is successful
            Pair(true, "Registration Successful! Please Log In.")
        } else {
            // Use backend error message if present, fallback otherwise
<<<<<<< Updated upstream
            Pair(false, body.error?.ifBlank { null } ?: "Registration Failed.")
        }

    } catch (e: Exception) {
        Pair(false, "Registration Failed. Please try again.")
=======
            Pair(false, body.error?.ifBlank { null } ?: "Registration Failed Else.")
        }
    } catch (e: Exception) {
        Log.e("RegisterError", "Other error: ${e.message}")
        Pair(false, "Registration Failed Catch.")
>>>>>>> Stashed changes
    }
}


// Function to perform login
suspend fun loginUser(usernameEmail: String, password: String): Boolean {
    return try {
        val response = httpClient.post("http://ec2-54-165-7-140.compute-1.amazonaws.com/login") {
            contentType(ContentType.Application.Json)
            setBody(
                mapOf(
                    "usernameEmail" to usernameEmail,
                    "password" to password
                )
            )
        }
        if (response.status == HttpStatusCode.OK) {
            val responseBody = response.bodyAsText()
            val json = Json.parseToJsonElement(responseBody).jsonObject
            val userId = json["user_id"]?.jsonPrimitive?.contentOrNull

            if (userId != null) {
                UserManager.userId = userId
                true
            } else {
                false
            }
        } else {
            false
        }
    } catch (e: Exception) {
        false
    }
}