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
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.christmastrees.R
import kotlin.random.Random

/**
 * Mutable состояние отдельного Гринча с observable полями
 * Позиция назначается один раз при появлении и не меняется
 * hasFadedIn — чтобы fade-in срабатывал только один раз
 */
data class MutableGrinchState(
    val index: Int,
    var position: IntOffset,
    val alpha: Animatable<Float, *> = Animatable(1f),
    val isLeavingState: MutableState<Boolean> = mutableStateOf(false),
    val hasFadedInState: MutableState<Boolean> = mutableStateOf(false)
) {
    var isLeaving: Boolean
        get() = isLeavingState.value
        set(value) { isLeavingState.value = value }

    var hasFadedIn: Boolean
        get() = hasFadedInState.value
        set(value) { hasFadedInState.value = value }
}

@Composable
fun GrinchOverlay(
    grinchStates: List<MutableGrinchState>,
    screenContentSize: IntSize,
    onGrinchDismissed: (Int) -> Unit,
    audioManager: com.example.christmastrees.util.AudioManager?
) {
    val grinchPxSize = with(LocalDensity.current) { 139.dp.toPx() }

    // Генерируем позиции ОДИН РАЗ при появлении группы Гринчей
    val positions = remember(grinchStates, screenContentSize) {
        val grinchCount = grinchStates.size
        if (grinchCount == 0) {
            emptyList<IntOffset>()
        } else {
            // Если у первого Гринча позиция уже назначена (не 0,0) — используем текущие позиции
            val firstPosition = grinchStates.firstOrNull()?.position
            if (firstPosition != null && firstPosition != IntOffset.Zero) {
                // Позиции уже назначены — сохраняем их
                grinchStates.map { it.position }
            } else {
                // Позиции ещё не назначены — генерируем новые
                generateNonOverlappingPositions(grinchCount, screenContentSize, grinchPxSize)
            }
        }
    }

    // Назначаем позиции Гринчам при появлении (только если position == 0,0)
    grinchStates.forEachIndexed { index, mutableState ->
        if (mutableState.position == IntOffset.Zero && index < positions.size) {
            mutableState.position = positions[index]
        }
    }

    // Fade in при появлении нового Гринча — только один раз
    grinchStates.forEach { mutableState ->
        LaunchedEffect(mutableState.index, mutableState.hasFadedIn) {
            if (!mutableState.hasFadedIn) {
                mutableState.alpha.snapTo(0f)
                mutableState.alpha.animateTo(1f, animationSpec = tween(3000))
                mutableState.hasFadedIn = true
            }
        }
    }

    // Уход Гринча: fade out за 500ms, затем dismissal
    grinchStates.forEach { mutableState ->
        LaunchedEffect(mutableState.isLeaving, mutableState.index) {
            if (mutableState.isLeaving) {
                mutableState.alpha.animateTo(0f, animationSpec = tween(500))
                kotlinx.coroutines.delay(100)
                onGrinchDismissed(mutableState.index)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        grinchStates.forEach { mutableState ->
            if (!mutableState.isLeaving || mutableState.alpha.value > 0f) {
                Image(
                    painter = painterResource(R.drawable.grinch),
                    contentDescription = "Grinch",
                    modifier = Modifier
                        .size(139.dp)
                        .offset { mutableState.position }
                        .alpha(mutableState.alpha.value)
                        .clickable {
                            if (!mutableState.isLeaving) {
                                audioManager?.playSound(R.raw.grinch_hit)
                                // Запускаем уход этого Гринча
                                mutableState.isLeaving = true
                            }
                        }
                )
            }
        }
    }
}

/**
 * Генерирует непересекающиеся позиции для указанного количества Гринчей.
 * Каждый Гринч имеет отступ 20px от краёв экрана.
 */
private fun generateNonOverlappingPositions(
    count: Int,
    screenSize: IntSize,
    grinchPxSize: Float
): List<IntOffset> {
    if (count <= 0 || screenSize.width <= 0 || screenSize.height <= 0) {
        return emptyList()
    }

    val positions = mutableListOf<IntOffset>()
    val grinchIntSize = grinchPxSize.toInt()
    val margin = 20

    // Максимальная область для размещения
    val maxX = (screenSize.width - grinchIntSize - margin).toInt().coerceAtLeast(margin)
    val maxY = (screenSize.height - grinchIntSize - margin).toInt().coerceAtLeast(margin)

    // Если область слишком мала — размещаем один Гринч в фиксированной позиции
    if (maxX < margin || maxY < margin) {
        return listOf(IntOffset(margin, margin))
    }

    repeat(count) { index ->
        var attempts = 0
        var position: IntOffset
        var overlaps: Boolean

        do {
            position = IntOffset(
                x = (margin..maxX).random(),
                y = (margin..maxY).random()
            )
            overlaps = positions.any { existing ->
                isOverlapping(position, existing, grinchIntSize)
            }
            attempts++
        } while (overlaps && attempts < 100)

        if (!positions.any { isOverlapping(position, it, grinchIntSize) }) {
            positions.add(position)
        } else if (positions.size < count) {
            // Если не удалось найти свободное место — добавляем ближайшую свободную позицию
            val freePos = findFreePosition(positions, margin, maxX, maxY, grinchIntSize)
            if (freePos != null) {
                positions.add(freePos)
            }
        }
    }

    return positions
}

/**
 * Проверяет, пересекаются ли два Гринча
 */
private fun isOverlapping(
    pos1: IntOffset,
    pos2: IntOffset,
    size: Int
): Boolean {
    val halfSize = size / 2
    val dx = kotlin.math.abs(pos1.x - pos2.x)
    val dy = kotlin.math.abs(pos1.y - pos2.y)
    return dx < size && dy < size
}

/**
 * Находит свободную позицию, не пересекающуюся с существующими
 */
private fun findFreePosition(
    existingPositions: List<IntOffset>,
    margin: Int,
    maxX: Int,
    maxY: Int,
    size: Int
): IntOffset? {
    // Пробуем сетку позиций
    val step = size / 2
    for (x in margin..maxX step step) {
        for (y in margin..maxY step step) {
            val candidate = IntOffset(x, y)
            if (!existingPositions.any { isOverlapping(candidate, it, size) }) {
                return candidate
            }
        }
    }
    return null
}
