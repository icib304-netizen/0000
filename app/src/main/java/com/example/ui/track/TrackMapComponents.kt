package com.example.ui.track

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GeoPoint
import com.example.data.GeocodingService
import com.example.data.OrderStatus
import com.example.data.WasaliConfig
import com.example.data.WasaliFormatters
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliGradEnd
import com.example.ui.theme.WasaliGradMid
import com.example.ui.theme.WasaliGradStart
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliGrey2
import com.example.ui.theme.WasaliLiveBorder
import com.example.ui.theme.WasaliMapBorder
import com.example.ui.theme.WasaliMapCanvasBg
import com.example.ui.theme.WasaliMapEmptyBg
import com.example.ui.theme.WasaliMapFootBorder
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliOrangeDeep
import com.example.ui.theme.WasaliPillGreenDot
import com.example.ui.theme.WasaliPillGreenInkLive
import com.example.ui.theme.WasaliPillRedInk
import com.example.ui.theme.WasaliRailDoneBg
import com.example.ui.theme.WasaliRailDoneBorder
import com.example.ui.theme.WasaliRailLine
import com.example.ui.theme.WasaliRailTodoBg
import com.example.ui.theme.WasaliRailTodoInk
import com.example.ui.theme.WasaliRejectBg
import com.example.ui.theme.WasaliRejectBorder
import com.example.ui.theme.WasaliRejectDarkInk
import com.example.ui.theme.WasaliTrackShadow
import com.example.ui.theme.WasaliWarnBg
import com.example.ui.theme.WasaliWarnBorder
import com.example.ui.theme.WasaliWarnInk
import com.example.ui.theme.WasaliWhite
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan

private const val TRACK_MIN_ZOOM = 11
private const val TRACK_MAX_ZOOM = 18
private const val TRACK_TILE_DP = 256f

private enum class RailStepState { DONE, NOW, TODO }

private data class RailStepUi(
    val label: String,
    val time: String,
    val iconRes: Int,
    val state: RailStepState,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrackMapAndRailCard(
    loaded: TrackContentState.Loaded,
    isWide: Boolean,
    geocodingService: GeocodingService,
    onRequestLocateMe: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val order = loaded.order
    val pickup = loaded.pickupPoint
    val dropoff = loaded.dropoffPoint
    val courier = loaded.courierLocation
    val userLoc = loaded.userLocation
    val hasPickup = pickup != null
    val hasDropoff = dropoff != null
    val hasAnyOrderPin = hasPickup || hasDropoff

    val shape = RoundedCornerShape(if (isWide) 24.dp else 22.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = Color(0x14140F28),
                spotColor = Color(0x14140F28),
            ),
        shape = shape,
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliMapBorder),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (!hasAnyOrderPin) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(WasaliMapEmptyBg)
                        .padding(horizontal = 18.dp, vertical = 30.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(id = R.string.track_no_pin),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = WasaliGrey,
                            textAlign = TextAlign.Center,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            } else {
                TrackInteractiveOsmMap(
                    orderUuid = order.uuid,
                    pickup = pickup,
                    dropoff = dropoff,
                    courier = courier,
                    userLoc = userLoc,
                    isWide = isWide,
                    geocodingService = geocodingService,
                    onRequestLocateMe = onRequestLocateMe,
                    onOpenPickupInMaps = {
                        if (pickup != null) {
                            onOpenUrl("https://www.google.com/maps?q=${pickup.lat},${pickup.lng}")
                        }
                    },
                )
            }

            // .mapfoot
            val etaText = when {
                loaded.drivingLeg != null ->
                    TrackFormatters.buildEtaSentence(
                        leg = loaded.drivingLeg,
                        isDropStage = loaded.isDropStage,
                        stale = loaded.isStaleCourierLocation,
                    )
                courier != null && !hasDropoff -> stringResource(id = R.string.track_eta_no_drop)
                courier != null -> stringResource(id = R.string.track_eta_calculating)
                else -> stringResource(id = R.string.track_eta_waiting)
            }

            val routeStart = if (courier != null) GeoPoint(courier.lat, courier.lng) else pickup
            val routeUrl = if (routeStart != null && dropoff != null) {
                "https://www.google.com/maps/dir/${routeStart.lat},${routeStart.lng}/${dropoff.lat},${dropoff.lng}"
            } else {
                null
            }

            val (freshMsg, freshBad) = TrackFormatters.buildFreshness(courier, loaded.nowMillis)

            val mapNote = when {
                hasPickup && !hasDropoff -> stringResource(id = R.string.track_note_no_drop)
                !hasPickup && hasDropoff -> stringResource(id = R.string.track_note_no_pickup)
                !hasPickup && !hasDropoff -> stringResource(id = R.string.track_no_pin)
                else -> ""
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WasaliWhite)
                    .border(
                        width = 0.dp,
                        color = Color.Transparent,
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(WasaliMapFootBorder),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = etaText,
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                color = WasaliNavy,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                            modifier = Modifier.align(Alignment.CenterVertically),
                        )

                        if (routeUrl != null) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd),
                                        ),
                                    )
                                    .clickable { onOpenUrl(routeUrl) }
                                    .padding(horizontal = 13.dp, vertical = 7.dp)
                                    .testTag("track_gmaps_route_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(id = R.string.track_route_gmaps),
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp,
                                        color = WasaliWhite,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                            }
                        }
                    }

                    if (freshMsg.isNotBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = if (freshBad) WasaliRejectBg else WasaliWarnBg,
                            border = BorderStroke(
                                1.dp,
                                if (freshBad) WasaliRejectBorder else WasaliWarnBorder,
                            ),
                        ) {
                            Text(
                                text = freshMsg,
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp,
                                    lineHeight = 18.sp,
                                    color = if (freshBad) WasaliRejectDarkInk else WasaliWarnInk,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }

                    if (mapNote.isNotBlank()) {
                        Text(
                            text = mapNote,
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                lineHeight = 18.sp,
                                color = WasaliGrey,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }
                }
            }

            // .rail (4 steps directly connected at the bottom of mapcard)
            TrackStatusRail(
                loaded = loaded,
                isWide = isWide,
            )
        }
    }
}

