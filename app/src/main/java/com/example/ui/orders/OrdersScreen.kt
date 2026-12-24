package com.example.ui.orders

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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.GeoPoint
import com.example.data.GeocodingService
import com.example.data.OrderKind
import com.example.data.OrderStatus
import com.example.data.WasaliFormatters
import com.example.data.WasaliOrder
import com.example.ui.components.WasaliAutoRefreshEffect
import com.example.ui.components.WasaliLoadingView
import com.example.ui.components.WasaliPullToRefreshBox
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliCancelBorder
import com.example.ui.theme.WasaliGradEnd
import com.example.ui.theme.WasaliGradMid
import com.example.ui.theme.WasaliGradStart
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliGrey2
import com.example.ui.theme.WasaliGreyBadgeBg
import com.example.ui.theme.WasaliLiveBorder
import com.example.ui.theme.WasaliMapBorder
import com.example.ui.theme.WasaliMapEmptyBg
import com.example.ui.theme.WasaliMapFootBorder
import com.example.ui.theme.WasaliMutedDot
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliOrangeDeep
import com.example.ui.theme.WasaliOrdersCardBorder
import com.example.ui.theme.WasaliPeach
import com.example.ui.theme.WasaliPillBlueBg
import com.example.ui.theme.WasaliPillBlueBorder
import com.example.ui.theme.WasaliPillBlueDot
import com.example.ui.theme.WasaliPillBlueInk
import com.example.ui.theme.WasaliPillGreenBg
import com.example.ui.theme.WasaliPillGreenBorder
import com.example.ui.theme.WasaliPillGreenDot
import com.example.ui.theme.WasaliPillGreenInk
import com.example.ui.theme.WasaliPillGreenInkLive
import com.example.ui.theme.WasaliPillOrangeBg
import com.example.ui.theme.WasaliPillOrangeBorder
import com.example.ui.theme.WasaliPillOrangeInk
import com.example.ui.theme.WasaliPillRedBg
import com.example.ui.theme.WasaliPillRedBorder
import com.example.ui.theme.WasaliPillRedDot
import com.example.ui.theme.WasaliPillRedInk
import com.example.ui.theme.WasaliPillYellowBg
import com.example.ui.theme.WasaliPillYellowBorder
import com.example.ui.theme.WasaliPillYellowDot
import com.example.ui.theme.WasaliPillYellowInk
import com.example.ui.theme.WasaliPromoGradEnd
import com.example.ui.theme.WasaliPromoGradStart
import com.example.ui.theme.WasaliPromoSubInk
import com.example.ui.theme.WasaliRejectBg
import com.example.ui.theme.WasaliRejectBorder
import com.example.ui.theme.WasaliRejectDarkInk
import com.example.ui.theme.WasaliShadowWarm
import com.example.ui.theme.WasaliTrackShadow
import com.example.ui.theme.WasaliWarnBg
import com.example.ui.theme.WasaliWarnBorder
import com.example.ui.theme.WasaliWarnInk
import com.example.ui.theme.WasaliWhite
import com.example.ui.track.TrackContentState
import com.example.ui.track.TrackFormatters
import com.example.ui.track.TrackInteractiveOsmMap
import com.example.ui.track.TrackStatusRail
import com.example.ui.track.fetchTrackUserLocation

private data class PillToneColors(
    val bg: Color,
    val border: Color,
    val ink: Color,
    val dot: Color,
)

