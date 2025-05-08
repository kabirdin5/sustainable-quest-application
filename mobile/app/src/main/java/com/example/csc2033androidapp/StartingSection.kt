package com.example.csc2033androidapp

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

val White = Color(0xFFFFFFFF)
val LightGrayishCyan = Color(0xFFdee7e4)
val MainBlue = Color(0xFF9ccfff)
val LightBlue = Color(0xFFd5e1ff)
val Black = Color(0xFF000000)

object isAdmin {
    var Admin = false
}

@Composable
fun StartingScreen(navController: NavHostController) {
    // State variable to toggle between Login and Registration views.
    var isLogin by remember { mutableStateOf(true) }

    // State variables for login form inputs.
    var loginUsernameEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

    // State variables for registration form inputs.
    var registerUsername by remember { mutableStateOf("") }
    var registerEmail by remember { mutableStateOf("") }
    var registerPassword by remember { mutableStateOf("") }
    var registerConfirmPassword by remember { mutableStateOf("") }

    // Obtain the context for showing Toast messages.
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlue)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Display the app logo at the top.
        Image(
            painter = painterResource(id = R.drawable.trashrush_logo),
            contentDescription = "TrashRush Logo",
            modifier = Modifier
                .height(100.dp)
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )

        // Authentication card container.
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                // Button row to toggle between Login and Register.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = { isLogin = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLogin) MainBlue else LightGrayishCyan,
                            contentColor = if (isLogin) Black else Black
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 4.dp)
                    ) {
                        Text("Login")
                    }
                    Button(
                        onClick = { isLogin = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isLogin) MainBlue else LightGrayishCyan,
                            contentColor = if (!isLogin) Black else Black
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 4.dp)
                    ) {
                        Text("Register")
                    }
                }

                if (isLogin) {
                    // --- Login Section ---
                    Text(
                        text = "Login",
                        fontSize = 24.sp,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Input field for username or email.
                    OutlinedTextField(
                        value = loginUsernameEmail,
                        onValueChange = { loginUsernameEmail = it },
                        label = { Text("Username/Email") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Input field for password with masked visual.
                    OutlinedTextField(
                        value = loginPassword,
                        onValueChange = { loginPassword = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Login button; performs login asynchronously.
                    Button(
                        onClick = {
                            // Attempt login on the main dispatcher.
                            CoroutineScope(Dispatchers.Main).launch {
                                val success = loginUser(loginUsernameEmail, loginPassword)

                                if ((loginUsernameEmail == "admin" || loginUsernameEmail == "admin@email.com") && loginPassword == "admin") {
                                    isAdmin.Admin = true
                                    Toast.makeText(context, "Admin Login Successful", Toast.LENGTH_LONG).show()
                                    navController.navigate(Routes.adminScreen)
                                } else if (success) {
                                    Toast.makeText(context, "Login Successful", Toast.LENGTH_LONG).show()
                                    navController.navigate(Routes.mapScreen)
                                } else {
                                    Toast.makeText(context, "Incorrect Login Details", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        modifier = Modifier.width(120.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MainBlue,
                            contentColor = White
                        )
                    ) {
                        Text("Login")
                    }

                    // Prompt text and link to switch to the Registration form.
                    Text (
                        text = "Don't have an account?",
                        style = TextStyle(fontSize = 15.sp),
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Text(
                        text = "Register",
                        style = TextStyle(
                            fontSize = 15.sp,
                            color = MainBlue,
                            textDecoration = TextDecoration.Underline
                        ),
                        modifier = Modifier
                            .clickable {
                                // Switch to registration view.
                                isLogin = false
                            }
                            .align(Alignment.Start)
                    )

                } else {
                    Text(
                        text = "Registration",
                        fontSize = 24.sp,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Input field for new username.
                    OutlinedTextField(
                        value = registerUsername,
                        onValueChange = { registerUsername = it },
                        label = { Text("Username") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    // Input field for new email.
                    OutlinedTextField(
                        value = registerEmail,
                        onValueChange = { registerEmail = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    // Input field for new password with masked input.
                    OutlinedTextField(
                        value = registerPassword,
                        onValueChange = { registerPassword = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    // Input field for confirming new password.
                    OutlinedTextField(
                        value = registerConfirmPassword,
                        onValueChange = { registerConfirmPassword = it },
                        label = { Text("Confirm Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Register button; validates inputs and registers the user asynchronously.
                    Button(
                        onClick = {
                            CoroutineScope(Dispatchers.Main).launch {
                                if (registerPassword != registerConfirmPassword) {
                                    Toast.makeText(context, "Passwords do not match.", Toast.LENGTH_LONG).show()
                                    return@launch
                                }

                                val (success, message) = registerUser(registerUsername, registerEmail, registerPassword)
                                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                if (success) {
                                    // On successful registration, switch to login view.
                                    isLogin = true
                                }
                            }
                        },
                        modifier = Modifier.width(120.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MainBlue,
                            contentColor = White
                        )
                    ) {
                        Text("Register")
                    }

                    // Prompt text and link to switch back to the Login form.
                    Text (
                        text = "Already have an account?",
                        style = TextStyle(fontSize = 15.sp),
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Text(
                        text = "Login",
                        style = TextStyle(
                            fontSize = 15.sp,
                            color = MainBlue,
                            textDecoration = TextDecoration.Underline
                        ),
                        modifier = Modifier
                            .clickable {
                                // Switch back to login view.
                                isLogin = true
                            }
                            .align(Alignment.Start)
                    )
                }
            }
        }
    }
}
