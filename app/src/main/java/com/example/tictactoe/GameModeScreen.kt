package com.example.tictactoe

import android.media.MediaParser
import android.media.MediaPlayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun GameModeScreen(navController: NavController) {

    val context = LocalContext.current

    val audio = MediaPlayer.create(context, R.raw.cllk)

    val backgroundBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF1e3b51),
            Color(0xFF95d4e4),
            Color(0xFF95d4e4),
            Color(0xFF1e3b51)
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Image(
            painter = painterResource(R.drawable.tictactoe),
            contentDescription = null,
            modifier = Modifier
                .size(width = 400.dp, height = 100.dp)
                .offset(x = 0.dp, y = (-50).dp)
        )

        Image(
            painter = painterResource(R.drawable.pvsp),
            contentDescription = null,
            modifier = Modifier
                .size(200.dp)
                .clickable {
                    audio.start()
                    navController.navigate("game/pvp")
                }
        )

        Spacer(modifier = Modifier.height(25.dp))

        Image(
            painter = painterResource(R.drawable.pvsai),
            contentDescription = null,
            modifier = Modifier
                .size(200.dp)
                .clickable {
                    audio.start()
                    navController.navigate("game/ai")
                }
        )
    }
}