@Composable
fun TrackInteractiveOsmMap(
    orderUuid: String,
    pickup: GeoPoint?,
    dropoff: GeoPoint?,
    courier: com.example.data.CourierLocationPing?,
    userLoc: GeoPoint?,
    isWide: Boolean,
    geocodingService: GeocodingService,
    onRequestLocateMe: () -> Unit,
    onOpenPickupInMaps: () -> Unit,
    mapHeightOverride: Dp? = null,
    showOpenMapsPill: Boolean = true,
    showLocateMeControl: Boolean = true,
    agentLabelRes: Int = R.string.track_pin_agent,
) {
    val defaultLat = pickup?.lat ?: dropoff?.lat ?: 30.1932
    val defaultLng = pickup?.lng ?: dropoff?.lng ?: 31.1369

    var centerLat by remember(orderUuid) { mutableDoubleStateOf(defaultLat) }
    var centerLng by remember(orderUuid) { mutableDoubleStateOf(defaultLng) }
    var zoom by remember(orderUuid) { mutableIntStateOf(15) }
    var didInitialFit by remember(orderUuid) { mutableStateOf(false) }

    val loadedTiles = remember { mutableStateMapOf<String, ImageBitmap>() }
    var mapSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val tilePx = remember(density) { (TRACK_TILE_DP * density.density).coerceAtLeast(256f) }
    val coroutineScope = rememberCoroutineScope()

    // Fit pickup + dropoff once viewport is measured
    LaunchedEffect(orderUuid, pickup?.lat, pickup?.lng, dropoff?.lat, dropoff?.lng, mapSize) {
        if (didInitialFit || mapSize.width <= 0 || mapSize.height <= 0) return@LaunchedEffect
        val pts = listOfNotNull(pickup, dropoff)
        if (pts.size >= 2) {
            val minLat = pts.minOf { it.lat }
            val maxLat = pts.maxOf { it.lat }
            val minLng = pts.minOf { it.lng }
            val maxLng = pts.maxOf { it.lng }
            centerLat = (minLat + maxLat) / 2.0
            centerLng = (minLng + maxLng) / 2.0

            var bestZ = 15
            for (z in 17 downTo TRACK_MIN_ZOOM) {
                val dx = abs(trackLngToWorldX(maxLng, z, tilePx) - trackLngToWorldX(minLng, z, tilePx))
                val dy = abs(trackLatToWorldY(maxLat, z, tilePx) - trackLatToWorldY(minLat, z, tilePx))
                if (dx <= mapSize.width * 0.62f && dy <= mapSize.height * 0.62f) {
                    bestZ = z
                    break
                }
                bestZ = z
            }
            zoom = bestZ
            didInitialFit = true
        } else if (pts.size == 1) {
            centerLat = pts[0].lat
            centerLng = pts[0].lng
            zoom = 15
            didInitialFit = true
        }
    }

    // Center on user location when "Locate me" succeeds
    LaunchedEffect(userLoc?.lat, userLoc?.lng) {
        if (userLoc != null) {
            centerLat = userLoc.lat
            centerLng = userLoc.lng
            zoom = 15
        }
    }

    // Pan slightly if courier moves out of padded viewport
    LaunchedEffect(courier?.lat, courier?.lng, mapSize) {
        if (courier == null || mapSize.width <= 0 || mapSize.height <= 0) return@LaunchedEffect
        val cwx = trackLngToWorldX(centerLng, zoom, tilePx)
        val cwy = trackLatToWorldY(centerLat, zoom, tilePx)
        val px = trackLngToWorldX(courier.lng, zoom, tilePx) - cwx + mapSize.width / 2f
        val py = trackLatToWorldY(courier.lat, zoom, tilePx) - cwy + mapSize.height / 2f
        val padPx = with(density) { 48.dp.toPx() }
        if (px < padPx || px > mapSize.width - padPx || py < padPx || py > mapSize.height - padPx) {
            centerLat = courier.lat
            centerLng = courier.lng
        }
    }

    val centerWorldX = trackLngToWorldX(centerLng, zoom, tilePx)
    val centerWorldY = trackLatToWorldY(centerLat, zoom, tilePx)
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

    val mapHeight = mapHeightOverride ?: if (isWide) 320.dp else 245.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(mapHeight)
            .background(WasaliMapCanvasBg)
            .testTag("track_map_container"),
    ) {
        // Map tiles + polyline + positioned pins in explicit LTR Mercator space
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { mapSize = it }
                    .pointerInput(zoom, tilePx) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val wx = trackLngToWorldX(centerLng, zoom, tilePx) - dragAmount.x
                            val wy = trackLatToWorldY(centerLat, zoom, tilePx) - dragAmount.y
                            centerLat = trackWorldYToLat(wy, zoom, tilePx).coerceIn(-85.0, 85.0)
                            centerLng = trackWorldXToLng(wx, zoom, tilePx)
                        }
                    },
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val cwx = trackLngToWorldX(centerLng, zoom, tilePx)
                    val cwy = trackLatToWorldY(centerLat, zoom, tilePx)
                    val worldTileCount = 1 shl zoom

                    val minTx = floor((cwx - w / 2f) / tilePx).toInt()
                    val maxTx = floor((cwx + w / 2f) / tilePx).toInt()
                    val minTy = floor((cwy - h / 2f) / tilePx).toInt().coerceAtLeast(0)
                    val maxTy = floor((cwy + h / 2f) / tilePx).toInt().coerceAtMost(worldTileCount - 1)

                    val gridColor = Color(0xFFDADFD7)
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
                                    size = Size(tilePx, tilePx),
                                    style = Stroke(width = 1f),
                                )
                            }
                        }
                    }

                    // Dashed route guide line (courier -> dropoff, or pickup -> dropoff)
                    val lineStart = if (courier != null && dropoff != null) {
                        GeoPoint(courier.lat, courier.lng)
                    } else if (pickup != null && dropoff != null) {
                        pickup
                    } else {
                        null
                    }
                    if (lineStart != null && dropoff != null) {
                        val sx = trackLngToWorldX(lineStart.lng, zoom, tilePx) - cwx + w / 2f
                        val sy = trackLatToWorldY(lineStart.lat, zoom, tilePx) - cwy + h / 2f
                        val ex = trackLngToWorldX(dropoff.lng, zoom, tilePx) - cwx + w / 2f
                        val ey = trackLatToWorldY(dropoff.lat, zoom, tilePx) - cwy + h / 2f
                        val dashPx = 9.dp.toPx()
                        drawLine(
                            color = WasaliOrange.copy(alpha = 0.95f),
                            start = Offset(sx, sy),
                            end = Offset(ex, ey),
                            strokeWidth = 3.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, dashPx), 0f),
                        )
                    }

                    // Green user location dot (matching Leaflet circleMarker)
                    if (userLoc != null) {
                        val ux = trackLngToWorldX(userLoc.lng, zoom, tilePx) - cwx + w / 2f
                        val uy = trackLatToWorldY(userLoc.lat, zoom, tilePx) - cwy + h / 2f
                        val r = 8.dp.toPx()
                        drawCircle(color = WasaliWhite, radius = r + 2.dp.toPx(), center = Offset(ux, uy))
                        drawCircle(color = WasaliPillGreenDot, radius = r, center = Offset(ux, uy))
                    }
                }

                // Projected Compose Pins
                if (mapSize.width > 0 && mapSize.height > 0) {
                    val halfW = mapSize.width / 2f
                    val halfH = mapSize.height / 2f
                    val cwx = centerWorldX
                    val cwy = centerWorldY

                    if (pickup != null) {
                        val px = trackLngToWorldX(pickup.lng, zoom, tilePx) - cwx + halfW
                        val py = trackLatToWorldY(pickup.lat, zoom, tilePx) - cwy + halfH
                        TrackMapPinMarker(
                            xPx = px,
                            yPx = py,
                            label = stringResource(id = R.string.track_pin_pickup),
                            iconRes = R.drawable.ic_nav_home,
                            circleBg = WasaliWhite,
                            borderColor = WasaliOrange,
                            iconTint = WasaliOrange,
                            isAgent = false,
                            rotationDeg = 0f,
                        )
                    }

                    if (dropoff != null) {
                        val px = trackLngToWorldX(dropoff.lng, zoom, tilePx) - cwx + halfW
                        val py = trackLatToWorldY(dropoff.lat, zoom, tilePx) - cwy + halfH
                        TrackMapPinMarker(
                            xPx = px,
                            yPx = py,
                            label = stringResource(id = R.string.track_pin_drop),
                            iconRes = R.drawable.ic_pin_outline,
                            circleBg = WasaliNavy,
                            borderColor = WasaliWhite,
                            iconTint = WasaliWhite,
                            isAgent = false,
                            rotationDeg = 0f,
                        )
                    }

                    if (courier != null) {
                        val px = trackLngToWorldX(courier.lng, zoom, tilePx) - cwx + halfW
                        val py = trackLatToWorldY(courier.lat, zoom, tilePx) - cwy + halfH
                        TrackMapPinMarker(
                            xPx = px,
                            yPx = py,
                            label = stringResource(id = agentLabelRes),
                            iconRes = R.drawable.ic_step_bike,
                            circleBg = WasaliOrange,
                            borderColor = WasaliWhite,
                            iconTint = WasaliWhite,
                            isAgent = true,
                            rotationDeg = courier.heading?.toFloat() ?: 0f,
                        )
                    }
                }
            }
        }

        // RTL Overlay Controls matching `.mapcard__top` (inset-inline-end = left) and `.mapcard__loc` (inset-inline-start = right)
        if (showOpenMapsPill && pickup != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .minimumInteractiveComponentSize()
                    .shadow(8.dp, RoundedCornerShape(999.dp), ambientColor = Color(0x24140F28))
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onOpenPickupInMaps)
                    .testTag("track_open_gmaps_pill"),
                shape = RoundedCornerShape(999.dp),
                color = WasaliWhite,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_pin_outline),
                        contentDescription = null,
                        tint = WasaliOrange,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(id = R.string.track_open_map),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TrackMapSquareControl(
                contentDescription = stringResource(id = R.string.cd_map_zoom_in),
                testTag = "track_zoom_in",
                onClick = { if (zoom < TRACK_MAX_ZOOM) zoom++ },
            ) {
                Text(
                    text = "+",
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
            TrackMapSquareControl(
                contentDescription = stringResource(id = R.string.cd_map_zoom_out),
                testTag = "track_zoom_out",
                onClick = { if (zoom > TRACK_MIN_ZOOM) zoom-- },
            ) {
                Text(
                    text = "−",
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
            if (showLocateMeControl) {
                TrackMapSquareControl(
                    contentDescription = stringResource(id = R.string.track_locate_me),
                    testTag = "track_locate_me",
                    onClick = onRequestLocateMe,
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_crosshair),
                        contentDescription = null,
                        tint = WasaliOrange,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackMapSquareControl(
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClickLabel = contentDescription, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .size(38.dp)
                .shadow(8.dp, RoundedCornerShape(12.dp), ambientColor = Color(0x24140F28)),
            shape = RoundedCornerShape(12.dp),
            color = WasaliWhite,
        ) {
            Box(contentAlignment = Alignment.Center) {
                content()
            }
        }
    }
}

@Composable
private fun TrackMapPinMarker(
    xPx: Float,
    yPx: Float,
    label: String,
    iconRes: Int,
    circleBg: Color,
    borderColor: Color,
    iconTint: Color,
    isAgent: Boolean,
    rotationDeg: Float,
) {
    val density = LocalDensity.current
    val circleDp = if (isAgent) 42.dp else 36.dp
    val halfCirclePx = with(density) { (circleDp / 2).toPx() }
    val halfTotalW = with(density) { 28.dp.toPx() }

    Column(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (xPx - halfTotalW).roundToInt(),
                    y = (yPx - halfCirclePx).roundToInt(),
                )
            }
            .width(56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(circleDp)
                .shadow(6.dp, CircleShape, ambientColor = Color(0x38140F28))
                .background(circleBg, CircleShape)
                .border(2.dp, borderColor, CircleShape)
                .rotate(rotationDeg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(if (isAgent) 21.dp else 18.dp),
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = WasaliWhite,
            shadowElevation = 3.dp,
        ) {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                maxLines = 1,
            )
        }
    }
}

@Composable
fun TrackStatusRail(
    loaded: TrackContentState.Loaded,
    isWide: Boolean,
) {
    val order = loaded.order
    val status = if (loaded.cancelledConfirmed) OrderStatus.CANCELLED else order.status
    val isDead = status == OrderStatus.CANCELLED || status == OrderStatus.REJECTED

    val stepIndex = when (status) {
        OrderStatus.PENDING_PRICE,
        OrderStatus.AWAITING_PAYMENT,
        OrderStatus.PENDING_TRANSFER,
        OrderStatus.CONFIRMED -> 0
        OrderStatus.PREPARING,
        OrderStatus.PICKED_UP -> 1
        OrderStatus.ON_THE_WAY -> 2
        OrderStatus.ARRIVED,
        OrderStatus.DELIVERED -> 3
        OrderStatus.CANCELLED,
        OrderStatus.REJECTED -> -1
    }

    fun stepState(i: Int): RailStepState = when {
        status == OrderStatus.DELIVERED -> RailStepState.DONE
        stepIndex < 0 -> RailStepState.TODO
        i < stepIndex -> RailStepState.DONE
        i == stepIndex -> RailStepState.NOW
        else -> RailStepState.TODO
    }

    val steps = listOf(
        RailStepUi(
            label = stringResource(id = R.string.step_ordered),
            time = WasaliFormatters.formatArabicClockTime(order.confirmedAt ?: order.createdAtRaw),
            iconRes = R.drawable.ic_step_check,
            state = stepState(0),
        ),
        RailStepUi(
            label = stringResource(id = R.string.step_preparing),
            time = WasaliFormatters.formatArabicClockTime(order.preparingAt ?: order.pickedUpAt),
            iconRes = R.drawable.ic_step_box,
            state = stepState(1),
        ),
        RailStepUi(
            label = stringResource(id = R.string.step_on_the_way),
            time = WasaliFormatters.formatArabicClockTime(order.onTheWayAt),
            iconRes = R.drawable.ic_step_bike,
            state = stepState(2),
        ),
        RailStepUi(
            label = stringResource(id = R.string.step_delivered),
            time = WasaliFormatters.formatArabicClockTime(order.arrivedAt ?: order.deliveredAt),
            iconRes = R.drawable.ic_nav_home,
            state = stepState(3),
        ),
    )

    val dotSize = if (isWide) 34.dp else 32.dp
    val iconSize = if (isWide) 17.dp else 15.dp
    val barCenterOffset = dotSize / 2

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isDead) 0.45f else 1f)
            .background(WasaliWhite),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(WasaliMapFootBorder),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (isWide) 18.dp else 10.dp,
                    vertical = if (isWide) 16.dp else 13.dp,
                ),
        ) {
            steps.forEachIndexed { idx, step ->
                val prevActive = idx > 0 && step.state != RailStepState.TODO
                val nextActive = idx < steps.lastIndex && steps[idx + 1].state != RailStepState.TODO

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    // Connector bar behind dot: solid for active/done, dashed for upcoming
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dotSize),
                    ) {
                        val y = barCenterOffset.toPx()
                        val halfW = size.width / 2f
                        val strokePx = 2.5.dp.toPx()
                        val dashFx = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
                        if (idx > 0) {
                            drawLine(
                                color = if (prevActive) WasaliOrange.copy(alpha = 0.72f) else WasaliRailLine,
                                start = Offset(0f, y),
                                end = Offset(halfW, y),
                                strokeWidth = strokePx,
                                cap = StrokeCap.Round,
                                pathEffect = if (prevActive) null else dashFx,
                            )
                        }
                        if (idx < steps.lastIndex) {
                            drawLine(
                                color = if (nextActive) WasaliOrange.copy(alpha = 0.72f) else WasaliRailLine,
                                start = Offset(halfW, y),
                                end = Offset(size.width, y),
                                strokeWidth = strokePx,
                                cap = StrokeCap.Round,
                                pathEffect = if (nextActive) null else dashFx,
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        val dotModifier = when (step.state) {
                            RailStepState.DONE -> Modifier
                                .size(dotSize)
                                .background(WasaliRailDoneBg, CircleShape)
                                .border(1.5.dp, WasaliRailDoneBorder, CircleShape)
                            RailStepState.NOW -> Modifier
                                .size(dotSize)
                                .shadow(10.dp, CircleShape, ambientColor = WasaliTrackShadow, spotColor = WasaliTrackShadow)
                                .background(
                                    Brush.linearGradient(
                                        listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd),
                                    ),
                                    CircleShape,
                                )
                            RailStepState.TODO -> Modifier
                                .size(dotSize)
                                .background(WasaliRailTodoBg, CircleShape)
                                .border(1.5.dp, WasaliRailLine, CircleShape)
                        }

                        Box(
                            modifier = dotModifier,
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(id = step.iconRes),
                                contentDescription = null,
                                tint = when (step.state) {
                                    RailStepState.DONE -> WasaliPillGreenInkLive
                                    RailStepState.NOW -> WasaliWhite
                                    RailStepState.TODO -> WasaliRailTodoInk
                                },
                                modifier = Modifier.size(iconSize),
                            )
                        }

                        Text(
                            text = step.label,
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (isWide) 12.5.sp else 11.sp,
                                color = if (step.state == RailStepState.NOW) WasaliOrangeDeep else WasaliNavy,
                                textAlign = TextAlign.Center,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                            maxLines = 1,
                        )

                        if (step.time.isNotBlank()) {
                            Text(
                                text = step.time,
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = if (isWide) 10.5.sp else 9.5.sp,
                                    color = WasaliGrey2,
                                    textAlign = TextAlign.Center,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
fun fetchTrackUserLocation(
    context: Context,
    onSuccess: (GeoPoint) -> Unit,
    onFailure: () -> Unit,
) {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    if (manager == null) {
        onFailure()
        return
    }

    val providers = listOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER,
    )
    var bestLast: Location? = null
    for (p in providers) {
        val loc = runCatching { manager.getLastKnownLocation(p) }.getOrNull() ?: continue
        if (bestLast == null || loc.time > bestLast.time) {
            bestLast = loc
        }
    }

    val isFresh = bestLast != null && (System.currentTimeMillis() - bestLast.time) < 120_000L
    if (bestLast != null && isFresh) {
        onSuccess(GeoPoint(bestLast.latitude, bestLast.longitude))
        return
    }

    val activeProvider = when {
        runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ->
            LocationManager.GPS_PROVIDER
        runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) ->
            LocationManager.NETWORK_PROVIDER
        else -> null
    }

    if (activeProvider == null) {
        if (bestLast != null) {
            onSuccess(GeoPoint(bestLast.latitude, bestLast.longitude))
        } else {
            onFailure()
        }
        return
    }

    var delivered = false
    val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            if (delivered) return
            delivered = true
            runCatching { manager.removeUpdates(this) }
            onSuccess(GeoPoint(location.latitude, location.longitude))
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {
            if (!delivered && bestLast != null) {
                delivered = true
                onSuccess(GeoPoint(bestLast.latitude, bestLast.longitude))
            }
        }
    }

    val started = runCatching {
        manager.requestLocationUpdates(
            activeProvider,
            0L,
            0f,
            listener,
            Looper.getMainLooper(),
        )
    }.isSuccess

    if (!started) {
        if (bestLast != null) {
            onSuccess(GeoPoint(bestLast.latitude, bestLast.longitude))
        } else {
            onFailure()
        }
    }
}

