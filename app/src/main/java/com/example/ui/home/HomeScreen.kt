package com.example.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.OrderKind
import com.example.ui.components.WasaliAnimatedScooter
import com.example.ui.components.WasaliAutoRefreshEffect
import com.example.ui.components.WasaliBrandLogo
import com.example.ui.components.WasaliLoadingView
import com.example.ui.components.WasaliPullToRefreshBox
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliBellInk
import com.example.ui.theme.WasaliCardBorder
import com.example.ui.theme.WasaliGradEnd
import com.example.ui.theme.WasaliGradMid
import com.example.ui.theme.WasaliGradStart
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliLine
import com.example.ui.theme.WasaliLocChevron
import com.example.ui.theme.WasaliLocInk
import com.example.ui.theme.WasaliLocSub
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliOrangeDeep
import com.example.ui.theme.WasaliPeach
import com.example.ui.theme.WasaliShadowWarm
import com.example.ui.theme.WasaliSwoosh
import com.example.ui.theme.WasaliTrackShadow
import com.example.ui.theme.WasaliWhite

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onPullRefresh: () -> Unit,
    onAutoRefresh: () -> Unit,
    onLocationClick: () -> Unit,
    onBellClick: () -> Unit,
    onAccountClick: () -> Unit,
    onTrackClick: (String?) -> Unit,
    onServiceClick: (OrderKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    WasaliAutoRefreshEffect(
        intervalMs = 12_000L,
        onRefresh = onAutoRefresh,
    )

    if (!uiState.hasLoadedOnce) {
        WasaliLoadingView(
            isFullScreen = true,
            modifier = modifier,
        )
        return
    }

    val cardAlpha = remember { Animatable(0f) }
    val cardOffsetY = remember { Animatable(18f) }
    val heroAlpha = remember { Animatable(0f) }
    val heroScale = remember { Animatable(0.95f) }
    val servicesAlpha = remember { Animatable(0f) }
    val servicesOffsetY = remember { Animatable(20f) }

    LaunchedEffect(uiState.hasLoadedOnce) {
        if (!uiState.hasLoadedOnce) return@LaunchedEffect
        launch { cardAlpha.animateTo(1f, tween(320, easing = FastOutSlowInEasing)) }
        launch { cardOffsetY.animateTo(0f, tween(340, easing = FastOutSlowInEasing)) }
        delay(65L)
        launch { heroAlpha.animateTo(1f, tween(360, easing = FastOutSlowInEasing)) }
        launch { heroScale.animateTo(1f, tween(380, easing = FastOutSlowInEasing)) }
        delay(75L)
        launch { servicesAlpha.animateTo(1f, tween(360, easing = FastOutSlowInEasing)) }
        launch { servicesOffsetY.animateTo(0f, tween(380, easing = FastOutSlowInEasing)) }
    }

    WasaliPullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onPullRefresh,
        modifier = modifier
            .fillMaxSize()
            .background(WasaliWhite),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            ) {
                WasaliTopBar(
                    area = uiState.area,
                    scope = uiState.scope,
                    unreadCount = uiState.unreadNotifications,
                    onLocationClick = onLocationClick,
                    onBellClick = onBellClick,
                    onAccountClick = onAccountClick,
                )

                Spacer(modifier = Modifier.height(6.dp))

                TrackingCard(
                    state = uiState.trackingState,
                    onTrackClick = onTrackClick,
                    modifier = Modifier
                        .padding(horizontal = 14.dp)
                        .alpha(cardAlpha.value)
                        .offset(y = cardOffsetY.value.dp),
                )

                Spacer(modifier = Modifier.height(20.dp))

                HeroSection(
                    modifier = Modifier
                        .padding(horizontal = 14.dp)
                        .alpha(heroAlpha.value)
                        .scale(heroScale.value),
                )

                Spacer(modifier = Modifier.height(8.dp))

                ServiceCardsRow(
                    onServiceClick = onServiceClick,
                    modifier = Modifier
                        .padding(horizontal = 14.dp)
                        .alpha(servicesAlpha.value)
                        .offset(y = servicesOffsetY.value.dp),
                )

                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun WasaliTopBar(
    area: String,
    scope: String,
    unreadCount: Int,
    onLocationClick: () -> Unit,
    onBellClick: () -> Unit,
    onAccountClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 12.dp, top = 8.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Right (Start in RTL): Brand mark
        WasaliBrandLogo()

        // Center: Location pill chip
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onLocationClick)
                    .testTag("location_chip"),
                shape = RoundedCornerShape(50),
                color = WasaliPeach,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_pin_outline),
                        contentDescription = null,
                        tint = WasaliOrange,
                        modifier = Modifier.size(14.dp),
                    )
                    Column(
                        modifier = Modifier.weight(1f, fill = false),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        Text(
                            text = area,
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                lineHeight = 14.sp,
                                color = WasaliLocInk,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = scope,
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 8.5.sp,
                                lineHeight = 11.sp,
                                color = WasaliLocSub,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_down),
                        contentDescription = stringResource(id = R.string.cd_change_location),
                        tint = WasaliLocChevron,
                        modifier = Modifier.size(10.dp),
                    )
                }
            }
        }

        // Left (End in RTL): Bell + Account circle buttons
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBellClick)
                    .testTag("bell_button"),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(37.dp)
                        .clip(CircleShape)
                        .background(WasaliWhite)
                        .border(1.dp, WasaliLine, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_bell),
                        contentDescription = stringResource(id = R.string.cd_notifications),
                        tint = WasaliBellInk,
                        modifier = Modifier.size(18.dp),
                    )
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-7).dp, y = 7.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(WasaliOrange)
                                .border(1.5.dp, WasaliWhite, CircleShape),
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onAccountClick)
                    .testTag("account_button"),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(37.dp)
                        .shadow(
                            elevation = 4.dp,
                            shape = CircleShape,
                            ambientColor = WasaliShadowWarm,
                            spotColor = WasaliShadowWarm,
                        )
                        .clip(CircleShape)
                        .background(WasaliWhite)
                        .border(1.dp, WasaliLine, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(25.dp)
                            .clip(CircleShape)
                            .background(WasaliPeach),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_person),
                            contentDescription = stringResource(id = R.string.cd_account),
                            tint = WasaliOrange,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackingCard(
    state: TrackingCardUiState,
    onTrackClick: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(20.dp)
    val isEmpty = state is TrackingCardUiState.Empty
    val subtitleText = when (state) {
        TrackingCardUiState.PreviewDefault -> stringResource(id = R.string.track_sub_placeholder)
        TrackingCardUiState.Empty -> stringResource(id = R.string.track_sub_empty)
        is TrackingCardUiState.ActiveOrder -> stringResource(
            id = R.string.track_sub_prefix,
            state.status.arabicLabel,
        )
    }
    val activeStep = when (state) {
        TrackingCardUiState.PreviewDefault -> 2 // Matches exact screenshot: "في الطريق"
        TrackingCardUiState.Empty -> -1
        is TrackingCardUiState.ActiveOrder -> if (state.allDone) 4 else state.currentStepIndex
    }
    val orderNo = (state as? TrackingCardUiState.ActiveOrder)?.orderNo

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = cardShape,
                ambientColor = WasaliTrackShadow,
                spotColor = WasaliTrackShadow,
            )
            .clip(cardShape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd),
                ),
            )
            .testTag("tracking_card"),
    ) {
        // Subtle radial ambient highlights matching ::before and ::after in CSS
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(size.width * 0.08f, -size.height * 0.15f),
                    radius = size.width * 0.55f,
                ),
                center = Offset(size.width * 0.08f, -size.height * 0.15f),
                radius = size.width * 0.55f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 1.15f),
                    radius = size.width * 0.42f,
                ),
                center = Offset(size.width * 0.92f, size.height * 1.15f),
                radius = size.width * 0.42f,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            // Header row: exact 64.dp top section to divider
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = stringResource(id = R.string.track_title),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (isEmpty) 16.sp else 20.sp,
                            lineHeight = if (isEmpty) 24.sp else 28.sp,
                            letterSpacing = 0.sp,
                            color = WasaliWhite,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitleText,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            color = WasaliWhite.copy(alpha = 0.92f),
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_route_pin),
                        contentDescription = null,
                        tint = WasaliWhite,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            if (!isEmpty) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(
                    thickness = 1.dp,
                    color = Color.White.copy(alpha = 0.24f),
                )
                Spacer(modifier = Modifier.height(11.dp))

                TrackingStepsRow(activeStepIndex = activeStep)

                Spacer(modifier = Modifier.height(11.dp))

                // CTA Pill Button aligned to Start (Right side in RTL, matching screenshot)
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(42.dp)
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(50),
                            ambientColor = Color(0x388C3200),
                            spotColor = Color(0x388C3200),
                        )
                        .clip(RoundedCornerShape(50))
                        .clickable { onTrackClick(orderNo) }
                        .testTag("track_view_button"),
                    shape = RoundedCornerShape(50),
                    color = WasaliWhite,
                ) {
                    Row(
                        modifier = Modifier.padding(start = 15.dp, end = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(id = R.string.track_btn_view),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp,
                                lineHeight = 16.sp,
                                color = WasaliOrangeDeep,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(WasaliGradStart, WasaliGradEnd),
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_left),
                                contentDescription = null,
                                tint = WasaliWhite,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class StepDescriptor(
    val index: Int,
    val labelRes: Int,
    val iconRes: Int,
)

@Composable
private fun TrackingStepsRow(activeStepIndex: Int) {
    val steps = listOf(
        StepDescriptor(0, R.string.step_ordered, R.drawable.ic_step_check),
        StepDescriptor(1, R.string.step_preparing, R.drawable.ic_step_box),
        StepDescriptor(2, R.string.step_on_the_way, R.drawable.ic_step_bike),
        StepDescriptor(3, R.string.step_delivered, R.drawable.ic_pin_outline),
    )

    Box(modifier = Modifier.fillMaxWidth()) {
        // Dashed connector line behind the step circles at the vertical center of the 52.dp slot
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            val slotW = size.width / 4f
            val centerY = size.height / 2f
            val dashEffect = PathEffect.dashPathEffect(
                floatArrayOf(6.dp.toPx(), 6.dp.toPx()),
                0f,
            )
            for (i in 0 until 3) {
                val xStart = slotW * (i + 0.5f) + 22.dp.toPx()
                val xEnd = slotW * (i + 1.5f) - 22.dp.toPx()
                if (xEnd > xStart) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.55f),
                        start = Offset(xStart, centerY),
                        end = Offset(xEnd, centerY),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = dashEffect,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            steps.forEach { step ->
                val isNow = step.index == activeStepIndex
                val isDone = activeStepIndex > step.index
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier.height(52.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        when {
                            isNow -> {
                                // 52.dp translucent halo ring + 43.dp solid white circle (exact screenshot match)
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(43.dp)
                                            .shadow(
                                                elevation = 8.dp,
                                                shape = CircleShape,
                                                ambientColor = Color(0x2E782800),
                                                spotColor = Color(0x2E782800),
                                            )
                                            .clip(CircleShape)
                                            .background(WasaliWhite),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            painter = painterResource(id = step.iconRes),
                                            contentDescription = stringResource(id = step.labelRes),
                                            tint = WasaliOrangeDeep,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }

                            isDone -> {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(WasaliWhite.copy(alpha = 0.78f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        painter = painterResource(id = step.iconRes),
                                        contentDescription = stringResource(id = step.labelRes),
                                        tint = WasaliOrangeDeep,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }

                            else -> {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f))
                                        .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        painter = painterResource(id = step.iconRes),
                                        contentDescription = stringResource(id = step.labelRes),
                                        tint = WasaliWhite,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = stringResource(id = step.labelRes),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = if (isNow) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontSize = if (isNow) 10.5.sp else 10.sp,
                            lineHeight = 14.sp,
                            color = WasaliWhite.copy(alpha = 0.96f),
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroSection(modifier: Modifier = Modifier) {
    val part1 = stringResource(id = R.string.hero_title_part1)
    val part2 = stringResource(id = R.string.hero_title_part2)
    val headline = remember(part1, part2) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = WasaliNavy)) { append(part1) }
            withStyle(SpanStyle(color = WasaliOrange)) { append(part2) }
        }
    }
    var fontSizeSp by remember { mutableStateOf(26f) }
    var swooshLeftPx by remember { mutableStateOf(0f) }
    var swooshWidthPx by remember { mutableStateOf(0f) }
    var swooshBaselinePx by remember { mutableStateOf(0f) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 2.dp, vertical = 4.dp),
        ) {
            Text(
                text = headline,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.45f).sp,
                    letterSpacing = 0.sp,
                ),
                onTextLayout = { layout ->
                    if (layout.didOverflowWidth && fontSizeSp > 19f) {
                        fontSizeSp = (fontSizeSp - 1f).coerceAtLeast(19f)
                    }
                    val startIdx = part1.length
                    val endIdx = (part1.length + part2.length - 1).coerceAtLeast(startIdx)
                    if (endIdx < headline.length) {
                        var minLeft = Float.MAX_VALUE
                        var maxRight = 0f
                        for (i in startIdx..endIdx) {
                            val box = layout.getBoundingBox(i)
                            if (box.left < minLeft) minLeft = box.left
                            if (box.right > maxRight) maxRight = box.right
                        }
                        if (maxRight > minLeft && minLeft < Float.MAX_VALUE) {
                            swooshLeftPx = minLeft
                            swooshWidthPx = maxRight - minLeft
                            swooshBaselinePx = layout.getLineBaseline(0)
                        }
                    }
                },
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .drawBehind {
                        if (swooshWidthPx > 0f) {
                            val strokeW = 4.dp.toPx()
                            val yStart = swooshBaselinePx + 8.dp.toPx()
                            val x0 = swooshLeftPx + 2.dp.toPx()
                            val x1 = swooshLeftPx + swooshWidthPx - 2.dp.toPx()
                            val w = (x1 - x0).coerceAtLeast(0f)
                            val path = Path().apply {
                                moveTo(x0, yStart + 1.5.dp.toPx())
                                cubicTo(
                                    x0 + w * 0.25f, yStart - 3.dp.toPx(),
                                    x0 + w * 0.75f, yStart - 3.dp.toPx(),
                                    x1, yStart + 0.8.dp.toPx(),
                                )
                            }
                            drawPath(
                                path = path,
                                color = WasaliSwoosh,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                            )
                        }
                    },
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            WasaliAnimatedScooter(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_animated_scooter"),
            )
        }
    }
}

private data class ServiceCardDescriptor(
    val kind: OrderKind,
    val iconRes: Int,
    val titleRes: Int,
    val descRes: Int,
    val testTag: String,
)

@Composable
private fun ServiceCardsRow(
    onServiceClick: (OrderKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cards = listOf(
        ServiceCardDescriptor(
            kind = OrderKind.RIDE,
            iconRes = R.drawable.ic_route_pin,
            titleRes = R.string.service_ride_title,
            descRes = R.string.service_ride_desc,
            testTag = "service_card_ride",
        ),
        ServiceCardDescriptor(
            kind = OrderKind.BUY,
            iconRes = R.drawable.ic_service_store,
            titleRes = R.string.service_buy_title,
            descRes = R.string.service_buy_desc,
            testTag = "service_card_buy",
        ),
        ServiceCardDescriptor(
            kind = OrderKind.DELIVER,
            iconRes = R.drawable.ic_service_parcel,
            titleRes = R.string.service_deliver_title,
            descRes = R.string.service_deliver_desc,
            testTag = "service_card_deliver",
        ),
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        cards.forEach { card ->
            ServiceCard(
                item = card,
                onClick = { onServiceClick(card.kind) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = 108.dp),
            )
        }
    }
}

@Composable
private fun ServiceCard(
    item: ServiceCardDescriptor,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Surface(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = WasaliShadowWarm,
                spotColor = WasaliShadowWarm,
            )
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(item.testTag),
        shape = shape,
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliCardBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            Icon(
                painter = painterResource(id = item.iconRes),
                contentDescription = null,
                tint = WasaliOrange,
                modifier = Modifier.size(32.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(id = item.titleRes),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    lineHeight = 14.5.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(id = item.descRes),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 9.5.sp,
                    lineHeight = 13.5.sp,
                    color = WasaliGrey,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
