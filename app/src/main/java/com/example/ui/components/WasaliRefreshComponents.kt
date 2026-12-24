package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.R
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliCreamBg
import com.example.ui.theme.WasaliGradEnd
import com.example.ui.theme.WasaliGradMid
import com.example.ui.theme.WasaliGradStart
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliGrey2
import com.example.ui.theme.WasaliLine
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliPeach
import com.example.ui.theme.WasaliPeach2
import com.example.ui.theme.WasaliShadowWarm
import com.example.ui.theme.WasaliTrackShadow
import com.example.ui.theme.WasaliWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Branded Wasali Loading & Data-Fetch Screen matching the Wasali loading visual direction:
 * Top brand header, organic peach halo + scooter illustration, "لحظة... بنجيب بياناتك" split title,
 * animated orange gradient progress capsule + 3 dots, and delivery promise badge pill.
 */
@Composable
fun WasaliLoadingView(
    isFullScreen: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "wasali_loader")
    val barProgress by infinite.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bar_progress",
    )
    val dotPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "dot_phase",
    )

    val containerMod = if (isFullScreen) {
        modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(WasaliWhite, WasaliCreamBg, WasaliWhite),
                ),
            )
    } else {
        modifier
            .fillMaxWidth()
            .padding(vertical = 22.dp)
    }

    Box(
        modifier = containerMod.testTag("wasali_loading_view"),
        contentAlignment = Alignment.Center,
    ) {
        if (isFullScreen) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(WasaliPeach2.copy(alpha = 0.72f), Color.Transparent),
                        center = Offset(size.width * 0.96f, size.height * 0.04f),
                        radius = size.width * 0.45f,
                    ),
                    center = Offset(size.width * 0.96f, size.height * 0.04f),
                    radius = size.width * 0.45f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(WasaliPeach2.copy(alpha = 0.65f), Color.Transparent),
                        center = Offset(size.width * 0.06f, size.height * 0.95f),
                        radius = size.width * 0.48f,
                    ),
                    center = Offset(size.width * 0.06f, size.height * 0.95f),
                    radius = size.width * 0.48f,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 24.dp, vertical = if (isFullScreen) 28.dp else 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = if (isFullScreen) Arrangement.SpaceBetween else Arrangement.Center,
        ) {
            if (isFullScreen) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 12.dp),
                ) {
                    WasaliBrandLogo()
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(id = R.string.loading_tagline),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            color = WasaliGrey2,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                // Organic Peach Backdrop + Scooter Illustration
                Box(
                    modifier = Modifier
                        .fillMaxWidth(if (isFullScreen) 0.78f else 0.68f)
                        .widthIn(max = 270.dp)
                        .aspectRatio(1.18f),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val blob = Path().apply {
                            moveTo(w * 0.14f, h * 0.34f)
                            cubicTo(w * 0.24f, h * 0.04f, w * 0.68f, h * 0.02f, w * 0.86f, h * 0.24f)
                            cubicTo(w * 0.98f, h * 0.42f, w * 0.95f, h * 0.80f, w * 0.74f, h * 0.90f)
                            cubicTo(w * 0.46f, h * 1.00f, w * 0.12f, h * 0.92f, w * 0.08f, h * 0.66f)
                            cubicTo(w * 0.05f, h * 0.50f, w * 0.08f, h * 0.42f, w * 0.14f, h * 0.34f)
                            close()
                        }
                        drawPath(
                            path = blob,
                            brush = Brush.linearGradient(
                                colors = listOf(WasaliPeach, WasaliPeach2.copy(alpha = 0.88f)),
                            ),
                        )
                        val routeArc = Path().apply {
                            moveTo(w * 0.14f, h * 0.82f)
                            cubicTo(w * 0.48f, h * 0.92f, w * 0.82f, h * 0.72f, w * 0.88f, h * 0.42f)
                        }
                        drawPath(
                            path = routeArc,
                            color = WasaliOrange.copy(alpha = 0.25f),
                            style = Stroke(
                                width = 3f,
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)),
                            ),
                        )
                        // Subtle corner ring & dots
                        drawCircle(
                            color = WasaliOrange.copy(alpha = 0.55f),
                            radius = 4.dp.toPx(),
                            center = Offset(w * 0.12f, h * 0.14f),
                        )
                        drawCircle(
                            color = WasaliGrey2.copy(alpha = 0.38f),
                            radius = 5.dp.toPx(),
                            center = Offset(w * 0.86f, h * 0.12f),
                            style = Stroke(width = 1.6.dp.toPx()),
                        )
                    }

                    Image(
                        painter = painterResource(id = R.drawable.auth_scooter),
                        contentDescription = stringResource(id = R.string.cd_hero_scooter),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .aspectRatio(518f / 353f),
                    )
                }

                Spacer(modifier = Modifier.height(if (isFullScreen) 20.dp else 14.dp))

                // Split Headline: "لحظة... " (Orange) + "بنجيب بياناتك" (Navy)
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = WasaliOrange)) {
                            append(stringResource(id = R.string.loading_title_lead))
                        }
                        append(" ")
                        withStyle(SpanStyle(color = WasaliNavy)) {
                            append(stringResource(id = R.string.loading_title_tail))
                        }
                    },
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (isFullScreen) 23.sp else 19.sp,
                        lineHeight = if (isFullScreen) 32.sp else 26.sp,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Animated Orange Progress Pill Bar + Leading White Dot + 3 Trailing Dots
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .height(18.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(WasaliPeach)
                        .border(1.dp, WasaliLine, RoundedCornerShape(999.dp))
                        .padding(2.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    // Right/End subtle indicator dots inside track
                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        repeat(3) { idx ->
                            val alpha = if (((dotPhase.toInt() + idx) % 3) == 0) 0.9f else 0.35f
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .alpha(alpha)
                                    .clip(CircleShape)
                                    .background(WasaliOrange),
                            )
                        }
                    }

                    // Active Animated Gradient Fill
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(barProgress)
                            .height(14.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(999.dp),
                                ambientColor = WasaliTrackShadow,
                                spotColor = WasaliTrackShadow,
                            )
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        WasaliPeach2,
                                        WasaliGradStart,
                                        WasaliGradMid,
                                        WasaliGradEnd,
                                    ),
                                ),
                            ),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(WasaliWhite),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3 Animated Dots Centered Under Track
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(3) { idx ->
                        val active = dotPhase.toInt() % 3 == idx
                        Box(
                            modifier = Modifier
                                .size(if (active) 7.dp else 5.dp)
                                .clip(CircleShape)
                                .background(if (active) WasaliOrange else WasaliOrange.copy(alpha = 0.35f)),
                        )
                    }
                }

                if (!isFullScreen) {
                    Spacer(modifier = Modifier.height(16.dp))
                    DeliveryPromiseBadge()
                }
            }

            if (isFullScreen) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 8.dp),
                ) {
                    DeliveryPromiseBadge()
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_pin_outline),
                            contentDescription = null,
                            tint = WasaliOrange,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = stringResource(id = R.string.brand_word),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = WasaliGrey2,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeliveryPromiseBadge() {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = WasaliPeach,
        border = BorderStroke(1.dp, WasaliLine),
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_pin_outline),
                contentDescription = null,
                tint = WasaliOrange,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = stringResource(id = R.string.loading_badge_promise),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
    }
}

/**
 * Unified Material 3 Pull-to-Refresh wrapper styled in Wasali White & Orange.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WasaliPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val refreshState = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = refreshState,
        modifier = modifier,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = refreshState,
                isRefreshing = isRefreshing,
                containerColor = WasaliWhite,
                color = WasaliOrange,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        },
        content = content,
    )
}

/**
 * Lifecycle-aware continuous server refresh effect:
 * 1) Polls every [intervalMs] silently while the host lifecycle is STARTED.
 * 2) Immediately triggers a refresh when returning from background / another app (ON_RESUME after pause).
 */
@Composable
fun WasaliAutoRefreshEffect(
    intervalMs: Long,
    key: Any? = Unit,
    onRefresh: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnRefresh by rememberUpdatedState(onRefresh)

    LaunchedEffect(lifecycleOwner, key, intervalMs) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var skipInitial = true
            while (isActive) {
                if (!skipInitial) {
                    currentOnRefresh()
                }
                skipInitial = false
                delay(intervalMs)
            }
        }
    }

    DisposableEffect(lifecycleOwner, key) {
        var wasStopped = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> wasStopped = true
                Lifecycle.Event.ON_RESUME -> {
                    if (wasStopped) {
                        wasStopped = false
                        currentOnRefresh()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}