data class DeviceLocationFix(
    val lat: Double,
    val lng: Double,
    val heading: Float?,
    val speed: Float?,
    val accuracy: Float?,
)

@SuppressLint("MissingPermission")
fun fetchFullDeviceLocation(
    context: Context,
    onSuccess: (DeviceLocationFix) -> Unit,
    onFailure: () -> Unit,
) {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    if (manager == null) {
        onFailure()
        return
    }

    fun Location.toFix() = DeviceLocationFix(
        lat = latitude,
        lng = longitude,
        heading = if (hasBearing()) bearing else null,
        speed = if (hasSpeed()) speed else null,
        accuracy = if (hasAccuracy()) accuracy else null,
    )

    val providers = listOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER,
    )
    var bestLast: Location? = null
    for (p in providers) {
        val loc = runCatching { manager.getLastKnownLocation(p) }.getOrNull() ?: continue
        if (bestLast == null || loc.time > bestLast.time) {
            bestLast = loc
        }
    }

    val isFresh = bestLast != null && (System.currentTimeMillis() - bestLast.time) < 15_000L
    if (bestLast != null && isFresh) {
        onSuccess(bestLast.toFix())
        return
    }

    val activeProvider = when {
        runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ->
            LocationManager.GPS_PROVIDER
        runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) ->
            LocationManager.NETWORK_PROVIDER
        else -> null
    }

    if (activeProvider == null) {
        if (bestLast != null) {
            onSuccess(bestLast.toFix())
        } else {
            onFailure()
        }
        return
    }

    var delivered = false
    val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            if (delivered) return
            delivered = true
            runCatching { manager.removeUpdates(this) }
            onSuccess(location.toFix())
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {
            if (!delivered && bestLast != null) {
                delivered = true
                onSuccess(bestLast.toFix())
            }
        }
    }

    val started = runCatching {
        manager.requestLocationUpdates(
            activeProvider,
            0L,
            0f,
            listener,
            Looper.getMainLooper(),
        )
    }.isSuccess

    if (!started) {
        if (bestLast != null) {
            onSuccess(bestLast.toFix())
        } else {
            onFailure()
        }
    }
}

private fun trackLngToWorldX(lng: Double, zoom: Int, tilePx: Float): Float {
    val n = (1 shl zoom).toDouble()
    return (((lng + 180.0) / 360.0) * n * tilePx).toFloat()
}

private fun trackLatToWorldY(lat: Double, zoom: Int, tilePx: Float): Float {
    val safeLat = lat.coerceIn(-85.0511, 85.0511)
    val rad = safeLat * PI / 180.0
    val n = (1 shl zoom).toDouble()
    val y = (1.0 - ln(tan(rad) + 1.0 / cos(rad)) / PI) / 2.0 * n * tilePx
    return y.toFloat()
}

private fun trackWorldXToLng(worldX: Float, zoom: Int, tilePx: Float): Double {
    val n = (1 shl zoom).toDouble()
    val raw = (worldX / (n * tilePx)) * 360.0 - 180.0
    return ((raw + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
}

private fun trackWorldYToLat(worldY: Float, zoom: Int, tilePx: Float): Double {
    val n = (1 shl zoom).toDouble()
    val yNorm = 1.0 - 2.0 * (worldY / (n * tilePx))
    return (atan(sinh(yNorm * PI)) * 180.0) / PI
}
