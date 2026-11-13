package com.example.christmastrees.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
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
import com.example.christmastrees.util.SettingsManager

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
    mapStyle: String = "default",
    onMapStyleChange: (String) -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    if (isOpen) {
        Box(
            modifier = Modifier
                .fillMaxSize()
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

                    // Управление снегом
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "❄️",
                            fontSize = 20.sp,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                        Text(
                            text = if (isSnowEnabled) context.getString(R.string.settings_snow_on) else context.getString(R.string.settings_snow_off),
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp
                        )
                        IconButton(onClick = onSnowToggle) {
                            Icon(
                                imageVector = if (isSnowEnabled) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isSnowEnabled) context.getString(R.string.settings_snow_toggle_off) else context.getString(R.string.settings_snow_toggle_on),
                                tint = ChristmasGold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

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

                    // Выбор стиля карты
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🗺️",
                            fontSize = 20.sp,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                        Text(
                            text = context.getString(R.string.map_style),
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp
                        )
                    }

                    var mapStyleExpanded by remember { mutableStateOf(false) }
                    val mapStyleLabels = arrayOf(
                        context.getString(R.string.map_style_default),
                        context.getString(R.string.map_style_light),
                        context.getString(R.string.map_style_dark),
                        context.getString(R.string.map_style_nature)
                    )
                    val mapStyleValues = arrayOf(
                        SettingsManager.MAP_STYLE_DEFAULT,
                        SettingsManager.MAP_STYLE_LIGHT,
                        SettingsManager.MAP_STYLE_DARK,
                        SettingsManager.MAP_STYLE_NATURE
                    )
                    val currentStyleIndex = mapStyleValues.indexOf(mapStyle).takeIf { it >= 0 } ?: 0
                    val currentStyleLabel = mapStyleLabels[currentStyleIndex]

                    ExposedDropdownMenuBox(
                        expanded = mapStyleExpanded,
                        onExpandedChange = { mapStyleExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = currentStyleLabel,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            textStyle = MaterialTheme.typography.bodyMedium,
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = mapStyleExpanded)
                            },
                            colors = ExposedDropdownMenuDefaults.textFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded = mapStyleExpanded,
                            onDismissRequest = { mapStyleExpanded = false }
                        ) {
                            mapStyleLabels.forEachIndexed { index, label ->
                                DropdownMenuItem(
                                    onClick = {
                                        onMapStyleChange(mapStyleValues[index])
                                        mapStyleExpanded = false
                                    },
                                    text = { Text(label, style = MaterialTheme.typography.bodyMedium) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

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
                }
            }
        }
    }
}
