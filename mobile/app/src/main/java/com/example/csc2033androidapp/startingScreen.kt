package com.example.csc2033androidapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StartingScreen() {
    Column (
        Modifier
            .fillMaxSize()
            .background(Color(0xFF90EE90)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = {  },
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
            onClick = {  },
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