package com.example.ui.components

import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.SystemClock
import android.widget.ImageView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.ui.home.WasaliRoute
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliCreamBg
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliLine
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliPeach
import com.example.ui.theme.WasaliPeach2
import com.example.ui.theme.WasaliTabInactive
import com.example.ui.theme.WasaliWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Exact Wasali wordmark matching the 390x844 screenshot (height ~39.dp):
 * small orange 3D cube above و, ExtraBold "وصلي", and curved orange underline swoosh.
 */
@Composable
fun WasaliBrandLogo(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box {
            Icon(
                painter = painterResource(id = R.drawable.ic_brand_cube),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier
                    .size(12.dp)
                    .align(Alignment.TopStart)
                    .offset(x = 2.dp, y = (-4).dp),
            )
            Text(
                text = stringResource(id = R.string.brand_word),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 25.sp,
                    lineHeight = 25.sp,
                    letterSpacing = (-0.3).sp,
                    color = WasaliOrange,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Icon(
            painter = painterResource(id = R.drawable.ic_brand_line),
            contentDescription = null,
            tint = WasaliOrange,
            modifier = Modifier
                .width(40.dp)
                .height(5.dp)
                .offset(y = (-1).dp),
        )
    }
}

private data class BottomTabItem(
    val route: WasaliRoute,
    val labelRes: Int,
    val iconRes: Int,
    val testTag: String,
)

/**
 * Fixed 3-item bottom tab bar matching the screenshot's exact 56.dp visual height.
 * Respects WindowInsets.navigationBars and keeps >= 48.dp touch targets.
 */
@Composable
fun WasaliBottomTabBar(
    currentRoute: WasaliRoute,
    onSelectRoute: (WasaliRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = listOf(
        BottomTabItem(
            route = WasaliRoute.Home,
            labelRes = R.string.nav_home,
            iconRes = R.drawable.ic_nav_home,
            testTag = "tab_home",
        ),
        BottomTabItem(
            route = WasaliRoute.Orders,
            labelRes = R.string.nav_orders,
            iconRes = R.drawable.ic_nav_orders,
            testTag = "tab_orders",
        ),
        BottomTabItem(
            route = WasaliRoute.Account,
            labelRes = R.string.nav_account,
            iconRes = R.drawable.ic_person,
            testTag = "tab_account",
        ),
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                ambientColor = Color(0x14140F28),
                spotColor = Color(0x14140F28),
            ),
        color = WasaliWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            HorizontalDivider(thickness = 1.dp, color = WasaliLine)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val isSelected = when (item.route) {
                        WasaliRoute.Home -> currentRoute is WasaliRoute.Home
                        WasaliRoute.Orders -> currentRoute is WasaliRoute.Orders
                        WasaliRoute.Account -> currentRoute is WasaliRoute.Account
                        else -> false
                    }
                    val tint = if (isSelected) WasaliOrange else WasaliTabInactive
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clickable { onSelectRoute(item.route) }
                            .testTag(item.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = item.iconRes),
                            contentDescription = stringResource(id = item.labelRes),
                            tint = tint,
                            modifier = Modifier.size(21.dp),
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(id = item.labelRes),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 10.5.sp,
                                lineHeight = 13.sp,
                                color = tint,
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

/**
 * Floating dark navy notification pill matching .notice in wasali-home HTML.
 */
@Composable
fun WasaliNoticeToast(
    message: String?,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(14.dp),
                    ambientColor = Color(0x47140F28),
                    spotColor = Color(0x47140F28),
                )
                .testTag("notice_toast"),
            shape = RoundedCornerShape(14.dp),
            color = WasaliNavy,
            border = BorderStroke(0.dp, Color.Transparent),
        ) {
            Text(
                text = message.orEmpty(),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    lineHeight = 22.sp,
                    color = WasaliWhite,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }
}

private object WasaliScooterPlaybackState {
    private const val SINGLE_PLAY_DURATION_MS = 3950L
    var hasFinishedFirstPlay by mutableStateOf(false)
    private var startedAtElapsedMs: Long? = null

    fun markStartedIfNeeded(): Long {
        val existing = startedAtElapsedMs
        if (existing != null) return existing
        val now = SystemClock.elapsedRealtime()
        startedAtElapsedMs = now
        return now
    }

    fun remainingDurationMs(): Long {
        if (hasFinishedFirstPlay) return 0L
        val started = startedAtElapsedMs ?: return SINGLE_PLAY_DURATION_MS
        return (SINGLE_PLAY_DURATION_MS - (SystemClock.elapsedRealtime() - started)).coerceAtLeast(0L)
    }

    fun markFinished() {
        hasFinishedFirstPlay = true
    }
}

/**
 * Plays the transparent animated Wasali scooter (exported from wasali-intro-alpha.webm as an RGBA
 * Animated WebP) ONCE on first entry, then smoothly switches to the static `R.drawable.hero_scooter`
 * illustration and stays on it for the rest of the session.
 */
@Composable
fun WasaliAnimatedScooter(
    modifier: Modifier = Modifier,
    contentDescription: String = stringResource(id = R.string.cd_hero_scooter),
) {
    val context = LocalContext.current
    val finished = WasaliScooterPlaybackState.hasFinishedFirstPlay

    val animatedDrawable by produceState<Drawable?>(initialValue = null, context, finished) {
        if (finished || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            value = null
            return@produceState
        }
        value = withContext(Dispatchers.IO) {
            runCatching {
                val src = android.graphics.ImageDecoder.createSource(
                    context.resources,
                    R.drawable.wasali_hero_scooter,
                )
                android.graphics.ImageDecoder.decodeDrawable(src)
            }.getOrNull()
        }
    }

    LaunchedEffect(animatedDrawable, finished) {
        if (finished) return@LaunchedEffect
        val anim = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            animatedDrawable as? AnimatedImageDrawable
        } else {
            null
        } ?: return@LaunchedEffect
        WasaliScooterPlaybackState.markStartedIfNeeded()
        val remaining = WasaliScooterPlaybackState.remainingDurationMs()
        if (remaining > 0L) {
            delay(remaining)
        }
        WasaliScooterPlaybackState.markFinished()
    }

    DisposableEffect(animatedDrawable, finished) {
        if (!finished && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val anim = animatedDrawable as? AnimatedImageDrawable
            if (anim != null) {
                anim.repeatCount = 0
                WasaliScooterPlaybackState.markStartedIfNeeded()
                anim.start()
            }
        }
        onDispose {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                (animatedDrawable as? AnimatedImageDrawable)?.stop()
            }
        }
    }

    val activeDrawable = if (finished) null else animatedDrawable

    Crossfade(
        targetState = activeDrawable,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "wasali_scooter_crossfade",
        modifier = modifier.aspectRatio(16f / 9f),
    ) { drawable ->
        if (drawable != null) {
            AndroidView(
                factory = { ctx ->
                    ImageView(ctx).apply {
                        scaleType = ImageView.ScaleType.FIT_CENTER
                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
                        this.contentDescription = contentDescription
                    }
                },
                update = { view ->
                    if (view.drawable !== drawable) {
                        view.setImageDrawable(drawable)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                            drawable is AnimatedImageDrawable &&
                            !drawable.isRunning &&
                            !WasaliScooterPlaybackState.hasFinishedFirstPlay
                        ) {
                            drawable.repeatCount = 0
                            drawable.start()
                        }
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.hero_scooter),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/**
 * Soft, silky entry animation overlay displayed once on cold app launch while background
 * repositories warm up, then smoothly fades & scales into the active screen.
 */
@Composable
fun WasaliEntryAnimationOverlay(
    visible: Boolean,
    onFinished: () -> Unit,
) {
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.84f) }
    val scooterAlpha = remember { Animatable(0f) }
    val scooterOffsetX = remember { Animatable(36f) }
    val footerAlpha = remember { Animatable(0f) }
    val footerOffsetY = remember { Animatable(16f) }

    LaunchedEffect(visible) {
        if (!visible) return@LaunchedEffect
        launch { logoAlpha.animateTo(1f, tween(380, easing = FastOutSlowInEasing)) }
        launch {
            logoScale.animateTo(
                1f,
                spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
            )
        }
        delay(140L)
        launch { scooterAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing)) }
        launch {
            scooterOffsetX.animateTo(
                0f,
                spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow),
            )
        }
        delay(180L)
        launch { footerAlpha.animateTo(1f, tween(380, easing = FastOutSlowInEasing)) }
        launch { footerOffsetY.animateTo(0f, tween(420, easing = FastOutSlowInEasing)) }
        delay(1500L)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(120)),
        exit = fadeOut(tween(460, easing = FastOutSlowInEasing)) +
            scaleOut(targetScale = 1.04f, animationSpec = tween(460, easing = FastOutSlowInEasing)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(WasaliWhite, WasaliCreamBg, WasaliWhite),
                    ),
                )
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onFinished,
                )
                .testTag("wasali_entry_overlay"),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(WasaliPeach2.copy(alpha = 0.78f), Color.Transparent),
                        center = Offset(size.width * 0.90f, size.height * 0.08f),
                        radius = size.width * 0.55f,
                    ),
                    center = Offset(size.width * 0.90f, size.height * 0.08f),
                    radius = size.width * 0.55f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(WasaliPeach.copy(alpha = 0.90f), Color.Transparent),
                        center = Offset(size.width * 0.14f, size.height * 0.88f),
                        radius = size.width * 0.52f,
                    ),
                    center = Offset(size.width * 0.14f, size.height * 0.88f),
                    radius = size.width * 0.52f,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .alpha(logoAlpha.value)
                        .scale(logoScale.value),
                ) {
                    WasaliBrandLogo()
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(id = R.string.brand_tagline),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = WasaliGrey,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                WasaliAnimatedScooter(
                    modifier = Modifier
                        .fillMaxWidth(0.94f)
                        .alpha(scooterAlpha.value)
                        .offset(x = scooterOffsetX.value.dp),
                )

                Spacer(modifier = Modifier.height(18.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = WasaliPeach,
                    border = BorderStroke(1.dp, WasaliLine),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .alpha(footerAlpha.value)
                        .offset(y = footerOffsetY.value.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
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
                            text = stringResource(id = R.string.entry_tagline),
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