@Composable
fun OrdersScreen(
    uiState: OrdersUiState,
    geocodingService: GeocodingService,
    onPullRefresh: () -> Unit,
    onAutoRefresh: () -> Unit,
    onBackHome: () -> Unit,
    onCreateOrder: (OrderKind) -> Unit,
    onOpenTrack: (String) -> Unit,
    onOpenPay: (String) -> Unit,
    onAgreePrice: (WasaliOrder) -> Unit,
    onCancelOrder: (WasaliOrder) -> Unit,
    onSeeAllClick: () -> Unit,
    onLocatingUser: () -> Unit,
    onUserLocationFound: (GeoPoint) -> Unit,
    onUserLocationDenied: () -> Unit,
    onShowGlobalNotice: (String) -> Unit,
    onNoticeConsumed: () -> Unit,
) {
    BackHandler { onBackHome() }

    WasaliAutoRefreshEffect(
        intervalMs = 8_000L,
        key = uiState.currentOrder?.uuid,
        onRefresh = onAutoRefresh,
    )

    val context = LocalContext.current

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

    val requestLocateMe = remember(context, permissionLauncher) {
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

    val dialPhone = remember(context) {
        { phone: String ->
            val cleaned = phone.filter { it.isDigit() || it == '+' }
            if (cleaned.isNotBlank()) {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned")))
                }
            }
            Unit
        }
    }

    val noticeText = when (uiState.noticeCode) {
        OrdersNotice.CASH_AGREED -> stringResource(id = R.string.orders_toast_cash_agreed)
        OrdersNotice.CANCELLED -> stringResource(id = R.string.orders_toast_cancelled)
        OrdersNotice.SEE_ALL -> stringResource(id = R.string.orders_toast_see_all)
        OrdersNotice.LOCATING -> stringResource(id = R.string.track_toast_locating)
        OrdersNotice.LOC_FOUND -> stringResource(id = R.string.track_toast_loc_found)
        OrdersNotice.LOC_DENIED -> stringResource(id = R.string.track_toast_loc_denied)
        OrdersNotice.ERR_NOT_YOUR_ORDER -> stringResource(id = R.string.err_not_your_order)
        OrdersNotice.ERR_PRICE_NOT_SET -> stringResource(id = R.string.err_price_not_set)
        OrdersNotice.ERR_NOT_WAITING_CONFIRM -> stringResource(id = R.string.err_not_waiting_confirm)
        OrdersNotice.ERR_NOT_WAITING_PAYMENT -> stringResource(id = R.string.err_not_waiting_payment)
        OrdersNotice.ERR_CANNOT_CANCEL -> stringResource(id = R.string.err_cannot_cancel)
        OrdersNotice.ERR_NOT_APPROVED_YET -> stringResource(id = R.string.err_not_approved_yet)
        OrdersNotice.ERR_SESSION_OLD -> stringResource(id = R.string.order_err_session_old)
        OrdersNotice.ERR_STATUS_CHANGED -> stringResource(id = R.string.order_err_status_changed)
        OrdersNotice.ERR_SERVER_ARABIC -> uiState.noticeRaw.ifBlank { stringResource(id = R.string.order_err_generic) }
        OrdersNotice.ERR_GENERIC -> stringResource(id = R.string.order_err_generic)
        null -> null
    }

    LaunchedEffect(uiState.noticeCode, uiState.noticeRaw) {
        if (!noticeText.isNullOrBlank()) {
            onShowGlobalNotice(noticeText)
            onNoticeConsumed()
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
                .padding(top = 14.dp, bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            ) {
                // Header (.ord__head)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(id = R.string.orders_title),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 23.sp,
                            lineHeight = 30.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    // Underline bar under "طلباتي"
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .width(72.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(WasaliOrange.copy(alpha = 0.92f)),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(id = R.string.orders_sub),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = WasaliGrey,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (uiState.isLoading) {
                    WasaliLoadingView(isFullScreen = false)
                } else if (uiState.orders.isEmpty()) {
                    OrdersZeroState(
                        onFirstOrderClick = { onCreateOrder(OrderKind.DELIVER) },
                    )
                } else {
                    val cur = uiState.currentOrder
                    val loadedTrack = uiState.liveTrackLoaded
                    if (cur == null || loadedTrack == null) {
                        EmptyOrdersCard(
                            onOrderNow = { onCreateOrder(OrderKind.DELIVER) },
                        )
                    } else {
                        LiveOrderCard(
                            loadedTrack = loadedTrack,
                            geocodingService = geocodingService,
                            isMutating = uiState.isMutating,
                            onCardClick = {
                                val no = cur.orderNo.ifBlank { cur.uuid }
                                when {
                                    cur.paymentMethod == "cash" -> onOpenTrack(no)
                                    cur.isOnlineMethod -> onOpenPay(no)
                                    else -> onOpenTrack(no)
                                }
                            },
                            onTrackClick = { onOpenTrack(cur.orderNo.ifBlank { cur.uuid }) },
                            onPayClick = { onOpenPay(cur.orderNo.ifBlank { cur.uuid }) },
                            onAgreePrice = { onAgreePrice(cur) },
                            onCancelOrder = { onCancelOrder(cur) },
                            onRequestLocateMe = requestLocateMe,
                            onOpenUrl = openExternalUrl,
                            onDialPhone = dialPhone,
                        )
                    }

                    // Finished Orders Bar (.ord__bar)
                    Spacer(modifier = Modifier.height(22.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_clock),
                                contentDescription = null,
                                tint = WasaliOrange,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(id = R.string.orders_finished_header),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = WasaliNavy,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }

                        if (uiState.finishedOrders.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onSeeAllClick)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("orders_see_all"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = stringResource(id = R.string.orders_see_all),
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp,
                                        color = WasaliGrey,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_arrow_left),
                                    contentDescription = null,
                                    tint = WasaliGrey,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (uiState.finishedOrders.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(id = R.string.orders_finished_empty),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = WasaliGrey2,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            uiState.finishedOrders.forEach { order ->
                                FinishedOrderRow(
                                    order = order,
                                    onClick = { onOpenTrack(order.orderNo.ifBlank { order.uuid }) },
                                )
                            }
                        }
                    }

                    // Bottom Promo Card (.promo2)
                    Spacer(modifier = Modifier.height(22.dp))
                    PromoNewOrderCard(
                        onNewOrderClick = { onCreateOrder(OrderKind.DELIVER) },
                    )
                }
            }
        }
    }
}

