package com.example.csc2033androidapp

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfileScreen() {
    val profileName = "F3ARxThunderZ"
    val dailyStreak = "10"
    val totalPoints = "1234"
    val tasksCompleted = "25"
    val startDate = "17-04-2025"

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF87CEEB))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        Text(
            profileName,
            modifier = Modifier.padding(top = 20.dp),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 37.sp,
                fontWeight = FontWeight.Bold
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        Image(
            painter = painterResource(id = R.drawable.profile_icon),
            contentDescription = "Profile Picture",
            modifier = Modifier
                .size(250.dp)
                .clip(RoundedCornerShape(50.dp))
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {},
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .width(100.dp)
                .height(40.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF36454F),
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Edit Profile",
                style = TextStyle(fontSize = 15.sp)
            )
        }

        Spacer(modifier = Modifier.height(100.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = 20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(text = "Daily Streak: $dailyStreak", fontSize = 18.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = "Total Points: $totalPoints", fontSize = 18.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = "Tasks Completed: $tasksCompleted", fontSize = 18.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = "Start Date: $startDate", fontSize = 18.sp)
        }
    }
}