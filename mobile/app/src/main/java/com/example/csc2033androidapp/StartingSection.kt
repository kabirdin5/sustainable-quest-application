package com.example.csc2033androidapp

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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

@Composable
fun StartingScreen(navController: NavHostController) {
    Column (
        Modifier
            .fillMaxSize()
            .background(Color(0xFF90EE90)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier
                .size(400.dp)
                .clip(RoundedCornerShape(50.dp))
        )

        Spacer(modifier = Modifier.height(100.dp))

        Button(
            onClick = {
                navController.navigate(Routes.loginScreen)
            },
            Modifier.width(150.dp),
            contentPadding = PaddingValues(horizontal = 32.dp, vertical = 20.dp)
        ) {
            Text(
                text = "Login",
                style = TextStyle(fontSize = 30.sp)
            )

        }
        Spacer(modifier = Modifier.height(100.dp))
        Button(
            onClick = {
                navController.navigate(Routes.registrationScreen)
                      },
            Modifier.width(240.dp),
            contentPadding = PaddingValues(horizontal = 32.dp, vertical = 20.dp)
        ) {
            Text(
                text = "Registration",
                style = TextStyle(fontSize = 30.sp)
            )

        }
    }
}

@Composable
fun RegistrationScreen(navController: NavHostController) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA90EE90)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "Registration",
                    fontSize = 24.sp,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirm Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                val context = LocalContext.current
                Button(
                    onClick = {
                        /*CoroutineScope(Dispatchers.Main).launch {
                            if (password != confirmPassword) {
                                Toast.makeText(context, "Passwords do not match.", Toast.LENGTH_LONG).show()
                                return@launch
                            }

                            val (success, message) = registerUser(username, email, password)
                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                            if (success) {
                                navController.navigate(Routes.loginScreen)
                            }
                        }*/
                        CoroutineScope(Dispatchers.Main).launch {
                            if (password != confirmPassword) {
                                Toast.makeText(context, "Passwords do not match.", Toast.LENGTH_LONG).show()
                                return@launch
                            }

                            val (success, message) = registerUser(username, email, password)
                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                            if (success) {
                                navController.navigate(Routes.loginScreen)
                            }
                        }

                    },
                    Modifier.width(100.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Register",
                        style = TextStyle(fontSize = 15.sp)
                    )

                }

                Spacer(modifier = Modifier.height(20.dp))

                Text (
                    text = "Already have an account?",
                    style = TextStyle(fontSize = 15.sp),
                    modifier = Modifier.align(Alignment.Start)
                )
                Text(
                    text = "Login",
                    style = TextStyle(
                        fontSize = 15.sp,
                        color = Color(0xFF00008B),
                        textDecoration = TextDecoration.Underline
                    ),
                    modifier = Modifier
                        .clickable {
                            navController.navigate(Routes.loginScreen)
                        }
                        .align(Alignment.Start)
                )
            }
        }
    }
}


@Composable
fun LoginScreen(navController: NavHostController) {
    var usernameEmail by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA90EE90)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "Login",
                    fontSize = 24.sp,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = usernameEmail,
                    onValueChange = { usernameEmail = it },
                    label = { Text("Username/Email") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                val context = LocalContext.current
                Button(
                    onClick = {
                        CoroutineScope(Dispatchers.Main).launch {
                            val success = loginUser(usernameEmail, password)

                            if (success) {
                                Toast.makeText(context, "Login Successful", Toast.LENGTH_LONG).show()
                                navController.navigate(Routes.mapScreen)
                            } else {
                                Toast.makeText(context, "Incorrect Login Details", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    Modifier.width(80.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Login",
                        style = TextStyle(fontSize = 15.sp)
                    )

                }

                Spacer(modifier = Modifier.height(20.dp))

                Text (
                    text = "Don't have an account?",
                    style = TextStyle(fontSize = 15.sp),
                    modifier = Modifier.align(Alignment.Start)
                )
                Text(
                    text = "Register",
                    style = TextStyle(
                        fontSize = 15.sp,
                        color = Color(0xFF00008B),
                        textDecoration = TextDecoration.Underline
                    ),
                    modifier = Modifier
                        .clickable {
                            navController.navigate(Routes.registrationScreen)
                        }
                        .align(Alignment.Start)
                )
            }
        }
    }
}


