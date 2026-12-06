package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SoftWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

private data class GoldDustParticle(
    val xFraction: Float,
    val yBaseFraction: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val alphaPeak: Float,
    val phase: Float,
)

@Composable
fun LaunchSplashIntro(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    autoDismissMillis: Long = 2750L,
) {
    val scope = rememberCoroutineScope()
    var isExiting by remember { mutableStateOf(false) }

    val backdropAlpha = remember { Animatable(0f) }
    val crestScale = remember { Animatable(0.68f) }
    val crestAlpha = remember { Animatable(0f) }
    val ringWave = remember { Animatable(0f) }
    val shimmerProgress = remember { Animatable(-0.6f) }
    val dividerProgress = remember { Animatable(0f) }
    val taglineAlpha = remember { Animatable(0f) }
    val taglineOffsetY = remember { Animatable(26f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    val particles = remember {
        List(22) { index ->
            val f = (index + 1) / 22f
            GoldDustParticle(
                xFraction = ((index * 37 + 13) % 100) / 100f,
                yBaseFraction = ((index * 53 + 29) % 100) / 100f,
                radiusDp = 1.2f + (index % 4) * 0.65f,
                speedFactor = 0.7f + (index % 5) * 0.22f,
                alphaPeak = 0.25f + (index % 4) * 0.16f,
                phase = f * 2f * PI.toFloat(),
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splashInfinite")
    val ambientAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ambientAngle",
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowPulse",
    )
    val particleDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "particleDrift",
    )

    fun triggerExit(fast: Boolean = false) {
        if (isExiting) return
        isExiting = true
        scope.launch {
            val exitDuration = if (fast) 240 else 420
            launch {
                exitScale.animateTo(
                    targetValue = 1.07f,
                    animationSpec = tween(durationMillis = exitDuration, easing = FastOutSlowInEasing),
                )
            }
            exitAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = exitDuration, easing = FastOutSlowInEasing),
            )
            onFinished()
        }
    }

    LaunchedEffect(Unit) {
        launch {
            backdropAlpha.animateTo(1f, animationSpec = tween(320, easing = FastOutSlowInEasing))
        }
        launch {
            delay(80L)
            launch {
                crestAlpha.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
            }
            crestScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.62f,
                    stiffness = Spring.StiffnessLow,
                ),
            )
        }
        launch {
            delay(180L)
            ringWave.animateTo(1f, animationSpec = tween(1450, easing = FastOutSlowInEasing))
        }
        launch {
            delay(460L)
            shimmerProgress.animateTo(1.55f, animationSpec = tween(920, easing = FastOutSlowInEasing))
            shimmerProgress.snapTo(-0.55f)
            delay(220L)
            shimmerProgress.animateTo(1.55f, animationSpec = tween(820, easing = FastOutSlowInEasing))
        }
        launch {
            delay(540L)
            dividerProgress.animateTo(1f, animationSpec = tween(560, easing = FastOutSlowInEasing))
        }
        launch {
            delay(620L)
            launch {
                taglineAlpha.animateTo(1f, animationSpec = tween(460, easing = FastOutSlowInEasing))
            }
            taglineOffsetY.animateTo(0f, animationSpec = tween(460, easing = FastOutSlowInEasing))
        }

        if (autoDismissMillis > 0L) {
            delay(autoDismissMillis)
            triggerExit(fast = false)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF030303))
            .graphicsLayer {
                alpha = exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { triggerExit(fast = true) },
            )
            .testTag("launch_splash_container"),
    ) {
        val compactHeight = maxHeight < 640.dp

        // Layered atmospheric radial glow, counter-rotating kinetic halos & rising gold dust
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.45f)
            val minDim = size.minDimension

            // Warm champagne obsidian aura behind crest
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldPrimary.copy(alpha = 0.24f * backdropAlpha.value),
                        GoldPrimary.copy(alpha = 0.09f * backdropAlpha.value),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = minDim * 0.62f * glowPulse,
                ),
                radius = minDim * 0.62f * glowPulse,
                center = center,
            )

            // Secondary subtle steel-silver spotlight at top edge
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.08f * backdropAlpha.value),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.16f),
                    radius = minDim * 0.48f,
                ),
                radius = minDim * 0.48f,
                center = Offset(size.width * 0.5f, size.height * 0.16f),
            )

            // Dual outward-expanding pulse rings synced with logo snap-in
            if (ringWave.value > 0.01f && ringWave.value < 0.99f) {
                val r1 = minDim * (0.24f + ringWave.value * 0.52f)
                val a1 = ((1f - ringWave.value) * 0.52f).coerceIn(0f, 1f)
                drawCircle(
                    color = GoldLight.copy(alpha = a1),
                    radius = r1,
                    center = center,
                    style = Stroke(width = 2.dp.toPx()),
                )

                val delayedWave = ((ringWave.value - 0.18f) / 0.82f).coerceIn(0f, 1f)
                if (delayedWave > 0.01f) {
                    val r2 = minDim * (0.22f + delayedWave * 0.46f)
                    val a2 = ((1f - delayedWave) * 0.34f).coerceIn(0f, 1f)
                    drawCircle(
                        color = GoldPrimary.copy(alpha = a2),
                        radius = r2,
                        center = center,
                        style = Stroke(width = 1.2.dp.toPx()),
                    )
                }
            }

            // Counter-rotating precision gold celestial arcs
            val outerRingRadius = minDim * 0.42f
            rotate(degrees = ambientAngle, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            GoldPrimary.copy(alpha = 0.45f * crestAlpha.value),
                            GoldLight.copy(alpha = 0.7f * crestAlpha.value),
                            Color.Transparent,
                        ),
                        center = center,
                    ),
                    startAngle = 0f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(center.x - outerRingRadius, center.y - outerRingRadius),
                    size = Size(outerRingRadius * 2f, outerRingRadius * 2f),
                    style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
                )
                drawArc(
                    color = GoldPrimary.copy(alpha = 0.25f * crestAlpha.value),
                    startAngle = 185f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(center.x - outerRingRadius, center.y - outerRingRadius),
                    size = Size(outerRingRadius * 2f, outerRingRadius * 2f),
                    style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            val innerRingRadius = minDim * 0.36f
            rotate(degrees = -ambientAngle * 1.4f, pivot = center) {
                drawArc(
                    color = GoldLight.copy(alpha = 0.22f * crestAlpha.value),
                    startAngle = 40f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(center.x - innerRingRadius, center.y - innerRingRadius),
                    size = Size(innerRingRadius * 2f, innerRingRadius * 2f),
                    style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // Rising golden bokeh dust
            particles.forEach { p ->
                val cycle = (particleDrift * p.speedFactor + p.yBaseFraction) % 1f
                val y = size.height * (1f - cycle)
                val driftX = sin((particleDrift * 2f * PI + p.phase).toDouble()).toFloat() * 14.dp.toPx()
                val x = (size.width * p.xFraction + driftX).coerceIn(0f, size.width)
                val edgeFade = sin((cycle * PI)).toFloat().coerceIn(0f, 1f)
                val dotAlpha = p.alphaPeak * edgeFade * backdropAlpha.value
                drawCircle(
                    color = GoldLight.copy(alpha = dotAlpha),
                    radius = p.radiusDp.dp.toPx(),
                    center = Offset(x, y),
                )
            }
        }

        // Top Signature Pill
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = if (compactHeight) 14.dp else 26.dp, start = 20.dp, end = 20.dp)
                .graphicsLayer { alpha = taglineAlpha.value },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = GoldPrimary,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = "WIDAX GROUP · EXPERIENCIA EXCLUSIVA",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 2.4.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = GoldLight,
                textAlign = TextAlign.Center,
            )
        }

        // Center Dramatic Crest Stage
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 390.dp)
                    .fillMaxWidth(0.92f)
                    .aspectRatio(1.48f)
                    .graphicsLayer {
                        scaleX = crestScale.value
                        scaleY = crestScale.value
                        alpha = crestAlpha.value
                    }
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.widax_intro_logo),
                    contentDescription = "Logotipo WIDAX GROUP: Innovación, Rendimiento, Estilo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                )

                // Soft perimeter vignette blending the logo black edges invisibly into #030303
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    Color(0xFF030303).copy(alpha = 0.62f),
                                    Color(0xFF030303),
                                ),
                            )
                        )
                )

                // Traveling metallic diagonal spotlight sweep across logo letters
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val beamCenterX = size.width * shimmerProgress.value
                    val beamWidth = size.width * 0.28f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                GoldLight.copy(alpha = 0.10f),
                                Color.White.copy(alpha = 0.22f),
                                GoldPrimary.copy(alpha = 0.12f),
                                Color.Transparent,
                            ),
                            start = Offset(beamCenterX - beamWidth, 0f),
                            end = Offset(beamCenterX + beamWidth, size.height),
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (compactHeight) 14.dp else 22.dp))

            // Expanding golden horizon line
            Box(
                modifier = Modifier
                    .widthIn(max = 260.dp)
                    .fillMaxWidth(0.68f * dividerProgress.value.coerceAtLeast(0.01f))
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                GoldPrimary,
                                GoldLight,
                                GoldPrimary,
                                Color.Transparent,
                            )
                        )
                    )
            )

            Spacer(modifier = Modifier.height(if (compactHeight) 12.dp else 18.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.graphicsLayer {
                    alpha = taglineAlpha.value
                    translationY = taglineOffsetY.value
                },
            ) {
                Text(
                    text = "ESENZA  ·  DRAKO  ·  WIDAX",
                    fontFamily = PlayfairDisplayFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compactHeight) 15.sp else 18.sp,
                    letterSpacing = 3.2.sp,
                    color = OffWhite,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "ALTA PERFUMERÍA · NUTRICIÓN · ALTO RENDIMIENTO",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.8.sp,
                    ),
                    color = SoftWhite.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Bottom Interactive Enter / Skip Pill
        Surface(
            onClick = { triggerExit(fast = true) },
            shape = RoundedCornerShape(99.dp),
            color = Color(0xFF14110B).copy(alpha = 0.88f),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.55f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (compactHeight) 20.dp else 32.dp)
                .graphicsLayer { alpha = taglineAlpha.value }
                .minimumInteractiveComponentSize()
                .testTag("launch_splash_skip"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "EXPLORAR BOUTIQUE",
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.6.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = GoldLight,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Entrar a la aplicación",
                    tint = GoldLight,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
