package com.example.christmastrees.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.christmastrees.R
import kotlin.random.Random

@Composable
fun GrinchOverlay(
    grinchVisible: Boolean,
    onGrinchDismissed: () -> Unit,
    audioManager: com.example.christmastrees.util.AudioManager?
) {
    var isLeaving by remember { mutableStateOf(false) }
    var screenContentSize by remember { mutableStateOf(IntSize.Zero) }
    var grinchPosition by remember { mutableStateOf<IntOffset?>(null) }
    val grinchPxSize = with(LocalDensity.current) { 198.dp.toPx() }

    // Alpha анимация: fade in при появлении, fade out при уходе
    val alpha = remember { Animatable(1f) }
    // Alpha feedback при клике
    var clickAlpha by remember { mutableStateOf(1f) }

    // Ранний выход если Гринч не виден и не уходит
    if (!grinchVisible && !isLeaving) return

    // Появление Гринча: fade in за 3 секунды, случайная позиция
    LaunchedEffect(grinchVisible) {
        if (grinchVisible) {
            clickAlpha = 1f
            if (screenContentSize.width > 0 && screenContentSize.height > 0) {
                // Случайная позиция с отступом 20px от краёв
                val maxX = (screenContentSize.width - grinchPxSize - 20).toInt().coerceAtLeast(20)
                val maxY = (screenContentSize.height - grinchPxSize - 20).toInt().coerceAtLeast(20)
                grinchPosition = IntOffset(
                    (20..maxX).random(),
                    (20..maxY).random()
                )
            }
            alpha.snapTo(0f)
            alpha.animateTo(1f, animationSpec = tween(3000))
        }
    }

    // Уход Гринча: fade out за 500ms, затем dismissal
    LaunchedEffect(isLeaving) {
        if (isLeaving) {
            alpha.animateTo(0f, animationSpec = tween(500))
            kotlinx.coroutines.delay(100)
            onGrinchDismissed()
            isLeaving = false
        }
    }

    // Обработчик клика по Гринчу
    val onGrinchClick: () -> Unit = remember {
        {
            if (!isLeaving) {
                isLeaving = true
                clickAlpha = 0.5f
                audioManager?.playSound(R.raw.grinch_hit)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                screenContentSize = coords.size
            }
    ) {
        if (grinchVisible && grinchPosition != null) {
            Image(
                painter = painterResource(R.drawable.grinch),
                contentDescription = "Grinch",
                modifier = Modifier
                    .size(198.dp)
                    .offset { grinchPosition!! }
                    .alpha(alpha.value * clickAlpha)
                    .clickable(onClick = onGrinchClick)
            )
        }
    }
}
