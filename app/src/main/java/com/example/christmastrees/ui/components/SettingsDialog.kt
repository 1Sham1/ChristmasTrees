package com.example.christmastrees.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.christmastrees.R
import com.example.christmastrees.ui.theme.ChristmasGold
import com.example.christmastrees.ui.theme.ChristmasGreen
import com.example.christmastrees.util.GrinchSettingsManager
import com.example.christmastrees.util.SettingsManager

sealed interface ExpandedSection {
    object Snow : ExpandedSection
    object Grinch : ExpandedSection
    object Filters : ExpandedSection
}

/**
 * Диалог настроек приложения с управлением аудио и анимацией снега.
 * Закрывается при нажатии на крестик или на область за пределами диалога.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDialog(
    isOpen: Boolean,
    isAudioPlaying: Boolean,
    isSnowEnabled: Boolean,
    onAudioToggle: () -> Unit,
    onSnowToggle: () -> Unit,
    onProfilesClick: () -> Unit,
    onClose: () -> Unit,
    isWorldMapMode: Boolean = false,
    onWorldMapToggle: () -> Unit = {},
    layerFilters: Map<String, Boolean> = emptyMap(),
    onLayerFilterChange: (String, Boolean) -> Unit = { _, _ -> },
    snowIntensity: Int = 0,
    onSnowIntensityChange: (Int) -> Unit = {},
    snowSize: Int = 0,
    onSnowSizeChange: (Int) -> Unit = {},
    snowCount: Int = 0,
    onSnowCountChange: (Int) -> Unit = {},
    snowOpacity: Int = 0,
    onSnowOpacityChange: (Int) -> Unit = {},
    isSnowConfettiEnabled: Boolean = false,
    onSnowConfettiChange: (Boolean) -> Unit = {},
    // Grinch settings
    isGrinchEnabled: Boolean = true,
    grinchFrequency: Int = GrinchSettingsManager.FREQUENCY_MEDIUM,
    onGrinchFrequencyChange: (Int) -> Unit = {},
    grinchCount: Int = 1,
    onGrinchCountChange: (Int) -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    if (isOpen) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFFF8E1))
                .clickable { onClose() }
        ) {
            // Карточка диалога — кликабельность отменяет, чтобы клик по карточке не закрывал
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .align(Alignment.Center)
                    .clickable(enabled = false) {},
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Заголовок с кнопкой закрытия
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = context.getString(R.string.settings_title),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = ChristmasGreen,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onClose) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = context.getString(R.string.settings_close),
                                tint = ChristmasGreen
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    // Управление музыкой
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isAudioPlaying) Icons.Default.MusicNote else Icons.Default.MusicOff,
                            contentDescription = if (isAudioPlaying) context.getString(R.string.settings_music_toggle_off) else context.getString(R.string.settings_music_toggle_on),
                            tint = ChristmasGold,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                        Text(
                            text = if (isAudioPlaying) context.getString(R.string.settings_music_on) else context.getString(R.string.settings_music_off),
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp
                        )
                        IconButton(onClick = onAudioToggle) {
                            Icon(
                                imageVector = if (isAudioPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isAudioPlaying) context.getString(R.string.settings_music_play) else context.getString(R.string.settings_music_pause),
                                tint = ChristmasGold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Настройки снега — раскрывающаяся секция
                    var expandedSection by remember { mutableStateOf<ExpandedSection?>(null) }

                    val snowExpanded = expandedSection == ExpandedSection.Snow
                    val filtersExpanded = expandedSection == ExpandedSection.Filters

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                            expandedSection = if (snowExpanded) null else ExpandedSection.Snow
                        }
                            .padding(vertical = 4.dp)
                            .padding(horizontal = 4.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(8.dp)
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "❄️",
                            fontSize = 20.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = context.getString(R.string.settings_snow_title),
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp
                        )
                        Icon(
                            imageVector = if (snowExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (snowExpanded) "Свернуть" else "Развернуть",
                            tint = ChristmasGold,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }

                    if (snowExpanded) {
                        Spacer(modifier = Modifier.height(4.dp))

                        // Переключатель снега
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isSnowEnabled) context.getString(R.string.settings_snow_on) else context.getString(R.string.settings_snow_off),
                                modifier = Modifier.weight(1f),
                                fontSize = 13.sp
                            )
                            IconButton(onClick = onSnowToggle) {
                                Icon(
                                    imageVector = if (isSnowEnabled) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isSnowEnabled) context.getString(R.string.settings_snow_toggle_off) else context.getString(R.string.settings_snow_toggle_on),
                                    tint = ChristmasGold
                                )
                            }
                        }

                        // Ползунок интенсивности
                        SnowSliderRow(
                            label = context.getString(R.string.settings_snow_intensity),
                            value = snowIntensity,
                            onValueChange = onSnowIntensityChange
                        )

                        // Ползунок объёма
                        SnowSliderRow(
                            label = context.getString(R.string.settings_snow_size),
                            value = snowSize,
                            onValueChange = onSnowSizeChange
                        )

                        // Ползунок количества
                        SnowSliderRow(
                            label = context.getString(R.string.settings_snow_count),
                            value = snowCount,
                            onValueChange = onSnowCountChange
                        )

                        // Ползунок прозрачности
                        SnowSliderRow(
                            label = context.getString(R.string.settings_snow_opacity),
                            value = snowOpacity,
                            onValueChange = onSnowOpacityChange
                        )

                        // Переключатель режима конфетти
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = context.getString(R.string.settings_snow_confetti),
                                modifier = Modifier.weight(1f),
                                fontSize = 13.sp
                            )
                            Switch(
                                checked = isSnowConfettiEnabled,
                                onCheckedChange = onSnowConfettiChange
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // Профили
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onProfilesClick() }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Профили",
                            tint = ChristmasGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Профили",
                            modifier = Modifier.padding(start = 12.dp),
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Фильтры маркеров — expandable submenu
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                            expandedSection = if (filtersExpanded) null else ExpandedSection.Filters
                        }
                            .padding(vertical = 4.dp)
                            .padding(horizontal = 4.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(8.dp)
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔍",
                            fontSize = 20.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = context.getString(R.string.map_layers_title),
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp
                        )
                        Icon(
                            imageVector = if (filtersExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (filtersExpanded) "Свернуть" else "Развернуть",
                            tint = ChristmasGold,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }

                    if (filtersExpanded) {
                        Spacer(modifier = Modifier.height(4.dp))

                        data class LayerItem(val key: String, val label: String, val emoji: String)
                        val layerItems = listOf(
                            LayerItem("trees", context.getString(R.string.map_layer_trees), "🎄"),
                            LayerItem("snowmen", context.getString(R.string.map_layer_snowmen), "☃️"),
                            LayerItem("decorations", context.getString(R.string.map_layer_decorations), "🎁"),
                            LayerItem("characters", context.getString(R.string.map_layer_characters), "🧌"),
                            LayerItem("custom", context.getString(R.string.map_layer_custom), "📌")
                        )

                        layerItems.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.emoji,
                                    fontSize = 16.sp,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(
                                    text = item.label,
                                    modifier = Modifier.weight(1f),
                                    fontSize = 13.sp
                                )
                                Switch(
                                    checked = layerFilters.getOrElse(item.key) { true },
                                    onCheckedChange = { checked -> onLayerFilterChange(item.key, checked) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // Переключение карты мира / СПб
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isWorldMapMode) "🌍" else "🏙️",
                            fontSize = 20.sp,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                        Text(
                            text = if (isWorldMapMode) "Карта мира" else "Карта СПб",
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp
                        )
                        Switch(
                            checked = isWorldMapMode,
                            onCheckedChange = { onWorldMapToggle() }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Настройки Гринча — раскрывающаяся секция
                    val grinchExpanded = expandedSection == ExpandedSection.Grinch

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                            expandedSection = if (grinchExpanded) null else ExpandedSection.Grinch
                        }
                            .padding(vertical = 4.dp)
                            .padding(horizontal = 4.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(8.dp)
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🎭",
                            fontSize = 20.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = context.getString(R.string.grinch_settings_title),
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp
                        )
                        Icon(
                            imageVector = if (grinchExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (grinchExpanded) "Свернуть" else "Развернуть",
                            tint = ChristmasGold,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }

                    if (grinchExpanded) {
                        Spacer(modifier = Modifier.height(4.dp))

                        // Подпись частоты
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = context.getString(R.string.grinch_settings_frequency),
                                modifier = Modifier.weight(1f),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Выпадающее меню частоты Гринча
                        var grinchFreqExpanded by remember { mutableStateOf(false) }
                        Box {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 2.dp)
                                    .clickable { grinchFreqExpanded = true }
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when (grinchFrequency) {
                                        GrinchSettingsManager.FREQUENCY_OFF -> context.getString(R.string.grinch_freq_off)
                                        GrinchSettingsManager.FREQUENCY_LOW -> context.getString(R.string.grinch_freq_low)
                                        GrinchSettingsManager.FREQUENCY_MEDIUM -> context.getString(R.string.grinch_freq_medium)
                                        GrinchSettingsManager.FREQUENCY_HIGH -> context.getString(R.string.grinch_freq_high)
                                        else -> context.getString(R.string.grinch_freq_medium)
                                    },
                                    modifier = Modifier.weight(1f),
                                    fontSize = 13.sp
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Частота",
                                    tint = ChristmasGold
                                )
                            }

                            androidx.compose.material3.DropdownMenu(
                                expanded = grinchFreqExpanded,
                                onDismissRequest = { grinchFreqExpanded = false }
                            ) {
                                arrayOf(
                                    GrinchSettingsManager.FREQUENCY_OFF to R.string.grinch_freq_off,
                                    GrinchSettingsManager.FREQUENCY_LOW to R.string.grinch_freq_low,
                                    GrinchSettingsManager.FREQUENCY_MEDIUM to R.string.grinch_freq_medium,
                                    GrinchSettingsManager.FREQUENCY_HIGH to R.string.grinch_freq_high
                                ).forEach { (value, stringRes) ->
                                    DropdownMenuItem(
                                        onClick = {
                                            onGrinchFrequencyChange(value)
                                            grinchFreqExpanded = false
                                        },
                                        text = {
                                            Text(
                                                text = context.getString(stringRes),
                                                fontSize = 13.sp
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        // Подпись количества
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = context.getString(R.string.grinch_settings_count),
                                modifier = Modifier.weight(1f),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Выпадающее меню количества Гринчей
                        var grinchCountExpanded by remember { mutableStateOf(false) }
                        Box {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 2.dp)
                                    .clickable { grinchCountExpanded = true }
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when (grinchCount) {
                                        1 -> context.getString(R.string.grinch_count_1)
                                        2 -> context.getString(R.string.grinch_count_2)
                                        3 -> context.getString(R.string.grinch_count_3)
                                        else -> context.getString(R.string.grinch_count_1)
                                    },
                                    modifier = Modifier.weight(1f),
                                    fontSize = 13.sp
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Количество",
                                    tint = ChristmasGold
                                )
                            }

                            androidx.compose.material3.DropdownMenu(
                                expanded = grinchCountExpanded,
                                onDismissRequest = { grinchCountExpanded = false }
                            ) {
                                arrayOf(1, 2, 3).forEach { count ->
                                    val resId = when (count) {
                                        1 -> R.string.grinch_count_1
                                        2 -> R.string.grinch_count_2
                                        3 -> R.string.grinch_count_3
                                        else -> R.string.grinch_count_1
                                    }
                                    DropdownMenuItem(
                                        onClick = {
                                            onGrinchCountChange(count)
                                            grinchCountExpanded = false
                                        },
                                        text = {
                                            Text(
                                                text = context.getString(resId),
                                                fontSize = 13.sp
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SnowSliderRow(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit
) {
    val labels = listOf("0%", "10%", "20%", "30%", "40%", "50%", "60%", "70%", "80%", "90%", "100%")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = labels[value],
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = 0f..10f,
            steps = 10,
            colors = SliderDefaults.colors(
                thumbColor = ChristmasGreen,
                activeTrackColor = ChristmasGreen,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
