package com.sednuzo8.qedcun.presentation.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sednuzo8.qedcun.R
import com.sednuzo8.qedcun.core.di.ServiceLocator
import com.sednuzo8.qedcun.core.theme.AccentCrimson
import com.sednuzo8.qedcun.core.theme.Brass
import com.sednuzo8.qedcun.core.theme.PalaceBlack
import com.sednuzo8.qedcun.core.theme.PalaceSurfaceAlt
import com.sednuzo8.qedcun.core.theme.PalaceSurfaceWarm
import com.sednuzo8.qedcun.core.theme.PrimaryGold
import com.sednuzo8.qedcun.core.theme.SecondaryGold
import com.sednuzo8.qedcun.core.theme.TextMuted
import com.sednuzo8.qedcun.core.theme.TextSecondary
import com.sednuzo8.qedcun.core.ui.ScreenBackground

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val splashViewModel: SplashViewModel = viewModel(factory = ServiceLocator.factory)
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()
    val revealed by splashViewModel.revealed.collectAsStateWithLifecycle()

    LaunchedEffect(finished) {
        if (finished) onFinished()
    }

    val loop = rememberInfiniteTransition(label = "splashLoop")
    val compass by loop.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "compassSpin"
    )
    val breath by loop.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bellBreath"
    )

    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(
                PalaceBlack.copy(alpha = 0.90f),
                PalaceSurfaceWarm.copy(alpha = 0.95f),
                PalaceBlack.copy(alpha = 0.95f)
            )
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp)
        ) {
            AnimatedVisibility(
                visible = revealed,
                enter = scaleIn(spring(dampingRatio = 0.55f, stiffness = 420f)) +
                    fadeIn(tween(durationMillis = 420))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(
                        modifier = Modifier
                            .size(268.dp)
                            .rotate(compass)
                            .alpha(0.12f)
                    ) {
                        val centre = Offset(size.width / 2f, size.height / 2f)
                        for (step in 1..3) {
                            drawCircle(
                                color = PrimaryGold,
                                radius = size.minDimension / 2f - step * 18f,
                                center = centre,
                                style = Stroke(width = 2f)
                            )
                        }
                        for (spoke in 0 until 8) {
                            val angle = spoke * 45.0
                            val radians = Math.toRadians(angle)
                            val reach = size.minDimension / 2f - 18f
                            drawLine(
                                color = SecondaryGold,
                                start = centre,
                                end = Offset(
                                    centre.x + (Math.cos(radians) * reach).toFloat(),
                                    centre.y + (Math.sin(radians) * reach).toFloat()
                                ),
                                strokeWidth = 1.5f
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = PalaceSurfaceWarm,
                        border = BorderStroke(2.dp, Brass),
                        shadowElevation = 18.dp,
                        modifier = Modifier.size(196.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(R.drawable.logo),
                                contentDescription = stringResource(R.string.cd_emblem),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(168.dp)
                            )
                        }
                    }
                    Canvas(modifier = Modifier.size(212.dp)) {
                        drawArc(
                            color = AccentCrimson,
                            startAngle = 120f,
                            sweepAngle = 300f,
                            useCenter = false,
                            topLeft = Offset(4f, 4f),
                            size = Size(size.width - 8f, size.height - 8f),
                            style = Stroke(width = 6f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            AnimatedVisibility(
                visible = revealed,
                enter = fadeIn(tween(durationMillis = 480)) +
                    slideInVertically(tween(durationMillis = 480)) { full -> full / 2 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box {
                        Text(
                            text = stringResource(R.string.app_title),
                            style = MaterialTheme.typography.displaySmall,
                            color = PalaceBlack,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(start = 2.dp, top = 2.dp)
                        )
                        Text(
                            text = stringResource(R.string.app_title),
                            style = MaterialTheme.typography.displaySmall,
                            color = SecondaryGold,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.app_tagline),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(44.dp))

            LinearProgressIndicator(
                color = PrimaryGold,
                trackColor = PalaceSurfaceAlt,
                modifier = Modifier
                    .width(180.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )

            Spacer(modifier = Modifier.height(16.dp))

            Canvas(
                modifier = Modifier
                    .width(74.dp)
                    .height(10.dp)
                    .alpha(breath)
            ) {
                val gap = size.width / 4f
                for (dot in 1..3) {
                    drawCircle(
                        color = PrimaryGold,
                        radius = 4f,
                        center = Offset(gap * dot, size.height / 2f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.loading_the_court),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.30f)
        ) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, PalaceBlack),
                    center = Offset(size.width / 2f, size.height * 0.42f),
                    radius = size.maxDimension * 0.62f
                )
            )
        }
    }
}
