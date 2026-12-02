package com.example.christmastrees.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

/**
 * Лёгкая анимация падающего снега.
 * ~15 снежинок, медленное падение, минимальная нагрузка на UI.
 */
@Composable
fun SnowfallOverlay(
    modifier: Modifier = Modifier.fillMaxSize(),
    snowflakeCount: Int = 15,
    snowSize: Int = 0,       // 0-4
    snowIntensity: Int = 0   // 0-4
) {
    val density = LocalDensity.current
    val snowflakes = remember(snowflakeCount, snowSize) {
        List(snowflakeCount) { index ->
            Snowflake(
                initialX = Random.nextFloat(),
                initialY = Random.nextFloat(),
                size = with(density) {
                    val baseSize = Random.nextInt(2, 5)
                    val sizeMultiplier = 1f + (snowSize * 1.25f)
                    (baseSize * sizeMultiplier).toInt().coerceIn(2, 20).toDp()
                },
                opacity = Random.nextFloat() * 0.35f + 0.2f,
                fallSpeed = Random.nextFloat() * 0.4f + 0.5f,
                driftAmplitude = Random.nextFloat() * 20f + 10f,
                driftPeriod = Random.nextInt(4000, 8000),
                delay = index * 300L
            )
        }
    }

    val fallAnimatables = remember(snowflakes) {
        snowflakes.map { Animatable(0f) }
    }

    val driftAnimatables = remember(snowflakes) {
        snowflakes.map { Animatable(0f) }
    }

    LaunchedEffect(snowflakes, snowIntensity) {
        snowflakes.forEachIndexed { index, sf ->
            val fallDuration = (sf.fallSpeed * 7000f).toInt()
            val intensityMultiplier = 2.0 - (snowIntensity * 0.375f)
            val adjustedDuration = (fallDuration * intensityMultiplier).toInt()
            val fallAnim = fallAnimatables[index]
            val driftAnim = driftAnimatables[index]

            launch {
                while (true) {
                    fallAnim.animateTo(1f, tween<Float>(adjustedDuration, easing = LinearEasing))
                    fallAnim.snapTo(0f)
                }
            }

            launch {
                while (true) {
                    driftAnim.animateTo(
                        2f * Math.PI.toFloat(),
                        tween<Float>(sf.driftPeriod, easing = LinearEasing)
                    )
                    driftAnim.snapTo(0f)
                }
            }
        }
    }

    Canvas(modifier = modifier) {
        snowflakes.forEachIndexed { index, sf ->
            val progress = fallAnimatables[index].value
            val driftAngle = driftAnimatables[index].value

            val x = sf.initialX * size.width +
                    sin(driftAngle.toDouble()) * sf.driftAmplitude
            val y = (sf.initialY + progress) * size.height

            drawCircle(
                color = Color.White.copy(alpha = sf.opacity),
                radius = sf.size.toPx(),
                center = Offset(x.toFloat(), y.toFloat())
            )
        }
    }
}

/** Модель одной снежинки */
internal data class Snowflake(
    val initialX: Float,
    val initialY: Float,
    val size: Dp,
    val opacity: Float,
    val fallSpeed: Float,
    val driftAmplitude: Float,
    val driftPeriod: Int,
    val delay: Long
)
