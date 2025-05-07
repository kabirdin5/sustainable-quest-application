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

@Composable
fun StartingScreen(navController: NavHostController) {
    var isLogin by remember { mutableStateOf(true) }

    var loginUsernameEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

    var registerUsername by remember { mutableStateOf("") }
    var registerEmail by remember { mutableStateOf("") }
    var registerPassword by remember { mutableStateOf("") }
    var registerConfirmPassword by remember { mutableStateOf("") }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlue)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.trashrush_logo),
            contentDescription = "TrashRush Logo",
            modifier = Modifier
                .height(100.dp)
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                  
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
                    Text(
                        text = "Login",
                        fontSize = 24.sp,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = loginUsernameEmail,
                        onValueChange = { loginUsernameEmail = it },
                        label = { Text("Username/Email") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = loginPassword,
                        onValueChange = { loginPassword = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            CoroutineScope(Dispatchers.Main).launch {
                                val success = loginUser(loginUsernameEmail, loginPassword)
                                if (success) {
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

                    OutlinedTextField(
                        value = registerUsername,
                        onValueChange = { registerUsername = it },
                        label = { Text("Username") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = registerEmail,
                        onValueChange = { registerEmail = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = registerPassword,
                        onValueChange = { registerPassword = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = registerConfirmPassword,
                        onValueChange = { registerConfirmPassword = it },
                        label = { Text("Confirm Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            CoroutineScope(Dispatchers.Main).launch {
                                if (registerPassword != registerConfirmPassword) {
                                    Toast.makeText(context, "Passwords do not match.", Toast.LENGTH_LONG).show()
                                    return@launch
                                }

                                val success = registerUser(registerUsername, registerEmail, registerPassword)
                                if (success) {
                                    Toast.makeText(context, "Registration Successful! Please Log In.", Toast.LENGTH_LONG).show()
                                    isLogin = true
                                } else {
                                    Toast.makeText(context, "Registration Failed.", Toast.LENGTH_LONG).show()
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
                                isLogin = true
                            }
                            .align(Alignment.Start)
                    )
                }
            }
        }
    }
}