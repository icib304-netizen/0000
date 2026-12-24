package com.example.ui.order

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.GeoPoint
import com.example.data.GeocodingService
import com.example.data.PlaceSearchResult
import com.example.data.WasaliFormatters
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliGradEnd
import com.example.ui.theme.WasaliGradMid
import com.example.ui.theme.WasaliGradStart
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliInputBorder
import com.example.ui.theme.WasaliLine
import com.example.ui.theme.WasaliLocBtnBg
import com.example.ui.theme.WasaliLocBtnBorder
import com.example.ui.theme.WasaliLocBtnInk
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliOverlayDim
import com.example.ui.theme.WasaliPeach
import com.example.ui.theme.WasaliPlaceholder
import com.example.ui.theme.WasaliWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan

private const val MIN_ZOOM = 11
private const val MAX_ZOOM = 18
private const val TILE_DP = 256f

/**
 * Pure native interactive OpenStreetMap picker dialog matching `.mapwrap` / `.mapbox`
 * in wasali-order HTML. Uses drag-to-pan, tap-to-pin, zoom controls, live search,
 * and reverse geocoding without WebView or heavy map SDK dependencies.
 */
@Composable
fun OrderMapPickerDialog(
    geocodingService: GeocodingService,
    initialCenter: GeoPoint,
    initialAddress: String,
    gpsAccuracyMeters: Float?,
    onRequestMyLocation: () -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (point: GeoPoint, address: String) -> Unit,
) {
    var centerLat by remember { mutableDoubleStateOf(initialCenter.lat) }
    var centerLng by remember { mutableDoubleStateOf(initialCenter.lng) }
    var zoom by remember { mutableIntStateOf(16) }
    var activeAccuracy by remember { mutableStateOf(gpsAccuracyMeters) }

    var resolvedAddress by remember { mutableStateOf(initialAddress) }
    var isResolving by remember { mutableStateOf(false) }
    var pinRevision by remember { mutableIntStateOf(0) }

    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<PlaceSearchResult>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var showResultsDropdown by remember { mutableStateOf(false) }

    var showWeakAccConfirm by remember { mutableStateOf(false) }

    val loadedTiles = remember { mutableStateMapOf<String, ImageBitmap>() }
    var mapSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val tilePx = remember(density) { (TILE_DP * density.density).coerceAtLeast(256f) }
    val coroutineScope = rememberCoroutineScope()

    // React when parent updates GPS fix while dialog is open
    LaunchedEffect(initialCenter.lat, initialCenter.lng, gpsAccuracyMeters) {
        if (gpsAccuracyMeters != null) {
            centerLat = initialCenter.lat
            centerLng = initialCenter.lng
            activeAccuracy = gpsAccuracyMeters
            if (zoom < 16) zoom = 16
            pinRevision++
        }
    }

    // Debounced reverse geocode whenever pin moves
    LaunchedEffect(pinRevision) {
        if (pinRevision == 0 && resolvedAddress.isNotBlank()) return@LaunchedEffect
        isResolving = true
        delay(350L)
        val addr = geocodingService.reverseGeocode(centerLat, centerLng)
        if (!addr.isNullOrBlank()) {
            resolvedAddress = addr
        }
        isResolving = false
    }

    // Debounced search autocomplete (Photon -> Nominatim fallback)
    LaunchedEffect(searchQuery) {
        val q = searchQuery.trim()
        if (q.length < 2) {
            searchResults = emptyList()
            isSearching = false
            showResultsDropdown = false
            return@LaunchedEffect
        }
        showResultsDropdown = true
        isSearching = true
        delay(380L)
        searchResults = geocodingService.searchPlaces(q)
        isSearching = false
    }

    // Preload visible OSM tiles around center
    val centerWorldX = lngToWorldX(centerLng, zoom, tilePx)
    val centerWorldY = latToWorldY(centerLat, zoom, tilePx)
    val maxTileIndex = (1 shl zoom) - 1

    LaunchedEffect(zoom, floor(centerWorldX / tilePx).toInt(), floor(centerWorldY / tilePx).toInt(), mapSize) {
        if (mapSize.width <= 0 || mapSize.height <= 0) return@LaunchedEffect
        val minTx = floor((centerWorldX - mapSize.width / 2f) / tilePx).toInt()
        val maxTx = floor((centerWorldX + mapSize.width / 2f) / tilePx).toInt()
        val minTy = floor((centerWorldY - mapSize.height / 2f) / tilePx).toInt().coerceAtLeast(0)
        val maxTy = floor((centerWorldY + mapSize.height / 2f) / tilePx).toInt().coerceAtMost(maxTileIndex)

        for (ty in minTy..maxTy) {
            for (txRaw in minTx..maxTx) {
                val tx = ((txRaw % (maxTileIndex + 1)) + (maxTileIndex + 1)) % (maxTileIndex + 1)
                val key = "$zoom/$tx/$ty"
                if (loadedTiles.containsKey(key)) continue
                val cached = geocodingService.getCachedTile(zoom, tx, ty)
                if (cached != null) {
                    loadedTiles[key] = cached
                } else {
                    coroutineScope.launch {
                        val bmp = geocodingService.loadTile(zoom, tx, ty)
                        if (bmp != null) {
                            loadedTiles[key] = bmp
                        }
                    }
                }
            }
        }
    }

    val addrPlaceholder = stringResource(id = R.string.map_addr_placeholder)
    val loadingAddrText = stringResource(id = R.string.map_addr_loading)

    if (showWeakAccConfirm && activeAccuracy != null) {
        val accText = WasaliFormatters.toArabicDigits(activeAccuracy!!.roundToInt().toString())
        AlertDialog(
            onDismissRequest = { showWeakAccConfirm = false },
            containerColor = WasaliWhite,
            title = null,
            text = {
                Text(
                    text = stringResource(id = R.string.map_weak_acc_confirm, accText),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWeakAccConfirm = false
                        onConfirm(
                            GeoPoint(centerLat, centerLng, activeAccuracy),
                            resolvedAddress.ifBlank { addrPlaceholder },
                        )
                    },
                    modifier = Modifier.testTag("map_confirm_weak_yes"),
                ) {
                    Text(
                        text = stringResource(id = R.string.map_confirm_yes),
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        color = WasaliOrange,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showWeakAccConfirm = false },
                    modifier = Modifier.testTag("map_confirm_weak_fix"),
                ) {
                    Text(
                        text = stringResource(id = R.string.map_confirm_fix),
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = WasaliGrey,
                    )
                }
            },
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WasaliOverlayDim)
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(24.dp, RoundedCornerShape(18.dp), ambientColor = Color(0x59140F28)),
                shape = RoundedCornerShape(18.dp),
                color = WasaliWhite,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                ) {
                    // Title
                    Text(
                        text = stringResource(id = R.string.map_title),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Search row + My Location button
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .background(WasaliWhite, RoundedCornerShape(12.dp))
                                        .border(1.5.dp, WasaliInputBorder, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_search),
                                        contentDescription = null,
                                        tint = WasaliGrey,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(modifier = Modifier.weight(1f)) {
                                        if (searchQuery.isEmpty()) {
                                            Text(
                                                text = stringResource(id = R.string.map_search_hint),
                                                style = TextStyle(
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 12.5.sp,
                                                    color = WasaliPlaceholder,
                                                    platformStyle = NoPaddingPlatformTextStyle,
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        BasicTextField(
                                            value = searchQuery,
                                            onValueChange = { searchQuery = it },
                                            singleLine = true,
                                            textStyle = TextStyle(
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp,
                                                color = WasaliNavy,
                                                platformStyle = NoPaddingPlatformTextStyle,
                                            ),
                                            cursorBrush = SolidColor(WasaliOrange),
                                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                            keyboardActions = KeyboardActions(
                                                onSearch = {
                                                    if (searchResults.isNotEmpty()) {
                                                        val first = searchResults.first()
                                                        centerLat = first.lat
                                                        centerLng = first.lng
                                                        resolvedAddress = listOf(first.title, first.subtitle)
                                                            .filter { it.isNotBlank() }
                                                            .joinToString("، ")
                                                        activeAccuracy = null
                                                        showResultsDropdown = false
                                                        zoom = 16
                                                    }
                                                },
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("map_search_input"),
                                        )
                                    }
                                }

                                Surface(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            showResultsDropdown = false
                                            onRequestMyLocation()
                                        }
                                        .testTag("map_me_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = WasaliLocBtnBg,
                                    border = BorderStroke(1.5.dp, WasaliLocBtnBorder),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_crosshair),
                                            contentDescription = null,
                                            tint = WasaliLocBtnInk,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(id = R.string.map_btn_me),
                                            style = TextStyle(
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.sp,
                                                color = WasaliLocBtnInk,
                                                platformStyle = NoPaddingPlatformTextStyle,
                                            ),
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }

                            // Hint
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(id = R.string.map_hint),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    lineHeight = 17.sp,
                                    color = WasaliGrey,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Interactive OSM Tile Map (explicitly LTR for accurate East/West drag)
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(290.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFFF3EDE9))
                                        .border(1.dp, WasaliLine, RoundedCornerShape(14.dp))
                                        .onSizeChanged { mapSize = it }
                                        .pointerInput(zoom, tilePx) {
                                            detectTapGestures { tapOffset ->
                                                val dx = tapOffset.x - size.width / 2f
                                                val dy = tapOffset.y - size.height / 2f
                                                val wx = lngToWorldX(centerLng, zoom, tilePx) + dx
                                                val wy = latToWorldY(centerLat, zoom, tilePx) + dy
                                                centerLat = worldYToLat(wy, zoom, tilePx).coerceIn(-85.0, 85.0)
                                                centerLng = worldXToLng(wx, zoom, tilePx)
                                                activeAccuracy = null
                                                showResultsDropdown = false
                                                pinRevision++
                                            }
                                        }
                                        .pointerInput(zoom, tilePx) {
                                            detectDragGestures(
                                                onDragStart = { showResultsDropdown = false },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    val wx = lngToWorldX(centerLng, zoom, tilePx) - dragAmount.x
                                                    val wy = latToWorldY(centerLat, zoom, tilePx) - dragAmount.y
                                                    centerLat = worldYToLat(wy, zoom, tilePx).coerceIn(-85.0, 85.0)
                                                    centerLng = worldXToLng(wx, zoom, tilePx)
                                                    activeAccuracy = null
                                                },
                                                onDragEnd = { pinRevision++ },
                                            )
                                        }
                                        .testTag("map_canvas"),
                                ) {
                                    val accVal = activeAccuracy
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val w = size.width
                                        val h = size.height
                                        val cwx = lngToWorldX(centerLng, zoom, tilePx)
                                        val cwy = latToWorldY(centerLat, zoom, tilePx)
                                        val worldTileCount = 1 shl zoom

                                        val minTx = floor((cwx - w / 2f) / tilePx).toInt()
                                        val maxTx = floor((cwx + w / 2f) / tilePx).toInt()
                                        val minTy = floor((cwy - h / 2f) / tilePx).toInt().coerceAtLeast(0)
                                        val maxTy = floor((cwy + h / 2f) / tilePx).toInt().coerceAtMost(worldTileCount - 1)

                                        val gridColor = Color(0xFFE7DDD6)
                                        for (ty in minTy..maxTy) {
                                            for (txRaw in minTx..maxTx) {
                                                val tx = ((txRaw % worldTileCount) + worldTileCount) % worldTileCount
                                                val drawX = (txRaw * tilePx - cwx + w / 2f).roundToInt()
                                                val drawY = (ty * tilePx - cwy + h / 2f).roundToInt()
                                                val tileSz = tilePx.roundToInt() + 1
                                                val img = loadedTiles["$zoom/$tx/$ty"]
                                                if (img != null) {
                                                    drawImage(
                                                        image = img,
                                                        dstOffset = IntOffset(drawX, drawY),
                                                        dstSize = IntSize(tileSz, tileSz),
                                                    )
                                                } else {
                                                    drawRect(
                                                        color = gridColor,
                                                        topLeft = Offset(drawX.toFloat(), drawY.toFloat()),
                                                        size = androidx.compose.ui.geometry.Size(tilePx, tilePx),
                                                        style = Stroke(width = 1f),
                                                    )
                                                }
                                            }
                                        }

                                        // Accuracy halo circle if GPS fix present
                                        if (accVal != null && accVal > 0f) {
                                            val metersPerPx =
                                                (156543.03392 * cos(centerLat * PI / 180.0)) /
                                                    (2.0.pow(zoom) * (tilePx / 256.0))
                                            val radiusPx = (accVal / metersPerPx).toFloat().coerceIn(18f, w * 0.45f)
                                            val center = Offset(w / 2f, h / 2f)
                                            drawCircle(
                                                color = Color(0x28FC6C3C),
                                                radius = radiusPx,
                                                center = center,
                                            )
                                            drawCircle(
                                                color = Color(0x99FC6C3C),
                                                radius = radiusPx,
                                                center = center,
                                                style = Stroke(width = 2f),
                                            )
                                        }
                                    }

                                    // Fixed center pin marker
                                    Box(
                                        modifier = Modifier.align(Alignment.Center),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp, 5.dp)
                                                .offset(y = 3.dp)
                                                .background(Color(0x4012113A), CircleShape),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .offset(y = (-16).dp)
                                                .size(36.dp)
                                                .shadow(6.dp, CircleShape, ambientColor = Color(0x55FB6410))
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd),
                                                    ),
                                                    CircleShape,
                                                )
                                                .border(2.5.dp, WasaliWhite, CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_pin_outline),
                                                contentDescription = stringResource(id = R.string.cd_map_pin),
                                                tint = WasaliWhite,
                                                modifier = Modifier.size(19.dp),
                                            )
                                        }
                                    }

                                    // Zoom controls (+ / -)
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        ZoomCircleButton(
                                            symbol = "+",
                                            contentDescription = stringResource(id = R.string.cd_map_zoom_in),
                                            testTag = "map_zoom_in",
                                            onClick = { if (zoom < MAX_ZOOM) zoom++ },
                                        )
                                        ZoomCircleButton(
                                            symbol = "−",
                                            contentDescription = stringResource(id = R.string.cd_map_zoom_out),
                                            testTag = "map_zoom_out",
                                            onClick = { if (zoom > MIN_ZOOM) zoom-- },
                                        )
                                    }
                                }
                            }
                        }

                        // Floating search results dropdown
                        if (showResultsDropdown) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 48.dp)
                                    .shadow(12.dp, RoundedCornerShape(12.dp), ambientColor = Color(0x28140F28)),
                                shape = RoundedCornerShape(12.dp),
                                color = WasaliWhite,
                                border = BorderStroke(1.dp, WasaliInputBorder),
                            ) {
                                when {
                                    isSearching -> {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                color = WasaliOrange,
                                                strokeWidth = 2.dp,
                                            )
                                            Text(
                                                text = stringResource(id = R.string.map_search_loading),
                                                style = TextStyle(
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = WasaliGrey,
                                                    platformStyle = NoPaddingPlatformTextStyle,
                                                ),
                                            )
                                        }
                                    }

                                    searchResults.isEmpty() -> {
                                        Text(
                                            text = stringResource(id = R.string.map_search_empty),
                                            style = TextStyle(
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = WasaliGrey,
                                                platformStyle = NoPaddingPlatformTextStyle,
                                            ),
                                            modifier = Modifier.padding(12.dp),
                                        )
                                    }

                                    else -> {
                                        LazyColumn(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(max = 210.dp),
                                        ) {
                                            items(searchResults) { item ->
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            centerLat = item.lat
                                                            centerLng = item.lng
                                                            resolvedAddress = listOf(item.title, item.subtitle)
                                                                .filter { it.isNotBlank() }
                                                                .joinToString("، ")
                                                            activeAccuracy = null
                                                            showResultsDropdown = false
                                                            zoom = 16
                                                        }
                                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                                ) {
                                                    Text(
                                                        text = item.title,
                                                        style = TextStyle(
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 12.5.sp,
                                                            color = WasaliNavy,
                                                            platformStyle = NoPaddingPlatformTextStyle,
                                                        ),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    if (item.subtitle.isNotBlank()) {
                                                        Spacer(modifier = Modifier.height(2.dp))
                                                        Text(
                                                            text = item.subtitle,
                                                            style = TextStyle(
                                                                fontFamily = CairoFontFamily,
                                                                fontWeight = FontWeight.SemiBold,
                                                                fontSize = 11.sp,
                                                                color = WasaliGrey,
                                                                platformStyle = NoPaddingPlatformTextStyle,
                                                            ),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                }
                                                HorizontalDivider(thickness = 1.dp, color = WasaliPeach)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Live address text
                    Text(
                        text = when {
                            isResolving -> loadingAddrText
                            resolvedAddress.isNotBlank() -> resolvedAddress
                            else -> addrPlaceholder
                        },
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            lineHeight = 20.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (activeAccuracy != null && activeAccuracy!! > 0f) {
                        val accStr = WasaliFormatters.toArabicDigits(activeAccuracy!!.roundToInt().toString())
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(id = R.string.map_acc_text, accStr),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = if (activeAccuracy!! > 100f) WasaliLocBtnInk else WasaliGrey,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Actions: Confirm + Cancel
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd),
                                    ),
                                )
                                .clickable {
                                    if (activeAccuracy != null && activeAccuracy!! > 100f) {
                                        showWeakAccConfirm = true
                                    } else {
                                        onConfirm(
                                            GeoPoint(centerLat, centerLng, activeAccuracy),
                                            resolvedAddress.ifBlank { addrPlaceholder },
                                        )
                                    }
                                }
                                .testTag("map_ok_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(id = R.string.map_btn_ok),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = WasaliWhite,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onDismiss)
                                .testTag("map_cancel_button"),
                            shape = RoundedCornerShape(12.dp),
                            color = WasaliWhite,
                            border = BorderStroke(1.5.dp, WasaliInputBorder),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(id = R.string.map_btn_cancel),
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = WasaliNavy,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoomCircleButton(
    symbol: String,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(38.dp)
            .shadow(4.dp, CircleShape, ambientColor = Color(0x2812113A))
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = CircleShape,
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliInputBorder),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = symbol,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
    }
}

private fun lngToWorldX(lng: Double, zoom: Int, tilePx: Float): Float {
    val n = (1 shl zoom).toDouble()
    return (((lng + 180.0) / 360.0) * n * tilePx).toFloat()
}

private fun latToWorldY(lat: Double, zoom: Int, tilePx: Float): Float {
    val safeLat = lat.coerceIn(-85.0511, 85.0511)
    val rad = safeLat * PI / 180.0
    val n = (1 shl zoom).toDouble()
    val y = (1.0 - ln(tan(rad) + 1.0 / cos(rad)) / PI) / 2.0 * n * tilePx
    return y.toFloat()
}

private fun worldXToLng(worldX: Float, zoom: Int, tilePx: Float): Double {
    val n = (1 shl zoom).toDouble()
    return (worldX / (n * tilePx)) * 360.0 - 180.0
}

private fun worldYToLat(worldY: Float, zoom: Int, tilePx: Float): Double {
    val n = (1 shl zoom).toDouble()
    val y = PI - 2.0 * PI * (worldY / (n * tilePx))
    return (180.0 / PI) * atan(sinh(y))
}