@Composable
private fun OrdersZeroState(
    onFirstOrderClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 20.dp)
            .testTag("orders_zero_state"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(id = R.drawable.auth_scooter),
            contentDescription = stringResource(id = R.string.cd_hero_scooter),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .widthIn(max = 280.dp)
                .aspectRatio(518f / 353f),
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(id = R.string.orders_empty_full_title),
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 23.sp,
                lineHeight = 30.sp,
                color = WasaliNavy,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(id = R.string.orders_empty_full_sub),
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.5.sp,
                lineHeight = 22.sp,
                color = WasaliGrey,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 290.dp),
        )
        Spacer(modifier = Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .fillMaxWidth(0.72f)
                .widthIn(max = 260.dp)
                .height(50.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(16.dp),
                    ambientColor = WasaliTrackShadow,
                    spotColor = WasaliTrackShadow,
                )
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd)))
                .clickable(onClick = onFirstOrderClick)
                .testTag("orders_empty_first_cta"),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.orders_empty_full_cta),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = WasaliWhite,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_left),
                    contentDescription = null,
                    tint = WasaliWhite,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun EmptyOrdersCard(
    onOrderNow: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("orders_empty_card"),
        shape = RoundedCornerShape(16.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(id = R.string.orders_empty_title),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(id = R.string.orders_empty_sub),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    lineHeight = 20.sp,
                    color = WasaliGrey,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd)))
                    .clickable(onClick = onOrderNow)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .testTag("orders_empty_cta"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(id = R.string.orders_empty_cta),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = WasaliWhite,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LiveOrderCard(
    loadedTrack: TrackContentState.Loaded,
    geocodingService: GeocodingService,
    isMutating: Boolean,
    onCardClick: () -> Unit,
    onTrackClick: () -> Unit,
    onPayClick: () -> Unit,
    onAgreePrice: () -> Unit,
    onCancelOrder: () -> Unit,
    onRequestLocateMe: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onDialPhone: (String) -> Unit,
) {
    val order = loadedTrack.order
    val pillColors = statusToneColors(order.status)
    val pillText = orderPillText(order.status)
    val (statePrimary, stateSub) = orderStateTexts(order.status)
    val methodText = paymentMethodArabic(order.paymentMethod)
    val priceText = WasaliFormatters.moneyText(order.price).ifBlank {
        stringResource(id = R.string.orders_price_pending)
    }
    val timeText = WasaliFormatters.formatArabicClockTime(order.createdAtRaw).ifBlank {
        stringResource(id = R.string.orders_when_today)
    }
    val showTrackPreview = order.status == OrderStatus.CONFIRMED ||
        order.status == OrderStatus.PREPARING ||
        order.status == OrderStatus.PICKED_UP ||
        order.status == OrderStatus.ON_THE_WAY ||
        order.status == OrderStatus.ARRIVED ||
        order.status == OrderStatus.PENDING_TRANSFER ||
        (!order.status.isFinished && (loadedTrack.pickupPoint != null || loadedTrack.dropoffPoint != null))

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(20.dp), ambientColor = WasaliShadowWarm, spotColor = WasaliShadowWarm)
            .clip(RoundedCornerShape(20.dp))
            .testTag("orders_live_card"),
        shape = RoundedCornerShape(20.dp),
        color = WasaliWhite,
        border = BorderStroke(1.6.dp, WasaliLiveBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 13.dp),
        ) {
            // Top header & state block (tapping opens full Track or Pay page)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onCardClick),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(WasaliPeach),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_service_parcel),
                                contentDescription = null,
                                tint = WasaliOrange,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = order.title.ifBlank { "طلب جديد" },
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.5.sp,
                                    lineHeight = 20.sp,
                                    color = WasaliNavy,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = priceText,
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp,
                                        color = WasaliNavy,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(WasaliMutedDot),
                                )
                                Text(
                                    text = methodText,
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
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Status Pill (.live__pill)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = pillColors.bg,
                        border = BorderStroke(1.dp, pillColors.border),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(pillColors.dot),
                            )
                            Text(
                                text = pillText,
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.5.sp,
                                    color = pillColors.ink,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }

                // State row (.live__state)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .border(2.dp, WasaliOrange, CircleShape)
                            .padding(3.dp)
                            .background(WasaliOrange, CircleShape),
                    )
                    Text(
                        text = statePrimary,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            color = WasaliOrangeDeep,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
                if (stateSub.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stateSub,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            lineHeight = 17.sp,
                            color = WasaliGrey,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }

            // Real Interactive OSM Map + Live Courier Telemetry + Real 4-Step Tracking Rail
            if (showTrackPreview) {
                Spacer(modifier = Modifier.height(12.dp))
                RealLiveOrderTrackSection(
                    loaded = loadedTrack,
                    geocodingService = geocodingService,
                    onRequestLocateMe = onRequestLocateMe,
                    onOpenUrl = onOpenUrl,
                    onDialPhone = onDialPhone,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Brush.linearGradient(listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd)))
                        .clickable(onClick = onTrackClick)
                        .testTag("orders_view_track_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(id = R.string.orders_btn_view_track),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = WasaliWhite,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_left),
                            contentDescription = null,
                            tint = WasaliWhite,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = order.shortId,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = WasaliGrey2,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(WasaliMutedDot),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = timeText,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = WasaliGrey2,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }

            // Action Buttons (#liveActs)
            LiveOrderActionButtons(
                order = order,
                isMutating = isMutating,
                onAgreePrice = onAgreePrice,
                onCancelOrder = onCancelOrder,
                onTrackClick = onTrackClick,
                onPayClick = onPayClick,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RealLiveOrderTrackSection(
    loaded: TrackContentState.Loaded,
    geocodingService: GeocodingService,
    onRequestLocateMe: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onDialPhone: (String) -> Unit,
) {
    val order = loaded.order
    val pickup = loaded.pickupPoint
    val dropoff = loaded.dropoffPoint
    val courierPing = loaded.courierLocation
    val hasPickup = pickup != null
    val hasDropoff = dropoff != null
    val hasAnyPin = hasPickup || hasDropoff

    val etaText = when {
        loaded.drivingLeg != null ->
            TrackFormatters.buildEtaSentence(
                leg = loaded.drivingLeg,
                isDropStage = loaded.isDropStage,
                stale = loaded.isStaleCourierLocation,
            )
        courierPing != null && !hasDropoff -> stringResource(id = R.string.track_eta_no_drop)
        courierPing != null -> stringResource(id = R.string.track_eta_calculating)
        else -> stringResource(id = R.string.track_eta_waiting)
    }

    val routeStart = if (courierPing != null) GeoPoint(courierPing.lat, courierPing.lng) else pickup
    val routeUrl = if (routeStart != null && dropoff != null) {
        "https://www.google.com/maps/dir/${routeStart.lat},${routeStart.lng}/${dropoff.lat},${dropoff.lng}"
    } else {
        null
    }

    val (freshMsg, freshBad) = TrackFormatters.buildFreshness(courierPing, loaded.nowMillis)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("orders_real_track_card"),
        shape = RoundedCornerShape(16.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliMapBorder),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (!hasAnyPin) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(WasaliMapEmptyBg)
                        .padding(horizontal = 16.dp, vertical = 22.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(id = R.string.track_no_pin),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            lineHeight = 19.sp,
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
                    courier = courierPing,
                    userLoc = loaded.userLocation,
                    isWide = false,
                    geocodingService = geocodingService,
                    onRequestLocateMe = onRequestLocateMe,
                    onOpenPickupInMaps = {
                        if (pickup != null) {
                            onOpenUrl("https://www.google.com/maps?q=${pickup.lat},${pickup.lng}")
                        }
                    },
                    mapHeightOverride = 210.dp,
                    showOpenMapsPill = true,
                    showLocateMeControl = true,
                )
            }

            HorizontalDivider(thickness = 1.dp, color = WasaliMapFootBorder)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = etaText,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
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
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                                .testTag("orders_gmaps_route_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(id = R.string.track_route_gmaps),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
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
                        shape = RoundedCornerShape(9.dp),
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
                                fontSize = 11.sp,
                                lineHeight = 17.sp,
                                color = if (freshBad) WasaliRejectDarkInk else WasaliWarnInk,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                if (loaded.courier.isAssigned) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(WasaliPeach.copy(alpha = 0.55f))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(WasaliOrange),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_step_bike),
                                    contentDescription = null,
                                    tint = WasaliWhite,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = loaded.courier.name.ifBlank {
                                        stringResource(id = R.string.track_card_courier)
                                    },
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = WasaliNavy,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = loaded.courier.vehicle.ifBlank {
                                        stringResource(id = R.string.track_courier_veh)
                                    },
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.sp,
                                        color = WasaliGrey,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                            }
                        }

                        if (loaded.courier.phone.isNotBlank()) {
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(9.dp))
                                    .clickable { onDialPhone(loaded.courier.phone) }
                                    .testTag("orders_call_courier_btn"),
                                shape = RoundedCornerShape(9.dp),
                                color = WasaliPillGreenBg,
                                border = BorderStroke(1.dp, WasaliPillGreenBorder),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_phone),
                                        contentDescription = stringResource(id = R.string.track_btn_call),
                                        tint = WasaliPillGreenInk,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = stringResource(id = R.string.drv_call_short),
                                        style = TextStyle(
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp,
                                            color = WasaliPillGreenInk,
                                            platformStyle = NoPaddingPlatformTextStyle,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Real 4-step status rail synced directly to live order state and timestamps
            TrackStatusRail(
                loaded = loaded,
                isWide = false,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LiveOrderActionButtons(
    order: WasaliOrder,
    isMutating: Boolean,
    onAgreePrice: () -> Unit,
    onCancelOrder: () -> Unit,
    onTrackClick: () -> Unit,
    onPayClick: () -> Unit,
) {
    when {
        order.status == OrderStatus.PENDING_PRICE && order.price != null -> {
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OrderActionPrimaryButton(
                    text = stringResource(id = R.string.orders_btn_agree_price),
                    enabled = !isMutating,
                    testTag = "orders_agree_price_btn",
                    modifier = Modifier.weight(1f),
                    onClick = onAgreePrice,
                )
                OrderActionCancelButton(
                    text = stringResource(id = R.string.orders_btn_cancel),
                    enabled = !isMutating,
                    testTag = "orders_cancel_btn",
                    modifier = Modifier.weight(1f),
                    onClick = onCancelOrder,
                )
            }
        }

        order.status == OrderStatus.PENDING_PRICE && order.price == null -> {
            Spacer(modifier = Modifier.height(12.dp))
            OrderActionWaitPill(
                text = stringResource(id = R.string.orders_btn_wait_price),
            )
        }

        order.status == OrderStatus.AWAITING_PAYMENT -> {
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OrderActionPrimaryButton(
                    text = stringResource(
                        id = if (order.paymentMethod == "cash") {
                            R.string.orders_btn_confirm_cash
                        } else {
                            R.string.orders_btn_complete_pay
                        },
                    ),
                    enabled = !isMutating,
                    testTag = "orders_pay_or_cash_btn",
                    modifier = Modifier.weight(1f),
                    onClick = { if (order.paymentMethod == "cash") onTrackClick() else onPayClick() },
                )
                OrderActionCancelButton(
                    text = stringResource(id = R.string.orders_btn_cancel),
                    enabled = !isMutating,
                    testTag = "orders_cancel_btn",
                    modifier = Modifier.weight(1f),
                    onClick = onCancelOrder,
                )
            }
        }

        order.status == OrderStatus.PENDING_TRANSFER -> {
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OrderActionWaitPill(
                    text = stringResource(id = R.string.orders_btn_wait_transfer),
                    modifier = Modifier.weight(1f),
                )
                OrderActionNavyButton(
                    text = stringResource(id = R.string.orders_btn_see_status),
                    testTag = "orders_see_status_btn",
                    modifier = Modifier.weight(1f),
                    onClick = onTrackClick,
                )
            }
        }

        order.status.isTransit -> {
            Spacer(modifier = Modifier.height(12.dp))
            OrderActionNavyButton(
                text = stringResource(id = R.string.orders_btn_track),
                testTag = "orders_track_btn",
                modifier = Modifier.fillMaxWidth(),
                onClick = onTrackClick,
            )
        }
    }
}

