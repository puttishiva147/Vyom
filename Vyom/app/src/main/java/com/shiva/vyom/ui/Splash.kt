package com.shiva.vyom.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shiva.vyom.R
import kotlinx.coroutines.delay

object SplashGate { var shown = false }

/** The mark lights up dot by dot (the red tip last), then VYOM scans in. */
@Composable
fun Splash(onDone: () -> Unit) {
    val build = remember { Animatable(0f) }
    val word = remember { Animatable(0f) }
    val tag = remember { Animatable(0f) }
    val out = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        build.animateTo(1f, tween(2100, easing = LinearEasing))
        delay(120)
        word.animateTo(1f, tween(1100, easing = LinearEasing))
        tag.animateTo(1f, tween(400))
        delay(1100)
        out.animateTo(0f, tween(650))
        SplashGate.shown = true
        onDone()
    }

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = out.value }
            .background(Vx.Graphite),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.size(220.dp, 190.dp)) {
                val pitch = this.size.width / 7f
                drawMatrix(VMARK, Offset.Zero, pitch, pitch * 0.36f, reveal = build.value)
            }
            Spacer(Modifier.height(30.dp))
            DotText("VYOM", pitch = 9.dp, ghost = true, reveal = { word.value })
            Spacer(Modifier.height(22.dp))
            Text(
                "A DESKTOP FOR YOUR TV",
                color = Vx.Dim,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 4.sp,
                modifier = Modifier.graphicsLayer { alpha = tag.value }
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "From",
                color = Vx.Ivory.copy(alpha = 0.72f),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 2.sp,
                modifier = Modifier.graphicsLayer { alpha = tag.value }
            )
            Spacer(Modifier.height(6.dp))
            Image(
                painter = painterResource(R.drawable.stg_primary_monogram),
                contentDescription = "STG",
                modifier = Modifier.size(width = 64.dp, height = 38.dp).graphicsLayer { alpha = tag.value }
            )
        }
    }
}
