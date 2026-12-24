package com.example.ui.track

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.GeoPoint
import com.example.data.GeocodingService
import com.example.data.OrderStatus
import com.example.data.WasaliOrder
import com.example.ui.components.WasaliAutoRefreshEffect
import com.example.ui.components.WasaliLoadingView
import com.example.ui.components.WasaliPullToRefreshBox
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliApprWaitBg
import com.example.ui.theme.WasaliApprWaitBorder
import com.example.ui.theme.WasaliApprWaitInk
import com.example.ui.theme.WasaliCardBorder
import com.example.ui.theme.WasaliGhostBorder
import com.example.ui.theme.WasaliGradEnd
import com.example.ui.theme.WasaliGradMid
import com.example.ui.theme.WasaliGradStart
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliHoursClock
import com.example.ui.theme.WasaliLine
import com.example.ui.theme.WasaliLocBtnBg
import com.example.ui.theme.WasaliLocBtnInk
import com.example.ui.theme.WasaliMiniMapPinBorder
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliOrangeDeep
import com.example.ui.theme.WasaliOrdersCardBorder
import com.example.ui.theme.WasaliPeach
import com.example.ui.theme.WasaliPeach2
import com.example.ui.theme.WasaliPillGreenBg
import com.example.ui.theme.WasaliPillGreenBorder
import com.example.ui.theme.WasaliPillGreenDot
import com.example.ui.theme.WasaliPillGreenInk
import com.example.ui.theme.WasaliPillGreenInkLive
import com.example.ui.theme.WasaliPillRedBg
import com.example.ui.theme.WasaliPillRedDot
import com.example.ui.theme.WasaliPillRedInk
import com.example.ui.theme.WasaliRailDoneBg
import com.example.ui.theme.WasaliRejectBg
import com.example.ui.theme.WasaliRejectBorder
import com.example.ui.theme.WasaliRejectDarkInk
import com.example.ui.theme.WasaliShadowWarm
import com.example.ui.theme.WasaliWhite