@Composable
private fun OrderActionPrimaryButton(
    text: String,
    enabled: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd)))
            .alpha(if (enabled) 1f else 0.6f)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = WasaliWhite,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun OrderActionCancelButton(
    text: String,
    enabled: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .alpha(if (enabled) 1f else 0.6f)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = WasaliWhite,
        border = BorderStroke(1.5.dp, WasaliCancelBorder),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = WasaliPillRedInk,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun OrderActionNavyButton(
    text: String,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(WasaliNavy)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = WasaliWhite,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun OrderActionWaitPill(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = RoundedCornerShape(12.dp),
        color = WasaliPillYellowBg,
        border = BorderStroke(1.dp, WasaliPillYellowBorder),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp,
                    color = WasaliPillYellowInk,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun FinishedOrderRow(
    order: WasaliOrder,
    onClick: () -> Unit,
) {
    val isDelivered = order.status == OrderStatus.DELIVERED
    val timeText = WasaliFormatters.formatArabicClockTime(order.createdAtRaw).ifBlank {
        stringResource(id = R.string.orders_when_today)
    }
    val priceText = WasaliFormatters.moneyText(order.price).ifBlank { "—" }
    val badgeText = when (order.status) {
        OrderStatus.DELIVERED -> stringResource(id = R.string.orders_badge_done)
        OrderStatus.REJECTED -> stringResource(id = R.string.orders_badge_rejected)
        else -> stringResource(id = R.string.orders_badge_cancelled)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isDelivered) 1f else 0.92f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("orders_finished_row_${order.orderNo}"),
        shape = RoundedCornerShape(14.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(WasaliPeach),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_service_parcel),
                    contentDescription = null,
                    tint = WasaliOrange,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = order.title.ifBlank { "طلب" },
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
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = order.shortId,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            color = WasaliGrey2,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(WasaliMutedDot),
                    )
                    Text(
                        text = timeText,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            color = WasaliGrey2,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }
            Text(
                text = priceText,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
                maxLines = 1,
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (isDelivered) WasaliPillGreenBg else WasaliGreyBadgeBg,
            ) {
                Text(
                    text = badgeText,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = if (isDelivered) WasaliPillGreenInkLive else WasaliGrey2,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun PromoNewOrderCard(
    onNewOrderClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(WasaliPromoGradStart, WasaliPromoGradEnd)))
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(id = R.string.orders_promo_title),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = R.string.orders_promo_sub),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        color = WasaliPromoSubInk,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd)))
                        .clickable(onClick = onNewOrderClick)
                        .padding(horizontal = 14.dp)
                        .testTag("orders_promo_new_btn"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Text(
                            text = stringResource(id = R.string.orders_promo_cta),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = WasaliWhite,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.ic_plus),
                            contentDescription = null,
                            tint = WasaliWhite,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Image(
                painter = painterResource(id = R.drawable.hero_scooter),
                contentDescription = stringResource(id = R.string.cd_hero_scooter),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .width(116.dp)
                    .height(92.dp),
            )
        }
    }
}

