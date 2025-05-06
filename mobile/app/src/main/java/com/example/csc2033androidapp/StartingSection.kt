package com.example.csc2033androidapp

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border // Import the border modifier
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box // Import Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row // Keep Row for centering the Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset // Import offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width // Import width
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

// Define your color palette
val White = Color(0xFFFFFFFF)
val LightGrayishCyan = Color(0xFFdee7e4)
val MainBlue = Color(0xFF9ccfff) // Your main color
val LightBlue = Color(0xFFd5e1ff)
val Black = Color(0xFF000000)

@Composable
fun StartingScreen(navController: NavHostController) {
    Column(
        Modifier
            .fillMaxSize()
            .background(White), // Use your main color for the background
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.trashrush_logo), // Changed to your new logo
            contentDescription = "TrashRish Logo", // Updated content description
            modifier = Modifier
                .size(500.dp) // Increased size of the trashrush_logo
                .clip(RoundedCornerShape(16.dp)) // Slightly less rounded corners
        )

        Spacer(modifier = Modifier.height(0.dp)) // Adjusted spacing to compensate for larger logo

        // Login Button and Logo in a Box within a Row for centering
        Row(
            horizontalArrangement = Arrangement.Center, // Center the Box horizontally within the Row
            modifier = Modifier.fillMaxWidth()
        ) {
            Box { // Use Box to stack Button and Image
                Button(
                    onClick = {
                        navController.navigate(Routes.loginScreen)
                    },
                    modifier = Modifier
                        .width(300.dp)
                        .height(75.dp)
                        .border(8.dp, MainBlue, RoundedCornerShape(8.dp))
                        .offset(x = -40.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp), // Adjusted padding inside the button
                    shape = RoundedCornerShape(32.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = White, // Change button background to White
                        contentColor = Black // Text color
                    )
                ) {
                    Text(
                        text = "Login",
                        style = TextStyle(fontSize = 24.sp)
                    )
                }
                // Image placed within the Box
                Image(
                    painter = painterResource(id = R.drawable.login_logo), // Your login logo
                    contentDescription = "Login Icon",
                    modifier = Modifier
                        .size(160.dp) // Increased size of the logo image
                        .align(Alignment.CenterEnd) // Align the image to the end (right) of the Box
                        .offset(x = 30.dp, y = -43.dp) // Offset the image to the right to overlap the button
                )
            }
        }


        Spacer(modifier = Modifier.height(64.dp)) // Adjusted spacing

        // Registration Button and Logo in a Box within a Row for centering
        Row(
            horizontalArrangement = Arrangement.Center, // Center the Box horizontally within the Row
            modifier = Modifier.fillMaxWidth()
        ) {
            Box { // Use Box to stack Button and Image
                Button(
                    onClick = {
                        navController.navigate(Routes.registrationScreen)
                    },
                    modifier = Modifier
                        .width(300.dp) // New width
                        .height(75.dp) // New height
                        .border(8.dp, MainBlue, RoundedCornerShape(8.dp)) // New border
                        .offset(x = -25.dp), // Adjusted offset
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp), // Adjusted padding inside the button
                    shape = RoundedCornerShape(32.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = White, // Change button background to White
                        contentColor = Black // Text color
                    )
                ) {
                    Text(
                        text = "Registration",
                        style = TextStyle(fontSize = 24.sp)
                    )
                }
                // Image placed within the Box
                Image(
                    painter = painterResource(id = R.drawable.register_logo), // Your registration logo
                    contentDescription = "Registration Icon",
                    modifier = Modifier
                        .size(200.dp)
                        .align(Alignment.CenterEnd) // Align the image to the end (right) of the Box
                        .offset(x = 85.dp, y = -60.dp) // Offset the image to the right to overlap the button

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
            .background(Color(0xFFd5e1ff)),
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
            .background(Color(0xFFd5e1ff)),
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