@Composable
fun TrackScreen(
    uiState: TrackUiState,
    geocodingService: GeocodingService,
    onPullRefresh: () -> Unit,
    onAutoRefresh: () -> Unit,
    onBackOrders: () -> Unit,
    onSelectOrder: (String) -> Unit,
    onCreateNewOrder: () -> Unit,
    onOpenPay: (String) -> Unit,
    onAgreePrice: () -> Unit,
    onRequestCancel: () -> Unit,
    onDismissCancelConfirm: () -> Unit,
    onConfirmCancel: () -> Unit,
    onLocatingUser: () -> Unit,
    onUserLocationFound: (GeoPoint) -> Unit,
    onUserLocationDenied: () -> Unit,
    onShowGlobalNotice: (String) -> Unit,
    onNoticeConsumed: () -> Unit,
) {
    BackHandler { onBackOrders() }

    WasaliAutoRefreshEffect(
        intervalMs = 12_000L,
        key = uiState.requestedOrderNo,
        onRefresh = onAutoRefresh,
    )
    val context = LocalContext.current

    val noticeText = when (uiState.noticeCode) {
        TrackNotice.AGREE_ONLINE -> stringResource(id = R.string.track_toast_agree_online)
        TrackNotice.AGREE_CASH -> stringResource(id = R.string.track_toast_agree_cash)
        TrackNotice.CANCELLED -> stringResource(id = R.string.track_toast_cancelled)
        TrackNotice.LOCATING -> stringResource(id = R.string.track_toast_locating)
        TrackNotice.LOC_FOUND -> stringResource(id = R.string.track_toast_loc_found)
        TrackNotice.LOC_DENIED -> stringResource(id = R.string.track_toast_loc_denied)
        TrackNotice.ERR_NOT_YOUR_ORDER -> stringResource(id = R.string.err_not_your_order)
        TrackNotice.ERR_PRICE_NOT_SET -> stringResource(id = R.string.err_price_not_set)
        TrackNotice.ERR_NOT_WAITING_CONFIRM -> stringResource(id = R.string.err_not_waiting_confirm)
        TrackNotice.ERR_NOT_WAITING_PAYMENT -> stringResource(id = R.string.err_not_waiting_payment)
        TrackNotice.ERR_CANNOT_CANCEL -> stringResource(id = R.string.err_cannot_cancel)
        TrackNotice.ERR_NOT_APPROVED_YET -> stringResource(id = R.string.err_not_approved_yet)
        TrackNotice.ERR_SESSION_OLD -> stringResource(id = R.string.order_err_session_old)
        TrackNotice.ERR_STATUS_CHANGED -> stringResource(id = R.string.order_err_status_changed)
        TrackNotice.ERR_SERVER_ARABIC -> uiState.noticeRaw.ifBlank { stringResource(id = R.string.order_err_generic) }
        TrackNotice.ERR_GENERIC -> stringResource(id = R.string.order_err_generic)
        null -> null
    }

    LaunchedEffect(uiState.noticeCode, uiState.noticeRaw) {
        if (!noticeText.isNullOrBlank()) {
            onShowGlobalNotice(noticeText)
            onNoticeConsumed()
        }
    }

    val startLocationFix = remember(context) {
        {
            onLocatingUser()
            fetchTrackUserLocation(
                context = context,
                onSuccess = onUserLocationFound,
                onFailure = onUserLocationDenied,
            )
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val ok = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (ok) startLocationFix() else onUserLocationDenied()
    }

    val requestLocateMe = remember(context) {
        {
            val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
            val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
            if (fine || coarse) {
                startLocationFix()
            } else {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    ),
                )
            }
        }
    }

    val openExternalUrl = remember(context) {
        { url: String ->
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
            Unit
        }
    }

    WasaliPullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onPullRefresh,
        modifier = Modifier
            .fillMaxSize()
            .background(WasaliWhite),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 14.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1040.dp),
            ) {
                val isWide = maxWidth >= 600.dp
                when (val content = uiState.content) {
                    TrackContentState.Loading -> TrackLoadingState()
                    is TrackContentState.PickOrder -> TrackPickOrderView(
                        orders = content.liveOrders,
                        onSelectOrder = onSelectOrder,
                    )
                    TrackContentState.NoLiveOrders -> TrackEmptyOrNotFoundView(
                        title = stringResource(id = R.string.track_no_live_title),
                        desc = stringResource(id = R.string.track_no_live_desc),
                        showNewOrderBtn = true,
                        showIllustration = true,
                        onGoOrders = onBackOrders,
                        onCreateNewOrder = onCreateNewOrder,
                    )
                    TrackContentState.NotFound -> TrackEmptyOrNotFoundView(
                        title = stringResource(id = R.string.track_not_found_title),
                        desc = stringResource(id = R.string.track_not_found_desc),
                        showNewOrderBtn = false,
                        showIllustration = false,
                        onGoOrders = onBackOrders,
                        onCreateNewOrder = onCreateNewOrder,
                    )
                    is TrackContentState.Loaded -> TrackLoadedBody(
                        loaded = content,
                        isWide = isWide,
                        geocodingService = geocodingService,
                        onBackOrders = onBackOrders,
                        onOpenPay = onOpenPay,
                        onAgreePrice = onAgreePrice,
                        onRequestCancel = onRequestCancel,
                        onDismissCancelConfirm = onDismissCancelConfirm,
                        onConfirmCancel = onConfirmCancel,
                        onRequestLocateMe = requestLocateMe,
                        onOpenUrl = openExternalUrl,
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackLoadingState() {
    WasaliLoadingView(
        isFullScreen = false,
        modifier = Modifier.padding(vertical = 24.dp),
    )
}

@Composable
private fun TrackPickOrderView(
    orders: List<WasaliOrder>,
    onSelectOrder: (String) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .shadow(10.dp, RoundedCornerShape(20.dp), ambientColor = WasaliShadowWarm, spotColor = WasaliShadowWarm),
        shape = RoundedCornerShape(20.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(id = R.string.track_pick_title),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            Spacer(modifier = Modifier.height(10.dp))
            orders.forEach { order ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectOrder(order.orderNo.ifBlank { order.uuid }) }
                        .testTag("track_pick_${order.displayOrderNo}"),
                    shape = RoundedCornerShape(14.dp),
                    color = WasaliWhite,
                    border = BorderStroke(1.dp, WasaliCardBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = order.shortId,
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = WasaliNavy,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = order.title,
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = WasaliGrey,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TrackEmptyOrNotFoundView(
    title: String,
    desc: String,
    showNewOrderBtn: Boolean,
    showIllustration: Boolean,
    onGoOrders: () -> Unit,
    onCreateNewOrder: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (showIllustration) {
            Box(
                modifier = Modifier
                    .size(144.dp)
                    .background(WasaliPeach, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.auth_scooter),
                    contentDescription = stringResource(id = R.string.cd_auth_scooter),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(116.dp),
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
        Text(
            text = title,
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = WasaliNavy,
                textAlign = TextAlign.Center,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = desc,
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                lineHeight = 24.sp,
                color = WasaliGrey,
                textAlign = TextAlign.Center,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
        )
        Spacer(modifier = Modifier.height(18.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd)))
                    .clickable(onClick = onGoOrders)
                    .padding(horizontal = 22.dp, vertical = 12.dp)
                    .testTag("track_empty_go_orders"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(id = R.string.track_go_orders),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = WasaliWhite,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }

            if (showNewOrderBtn) {
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onCreateNewOrder)
                        .testTag("track_empty_new_order"),
                    shape = RoundedCornerShape(12.dp),
                    color = WasaliWhite,
                    border = BorderStroke(1.5.dp, WasaliGhostBorder),
                ) {
                    Text(
                        text = stringResource(id = R.string.track_new_order),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TrackLoadedBody(
    loaded: TrackContentState.Loaded,
    isWide: Boolean,
    geocodingService: GeocodingService,
    onBackOrders: () -> Unit,
    onOpenPay: (String) -> Unit,
    onAgreePrice: () -> Unit,
    onRequestCancel: () -> Unit,
    onDismissCancelConfirm: () -> Unit,
    onConfirmCancel: () -> Unit,
    onRequestLocateMe: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val order = loaded.order
    val effStatus = if (loaded.cancelledConfirmed) OrderStatus.CANCELLED else order.status
    val stateLabel = resolveTrackStateLabel(order, effStatus)
    val isBadState = effStatus == OrderStatus.CANCELLED || effStatus == OrderStatus.REJECTED

    val bannerText = when {
        loaded.cancelledConfirmed -> stringResource(id = R.string.track_banner_cancelled_now)
        effStatus == OrderStatus.CANCELLED -> stringResource(id = R.string.track_banner_cancelled)
        effStatus == OrderStatus.REJECTED -> stringResource(id = R.string.track_banner_rejected)
        else -> stringResource(id = R.string.track_banner_state, stateLabel)
    }

    val etaShort = loaded.drivingLeg?.let {
        TrackFormatters.buildEtaShort(it, loaded.isStaleCourierLocation)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Header (.trk__head)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(
                            onClickLabel = stringResource(id = R.string.cd_back),
                            onClick = onBackOrders,
                        )
                        .testTag("track_back_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        modifier = Modifier
                            .size(if (isWide) 40.dp else 38.dp)
                            .shadow(6.dp, CircleShape, ambientColor = WasaliShadowWarm, spotColor = WasaliShadowWarm),
                        shape = CircleShape,
                        color = WasaliWhite,
                        border = BorderStroke(1.dp, WasaliLine),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_chevron_right),
                                contentDescription = stringResource(id = R.string.cd_back),
                                tint = WasaliOrange,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = stringResource(id = R.string.track_page_title),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (isWide) 24.sp else 21.sp,
                            lineHeight = 28.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Box(
                                modifier = Modifier
                                    .background(WasaliPeach, RoundedCornerShape(999.dp))
                                    .padding(horizontal = 9.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = order.displayOrderNo,
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp,
                                        color = WasaliLocBtnInk,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onBackOrders)
                                .padding(horizontal = 4.dp)
                                .testTag("track_orders_backlink"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(id = R.string.track_back_orders_link),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = WasaliOrange,
                                    textDecoration = TextDecoration.Underline,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                    }
                }
            }

            // Status pill (#statePill) + Approval pill (#apprBadge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.align(Alignment.CenterVertically),
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isBadState) WasaliPillRedBg else WasaliPillGreenBg,
                    border = BorderStroke(
                        1.dp,
                        if (isBadState) WasaliRejectBorder else WasaliPillGreenBorder,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = if (isWide) 13.dp else 11.dp,
                            vertical = if (isWide) 7.dp else 6.dp,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    if (isBadState) WasaliPillRedDot else WasaliPillGreenDot,
                                    CircleShape,
                                ),
                        )
                        Text(
                            text = stateLabel,
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (isWide) 12.5.sp else 11.5.sp,
                                color = if (isBadState) WasaliPillRedInk else WasaliPillGreenInkLive,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }
                }

                if (!isBadState) {
                    val isAppr = order.approved || effStatus == OrderStatus.CONFIRMED
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isAppr) WasaliRailDoneBg else WasaliApprWaitBg,
                        border = BorderStroke(
                            1.dp,
                            if (isAppr) WasaliPillGreenBorder else WasaliApprWaitBorder,
                        ),
                    ) {
                        Text(
                            text = stringResource(
                                id = if (isAppr) R.string.track_approved_ok else R.string.track_approved_wait,
                            ),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = if (isAppr) WasaliPillGreenInk else WasaliApprWaitInk,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // #rejectedBox
        if (effStatus == OrderStatus.REJECTED) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = WasaliRejectBg,
                border = BorderStroke(1.dp, WasaliRejectBorder),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_warning),
                            contentDescription = null,
                            tint = WasaliPillRedInk,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(id = R.string.track_rejected_title),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = WasaliPillRedInk,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }
                    Text(
                        text = order.rejectionReason?.takeIf { it.isNotBlank() }
                            ?: stringResource(id = R.string.track_rejected_no_reason),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = WasaliRejectDarkInk,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    if (order.paymentMethod != "cash") {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onOpenPay(order.orderNo.ifBlank { order.uuid }) }
                                .testTag("track_rejected_retry_pay"),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = stringResource(id = R.string.track_rejected_retry),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = WasaliOrange,
                                    textDecoration = TextDecoration.Underline,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Status Banner (.banner) inspired by mockup card with soft icon badge & live dot
        TrackStatusBanner(
            effStatus = effStatus,
            isBadState = isBadState,
            bannerText = bannerText,
            subText = etaShort ?: stringResource(id = R.string.track_head_eta_default),
            hasLiveEta = etaShort != null,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Map + Connected 4-step Rail
        TrackMapAndRailCard(
            loaded = loaded,
            isWide = isWide,
            geocodingService = geocodingService,
            onRequestLocateMe = onRequestLocateMe,
            onOpenUrl = onOpenUrl,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 3 Cards (.cols)
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top,
            ) {
                TrackCourierCard(loaded = loaded, modifier = Modifier.weight(1f), onOpenUrl = onOpenUrl)
                TrackPriceCard(
                    loaded = loaded,
                    modifier = Modifier.weight(1f),
                    onAgreePrice = onAgreePrice,
                    onRequestCancel = onRequestCancel,
                    onDismissCancelConfirm = onDismissCancelConfirm,
                    onConfirmCancel = onConfirmCancel,
                )
                TrackSummaryCard(order = order, modifier = Modifier.weight(1f))
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                TrackCourierCard(loaded = loaded, modifier = Modifier.fillMaxWidth(), onOpenUrl = onOpenUrl)
                TrackPriceCard(
                    loaded = loaded,
                    modifier = Modifier.fillMaxWidth(),
                    onAgreePrice = onAgreePrice,
                    onRequestCancel = onRequestCancel,
                    onDismissCancelConfirm = onDismissCancelConfirm,
                    onConfirmCancel = onConfirmCancel,
                )
                TrackSummaryCard(order = order, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun TrackStatusBanner(
    effStatus: OrderStatus,
    isBadState: Boolean,
    bannerText: String,
    subText: String,
    hasLiveEta: Boolean,
) {
    val iconRes = when {
        isBadState -> R.drawable.ic_warning
        effStatus == OrderStatus.DELIVERED -> R.drawable.ic_step_check
        effStatus == OrderStatus.PENDING_PRICE || effStatus.isWaitingPayment -> R.drawable.ic_hourglass
        else -> R.drawable.ic_route_pin
    }
    val bgColor = if (isBadState) WasaliRejectBg else WasaliLocBtnBg
    val borderColor = if (isBadState) WasaliRejectBorder else WasaliMiniMapPinBorder
    val badgeBg = if (isBadState) Color(0xFFFAD7D7) else WasaliPeach2
    val iconTint = if (isBadState) WasaliPillRedInk else WasaliOrange
    val titleColor = if (isBadState) WasaliPillRedInk else WasaliNavy
    val dotColor = when {
        isBadState -> WasaliPillRedDot
        effStatus == OrderStatus.DELIVERED -> WasaliPillGreenDot
        else -> WasaliOrange
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(badgeBg, RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = bannerText,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            color = titleColor,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        if (hasLiveEta) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_clock),
                                contentDescription = null,
                                tint = WasaliHoursClock,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                        Text(
                            text = subText,
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                lineHeight = 17.sp,
                                color = if (isBadState) WasaliRejectDarkInk else WasaliGrey,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(dotColor.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(dotColor, CircleShape),
                )
            }
        }
    }
}

private fun resolveTrackStateLabel(order: WasaliOrder, status: OrderStatus): String {
    val base = when (status) {
        OrderStatus.PENDING_PRICE -> "مستني الموافقة على السعر"
        OrderStatus.AWAITING_PAYMENT -> "مستني الدفع"
        OrderStatus.PENDING_TRANSFER -> "مستني تأكيد التحويل"
        OrderStatus.CONFIRMED -> "مندوب في الطريق للاستلام"
        OrderStatus.PREPARING, OrderStatus.PICKED_UP -> "اتحضر"
        OrderStatus.ON_THE_WAY -> "في الطريق"
        OrderStatus.ARRIVED -> "وصل"
        OrderStatus.DELIVERED -> "تم التسليم"
        OrderStatus.CANCELLED -> "ملغي"
        OrderStatus.REJECTED -> "مرفوض"
    }
    if (status == OrderStatus.CANCELLED || status == OrderStatus.REJECTED) return base
    return if (order.paymentMethod == "cash") {
        when {
            status.isTransit -> "المندوب في الطريق"
            status == OrderStatus.DELIVERED -> "اتسلم — اتدفع كاش"
            status.isWaitingPayment -> "قيد التجهيز"
            else -> base
        }
    } else if (status.isWaitingPayment) {
        "مستني تحويل"
    } else {
        base
    }
}
