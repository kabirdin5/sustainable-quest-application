package com.example.csc2033androidapp

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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

val White = Color(0xFFFFFFFF)
val LightGrayishCyan = Color(0xFFdee7e4)
val MainBlue = Color(0xFF9ccfff)
val LightBlue = Color(0xFFd5e1ff)
val Black = Color(0xFF000000)

@Composable
fun StartingScreen(navController: NavHostController) {
    Column(
        Modifier
            .fillMaxSize()
            .background(White),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.trashrush_logo),
            contentDescription = "TrashRish Logo",
            modifier = Modifier
                .size(400.dp)
                .clip(RoundedCornerShape(16.dp))
        )

        Spacer(modifier = Modifier.height(0.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box {
                Button(
                    onClick = {
                        navController.navigate(Routes.loginScreen)
                    },
                    modifier = Modifier
                        .width(300.dp)
                        .height(75.dp)
                        .border(8.dp, MainBlue, RoundedCornerShape(8.dp))
                        .offset(x = -40.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(32.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = White,
                        contentColor = Black
                    )
                ) {
                    Text(
                        text = "Login",
                        style = TextStyle(fontSize = 24.sp)
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.login_logo),
                    contentDescription = "Login Icon",
                    modifier = Modifier
                        .size(160.dp)
                        .align(Alignment.CenterEnd)
                        .offset(x = 30.dp, y = -43.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box {
                Button(
                    onClick = {
                        navController.navigate(Routes.registrationScreen)
                    },
                    modifier = Modifier
                        .width(300.dp)
                        .height(75.dp)
                        .border(8.dp, MainBlue, RoundedCornerShape(8.dp))
                        .offset(x = -25.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(32.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = White,
                        contentColor = Black
                    )
                ) {
                    Text(
                        text = "Registration",
                        style = TextStyle(fontSize = 24.sp)
                    )
                }
                Image(
                    painter = painterResource(id = R.drawable.register_logo),
                    contentDescription = "Registration Icon",
                    modifier = Modifier
                        .size(200.dp)
                        .align(Alignment.CenterEnd)
                        .offset(x = 85.dp, y = -60.dp)
                )
            }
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
            .background(Color(0xFFd5e1ff))
            .border(8.dp, MainBlue, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .padding(16.dp)
                .border(8.dp, MainBlue, RoundedCornerShape(8.dp)),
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
                    letterSpacing = 2.sp,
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
                        CoroutineScope(Dispatchers.Main).launch {
                            if (password != confirmPassword) {
                                Toast.makeText(context, "Passwords do not match.", Toast.LENGTH_LONG).show()
                                return@launch
                            }

                            val success = registerUser(username, email, password)
                            if (success) {
                                Toast.makeText(context, "Registration Successful! Please Log In.", Toast.LENGTH_LONG).show()
                                navController.navigate(Routes.loginScreen)
                            } else {
                                Toast.makeText(context, "Registration Failed.", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    Modifier.width(100.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MainBlue,
                        contentColor = White
                    )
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
                        color = Color(0xFF9ccfff),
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
            .background(Color(0xFFd5e1ff))
            .border(8.dp, MainBlue, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .padding(16.dp)
                .border(8.dp, MainBlue, RoundedCornerShape(8.dp)),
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
                    fontSize = 30.sp,
                    style = MaterialTheme.typography.headlineMedium,
                    letterSpacing = 2.sp,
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
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MainBlue,
                        contentColor = White
                    )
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
                        color = Color(0xFF9ccfff),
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


