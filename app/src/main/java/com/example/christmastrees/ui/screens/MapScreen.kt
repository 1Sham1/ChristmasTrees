package com.example.christmastrees.ui.screens

import android.Manifest
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.AppCompatImageView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.christmastrees.data.Category
import com.example.christmastrees.data.MarkerSize
import com.example.christmastrees.data.MarkerType
import com.example.christmastrees.data.MarkerTypeOrCustom
import com.example.christmastrees.ui.components.GarlandOverlay
import com.example.christmastrees.ui.components.LabelOverlay
import com.example.christmastrees.ui.components.MarkerPickerBottomSheet
import com.example.christmastrees.ui.components.SnowfallOverlay
import com.example.christmastrees.ui.navigation.LocalShowSettingsDialog
import com.example.christmastrees.util.ProfileManager
import com.example.christmastrees.viewmodel.MarkersViewModel
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import android.graphics.Color as AndroidColor
import org.osmdroid.views.overlay.Marker as OsmdroidMarker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: MarkersViewModel = MarkersViewModel.LocalMarkersViewModel.current ?: throw IllegalStateException("MarkersViewModel not provided"),
    showPicker: Boolean,
    onPickerStateChanged: (Boolean) -> Unit,
    isWorldMapMode: Boolean = false,
    layerFilters: Map<String, Boolean> = emptyMap()
) {
    // Константы границ СПб — плотная обрезка города
    val SPB_NORTH = 60.00
    val SPB_SOUTH = 59.80
    val SPB_WEST = 29.95
    val SPB_EAST = 30.55
    val SPB_CENTER = GeoPoint(59.9343, 30.3351)

    var currentIsWorldMapMode by remember { mutableStateOf(isWorldMapMode) }
    LaunchedEffect(isWorldMapMode) {
        currentIsWorldMapMode = isWorldMapMode
    }

    val context = LocalContext.current
    val uiState = viewModel.uiState
    val markers = viewModel.markers
    val customTypes = viewModel.customTypes
    var showCustomEditor by remember { mutableStateOf(false) }
    var selectedMarkerId by remember { mutableStateOf<Long?>(null) }
    var showContextMenu by remember { mutableStateOf(false) }
    var contextMenuMarkerName by remember { mutableStateOf("") }
    var contextMenuMarkerQuantity by remember { mutableStateOf("") }
    var contextMenuOpenedMarkerId by remember { mutableStateOf<Long?>(null) }
    var contextMenuMarkerSize by remember { mutableStateOf(MarkerSize.NORMAL) }
    
    val mapReady = remember { mutableStateOf(false) }
    val userLocation = remember { mutableStateOf<GeoPoint?>(null) }
    var userMarker by remember { mutableStateOf<OsmdroidMarker?>(null) }
    val mapViewRef = remember { mutableStateOf<MapView?>(null) }

    // Switch map position and bounds when mode changes
    LaunchedEffect(isWorldMapMode) {
        val mv = mapViewRef.value ?: return@LaunchedEffect
        Handler(Looper.getMainLooper()).post {
            if (isWorldMapMode) {
                // Мировой режим: глобальные границы с разумными пределами
                mv.setScrollableAreaLimitLatitude(85.0, -85.0, 2)
                mv.setScrollableAreaLimitLongitude(-180.0, 180.0, 2)
                mv.controller.setCenter(GeoPoint(59.9343, 30.3351))
                mv.controller.setZoom(13.0)
            } else {
                // Режим СПб: плотные границы
                mv.setScrollableAreaLimitLatitude(SPB_NORTH, SPB_SOUTH, 10)
                mv.setScrollableAreaLimitLongitude(SPB_WEST, SPB_EAST, 10)
                mv.controller.setCenter(GeoPoint(59.9343, 30.3351))
                mv.controller.setZoom(13.0)
            }
        }
    }
    
    var activeProfile by remember { mutableStateOf(ProfileManager.getActiveProfile(context.applicationContext)) }
    var prefs by remember { mutableStateOf(context.getSharedPreferences("map_settings_$activeProfile", android.content.Context.MODE_PRIVATE)) }

    var showSizeDropdown by remember { mutableStateOf(false) }
    var labeledMarkerIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var labelOverlays by remember { mutableStateOf<List<LabelOverlay>>(emptyList()) }
    
    // Загрузка сохранённых id маркированных маркеров
    LaunchedEffect(Unit) {
        val activeProfile = ProfileManager.getActiveProfile(context.applicationContext)
        val profilePrefs = context.getSharedPreferences("map_settings_$activeProfile", android.content.Context.MODE_PRIVATE)
        val saved = profilePrefs.getString("labeled_marker_ids", null)
        if (saved != null) {
            labeledMarkerIds = saved.split(",").filter { it.isNotBlank() }.mapNotNull { it.toLongOrNull() }.toSet()
        }
    }
    
    // Сохранение id маркированных маркеров при изменении
    LaunchedEffect(labeledMarkerIds) {
        val activeProfile = ProfileManager.getActiveProfile(context.applicationContext)
        val profilePrefs = context.getSharedPreferences("map_settings_$activeProfile", android.content.Context.MODE_PRIVATE)
        profilePrefs.edit().putString("labeled_marker_ids", labeledMarkerIds.joinToString(",")).apply()
    }
    
    // Отслеживание состояния диалога настроек и закрытие контекстного меню при открытии
    val showSettings = LocalShowSettingsDialog.current
    
    LaunchedEffect(showSettings) {
        if (showSettings && showContextMenu) {
            showContextMenu = false
            contextMenuOpenedMarkerId = null
        }
    }
    
    // Очистка labeledMarkerIds при удалении маркеров
    LaunchedEffect(markers) {
        val markerIds = markers.map { it.id }.toSet()
        labeledMarkerIds = labeledMarkerIds.filter { it in markerIds }.toSet()
    }

    // Реактивное обновление маркеров на карте
    LaunchedEffect(markers, labeledMarkerIds, layerFilters) {
        val mapView = mapViewRef.value ?: return@LaunchedEffect
        Handler(Looper.getMainLooper()).post {
            try {
                // Удаляем все пользовательские маркеры (сохраняем маркер местоположения пользователя)
                val markersToRemove = mutableListOf<OsmdroidMarker>()
                for (overlay in mapView.overlays) {
                    if (overlay is OsmdroidMarker && overlay.title != null && overlay.title != "Вы здесь") {
                        markersToRemove.add(overlay)
                    }
                }
                mapView.overlays.removeAll(markersToRemove)

                // Удаляем старые label overlay
                val labelOverlaysToRemove = mutableListOf<LabelOverlay>()
                for (overlay in mapView.overlays) {
                    if (overlay is LabelOverlay) {
                        labelOverlaysToRemove.add(overlay)
                    }
                }
                mapView.overlays.removeAll(labelOverlaysToRemove)

                // Повторно добавляем все маркеры из состояния ViewModel (отфильтрованные по видимости слоёв)
                val newLabelOverlays = mutableListOf<LabelOverlay>()
                for (marker in markers) {
                    // Определяем категорию и проверяем, включён ли слой
                    val isCustom = marker.type.startsWith(com.example.christmastrees.data.CUSTOM_MARKER_PREFIX)
                    val categoryKey = when {
                        isCustom -> "custom"
                        else -> {
                            val mType = MarkerType.fromString(marker.type)
                            when (mType.category) {
                                Category.TREES -> "trees"
                                Category.SNOWMEN -> "snowmen"
                                Category.DECORATIONS -> "decorations"
                                Category.CHARACTERS -> "characters"
                                else -> "trees"
                            }
                        }
                    }
                    val layerEnabled = layerFilters.getOrElse(categoryKey) { true }
                    if (!layerEnabled) continue

                    val latLng = GeoPoint(marker.latitude, marker.longitude)
                    val markerSize = marker.markerSize()

                    val typeOrCustom = marker.markerTypeOrCustom(customTypes)
                    val bitmap = when (typeOrCustom) {
                        is MarkerTypeOrCustom.BuiltIn -> {
                            if (typeOrCustom.type == MarkerType.GRINCH) {
                                createGrinchMarkerBitmap(context.applicationContext, marker.quantity, markerSize)
                            } else {
                                createEmojiMarkerBitmap(typeOrCustom.type.emoji, marker.quantity, markerSize)
                            }
                        }
                        is MarkerTypeOrCustom.Custom -> {
                            createCustomMarkerBitmap(
                                context.applicationContext,
                                typeOrCustom.custom.iconBase64,
                                typeOrCustom.custom.bgColor,
                                typeOrCustom.custom.borderColor,
                                typeOrCustom.custom.accentColor,
                                marker.quantity,
                                markerSize
                            )
                        }
                    }
                    val markerIcon = BitmapDrawable(mapView.resources, bitmap)
                    val osmdroidMarker = OsmdroidMarker(mapView).apply {
                        position = latLng
                        setIcon(markerIcon)
                        setAnchor(OsmdroidMarker.ANCHOR_CENTER, OsmdroidMarker.ANCHOR_BOTTOM)
                        title = marker.id.toString()
                        setOnMarkerClickListener { _, _ -> false }
                    }
                    mapView.overlays.add(osmdroidMarker)

                    if (marker.id in labeledMarkerIds) {
                        val displayName = when (val toc = marker.markerTypeOrCustom(customTypes)) {
                            is MarkerTypeOrCustom.Custom -> toc.custom.name
                            is MarkerTypeOrCustom.BuiltIn -> marker.name
                        }
                        val labelOverlay = LabelOverlay(latLng, displayName, marker.quantity, markerSize)
                        newLabelOverlays.add(labelOverlay)
                        mapView.overlays.add(labelOverlay)
                    }
                }

                labelOverlays = newLabelOverlays
                mapView.invalidate()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    // Глобальные счётчики из uiState — реактивные
    val treesCount by derivedStateOf { uiState.treesCount }
    val snowmenCount by derivedStateOf { uiState.snowmenCount }
    val decorationsCount by derivedStateOf { uiState.decorationsCount }
    val grinchCount by derivedStateOf { uiState.grinchCount }
    
    val pendingMarkerType = remember { mutableStateOf<MarkerTypeOrCustom?>(null) }
    
    // Состояние режима перетаскивания — активируется из контекстного меню
    var isDraggingMarker by remember { mutableStateOf(false) }
    var draggingMarkerId by remember { mutableStateOf<Long?>(null) }
    var dragStartPos by remember { mutableStateOf<GeoPoint?>(null) }
    
    // Подсказка поиска владельца
    var showOwnerSearchHint by remember { mutableStateOf(false) }
    
    // Синхронизация состояния picker с родительским компонентом
    var localShowPicker by remember { mutableStateOf(false) }
    LaunchedEffect(showPicker) {
        localShowPicker = showPicker
    }
    
    // Центрирование карты на местоположении при запросе
    LaunchedEffect(uiState.centerOnLocation, uiState.currentLocation) {
        if (uiState.centerOnLocation && uiState.currentLocation != null) {
            var lat = uiState.currentLocation!!.latitude.coerceIn(SPB_SOUTH, SPB_NORTH)
            var lng = uiState.currentLocation!!.longitude.coerceIn(SPB_WEST, SPB_EAST)
            val geoPoint = GeoPoint(lat, lng)
            mapViewRef.value?.controller?.setCenter(geoPoint)
            mapViewRef.value?.controller?.setZoom(16.0)
            viewModel.uiState = viewModel.uiState.copy(centerOnLocation = false)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onPermissionResult(fineGranted || coarseGranted)
    }

    // Запрашиваем разрешение один раз при запуске
    LaunchedEffect(Unit) {
        if (!uiState.isLocationPermissionGranted) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            // Пытаемся загрузить местоположение немедленно, если разрешение предоставлено
            viewModel.loadCurrentLocation()
        }
    }
    
    // Устанавливаем callback для добавления новых маркеров прямо на карту
    LaunchedEffect(Unit) {
        viewModel.onMarkerAdded = { newMarker ->
            Handler(Looper.getMainLooper()).post {
                try {
                    val mapView = mapViewRef.value ?: return@post

                    // Проверяем, включена ли категория этого маркера
                    val isCustom = newMarker.type.startsWith(com.example.christmastrees.data.CUSTOM_MARKER_PREFIX)
                    val categoryKey = when {
                        isCustom -> "custom"
                        else -> {
                            val mType = MarkerType.fromString(newMarker.type)
                            when (mType.category) {
                                Category.TREES -> "trees"
                                Category.SNOWMEN -> "snowmen"
                                Category.DECORATIONS -> "decorations"
                                Category.CHARACTERS -> "characters"
                                else -> "trees"
                            }
                        }
                    }
                    if (!layerFilters.getOrElse(categoryKey) { true }) return@post

                    val latLng = GeoPoint(newMarker.latitude, newMarker.longitude)
                    val typeOrCustom = newMarker.markerTypeOrCustom(customTypes)
                    val bitmap = when (typeOrCustom) {
                        is MarkerTypeOrCustom.BuiltIn -> {
                            if (typeOrCustom.type == MarkerType.GRINCH) {
                                createGrinchMarkerBitmap(context.applicationContext, newMarker.quantity, newMarker.markerSize())
                            } else {
                                createEmojiMarkerBitmap(typeOrCustom.type.emoji, newMarker.quantity, newMarker.markerSize())
                            }
                        }
                        is MarkerTypeOrCustom.Custom -> {
                            createCustomMarkerBitmap(
                                context.applicationContext,
                                typeOrCustom.custom.iconBase64,
                                typeOrCustom.custom.bgColor,
                                typeOrCustom.custom.borderColor,
                                typeOrCustom.custom.accentColor,
                                newMarker.quantity,
                                newMarker.markerSize()
                            )
                        }
                    }
                    
                    val markerIcon = BitmapDrawable(mapView.resources, bitmap)
                    val osmdroidMarker = OsmdroidMarker(mapView).apply {
                        position = latLng
                        setIcon(markerIcon)
                        setAnchor(OsmdroidMarker.ANCHOR_CENTER, OsmdroidMarker.ANCHOR_BOTTOM)
                        title = newMarker.id.toString()
                        setOnMarkerClickListener { _, _ -> false }
                    }
                    mapView.overlays.add(osmdroidMarker)
                    mapView.invalidate()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
    
    // Сохраняем состояние маркера при открытии контекстного меню (для закрытия при нажатии вне него)
    // contextMenuOpenedMarkerId объявлен выше

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                try {
                    val mapView = MapView(ctx)
                    
                    // Set default tile source (MAPNIK)
                    mapView.tileProvider = org.osmdroid.tileprovider.MapTileProviderBasic(
                        ctx,
                        org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK
                    )
                    
                    // Set initial SPB bounds and position
                    mapView.setScrollableAreaLimitLatitude(SPB_NORTH, SPB_SOUTH, 10)
                    mapView.setScrollableAreaLimitLongitude(SPB_WEST, SPB_EAST, 10)
                    mapView.controller.setZoom(12.0)
                    mapView.controller.setCenter(GeoPoint(59.9343, 30.3351))
                    
                    // Add user location marker
                    userMarker = OsmdroidMarker(mapView).apply {
                        setAnchor(OsmdroidMarker.ANCHOR_CENTER, OsmdroidMarker.ANCHOR_BOTTOM)
                        title = "Вы здесь"
                    }
                    mapView.overlays.add(userMarker)
                    
                    // Disable osmdroid's built-in pinch-to-zoom and zoom buttons in SPB mode
                    mapView.setMultiTouchControls(false)
                    
                    // Implement custom pinch-to-zoom without zoom buttons
                    val scaleDetector = android.view.ScaleGestureDetector(
                        ctx,
                        object : android.view.ScaleGestureDetector.SimpleOnScaleGestureListener() {
                            override fun onScale(detector: android.view.ScaleGestureDetector): Boolean {
                                val currentZoom = mapView.zoomLevelDouble
                                val zoomDelta = (detector.scaleFactor - 1f) * 2
                                val newZoom = currentZoom + zoomDelta
                                // Clamp zoom: SPB mode 12.0-18.0, World mode 2.0-20.0
                                val clampedZoom = if (!currentIsWorldMapMode) {
                                        newZoom.coerceIn(12.0, 19.0)
                                } else {
                                    newZoom.coerceIn(2.0, 19.0)
                                }
                                mapView.controller.setZoom(clampedZoom)
                                return true
                            }
                        }
                    )
                    
                    fun saveMapPosition(mv: MapView) {
                        val activeProfile = ProfileManager.getActiveProfile(context.applicationContext)
                        val profilePrefs = context.getSharedPreferences("map_settings_$activeProfile", android.content.Context.MODE_PRIVATE)
                        profilePrefs.edit().apply {
                            putFloat("lat", mv.mapCenter.latitude.toFloat())
                            putFloat("lon", mv.mapCenter.longitude.toFloat())
                            putFloat("zoom", mv.zoomLevelDouble.toFloat())
                            apply()
                        }
                    }
                    
                    // Add tap listener with null check
                    var lastSaveTime = 0L
                    
                    mapView.setOnTouchListener(object : View.OnTouchListener {
                        override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                            if (event != null) {
                                // Handle pinch-to-zoom
                                scaleDetector.onTouchEvent(event)
                                
                                when (event.action) {
                                    MotionEvent.ACTION_MOVE -> {
                                        if (isDraggingMarker && draggingMarkerId != null) {
                                            val proj = mapView.projection
                                            if (proj != null) {
                                                val newGeoPoint = proj.fromPixels(event.x.toInt(), event.y.toInt())
                                                if (newGeoPoint != null) {
                                                    val currentMarkers = mapView.overlays.filterIsInstance<OsmdroidMarker>()
                                                    for (marker in currentMarkers) {
                                                        if (marker.title != null && marker.title != "Вы здесь") {
                                                            val markerId = marker.title.toLongOrNull()
                                                            if (markerId == draggingMarkerId) {
                                                                val newPos = GeoPoint(newGeoPoint.latitude, newGeoPoint.longitude)
                                                                marker.position = newPos
                                                                mapView.invalidate()
                                                                break
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            return true
                                        }
                                        // Debounce saves during movement
                                        val now = System.currentTimeMillis()
                                        if (now - lastSaveTime > 500) {
                                            saveMapPosition(mapView)
                                            lastSaveTime = now
                                        }
                                    }
                                    MotionEvent.ACTION_UP -> {
                                        saveMapPosition(mapView)
                                        
                                        if (isDraggingMarker && draggingMarkerId != null) {
                                            val proj = mapView.projection
                                            if (proj != null) {
                                                val tappedGeoPoint = proj.fromPixels(event.x.toInt(), event.y.toInt())
                                                if (tappedGeoPoint != null) {
                                                    val currentMarkers = mapView.overlays.filterIsInstance<OsmdroidMarker>()
                                                    for (marker in currentMarkers) {
                                                        if (marker.title != null && marker.title != "Вы здесь") {
                                                            val markerId = marker.title.toLongOrNull()
                                                            if (markerId == draggingMarkerId) {
                                                                val clampedLat = tappedGeoPoint.latitude.coerceIn(SPB_SOUTH, SPB_NORTH)
                                                                val clampedLng = tappedGeoPoint.longitude.coerceIn(SPB_WEST, SPB_EAST)
                                                                viewModel.moveMarker(markerId!!, clampedLat, clampedLng)
                                                                break
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            isDraggingMarker = false
                                            draggingMarkerId = null
                                        } else if (pendingMarkerType.value != null) {
                                            val proj = mapView.projection
                                            if (proj != null) {
                                                val latLng = proj.fromPixels(event.x.toInt(), event.y.toInt())
                                                if (latLng != null) {
                                                    var placeLat = latLng.latitude.coerceIn(SPB_SOUTH, SPB_NORTH)
                                                    var placeLng = latLng.longitude.coerceIn(SPB_WEST, SPB_EAST)
                                                    try {
                                                        viewModel.placeMarker(placeLat, placeLng, pendingMarkerType.value!!)
                                                        pendingMarkerType.value = null
                                                    } catch (e: Exception) {
                                                        Handler(Looper.getMainLooper()).post {
                                                            Toast.makeText(ctx, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                                                        }
                                                        e.printStackTrace()
                                                    }
                                                }
                                            }
                                        } else if (showContextMenu) {
                                            showContextMenu = false
                                            contextMenuOpenedMarkerId = null
                                        } else {
                                            val proj = mapView.projection
                                            if (proj != null) {
                                                val currentMarkers = mapView.overlays.filterIsInstance<OsmdroidMarker>()
                                                for (marker in currentMarkers) {
                                                    if (marker.title != null && marker.title != "Вы здесь") {
                                                        val markerScreenPos = proj.toPixels(marker.position, null)
                                                        if (markerScreenPos != null) {
                                                            val markerId = marker.title.toLongOrNull()
                                                            val markerSize = markerId?.let { id -> markers.find { it.id == id }?.markerSize() }
                                                            val hitboxScale = markerSize?.iconScale ?: 1.0f
                                                            val emojiVisualCenterY = markerScreenPos.y - (40f * hitboxScale)
                                                            val dx = event.x - markerScreenPos.x
                                                            val dy = event.y - emojiVisualCenterY
                                                            val distance = kotlin.math.sqrt(dx * dx + dy * dy)
                                                            val hitboxRadius = (60f * (10f / mapView.zoomLevel)) * hitboxScale
                                                            if (distance < hitboxRadius) {
                                                                val markerId = marker.title.toLongOrNull()
                                                                android.util.Log.d("MapScreen", "Tapped marker: ${marker.position}, id: $markerId")
                                                                selectedMarkerId = markerId
                                                                showContextMenu = true
                                                                contextMenuOpenedMarkerId = markerId
                                                                viewModel.refreshUiState()
                                                                break
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            return false
                        }
                    })
                    
                    // Mark map as ready
                    mapReady.value = true
                    
                    mapViewRef.value = mapView
                    mapView
                } catch (e: Exception) {
                    e.printStackTrace()
                    MapView(ctx)
                }
            },
            update = { mapView ->
                // Show zoom buttons only in world mode (hidden in SPB mode)
                if (currentIsWorldMapMode) {
                    mapView.setMultiTouchControls(true)
                    mapView.zoomController.setVisibility(
                        org.osmdroid.views.CustomZoomButtonsController.Visibility.ALWAYS
                    )
                } else {
                    mapView.setMultiTouchControls(false)
                    mapView.zoomController.setVisibility(
                        org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER
                    )
                }
                // Update user location marker
                uiState.currentLocation?.let { location ->
                    val geoPoint = GeoPoint(location.latitude, location.longitude)
                    userMarker?.position = geoPoint
                    val currentZoom = mapView.zoomLevelDouble
                    val orangeBitmap = createLocationBitmap(currentZoom)
                    userMarker?.setIcon(BitmapDrawable(context.resources, orangeBitmap))
                }
            }
        )

        // Show tap hint when placing a marker
        if (pendingMarkerType.value != null) {
            val pmt = pendingMarkerType.value!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    tonalElevation = 8.dp,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = pmt.emoji,
                            fontSize = 24.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "Нажмите на карту, чтобы поставить ${pmt.label}",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                FloatingActionButton(
                    onClick = { pendingMarkerType.value = null }
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Отмена размещения")
                }
            }
        }

        // Context menu for marker
        LaunchedEffect(showContextMenu, selectedMarkerId, markers) {
            if (showContextMenu && selectedMarkerId != null) {
                android.util.Log.d("MapScreen", "Opening context menu for marker: $selectedMarkerId, markers count: ${markers.size}")
                val marker = markers.find { it.id == selectedMarkerId }
                if (marker != null) {
                    android.util.Log.d("MapScreen", "Found marker: ${marker.name}, quantity: ${marker.quantity}")
                    contextMenuMarkerName = marker.name
                    contextMenuMarkerQuantity = marker.quantity.toString()
                    contextMenuMarkerSize = marker.markerSize()
                } else {
                    android.util.Log.w("MapScreen", "Marker not found: $selectedMarkerId")
                }
            }
        }

        if (showContextMenu && selectedMarkerId != null) {
            val selectedMarker = markers.find { it.id == selectedMarkerId }
            if (selectedMarker != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { showContextMenu = false }
                ) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (selectedMarker.markerType() == MarkerType.GRINCH) {
                                    AndroidView(
                                        factory = { ctx ->
                                            AppCompatImageView(ctx).apply {
                                                layoutParams = android.view.ViewGroup.LayoutParams(48, 48)
                                                setImageBitmap(createGrinchFaceBitmap(48))
                                            }
                                        }
                                    )
                                } else {
                                    Text(
                                        text = selectedMarker.markerType().emoji,
                                        fontSize = 32.sp
                                    )
                                }

                                // Editable name field
                                Text(
                                    text = "Имя",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                BasicTextField(
                                    value = contextMenuMarkerName,
                                    onValueChange = { contextMenuMarkerName = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(8.dp),
                                    textStyle = androidx.compose.ui.text.TextStyle(
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    decorationBox = { innerTextField ->
                                        if (contextMenuMarkerName.isEmpty()) {
                                            Text(
                                                text = selectedMarker.markerType().label,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        innerTextField()
                                    }
                                )

                                // Editable quantity field
                                Text(
                                    text = "Количество",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            val current = contextMenuMarkerQuantity.toIntOrNull() ?: 1
                                            if (current > 1) {
                                                contextMenuMarkerQuantity = (current - 1).toString()
                                            }
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Text("−", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    }

                                    BasicTextField(
                                        value = contextMenuMarkerQuantity,
                                        onValueChange = { newValue ->
                                            if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                                                contextMenuMarkerQuantity = newValue
                                            }
                                        },
                                        modifier = Modifier
                                            .width(50.dp)
                                            .background(
                                                MaterialTheme.colorScheme.surfaceVariant,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(6.dp),
                                        textStyle = androidx.compose.ui.text.TextStyle(
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                                    )

                                    IconButton(
                                        onClick = {
                                            val current = contextMenuMarkerQuantity.toIntOrNull() ?: 1
                                            contextMenuMarkerQuantity = (current + 1).toString()
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Size selector
                                Text(
                                    text = "Размер",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                ExposedDropdownMenuBox(
                                    expanded = showSizeDropdown,
                                    onExpandedChange = { showSizeDropdown = it }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor()
                                            .background(
                                                MaterialTheme.colorScheme.surfaceVariant,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onClick = { showSizeDropdown = true }
                                            )
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                val sizeEmoji = when (contextMenuMarkerSize) {
                                                    MarkerSize.SMALL -> "🔹"
                                                    MarkerSize.NORMAL -> "🔵"
                                                    MarkerSize.BOSS -> "🔴"
                                                }
                                                Text(
                                                    text = "$sizeEmoji ${contextMenuMarkerSize.label}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Icon(
                                                imageVector = androidx.compose.material.icons.Icons.Default.ArrowDropDown,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    
                                    ExposedDropdownMenu(
                                        expanded = showSizeDropdown,
                                        onDismissRequest = { showSizeDropdown = false }
                                    ) {
                                        MarkerSize.values().forEach { size ->
                                            val sizeEmoji = when (size) {
                                                MarkerSize.SMALL -> "🔹"
                                                MarkerSize.NORMAL -> "🔵"
                                                MarkerSize.BOSS -> "🔴"
                                            }
                                            DropdownMenuItem(
                                                onClick = {
                                                    contextMenuMarkerSize = size
                                                    viewModel.updateMarkerSize(selectedMarker.id, size)
                                                    showSizeDropdown = false
                                                },
                                                text = { Text("$sizeEmoji ${size.label}", style = MaterialTheme.typography.bodyMedium) }
                                            )
                                        }
                                    }
                                }

                                // Show name label toggle
                                Row(
                                    modifier = Modifier
                                        .wrapContentWidth()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = {
                                                if (selectedMarker.id in labeledMarkerIds) {
                                                    labeledMarkerIds = labeledMarkerIds - selectedMarker.id
                                                } else {
                                                    labeledMarkerIds = labeledMarkerIds + selectedMarker.id
                                                }
                                            }
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Показать название",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Checkbox(
                                        checked = selectedMarker.id in labeledMarkerIds,
                                        onCheckedChange = {
                                            if (it) {
                                                labeledMarkerIds = labeledMarkerIds + selectedMarker.id
                                            } else {
                                                labeledMarkerIds = labeledMarkerIds - selectedMarker.id
                                            }
                                        }
                                    )
                                }

                                // Save button
                                Button(
                                    onClick = {
                                        viewModel.updateMarkerName(selectedMarker.id, contextMenuMarkerName)
                                        val newQuantity = contextMenuMarkerQuantity.toIntOrNull()
                                        if (newQuantity != null && newQuantity >= 1) {
                                            viewModel.setMarkerQuantity(selectedMarker.id, newQuantity)
                                        }
                                        showContextMenu = false
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Сохранить")
                                }

                                // Drag button
                                Button(
                                    onClick = {
                                        val selected = markers.find { it.id == selectedMarker.id }
                                        isDraggingMarker = true
                                        draggingMarkerId = selectedMarker.id
                                        dragStartPos = selected?.let { GeoPoint(it.latitude, it.longitude) }
                                        showContextMenu = false
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary
                                    )
                                ) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Переместить", color = MaterialTheme.colorScheme.onSecondary)
                                }

                                // Delete button
                                OutlinedButton(
                                    onClick = {
                                        viewModel.deleteMarker(selectedMarker)
                                        showContextMenu = false
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.tertiary
                                    )
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Удалить")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Drag mode hint
        if (isDraggingMarker) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 56.dp, start = 8.dp, end = 8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(),
                    tonalElevation = 8.dp,
                    color = MaterialTheme.colorScheme.secondary
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Перемещение маркера. Нажмите на карту, чтобы установить новую позицию.",
                                color = MaterialTheme.colorScheme.onSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        TextButton(
                            onClick = {
                                // Cancel drag - restore original position
                                val mapView = mapViewRef.value
                                if (mapView != null && dragStartPos != null && draggingMarkerId != null) {
                                    val currentMarkers = mapView.overlays.filterIsInstance<OsmdroidMarker>()
                                    for (marker in currentMarkers) {
                                        if (marker.title != null && marker.title != "Вы здесь") {
                                            val markerId = marker.title.toLongOrNull()
                                            if (markerId == draggingMarkerId) {
                                                marker.position = dragStartPos
                                                viewModel.moveMarker(draggingMarkerId!!, dragStartPos!!.latitude, dragStartPos!!.longitude)
                                                mapView.invalidate()
                                                break
                                            }
                                        }
                                    }
                                }
                                isDraggingMarker = false
                                draggingMarkerId = null
                                dragStartPos = null
                            }
                        ) {
                            Text(
                                text = "Отмена",
                                color = MaterialTheme.colorScheme.onSecondary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Picker bottom sheet
        if (localShowPicker) {
            MarkerPickerBottomSheet(
                customTypes = customTypes,
                onTypeSelected = { type ->
                    localShowPicker = false
                    onPickerStateChanged(false)
                    pendingMarkerType.value = type
                },
                onDismiss = {
                    localShowPicker = false
                    onPickerStateChanged(false)
                }
            )
        }

        // Loading indicator
        if (uiState.isLoadingLocation) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        
        // Garland overlay at the top
        GarlandOverlay()

        // Snowfall overlay
        if (uiState.isSnowEnabled) {
            SnowfallOverlay(
                modifier = Modifier.fillMaxSize(),
                snowflakeCount = computeSnowflakeCount(uiState.snowCount),
                snowSize = uiState.snowSize,
                snowIntensity = uiState.snowIntensity,
                isConfettiMode = uiState.isSnowConfettiEnabled,
                snowOpacity = uiState.snowOpacity
            )
        }
        
        // Marker counters at the top (drawn last = on top)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 56.dp, start = 8.dp, end = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .wrapContentWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CounterCard(
                    markerType = MarkerType.CHRISTMAS_TREE,
                    count = treesCount,
                    label = "Ёлки",
                    smallCount = uiState.treesSmallCount,
                    normalCount = uiState.treesNormalCount,
                    bossCount = uiState.treesBossCount
                )
                CounterCard(
                    markerType = MarkerType.SNOWMAN,
                    count = snowmenCount,
                    label = "Снеговики",
                    smallCount = uiState.snowmenSmallCount,
                    normalCount = uiState.snowmenNormalCount,
                    bossCount = uiState.snowmenBossCount
                )
                CounterCard(
                    markerType = MarkerType.CITY_DECORATION,
                    count = decorationsCount,
                    label = "Украшения",
                    smallCount = uiState.decorationsSmallCount,
                    normalCount = uiState.decorationsNormalCount,
                    bossCount = uiState.decorationsBossCount
                )
                CounterCard(
                    markerType = MarkerType.GRINCH,
                    count = grinchCount,
                    label = "Гринч",
                    smallCount = uiState.grinchSmallCount,
                    normalCount = uiState.grinchNormalCount,
                    bossCount = uiState.grinchBossCount
                )

                // Custom marker counters
                uiState.customMarkerCounts.forEach { entry ->
                    val customType = customTypes.find { it.id == entry.customId }
                    CustomCounterCard(
                        name = entry.customName,
                        count = entry.total,
                        smallCount = entry.small,
                        normalCount = entry.normal,
                        bossCount = entry.boss,
                        iconBase64 = customType?.iconBase64 ?: ""
                    )
                }
            }
        }
    }
}



private fun createCustomMarkerBitmap(
    appCtx: android.content.Context,
    iconBase64: String,
    bgColor: Int,
    borderColor: Int,
    accentColor: Int,
    quantity: Int,
    size: com.example.christmastrees.data.MarkerSize
): Bitmap {
    val bitmapSize = size.iconSize
    val bitmap = Bitmap.createBitmap(bitmapSize, bitmapSize, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = bitmapSize / 2f
    val cy = bitmapSize / 2f

    val iconBytes = try {
        android.util.Base64.decode(iconBase64, android.util.Base64.NO_WRAP)
    } catch (e: Exception) {
        byteArrayOf()
    }
    val iconBitmap = BitmapFactory.decodeByteArray(iconBytes, 0, iconBytes.size)

    val bgPaint = Paint().apply { color = bgColor; isAntiAlias = true }
    canvas.drawCircle(cx, cy, bitmapSize / 2f, bgPaint)

    val borderPaint = Paint().apply {
        color = borderColor
        strokeWidth = (3f * size.iconScale).coerceAtMost(5f)
        isAntiAlias = true
        style = Paint.Style.STROKE
    }
    canvas.drawCircle(cx, cy, bitmapSize / 2f - 2f, borderPaint)

    if (iconBitmap != null && iconBitmap.width > 0) {
        val scale = ((bitmapSize - 20) / iconBitmap.width.toFloat()).coerceAtMost(
            ((bitmapSize - 20) / iconBitmap.height.toFloat()).coerceAtMost(1f)
        )
        val iconSize = (iconBitmap.width * scale).toInt()
        val iconX = (bitmapSize - iconSize) / 2f
        val iconY = (bitmapSize - iconSize) / 2f
        canvas.drawBitmap(iconBitmap, null, android.graphics.RectF(iconX, iconY, iconX + iconSize, iconY + iconSize), null)
    }

    if (quantity > 1) {
        val badgeRadius = (20f * size.iconScale).coerceAtMost(25f)
        val badgeX = bitmapSize - 18f * size.iconScale
        val badgeY = 18f * size.iconScale
        val badgePaint = Paint().apply { color = accentColor; isAntiAlias = true }
        canvas.drawCircle(badgeX, badgeY, badgeRadius, badgePaint)
        val badgeTextPaint = Paint().apply {
            color = AndroidColor.WHITE
            textSize = (20f * size.iconScale).coerceAtMost(24f)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(quantity.toString(), badgeX, badgeY + (7f * size.iconScale).toFloat(), badgeTextPaint)
    }

    if (size == com.example.christmastrees.data.MarkerSize.BOSS) {
        val starPaint = Paint().apply { color = AndroidColor.parseColor("#FFD700"); isAntiAlias = true }
        val starPositions = listOf(
            Pair(cx, 8f * size.iconScale), Pair(bitmapSize - 8f * size.iconScale, cy),
            Pair(cx, bitmapSize - 8f * size.iconScale), Pair(8f * size.iconScale, cy)
        )
        for ((sx, sy) in starPositions) {
            canvas.drawCircle(sx, sy, 3f * size.iconScale, starPaint)
        }
    }

    return bitmap
}

@Composable
private fun CustomCounterCard(
    name: String,
    count: Int,
    smallCount: Int,
    normalCount: Int,
    bossCount: Int,
    iconBase64: String = "",
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val iconBitmap by remember(iconBase64) {
        mutableStateOf(
            if (iconBase64.isNotBlank()) {
                try {
                    val bytes = android.util.Base64.decode(iconBase64, android.util.Base64.NO_WRAP)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                } catch (e: Exception) { null }
            } else { null }
        )
    }

    Card(
        modifier = modifier
            .wrapContentWidth()
            .height(if (expanded) 128.dp else 32.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { expanded = !expanded }
            ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap!!.asImageBitmap(),
                        contentDescription = name,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text(text = "📌", fontSize = 14.sp)
                }
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiary
                )
                Icon(
                    imageVector = if (expanded) androidx.compose.material.icons.Icons.Default.KeyboardArrowUp
                    else androidx.compose.material.icons.Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Свернуть" else "Развернуть",
                    tint = MaterialTheme.colorScheme.onTertiary,
                    modifier = Modifier.size(16.dp)
                )
            }

            if (expanded) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.3f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🔹", fontSize = 10.sp)
                        Text(text = smallCount.toString(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🔵", fontSize = 10.sp)
                        Text(text = normalCount.toString(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🔴", fontSize = 10.sp)
                        Text(text = bossCount.toString(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiary)
                    }
                }
            }
        }
    }
}

private fun createLocationBitmap(zoomLevel: Double): Bitmap {
    val size = 64
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    
    val cx = size / 2f
    val cy = size / 2f
    
    val personPaint = Paint().apply {
        color = AndroidColor.parseColor("#FF6B35")
        strokeWidth = 6f
        isAntiAlias = true
        style = Paint.Style.STROKE
    }
    
    val headRadius = 8f
    val headY = cy - 14f
    
    personPaint.style = Paint.Style.STROKE
    canvas.drawCircle(cx, headY, headRadius, personPaint)
    canvas.drawLine(cx, headY + headRadius, cx, cy + 16f, personPaint)
    canvas.drawLine(cx - 14f, cy - 4f, cx + 14f, cy - 4f, personPaint)
    canvas.drawLine(cx, cy + 16f, cx - 14f, cy + 30f, personPaint)
    canvas.drawLine(cx, cy + 16f, cx + 14f, cy + 30f, personPaint)
    
    return bitmap
}

private fun createGrinchMarkerBitmap(
    appCtx: android.content.Context,
    quantity: Int,
    size: com.example.christmastrees.data.MarkerSize
): Bitmap {
    val bitmapSize = size.iconSize
    val bitmap = Bitmap.createBitmap(bitmapSize, bitmapSize, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = bitmapSize / 2f
    val cy = bitmapSize / 2f
    
    // Draw background circle
    val bgPaint = Paint().apply {
        color = AndroidColor.parseColor("#E3F2FD")
        isAntiAlias = true
    }
    canvas.drawCircle(cx, cy, bitmapSize / 2f, bgPaint)
    
    // Draw border circle with size-specific color
    val borderPaint = Paint().apply {
        color = size.borderColor
        strokeWidth = (3f * size.iconScale).coerceAtMost(5f)
        isAntiAlias = true
        style = Paint.Style.STROKE
    }
    canvas.drawCircle(cx, cy, bitmapSize / 2f - 2f, borderPaint)
    
    // Scale factor for Grinch drawing
    val scale = size.iconScale
    val faceSize = bitmapSize * 0.22f * scale
    
    // Grinch colors
    val greenPaint = Paint().apply {
        color = AndroidColor.parseColor("#4CAF50")
        isAntiAlias = true
    }
    val lightGreenPaint = Paint().apply {
        color = AndroidColor.parseColor("#66BB6A")
        isAntiAlias = true
    }
    val darkGreenPaint = Paint().apply {
        color = AndroidColor.parseColor("#2E7D32")
        isAntiAlias = true
    }
    val whitePaint = Paint().apply {
        color = AndroidColor.parseColor("#FFFFFF")
        isAntiAlias = true
    }
    val darkEyePaint = Paint().apply {
        color = AndroidColor.parseColor("#1B5E20")
        isAntiAlias = true
    }
    val redPaint = Paint().apply {
        color = AndroidColor.parseColor("#C62828")
        isAntiAlias = true
    }
    val hatWhitePaint = Paint().apply {
        color = AndroidColor.parseColor("#F5F5F5")
        isAntiAlias = true
    }
    val mouthPaint = Paint().apply {
        color = AndroidColor.parseColor("#1B5E20")
        isAntiAlias = true
    }
    
    // Face shape - round monster head
    val faceRadius = faceSize
    canvas.drawCircle(cx, cy + faceSize * 0.1f, faceRadius, greenPaint)
    
    // Left cheek highlight
    canvas.drawCircle(cx - faceSize * 0.5f, cy + faceSize * 0.3f, faceSize * 0.3f, lightGreenPaint)
    
    // Right cheek highlight
    canvas.drawCircle(cx + faceSize * 0.5f, cy + faceSize * 0.3f, faceSize * 0.3f, lightGreenPaint)
    
    // Left eye - slightly angled up (mischievous look)
    val eyeW = faceSize * 0.3f
    val eyeH = faceSize * 0.28f
    val leftEyeX = cx - faceSize * 0.35f
    val rightEyeX = cx + faceSize * 0.35f
    val eyeY = cy - faceSize * 0.15f
    
    // Eye whites (slanted ovals)
    canvas.drawOval(
        android.graphics.RectF(leftEyeX - eyeW, eyeY - eyeH, leftEyeX + eyeW, eyeY + eyeH),
        whitePaint
    )
    canvas.drawOval(
        android.graphics.RectF(rightEyeX - eyeW, eyeY - eyeH, rightEyeX + eyeW, eyeY + eyeH),
        whitePaint
    )
    
    // Pupils (green, looking slightly to the side)
    canvas.drawCircle(leftEyeX + eyeW * 0.15f, eyeY, eyeW * 0.35f, darkEyePaint)
    canvas.drawCircle(rightEyeX + eyeW * 0.15f, eyeY, eyeW * 0.35f, darkEyePaint)
    
    // Eye highlights
    canvas.drawCircle(leftEyeX + eyeW * 0.3f, eyeY - eyeH * 0.3f, eyeW * 0.12f, whitePaint)
    canvas.drawCircle(rightEyeX + eyeW * 0.3f, eyeY - eyeH * 0.3f, eyeW * 0.12f, whitePaint)
    
    // Eyebrows (angry/mischievous)
    val browPaint = Paint().apply {
        color = AndroidColor.parseColor("#1B5E20")
        strokeWidth = faceSize * 0.08f
        isAntiAlias = true
    }
    canvas.drawLine(leftEyeX - eyeW, eyeY - eyeH - faceSize * 0.05f, leftEyeX + eyeW * 0.5f, eyeY - eyeH - faceSize * 0.2f, browPaint)
    canvas.drawLine(rightEyeX - eyeW * 0.5f, eyeY - eyeH - faceSize * 0.2f, rightEyeX + eyeW, eyeY - eyeH - faceSize * 0.05f, browPaint)
    
    // Nose - small protruding (Grinch has a distinctive nose)
    canvas.drawCircle(cx, cy + faceSize * 0.05f, faceSize * 0.12f, darkGreenPaint)
    canvas.drawCircle(cx - faceSize * 0.04f, cy + faceSize * 0.0f, faceSize * 0.05f, lightGreenPaint)
    
    // Mouth - big wide grin with teeth
    val mouthY = cy + faceSize * 0.4f
    val mouthPath = android.graphics.Path()
    mouthPath.moveTo(cx - faceSize * 0.65f, mouthY - faceSize * 0.05f)
    mouthPath.quadTo(cx, mouthY + faceSize * 0.4f, cx + faceSize * 0.65f, mouthY - faceSize * 0.05f)
    mouthPath.lineTo(cx + faceSize * 0.65f, mouthY + faceSize * 0.15f)
    mouthPath.quadTo(cx, mouthY + faceSize * 0.55f, cx - faceSize * 0.65f, mouthY + faceSize * 0.15f)
    mouthPath.close()
    canvas.drawPath(mouthPath, mouthPaint)
    
    // Teeth (white rectangles in mouth)
    val toothPaint = Paint().apply {
        color = AndroidColor.parseColor("#FFFFFF")
        isAntiAlias = true
    }
    val toothCount = 6
    val toothWidth = faceSize * 0.1f
    for (i in 0 until toothCount) {
        val tx = cx - faceSize * 0.5f + i * (faceSize * 0.2f)
        canvas.drawRect(
            android.graphics.RectF(tx, mouthY + faceSize * 0.05f, tx + toothWidth, mouthY + faceSize * 0.22f),
            toothPaint
        )
    }
    
    // Chin highlight
    canvas.drawCircle(cx, cy + faceSize * 0.7f, faceSize * 0.25f, lightGreenPaint)
    
    // Ears - pointed monster ears
    val earPaint = Paint().apply {
        color = AndroidColor.parseColor("#388E3C")
        isAntiAlias = true
    }
    val innerEarPaint = Paint().apply {
        color = AndroidColor.parseColor("#4CAF50")
        isAntiAlias = true
    }
    // Left ear
    val leftEarPath = android.graphics.Path()
    leftEarPath.moveTo(cx - faceSize * 0.85f, cy - faceSize * 0.3f)
    leftEarPath.lineTo(cx - faceSize * 1.2f, cy - faceSize * 0.9f)
    leftEarPath.lineTo(cx - faceSize * 0.6f, cy - faceSize * 0.7f)
    leftEarPath.close()
    canvas.drawPath(leftEarPath, earPaint)
    // Right ear
    val rightEarPath = android.graphics.Path()
    rightEarPath.moveTo(cx + faceSize * 0.85f, cy - faceSize * 0.3f)
    rightEarPath.lineTo(cx + faceSize * 1.2f, cy - faceSize * 0.9f)
    rightEarPath.lineTo(cx + faceSize * 0.6f, cy - faceSize * 0.7f)
    rightEarPath.close()
    canvas.drawPath(rightEarPath, earPaint)
    
    // Christmas hat - red Santa/Grinch hat
    val hatBaseY = cy - faceSize * 0.7f
    val hatTopY = cy - faceSize * 1.7f
    
    // Hat body (red)
    val hatPath = android.graphics.Path()
    hatPath.moveTo(cx - faceSize * 0.7f, hatBaseY)
    hatPath.quadTo(cx - faceSize * 0.9f, (hatBaseY + hatTopY) / 2f, cx + faceSize * 0.1f, hatTopY)
    hatPath.lineTo(cx + faceSize * 0.3f, hatTopY - faceSize * 0.05f)
    hatPath.quadTo(cx + faceSize * 0.5f, (hatBaseY + hatTopY) / 2f, cx + faceSize * 0.7f, hatBaseY)
    hatPath.close()
    canvas.drawPath(hatPath, redPaint)
    
    // Hat brim (white fluffy)
    canvas.drawRoundRect(
        android.graphics.RectF(cx - faceSize * 0.8f, hatBaseY - faceSize * 0.1f, cx + faceSize * 0.8f, hatBaseY + faceSize * 0.1f),
        faceSize * 0.15f,
        faceSize * 0.15f,
        hatWhitePaint
    )
    
    // Hat pom-pom (white ball on top)
    canvas.drawCircle(cx + faceSize * 0.2f, hatTopY, faceSize * 0.15f, hatWhitePaint)
    
    // Draw quantity badge at top-right
    if (quantity > 1) {
        val badgeRadius = (20f * size.iconScale).coerceAtMost(25f)
        val badgeX = bitmapSize - 18f * size.iconScale
        val badgeY = 18f * size.iconScale
        
        val badgePaint = Paint().apply {
            color = size.badgeColor
            isAntiAlias = true
        }
        canvas.drawCircle(badgeX, badgeY, badgeRadius, badgePaint)
        
        val badgeTextPaint = Paint().apply {
            color = AndroidColor.WHITE
            textSize = (20f * size.iconScale).coerceAtMost(24f)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(quantity.toString(), badgeX, badgeY + (7f * size.iconScale).toFloat(), badgeTextPaint)
    }
    
    // BOSS: Draw crown/star decoration around the marker
    if (size == com.example.christmastrees.data.MarkerSize.BOSS) {
        val starPaint = Paint().apply {
            color = AndroidColor.parseColor("#FFD700")
            isAntiAlias = true
        }
        val starPositions = listOf(
            Pair(cx, 8f * size.iconScale),
            Pair(bitmapSize - 8f * size.iconScale, cy),
            Pair(cx, bitmapSize - 8f * size.iconScale),
            Pair(8f * size.iconScale, cy)
        )
        for ((sx, sy) in starPositions) {
            canvas.drawCircle(sx, sy, 3f * size.iconScale, starPaint)
        }
    }
    
    return bitmap
}

private fun createGrinchFaceBitmap(size: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = size / 2f
    val cy = size / 2f
    val faceSize = size * 0.35f
    
    val greenPaint = Paint().apply { color = AndroidColor.parseColor("#4CAF50"); isAntiAlias = true }
    val lightGreenPaint = Paint().apply { color = AndroidColor.parseColor("#66BB6A"); isAntiAlias = true }
    val darkGreenPaint = Paint().apply { color = AndroidColor.parseColor("#2E7D32"); isAntiAlias = true }
    val whitePaint = Paint().apply { color = AndroidColor.parseColor("#FFFFFF"); isAntiAlias = true }
    val darkEyePaint = Paint().apply { color = AndroidColor.parseColor("#1B5E20"); isAntiAlias = true }
    val redPaint = Paint().apply { color = AndroidColor.parseColor("#C62828"); isAntiAlias = true }
    val hatWhitePaint = Paint().apply { color = AndroidColor.parseColor("#F5F5F5"); isAntiAlias = true }
    val mouthPaint = Paint().apply { color = AndroidColor.parseColor("#1B5E20"); isAntiAlias = true }
    
    // Face
    canvas.drawCircle(cx, cy + faceSize * 0.1f, faceSize, greenPaint)
    canvas.drawCircle(cx - faceSize * 0.5f, cy + faceSize * 0.3f, faceSize * 0.3f, lightGreenPaint)
    canvas.drawCircle(cx + faceSize * 0.5f, cy + faceSize * 0.3f, faceSize * 0.3f, lightGreenPaint)
    
    // Eyes
    val eyeW = faceSize * 0.3f
    val eyeH = faceSize * 0.28f
    val leftEyeX = cx - faceSize * 0.35f
    val rightEyeX = cx + faceSize * 0.35f
    val eyeY = cy - faceSize * 0.15f
    canvas.drawOval(android.graphics.RectF(leftEyeX - eyeW, eyeY - eyeH, leftEyeX + eyeW, eyeY + eyeH), whitePaint)
    canvas.drawOval(android.graphics.RectF(rightEyeX - eyeW, eyeY - eyeH, rightEyeX + eyeW, eyeY + eyeH), whitePaint)
    canvas.drawCircle(leftEyeX + eyeW * 0.15f, eyeY, eyeW * 0.35f, darkEyePaint)
    canvas.drawCircle(rightEyeX + eyeW * 0.15f, eyeY, eyeW * 0.35f, darkEyePaint)
    canvas.drawCircle(leftEyeX + eyeW * 0.3f, eyeY - eyeH * 0.3f, eyeW * 0.12f, whitePaint)
    canvas.drawCircle(rightEyeX + eyeW * 0.3f, eyeY - eyeH * 0.3f, eyeW * 0.12f, whitePaint)
    
    // Eyebrows
    val browPaint = Paint().apply { color = AndroidColor.parseColor("#1B5E20"); strokeWidth = faceSize * 0.08f; isAntiAlias = true }
    canvas.drawLine(leftEyeX - eyeW, eyeY - eyeH - faceSize * 0.05f, leftEyeX + eyeW * 0.5f, eyeY - eyeH - faceSize * 0.2f, browPaint)
    canvas.drawLine(rightEyeX - eyeW * 0.5f, eyeY - eyeH - faceSize * 0.2f, rightEyeX + eyeW, eyeY - eyeH - faceSize * 0.05f, browPaint)
    
    // Nose
    canvas.drawCircle(cx, cy + faceSize * 0.05f, faceSize * 0.12f, darkGreenPaint)
    
    // Mouth
    val mouthY = cy + faceSize * 0.4f
    val mouthPath = android.graphics.Path()
    mouthPath.moveTo(cx - faceSize * 0.65f, mouthY - faceSize * 0.05f)
    mouthPath.quadTo(cx, mouthY + faceSize * 0.4f, cx + faceSize * 0.65f, mouthY - faceSize * 0.05f)
    mouthPath.lineTo(cx + faceSize * 0.65f, mouthY + faceSize * 0.15f)
    mouthPath.quadTo(cx, mouthY + faceSize * 0.55f, cx - faceSize * 0.65f, mouthY + faceSize * 0.15f)
    mouthPath.close()
    canvas.drawPath(mouthPath, mouthPaint)
    
    // Teeth
    val toothPaint = Paint().apply { color = AndroidColor.parseColor("#FFFFFF"); isAntiAlias = true }
    for (i in 0..4) {
        val tx = cx - faceSize * 0.5f + i * (faceSize * 0.2f)
        canvas.drawRect(android.graphics.RectF(tx, mouthY + faceSize * 0.05f, tx + faceSize * 0.1f, mouthY + faceSize * 0.22f), toothPaint)
    }
    
    // Ears
    val earPaint = Paint().apply { color = AndroidColor.parseColor("#388E3C"); isAntiAlias = true }
    val leftEarPath = android.graphics.Path()
    leftEarPath.moveTo(cx - faceSize * 0.85f, cy - faceSize * 0.3f)
    leftEarPath.lineTo(cx - faceSize * 1.2f, cy - faceSize * 0.9f)
    leftEarPath.lineTo(cx - faceSize * 0.6f, cy - faceSize * 0.7f)
    leftEarPath.close()
    canvas.drawPath(leftEarPath, earPaint)
    val rightEarPath = android.graphics.Path()
    rightEarPath.moveTo(cx + faceSize * 0.85f, cy - faceSize * 0.3f)
    rightEarPath.lineTo(cx + faceSize * 1.2f, cy - faceSize * 0.9f)
    rightEarPath.lineTo(cx + faceSize * 0.6f, cy - faceSize * 0.7f)
    rightEarPath.close()
    canvas.drawPath(rightEarPath, earPaint)
    
    // Hat
    val hatBaseY = cy - faceSize * 0.7f
    val hatTopY = cy - faceSize * 1.7f
    val hatPath = android.graphics.Path()
    hatPath.moveTo(cx - faceSize * 0.7f, hatBaseY)
    hatPath.quadTo(cx - faceSize * 0.9f, (hatBaseY + hatTopY) / 2f, cx + faceSize * 0.1f, hatTopY)
    hatPath.lineTo(cx + faceSize * 0.3f, hatTopY - faceSize * 0.05f)
    hatPath.quadTo(cx + faceSize * 0.5f, (hatBaseY + hatTopY) / 2f, cx + faceSize * 0.7f, hatBaseY)
    hatPath.close()
    canvas.drawPath(hatPath, redPaint)
    canvas.drawRoundRect(android.graphics.RectF(cx - faceSize * 0.8f, hatBaseY - faceSize * 0.1f, cx + faceSize * 0.8f, hatBaseY + faceSize * 0.1f), faceSize * 0.15f, faceSize * 0.15f, hatWhitePaint)
    canvas.drawCircle(cx + faceSize * 0.2f, hatTopY, faceSize * 0.15f, hatWhitePaint)
    
    return bitmap
}

@Composable
private fun CounterCard(
    markerType: MarkerType,
    count: Int,
    label: String,
    smallCount: Int,
    normalCount: Int,
    bossCount: Int,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    
    Card(
        modifier = modifier
            .wrapContentWidth()
            .height(if (expanded) 128.dp else 32.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { expanded = !expanded }
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (markerType == MarkerType.GRINCH) {
                    AndroidView(
                        factory = { ctx ->
                            AppCompatImageView(ctx).apply {
                                layoutParams = android.view.ViewGroup.LayoutParams(48, 48)
                                setImageBitmap(createGrinchFaceBitmap(48))
                            }
                        }
                    )
                } else {
                    Text(
                        text = markerType.emoji,
                        fontSize = 18.sp
                    )
                }
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Icon(
                    imageVector = if (expanded) 
                        androidx.compose.material.icons.Icons.Default.KeyboardArrowUp 
                    else 
                        androidx.compose.material.icons.Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Свернуть" else "Развернуть",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
            }
            
            if (expanded) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔹", fontSize = 10.sp)
                        Text(
                            text = smallCount.toString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔵", fontSize = 10.sp)
                        Text(
                            text = normalCount.toString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔴", fontSize = 10.sp)
                        Text(
                            text = bossCount.toString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

private fun createEmojiMarkerBitmap(emoji: String, quantity: Int, size: com.example.christmastrees.data.MarkerSize): Bitmap {
    val bitmapSize = size.iconSize
    val bitmap = Bitmap.createBitmap(bitmapSize, bitmapSize, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = bitmapSize / 2f
    val cy = bitmapSize / 2f
    
    // Draw background circle
    val bgPaint = Paint().apply {
        color = AndroidColor.parseColor("#E3F2FD")
        isAntiAlias = true
    }
    canvas.drawCircle(cx, cy, bitmapSize / 2f, bgPaint)
    
    // Draw border circle with size-specific color
    val borderPaint = Paint().apply {
        color = size.borderColor
        strokeWidth = (3f * size.iconScale).coerceAtMost(5f)
        isAntiAlias = true
        style = Paint.Style.STROKE
    }
    canvas.drawCircle(cx, cy, bitmapSize / 2f - 2f, borderPaint)
    
    // Draw emoji centered properly using text bounds
    val emojiTextSize = (size.emojiTextSize * size.iconScale).toFloat()
    val emojiPaint = Paint().apply {
        textSize = emojiTextSize
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
    }
    
    // Measure emoji bounds for proper centering
    val emojiBounds = Rect()
    emojiPaint.getTextBounds(emoji, 0, emoji.length, emojiBounds)
    val emojiHeight = emojiBounds.height().toFloat()
    val emojiY = cy + emojiHeight / 2f
    
    canvas.drawText(emoji, cx, emojiY, emojiPaint)
    
    // Draw quantity badge at top-right
    if (quantity > 1) {
        val badgeRadius = (20f * size.iconScale).coerceAtMost(25f)
        val badgeX = bitmapSize - 18f * size.iconScale
        val badgeY = 18f * size.iconScale
        
        val badgePaint = Paint().apply {
            color = size.badgeColor
            isAntiAlias = true
        }
        canvas.drawCircle(badgeX, badgeY, badgeRadius, badgePaint)
        
        val badgeTextPaint = Paint().apply {
            color = AndroidColor.WHITE
            textSize = (20f * size.iconScale).coerceAtMost(24f)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(quantity.toString(), badgeX, badgeY + (7f * size.iconScale).toFloat(), badgeTextPaint)
    }
    
    // BOSS: Draw crown/star decoration around the marker
    if (size == com.example.christmastrees.data.MarkerSize.BOSS) {
        val starPaint = Paint().apply {
            color = AndroidColor.parseColor("#FFD700")
            isAntiAlias = true
        }
        // Draw small stars around the border
        val starPositions = listOf(
            Pair(cx, 8f * size.iconScale),
            Pair(bitmapSize - 8f * size.iconScale, cy),
            Pair(cx, bitmapSize - 8f * size.iconScale),
            Pair(8f * size.iconScale, cy)
        )
        for ((sx, sy) in starPositions) {
            canvas.drawCircle(sx, sy, 3f * size.iconScale, starPaint)
        }
    }
    
    return bitmap
}

private fun computeSnowflakeCount(level: Int): Int {
    return maxOf(5, minOf(120, 5 + (level * 115) / 10))
}

private fun drawRealisticTree(canvas: Canvas, size: Int) {
    val cx = size / 2f
    val cy = size / 2f
    
    // Background circle - light blue like snowman
    val bgPaint = Paint().apply {
        color = AndroidColor.parseColor("#E3F2FD")
        isAntiAlias = true
    }
    canvas.drawCircle(cx, cy, size / 2f, bgPaint)
    
    // Trunk - brown with texture lines
    val trunkPaint = Paint().apply {
        color = AndroidColor.parseColor("#5D4037")
        isAntiAlias = true
    }
    val trunkLinePaint = Paint().apply {
        color = AndroidColor.parseColor("#4E342E")
        strokeWidth = 1f
        isAntiAlias = true
    }
    canvas.drawRect(cx - 6f, cy + 16f, cx + 6f, cy + 30f, trunkPaint)
    // Texture lines on trunk
    canvas.drawLine(cx - 3f, cy + 18f, cx - 3f, cy + 28f, trunkLinePaint)
    canvas.drawLine(cx + 2f, cy + 18f, cx + 2f, cy + 28f, trunkLinePaint)
    
    // Tree crown - 3 tiers (rich green)
    val tierPaint = Paint().apply {
        color = AndroidColor.parseColor("#2E7D32")
        isAntiAlias = true
    }
    val highlightPaint = Paint().apply {
        color = AndroidColor.parseColor("#4CAF50")
        isAntiAlias = true
    }
    val shadowPaint = Paint().apply {
        color = AndroidColor.parseColor("#1B5E20")
        isAntiAlias = true
    }
    // Bottom tier
    canvas.drawPath(createTriangle(cx, cy + 6f, 30f, 22f), tierPaint)
    canvas.drawPath(createTriangle(cx + 3f, cy + 8f, 24f, 18f), shadowPaint)
    // Middle tier
    canvas.drawPath(createTriangle(cx, cy - 8f, 24f, 20f), tierPaint)
    canvas.drawPath(createTriangle(cx + 2f, cy - 6f, 19f, 16f), shadowPaint)
    // Top tier
    canvas.drawPath(createTriangle(cx, cy - 22f, 18f, 18f), tierPaint)
    canvas.drawPath(createTriangle(cx + 2f, cy - 20f, 14f, 14f), shadowPaint)
    
    // Branch highlights (lighter green edges)
    val edgeHighlightPaint = Paint().apply {
        color = AndroidColor.parseColor("#66BB6A")
        strokeWidth = 1.5f
        isAntiAlias = true
    }
    // Bottom tier highlights
    canvas.drawLine(cx - 15f, cy + 18f, cx - 3f, cy + 6f, edgeHighlightPaint)
    canvas.drawLine(cx + 15f, cy + 18f, cx + 3f, cy + 6f, edgeHighlightPaint)
    // Middle tier highlights
    canvas.drawLine(cx - 12f, cy + 4f, cx - 2f, cy - 8f, edgeHighlightPaint)
    canvas.drawLine(cx + 12f, cy + 4f, cx + 2f, cy - 8f, edgeHighlightPaint)
    
    // Gold star on top
    val starPaint = Paint().apply {
        color = AndroidColor.parseColor("#FFD700")
        isAntiAlias = true
    }
    val starGlowPaint = Paint().apply {
        color = AndroidColor.parseColor("#FFECB3")
        isAntiAlias = true
    }
    canvas.drawPath(createStar(cx, cy - 30f, 4f, 8f), starPaint)
    canvas.drawPath(createStar(cx, cy - 30f, 2f, 5f), starGlowPaint)
    
    // Realistic ornaments (colorful baubles with highlights)
    val ornamentColors = listOf(
        AndroidColor.parseColor("#D32F2F"), // Red
        AndroidColor.parseColor("#FFD700"), // Gold
        AndroidColor.parseColor("#1976D2"), // Blue
        AndroidColor.parseColor("#C2185B"), // Pink
        AndroidColor.parseColor("#7B1FA2"), // Purple
        AndroidColor.parseColor("#D32F2F")  // Red
    )
    val ornamentPositions = listOf(
        Pair(cx - 12f, cy + 12f), Pair(cx + 10f, cy + 16f),
        Pair(cx - 8f, cy - 2f), Pair(cx + 12f, cy - 6f),
        Pair(cx - 6f, cy - 18f), Pair(cx + 7f, cy - 24f)
    )
    
    for (i in ornamentPositions.indices) {
        val (ox, oy) = ornamentPositions[i]
        val ornamentColor = ornamentColors[i]
        
        // Main ornament sphere
        val ornamentPaint = Paint().apply {
            color = ornamentColor
            isAntiAlias = true
        }
        canvas.drawCircle(ox, oy, 3.5f, ornamentPaint)
        
        // Highlight (shine effect)
        val highlightPaint2 = Paint().apply {
            color = AndroidColor.parseColor("#FFFFFF")
            isAntiAlias = true
            alpha = 150
        }
        canvas.drawCircle(ox - 1f, oy - 1f, 1.5f, highlightPaint2)
        
        // Small cap on top of ornament
        val capPaint = Paint().apply {
            color = AndroidColor.parseColor("#B0BEC5")
            isAntiAlias = true
        }
        canvas.drawRect(ox - 2f, oy - 4.5f, ox + 2f, oy - 3f, capPaint)
    }
    
    // Garland (colorful lights wrapped around tree)
    val garlandColors = listOf(
        AndroidColor.parseColor("#FF5252"), // Red
        AndroidColor.parseColor("#FFEB3B"), // Yellow
        AndroidColor.parseColor("#448AFF"), // Blue
        AndroidColor.parseColor("#69F0AE"), // Green
        AndroidColor.parseColor("#FF5252"), // Red
        AndroidColor.parseColor("#FFEB3B"), // Yellow
        AndroidColor.parseColor("#448AFF"), // Blue
        AndroidColor.parseColor("#69F0AE")  // Green
    )
    val garlandPositions = listOf(
        Pair(cx - 18f, cy + 14f), Pair(cx + 18f, cy + 14f),
        Pair(cx - 14f, cy + 4f), Pair(cx + 14f, cy + 4f),
        Pair(cx - 10f, cy - 10f), Pair(cx + 10f, cy - 10f),
        Pair(cx - 7f, cy - 20f), Pair(cx + 7f, cy - 20f)
    )
    
    for (i in garlandPositions.indices) {
        val (gx, gy) = garlandPositions[i]
        val garlandColor = garlandColors[i]
        
        // Light bulb
        val bulbPaint = Paint().apply {
            color = garlandColor
            isAntiAlias = true
        }
        canvas.drawCircle(gx, gy, 2f, bulbPaint)
        
        // Glow effect
        val glowPaint = Paint().apply {
            color = garlandColor
            isAntiAlias = true
            alpha = 60
        }
        canvas.drawCircle(gx, gy, 4f, glowPaint)
    }
    
    // Snow particles on branches
    val snowPaint = Paint().apply {
        color = AndroidColor.parseColor("#FFFFFF")
        isAntiAlias = true
        alpha = 180
    }
    val snowPositions = listOf(
        Pair(cx - 10f, cy + 10f), Pair(cx + 14f, cy + 12f),
        Pair(cx - 6f, cy - 4f), Pair(cx + 10f, cy - 10f),
        Pair(cx - 4f, cy - 18f), Pair(cx + 5f, cy - 22f),
        Pair(cx - 16f, cy + 16f), Pair(cx + 18f, cy + 8f)
    )
    for ((sx, sy) in snowPositions) {
        canvas.drawCircle(sx, sy, 1.2f, snowPaint)
    }
}

private fun createTriangle(cx: Float, topY: Float, bottomWidth: Float, height: Float): android.graphics.Path {
    val path = android.graphics.Path()
    path.moveTo(cx, topY)
    path.lineTo(cx - bottomWidth / 2f, topY + height)
    path.lineTo(cx + bottomWidth / 2f, topY + height)
    path.close()
    return path
}

private fun createStar(cx: Float, cy: Float, innerRadius: Float, outerRadius: Float): android.graphics.Path {
    val path = android.graphics.Path()
    val points = 5
    for (i in 0 until points * 2) {
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val angle = (Math.PI * i / points) - Math.PI / 2
        val x = cx + radius * kotlin.math.cos(angle).toFloat()
        val y = cy + radius * kotlin.math.sin(angle).toFloat()
        if (i == 0) path.moveTo(x, y)
        else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun drawRealisticSnowman(canvas: Canvas, size: Int) {
    val cx = size / 2f
    val cy = size / 2f
    
    // Background circle - light blue
    val bgPaint = Paint().apply {
        color = AndroidColor.parseColor("#E3F2FD")
        isAntiAlias = true
    }
    canvas.drawCircle(cx, cy, size / 2f, bgPaint)
    
    // Body - 3 spheres
    val bodyPaint = Paint().apply {
        color = AndroidColor.parseColor("#FAFAFA")
        isAntiAlias = true
    }
    val shadowPaint = Paint().apply {
        color = AndroidColor.parseColor("#E0E0E0")
        isAntiAlias = true
    }
    canvas.drawCircle(cx, cy + 20f, 20f, bodyPaint)
    canvas.drawCircle(cx + 3f, cy + 22f, 16f, shadowPaint)
    canvas.drawCircle(cx, cy, 15f, bodyPaint)
    canvas.drawCircle(cx + 3f, cy + 2f, 12f, shadowPaint)
    canvas.drawCircle(cx, cy - 22f, 13f, bodyPaint)
    canvas.drawCircle(cx + 2f, cy - 20f, 9f, shadowPaint)
    
    // Top hat
    val hatPaint = Paint().apply {
        color = AndroidColor.parseColor("#1C1C1C")
        isAntiAlias = true
    }
    val hatBandPaint = Paint().apply {
        color = AndroidColor.parseColor("#D32F2F")
        isAntiAlias = true
    }
    canvas.drawRoundRect(android.graphics.RectF(cx - 16f, cy - 32f, cx + 16f, cy - 28f), 3f, 3f, hatPaint)
    canvas.drawRoundRect(android.graphics.RectF(cx - 11f, cy - 46f, cx + 11f, cy - 28f), 3f, 3f, hatPaint)
    canvas.drawRoundRect(android.graphics.RectF(cx - 11f, cy - 34f, cx + 11f, cy - 28f), 2f, 2f, hatBandPaint)
    
    // Scarf
    val scarfPaint = Paint().apply {
        color = AndroidColor.parseColor("#D32F2F")
        isAntiAlias = true
    }
    val scarfStripePaint = Paint().apply {
        color = AndroidColor.parseColor("#FFC107")
        isAntiAlias = true
    }
    canvas.drawRoundRect(android.graphics.RectF(cx - 14f, cy - 12f, cx + 14f, cy - 4f), 3f, 3f, scarfPaint)
    canvas.drawRoundRect(android.graphics.RectF(cx + 5f, cy - 4f, cx + 14f, cy + 12f), 2f, 2f, scarfPaint)
    canvas.drawRect(cx + 7f, cy + 0f, cx + 12f, cy + 3f, scarfStripePaint)
    
    // Eyes
    val coalPaint = Paint().apply {
        color = AndroidColor.parseColor("#212121")
        isAntiAlias = true
    }
    canvas.drawCircle(cx - 5f, cy - 24f, 2.5f, coalPaint)
    canvas.drawCircle(cx + 5f, cy - 24f, 2.5f, coalPaint)
    
    // Carrot nose
    val nosePaint = Paint().apply {
        color = AndroidColor.parseColor("#FF6D00")
        isAntiAlias = true
    }
    canvas.drawPath(createTriangle(cx, cy - 18f, 2.5f, 10f), nosePaint)
    
    // Buttons
    canvas.drawCircle(cx, cy - 5f, 2f, coalPaint)
    canvas.drawCircle(cx, cy + 6f, 2f, coalPaint)
    canvas.drawCircle(cx, cy + 16f, 2f, coalPaint)
    
    // Arms
    val armPaint = Paint().apply {
        color = AndroidColor.parseColor("#5D4037")
        isAntiAlias = true
        strokeWidth = 3f
    }
    canvas.drawLine(cx - 15f, cy, cx - 26f, cy - 10f, armPaint)
    canvas.drawLine(cx + 15f, cy, cx + 26f, cy - 9f, armPaint)
}

private fun drawRealisticOrnament(canvas: Canvas, size: Int) {
    val cx = size / 2f
    val cy = size / 2f
    
    // Background circle - light blue like snowman
    val bgPaint = Paint().apply {
        color = AndroidColor.parseColor("#E3F2FD")
        isAntiAlias = true
    }
    canvas.drawCircle(cx, cy, size / 2f, bgPaint)
    
    // Main red ball
    val ballPaint = Paint().apply {
        color = AndroidColor.parseColor("#C62828")
        isAntiAlias = true
    }
    canvas.drawCircle(cx, cy + 2f, 26f, ballPaint)
    
    // Ball highlight
    val ballHighlight = Paint().apply {
        color = AndroidColor.parseColor("#EF5350")
        isAntiAlias = true
    }
    canvas.drawCircle(cx - 7f, cy - 10f, 12f, ballHighlight)
    
    // Specular highlight
    val specularPaint = Paint().apply {
        color = AndroidColor.parseColor("#FFFFFF")
        isAntiAlias = true
        alpha = 180
    }
    canvas.drawCircle(cx - 9f, cy - 12f, 5f, specularPaint)
    
    // Gold cap
    val goldPaint = Paint().apply {
        color = AndroidColor.parseColor("#FFD700")
        isAntiAlias = true
    }
    canvas.drawRoundRect(android.graphics.RectF(cx - 8f, cy - 26f, cx + 8f, cy - 18f), 2f, 2f, goldPaint)
    
    // Hook
    val hookPaint = Paint().apply {
        color = AndroidColor.parseColor("#FFD700")
        strokeWidth = 3f
        isAntiAlias = true
        style = Paint.Style.STROKE
    }
    canvas.drawArc(android.graphics.RectF(cx - 6f, cy - 36f, cx + 6f, cy - 18f), 0f, 180f, false, hookPaint)
    
    // Small blue ornament (left)
    val blueOrnamentPaint = Paint().apply {
        color = AndroidColor.parseColor("#1565C0")
        isAntiAlias = true
    }
    canvas.drawCircle(cx - 24f, cy + 12f, 10f, blueOrnamentPaint)
    val blueHighlight = Paint().apply {
        color = AndroidColor.parseColor("#64B5F6")
        isAntiAlias = true
        alpha = 150
    }
    canvas.drawCircle(cx - 26f, cy + 9f, 4f, blueHighlight)
    
    // Small gold ornament (right)
    val goldOrnamentPaint = Paint().apply {
        color = AndroidColor.parseColor("#FFB300")
        isAntiAlias = true
    }
    canvas.drawCircle(cx + 24f, cy + 10f, 9f, goldOrnamentPaint)
    val goldHighlight = Paint().apply {
        color = AndroidColor.parseColor("#FFE082")
        isAntiAlias = true
        alpha = 150
    }
    canvas.drawCircle(cx + 22f, cy + 8f, 3f, goldHighlight)
    
    // Sparkles
    val sparklePaint = Paint().apply {
        color = AndroidColor.parseColor("#FFFFFF")
        isAntiAlias = true
        alpha = 200
    }
    val sparklePositions = listOf(
        Pair(cx - 18f, cy - 16f), Pair(cx + 20f, cy - 18f),
        Pair(cx - 24f, cy + 2f), Pair(cx + 24f, cy + 2f)
    )
    for ((sx, sy) in sparklePositions) {
        canvas.drawCircle(sx, sy, 2f, sparklePaint)
    }
}