private fun statusToneColors(status: OrderStatus): PillToneColors = when (status) {
    OrderStatus.PENDING_PRICE -> PillToneColors(
        bg = WasaliPillYellowBg,
        border = WasaliPillYellowBorder,
        ink = WasaliPillYellowInk,
        dot = WasaliPillYellowDot,
    )
    OrderStatus.AWAITING_PAYMENT -> PillToneColors(
        bg = WasaliPillOrangeBg,
        border = WasaliPillOrangeBorder,
        ink = WasaliPillOrangeInk,
        dot = WasaliOrange,
    )
    OrderStatus.PENDING_TRANSFER -> PillToneColors(
        bg = WasaliPillBlueBg,
        border = WasaliPillBlueBorder,
        ink = WasaliPillBlueInk,
        dot = WasaliPillBlueDot,
    )
    OrderStatus.CONFIRMED,
    OrderStatus.PREPARING,
    OrderStatus.PICKED_UP,
    OrderStatus.ON_THE_WAY,
    OrderStatus.ARRIVED,
    OrderStatus.DELIVERED -> PillToneColors(
        bg = WasaliPillGreenBg,
        border = WasaliPillGreenBorder,
        ink = WasaliPillGreenInk,
        dot = WasaliPillGreenDot,
    )
    OrderStatus.CANCELLED,
    OrderStatus.REJECTED -> PillToneColors(
        bg = WasaliPillRedBg,
        border = WasaliPillRedBorder,
        ink = WasaliPillRedInk,
        dot = WasaliPillRedDot,
    )
}

