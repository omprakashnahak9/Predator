package com.hackathon.predator.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hackathon.predator.ui.theme.AppGradientBrush

@Composable
fun LandingScreen(onGetStarted: () -> Unit) {
    val context = LocalContext.current
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradientBrush)
    ) {
        // Title - Poster Style (Top-Left Aligned, Stacked)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopStart)
                .padding(top = 50.dp, start = 14.dp, end = 24.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "VIGILANT",
                fontSize = 56.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
                letterSpacing = 5.sp,
                lineHeight = 50.sp,
                textAlign = TextAlign.Start
            )
            Text(
                text = "VISION",
                fontSize = 56.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
                letterSpacing = 5.sp,
                modifier = Modifier.offset(y = (-12).dp),
                textAlign = TextAlign.Start
            )
            Text(
                text = "NETWORK",
                fontSize = 56.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
                letterSpacing = 5.sp,
                modifier = Modifier.offset(y = (-22).dp),
                textAlign = TextAlign.Start
            )
        }
        
        // Large Robot Image - Bottom Anchored
        val bitmap = remember {
            try {
                val inputStream = context.assets.open("login/robo-login.png")
                BitmapFactory.decodeStream(inputStream)
            } catch (e: Exception) {
                null
            }
        }
        
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Security Robot",
                modifier = Modifier
                    .fillMaxWidth(1.0f)      // 1.0 se bada allowed hai
                    .height(690.dp)           // BIG size
                    .align(Alignment.BottomCenter)
                    .offset(y = 140.dp),       // 110dp se kam karo
                contentScale = ContentScale.Crop
            )
        } else {
            // Fallback
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .aspectRatio(1f)
                    .align(Alignment.BottomCenter)
                    .offset(y = 100.dp)
                    .background(
                        Color.White.copy(alpha = 0.1f),
                        RoundedCornerShape(200.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🤖",
                    fontSize = 150.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
        
        // Get Started Button - Overlapping robot area
        Button(
            onClick = onGetStarted,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 72.dp)
                .align(Alignment.BottomCenter)
                .offset(y = (-48).dp)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(28.dp),
                    spotColor = Color.Black.copy(alpha = 0.25f)
                ),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(28.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 4.dp,
                pressedElevation = 8.dp
            )
        ) {
            Text(
                text = "Get Started",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true)
@Composable
fun LandingScreenPreview() {
    com.hackathon.predator.ui.theme.PredatorTheme {
        LandingScreen(onGetStarted = {})
    }
}
