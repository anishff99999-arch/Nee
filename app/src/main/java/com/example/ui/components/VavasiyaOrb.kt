package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.OrbState
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.BlueSapphire
import com.example.ui.theme.VioletLuminous
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Futuristic animated 3D glowing AI orb (no human avatar).
 * Visually expresses IDLE, LISTENING, THINKING, SPEAKING, and ERROR states.
 */
@Composable
fun VavasiyaOrb(
    orbState: OrbState,
    audioLevel: Float = 0f,
    size: Dp = 196.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "vavasiya_orb")

    val breath by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (orbState) {
                    OrbState.IDLE -> 3000
                    OrbState.LISTENING -> 1200
                    OrbState.THINKING -> 950
                    OrbState.SPEAKING -> 760
                    OrbState.ERROR -> 1000
                },
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath",
    )

    val floatPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "float",
    )

    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (orbState) {
                    OrbState.THINKING -> 2600
                    OrbState.SPEAKING -> 4200
                    OrbState.LISTENING -> 5000
                    OrbState.ERROR -> 9000
                    OrbState.IDLE -> 11000
                },
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ring_rotation",
    )

    val rippleProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ripple",
    )

    val smoothedAudio by animateFloatAsState(
        targetValue = audioLevel.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.7f),
        label = "audio_level",
    )

    val primaryGlow by animateColorAsState(
        targetValue = when (orbState) {
            OrbState.IDLE -> CyanElectric
            OrbState.LISTENING -> Color(0xFF28F5E3)
            OrbState.THINKING -> VioletLuminous
            OrbState.SPEAKING -> Color(0xFF47C9FF)
            OrbState.ERROR -> CoralError
        },
        animationSpec = tween(320),
        label = "primary_glow",
    )

    val secondaryGlow by animateColorAsState(
        targetValue = when (orbState) {
            OrbState.IDLE -> BlueSapphire
            OrbState.LISTENING -> CyanElectric
            OrbState.THINKING -> CyanElectric
            OrbState.SPEAKING -> VioletLuminous
            OrbState.ERROR -> Color(0xFFFFA040)
        },
        animationSpec = tween(320),
        label = "secondary_glow",
    )

    val cdLabel = stringResource(R.string.cd_orb_avatar)
    val stateDesc = "$cdLabel — ${orbState.name.lowercase()}"

    val clickableModifier = if (onClick != null) {
        Modifier
            .clip(CircleShape)
            .clickable(
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = primaryGlow),
                onClick = onClick,
            )
    } else {
        Modifier
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .testTag("vavasiya_orb")
            .semantics { contentDescription = stateDesc }
            .then(clickableModifier),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasMin = this.size.minDimension
            val floatOffsetY = sin(floatPhase) * (canvasMin * 0.025f)
            val center = Offset(this.size.width / 2f, this.size.height / 2f + floatOffsetY)
            val levelBoost = if (orbState == OrbState.LISTENING) smoothedAudio * 0.09f else 0f
            val baseRadius = canvasMin * (0.28f + breath * 0.022f + levelBoost)

            // 1. Ambient deep outer halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryGlow.copy(alpha = 0.34f + breath * 0.14f),
                        secondaryGlow.copy(alpha = 0.16f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = baseRadius * 2.15f,
                ),
                radius = baseRadius * 2.15f,
                center = center,
            )

            // 2. Concentric sonar ripples for LISTENING / ERROR / SPEAKING
            if (orbState == OrbState.LISTENING || orbState == OrbState.ERROR) {
                for (i in 0..1) {
                    val phase = (rippleProgress + i * 0.5f) % 1f
                    val ringRadius = baseRadius * (1.12f + phase * (0.78f + smoothedAudio * 0.2f))
                    val alpha = (1f - phase) * if (orbState == OrbState.ERROR) 0.55f else 0.65f
                    drawCircle(
                        color = primaryGlow.copy(alpha = alpha),
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = (3f - phase * 1.5f).coerceAtLeast(1f)),
                    )
                }
            }

            // 3. Harmonic radial voice bars during SPEAKING
            if (orbState == OrbState.SPEAKING) {
                val barCount = 28
                for (i in 0 until barCount) {
                    val angleDeg = i * (360f / barCount) + ringRotation * 0.4f
                    val angleRad = Math.toRadians(angleDeg.toDouble())
                    val wave = ((sin(floatPhase * 6f + i * 0.75f) + 1f) * 0.5f)
                    val innerR = baseRadius * 1.15f
                    val outerR = innerR + baseRadius * (0.14f + wave * 0.30f)
                    val start = Offset(
                        center.x + (cos(angleRad) * innerR).toFloat(),
                        center.y + (sin(angleRad) * innerR).toFloat(),
                    )
                    val end = Offset(
                        center.x + (cos(angleRad) * outerR).toFloat(),
                        center.y + (sin(angleRad) * outerR).toFloat(),
                    )
                    drawLine(
                        color = (if (i % 2 == 0) primaryGlow else secondaryGlow).copy(alpha = 0.75f),
                        start = start,
                        end = end,
                        strokeWidth = 3.5f,
                        cap = StrokeCap.Round,
                    )
                }
            }

            // 4. Back orbital rings (3D depth illusion)
            rotate(degrees = ringRotation * 0.5f + 22f, pivot = center) {
                drawOval(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            primaryGlow.copy(alpha = 0.8f),
                            secondaryGlow.copy(alpha = 0.35f),
                            Color.Transparent,
                        ),
                    ),
                    topLeft = Offset(center.x - baseRadius * 1.48f, center.y - baseRadius * 0.46f),
                    size = Size(baseRadius * 2.96f, baseRadius * 0.92f),
                    style = Stroke(width = if (orbState == OrbState.THINKING) 4.2f else 2.6f),
                )
            }

            rotate(degrees = -ringRotation * 0.75f - 32f, pivot = center) {
                drawOval(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            VioletLuminous.copy(alpha = 0.65f),
                            primaryGlow.copy(alpha = 0.85f),
                            Color.Transparent,
                        ),
                    ),
                    topLeft = Offset(center.x - baseRadius * 1.32f, center.y - baseRadius * 0.58f),
                    size = Size(baseRadius * 2.64f, baseRadius * 1.16f),
                    style = Stroke(width = 2.2f),
                )
            }

            // 5. Core 3D plasma sphere body
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f),
                        primaryGlow.copy(alpha = 0.92f),
                        secondaryGlow.copy(alpha = 0.88f),
                        Color(0xFF0A1635),
                    ),
                    center = Offset(center.x - baseRadius * 0.24f, center.y - baseRadius * 0.26f),
                    radius = baseRadius * 1.32f,
                ),
                radius = baseRadius,
                center = center,
            )

            // 6. Inner swirling energy arc
            rotate(degrees = ringRotation * 1.4f, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.72f),
                            primaryGlow.copy(alpha = 0.85f),
                            VioletLuminous.copy(alpha = 0.6f),
                            Color.Transparent,
                        ),
                        center = center,
                    ),
                    startAngle = 0f,
                    sweepAngle = 210f,
                    useCenter = false,
                    topLeft = Offset(center.x - baseRadius * 0.72f, center.y - baseRadius * 0.72f),
                    size = Size(baseRadius * 1.44f, baseRadius * 1.44f),
                    style = Stroke(width = baseRadius * 0.14f, cap = StrokeCap.Round),
                )
            }

            // 7. Crisp glass rim light
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.82f),
                        primaryGlow.copy(alpha = 0.55f),
                        secondaryGlow.copy(alpha = 0.45f),
                    ),
                    start = Offset(center.x - baseRadius, center.y - baseRadius),
                    end = Offset(center.x + baseRadius, center.y + baseRadius),
                ),
                radius = baseRadius,
                center = center,
                style = Stroke(width = 2.4f),
            )

            // 8. Top-left specular glass reflection highlight
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.78f),
                        Color.Transparent,
                    ),
                    center = Offset(center.x - baseRadius * 0.34f, center.y - baseRadius * 0.38f),
                    radius = baseRadius * 0.36f,
                ),
                topLeft = Offset(center.x - baseRadius * 0.62f, center.y - baseRadius * 0.58f),
                size = Size(baseRadius * 0.62f, baseRadius * 0.38f),
            )

            // 9. Orbiting glowing node particles
            val nodeAngle1 = Math.toRadians((ringRotation * 1.2f).toDouble())
            val nodePos1 = Offset(
                center.x + (cos(nodeAngle1) * baseRadius * 1.42f).toFloat(),
                center.y + (sin(nodeAngle1) * baseRadius * 0.48f).toFloat(),
            )
            drawCircle(color = Color.White, radius = 4.5f, center = nodePos1)
            drawCircle(color = primaryGlow.copy(alpha = 0.45f), radius = 11f, center = nodePos1)

            val nodeAngle2 = Math.toRadians((-ringRotation * 1.6f + 180f).toDouble())
            val nodePos2 = Offset(
                center.x + (cos(nodeAngle2) * baseRadius * 1.28f).toFloat(),
                center.y + (sin(nodeAngle2) * baseRadius * 0.56f).toFloat(),
            )
            drawCircle(color = Color.White.copy(alpha = 0.9f), radius = 3.5f, center = nodePos2)
            drawCircle(color = VioletLuminous.copy(alpha = 0.45f), radius = 9f, center = nodePos2)
        }
    }
}