private fun orderPillText(status: OrderStatus): String = when (status) {
    OrderStatus.PENDING_PRICE -> "مستني الموافقة على السعر"
    OrderStatus.AWAITING_PAYMENT -> "مستني الدفع"
    OrderStatus.PENDING_TRANSFER -> "مستني تأكيد التحويل"
    OrderStatus.CONFIRMED -> "اتوافق عليه"
    OrderStatus.PREPARING, OrderStatus.PICKED_UP -> "الطلب اتحضر"
    OrderStatus.ON_THE_WAY -> "المندوب في الطريق"
    OrderStatus.ARRIVED -> "المندوب وصل"
    OrderStatus.DELIVERED -> "تم التسليم"
    OrderStatus.CANCELLED -> "ملغي"
    OrderStatus.REJECTED -> "مرفوض"
}

private fun orderStateTexts(status: OrderStatus): Pair<String, String> = when (status) {
    OrderStatus.PENDING_PRICE -> "مستني الموافقة على السعر" to "صاحب الشغل بيراجع الطلب ويحدد سعر التوصيل"
    OrderStatus.AWAITING_PAYMENT -> "الطلب اتوافق عليه" to "ادفع سعر التوصيل عشان المندوب يتحرك"
    OrderStatus.PENDING_TRANSFER -> "مستني تأكيد التحويل" to "هنراجع الصورة ونأكد التحويل خلال دقايق"
    OrderStatus.CONFIRMED -> "اتوافق عليه" to "المندوب في الطريق إليك"
    OrderStatus.PREPARING, OrderStatus.PICKED_UP -> "الطلب اتحضر" to "المندوب في الطريق إليك"
    OrderStatus.ON_THE_WAY -> "المندوب في الطريق" to "المندوب في الطريق إليك"
    OrderStatus.ARRIVED -> "المندوب وصل" to "المندوب وصل عند نقطة التسليم"
    OrderStatus.DELIVERED -> "تم التسليم" to "تم تسليم الطلب بنجاح"
    OrderStatus.CANCELLED -> "الطلب ملغي" to "لو حابب تطلب تاني اضغط طلب جديد"
    OrderStatus.REJECTED -> "الطلب مرفوض" to "لو حابب تطلب تاني اضغط طلب جديد"
}

@Composable
private fun paymentMethodArabic(method: String): String = when (method.lowercase()) {
    "cash" -> stringResource(id = R.string.orders_method_cash)
    "etisalat" -> stringResource(id = R.string.orders_method_etisalat)
    "vodafone" -> stringResource(id = R.string.orders_method_vodafone)
    "instapay" -> stringResource(id = R.string.orders_method_instapay)
    else -> stringResource(id = R.string.orders_method_pending)
}
