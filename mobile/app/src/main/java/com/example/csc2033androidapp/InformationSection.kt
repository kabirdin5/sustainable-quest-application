package com.example.csc2033androidapp

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController

@Composable
fun InformationScreen(navController: NavHostController) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF87CEEB))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Button(
            onClick = {
                navController.popBackStack()
            },
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .width(90.dp)
                .height(45.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0x7E1D3849),
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Return",
                style = TextStyle(fontSize = 25.sp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))


        Text(
            text = "Welcome to TRASHRUSH, part of the Sustainable Quest initiative!\n\n" +
                    "Every piece of litter you pick up helps create cleaner, safer, and more beautiful communities.\n\n" +
                    "By using TRASHRUSH, you’re not just cleaning up, you’re joining a global movement. Our app combines GPS " +
                    "tracking, real-time data, and gamified challenges to make sustainability fun, rewarding, and social. Whether " +
                    "you're competing with friends or just doing your part, every action counts.\n\n" +
                    "Our goal is simple, to turn small, everyday efforts into a powerful force for environmental change.\n\n" +
                    "Thanks for being part of the journey. Keep rushing, your planet thanks you!",
            fontSize = 20.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        Image(
            painter = painterResource(id = R.drawable.goal_image),
            contentDescription = "Goal Image",
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
        )
    }
}