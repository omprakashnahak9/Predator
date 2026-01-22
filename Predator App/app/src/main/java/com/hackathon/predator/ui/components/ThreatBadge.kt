package com.hackathon.predator.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hackathon.predator.ui.theme.ThreatHigh
import com.hackathon.predator.ui.theme.ThreatLow
import com.hackathon.predator.ui.theme.ThreatMedium

@Composable
fun ThreatBadge(threatScore: Int) {
    val color = when {
        threatScore <= 30 -> ThreatLow
        threatScore <= 70 -> ThreatMedium
        else -> ThreatHigh
    }

    val label = when {
        threatScore <= 30 -> "LOW"
        threatScore <= 70 -> "MEDIUM"
        else -> "HIGH"
    }

    Text(
        text = label,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = Modifier
            .background(color, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}
