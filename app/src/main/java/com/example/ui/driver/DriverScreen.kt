package com.example.ui.driver

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.R
import com.example.data.WasaliFormatters
import com.example.ui.components.WasaliAutoRefreshEffect
import com.example.ui.components.WasaliLoadingView
import com.example.ui.components.WasaliNoticeToast
import com.example.ui.components.WasaliPullToRefreshBox
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliCreamBg
import com.example.ui.theme.WasaliDividerSoft
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliLocBtnBg
import com.example.ui.theme.WasaliLocBtnBorder
import com.example.ui.theme.WasaliLocBtnInk
import com.example.ui.theme.WasaliLogoutBorder
import com.example.ui.theme.WasaliLogoutInk
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliOrdersCardBorder
import com.example.ui.theme.WasaliPeach
import com.example.ui.theme.WasaliPillGreenInk
import com.example.ui.theme.WasaliPillRedInk
import com.example.ui.theme.WasaliShadowWarm
import com.example.ui.theme.WasaliWhite
import com.example.ui.track.fetchFullDeviceLocation
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Composable
fun DriverRoot(
    driverViewModel: DriverViewModel,
    onSignedOut: () -> Unit,
) {
    val uiState by driverViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var toastMessage by remember { mutableStateOf<String?>(null) }
    var toastTrigger by remember { mutableStateOf(0) }

    val resolvedNotice = when (uiState.notice) {
        DriverNotice.AVAIL_ON -> stringResource(id = R.string.drv_toast_avail_on)
        DriverNotice.AVAIL_OFF -> stringResource(id = R.string.drv_toast_avail_off)
        DriverNotice.BELL_NOTE -> stringResource(id = R.string.drv_toast_bell_note)
        DriverNotice.SHARE_ON -> stringResource(id = R.string.drv_toast_share_on)
        DriverNotice.SHARE_OFF -> stringResource(id = R.string.drv_toast_share_off)
        DriverNotice.LOC_PERM_DENIED -> stringResource(id = R.string.drv_toast_loc_perm_denied)
        DriverNotice.LOC_RLS_OFF -> stringResource(id = R.string.drv_toast_loc_rls_off)
        DriverNotice.LOC_PUSH_FAILED -> stringResource(id = R.string.drv_toast_loc_push_failed)
        DriverNotice.ORDER_COPIED -> stringResource(id = R.string.drv_toast_order_copied)
        DriverNotice.ACCEPTED -> stringResource(id = R.string.drv_toast_accepted)
        DriverNotice.STEP_PREPARING -> stringResource(id = R.string.drv_toast_step_preparing)
        DriverNotice.STEP_ON_THE_WAY -> stringResource(id = R.string.drv_toast_step_on_the_way)
        DriverNotice.STEP_ARRIVED -> stringResource(id = R.string.drv_toast_step_arrived)
        DriverNotice.STEP_DELIVERED -> stringResource(id = R.string.drv_toast_step_delivered)
        DriverNotice.ERR_NOT_APPROVED_YET -> stringResource(id = R.string.err_not_approved_yet)
        DriverNotice.ERR_SESSION_OLD -> stringResource(id = R.string.order_err_session_old)
        DriverNotice.ERR_STATUS_CHANGED -> stringResource(id = R.string.order_err_status_changed)
        DriverNotice.ERR_ACCEPT_FAILED -> stringResource(
            id = R.string.drv_toast_accept_failed,
            uiState.noticeRaw.ifBlank { stringResource(id = R.string.order_err_generic) },
        )
        DriverNotice.ERR_STEP_FAILED -> stringResource(
            id = R.string.drv_toast_step_failed,
            uiState.noticeRaw.ifBlank { stringResource(id = R.string.order_err_generic) },
        )
        DriverNotice.ERR_SERVER_ARABIC -> uiState.noticeRaw.ifBlank {
            stringResource(id = R.string.order_err_generic)
        }
        DriverNotice.ERR_GENERIC -> stringResource(id = R.string.order_err_generic)
        null -> null
    }

    LaunchedEffect(uiState.notice, uiState.noticeRaw) {
        if (!resolvedNotice.isNullOrBlank()) {
            toastMessage = resolvedNotice
            toastTrigger++
            driverViewModel.clearNotice()
        }
    }

    LaunchedEffect(toastTrigger) {
        if (toastMessage != null) {
            delay(3000L)
            toastMessage = null
        }
    }

    // Continuous 8-second live server polling
    WasaliAutoRefreshEffect(
        intervalMs = 8_000L,
        key = uiState.currentOrder?.uuid,
        onRefresh = { driverViewModel.refresh(userInitiated = false) },
    )

    val hasLocationPermission: () -> Boolean = remember(context) {
        {
            val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
            val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
            fine || coarse
        }
    }

    val pushOnce: () -> Unit = remember(context, driverViewModel) {
        {
            if (hasLocationPermission()) {
                fetchFullDeviceLocation(
                    context = context,
                    onSuccess = { fix -> driverViewModel.pushDeviceLocation(fix) },
                    onFailure = { driverViewModel.onLocationPermissionDenied() },
                )
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            pushOnce()
        } else {
            driverViewModel.onLocationPermissionDenied()
        }
    }

    val requestLocationPermission = remember(permissionLauncher) {
        {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        }
    }

    // Live 20-second GPS push loop whenever location sharing is ON and there is a live order
    val activeOrderUuid = uiState.currentOrder?.uuid
    LaunchedEffect(lifecycleOwner, uiState.isLocationSharing, activeOrderUuid) {
        if (!uiState.isLocationSharing || activeOrderUuid.isNullOrBlank()) return@LaunchedEffect
        if (!hasLocationPermission()) {
            requestLocationPermission()
            return@LaunchedEffect
        }
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (isActive) {
                pushOnce()
                delay(20_000L)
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
        { rawPhone: String ->
            val cleaned = rawPhone.filter { it.isDigit() || it == '+' }
            if (cleaned.isNotBlank()) {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned")))
                }
            }
            Unit
        }
    }

    val copyOrderNo = remember(context, driverViewModel) {
        { orderNo: String ->
            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cb?.setPrimaryClip(ClipData.newPlainText("Wasali Order", orderNo))
            driverViewModel.onOrderNumberCopied()
        }
    }

    if (uiState.selectedTab != DriverTab.ORDERS) {
        BackHandler {
            driverViewModel.selectTab(DriverTab.ORDERS)
        }
    }

    uiState.selectedDoneOrder?.let { selected ->
        DriverOrderDetailDialog(
            order = selected,
            onDismiss = driverViewModel::dismissDoneOrderDetails,
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(WasaliWhite),
        containerColor = WasaliWhite,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            DriverBottomNavBar(
                selectedTab = uiState.selectedTab,
                onSelectTab = driverViewModel::selectTab,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                DriverTopBar(
                    driverName = uiState.account.fullName,
                    isAvailable = uiState.isAvailable,
                    unreadCount = uiState.unreadNotificationsCount,
                    onToggleAvailability = driverViewModel::toggleAvailability,
                    onBellClick = driverViewModel::onBellClick,
                    onAccountClick = { driverViewModel.selectTab(DriverTab.ACCOUNT) },
                )

                HorizontalDivider(thickness = 1.dp, color = WasaliDividerSoft)

                if (uiState.isInitialLoading) {
                    WasaliLoadingView(isFullScreen = true)
                } else {
                    WasaliPullToRefreshBox(
                        isRefreshing = uiState.isRefreshing,
                        onRefresh = { driverViewModel.refresh(userInitiated = true) },
                        modifier = Modifier
                            .fillMaxSize()
                            .background(WasaliCreamBg),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(scrollState)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 1120.dp),
                            ) {
                                val isWide = maxWidth >= 680.dp
                                AnimatedContent(
                                    targetState = uiState.selectedTab,
                                    transitionSpec = {
                                        (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                                            slideInVertically(tween(220, easing = FastOutSlowInEasing)) { it / 36 })
                                            .togetherWith(fadeOut(tween(160, easing = FastOutSlowInEasing)))
                                    },
                                    label = "driver_tab_transition",
                                ) { tab ->
                                    when (tab) {
                                        DriverTab.ORDERS -> DriverOrdersDashboard(
                                            uiState = uiState,
                                            isWide = isWide,
                                            geocodingService = driverViewModel.geocodingService,
                                            onCopyOrderNo = copyOrderNo,
                                            onToggleShare = {
                                                driverViewModel.toggleLocationSharing(
                                                    hasPermission = hasLocationPermission(),
                                                    onNeedPermission = requestLocationPermission,
                                                )
                                            },
                                            onOpenUrl = openExternalUrl,
                                            onDialPhone = dialPhone,
                                            onAdvanceStep = driverViewModel::advanceOrderStep,
                                            onAcceptOrder = driverViewModel::acceptOrder,
                                            onDoneOrderClick = driverViewModel::openDoneOrderDetails,
                                            onJumpIncoming = {
                                                coroutineScope.launch {
                                                    scrollState.animateScrollTo(scrollState.maxValue / 2)
                                                }
                                            },
                                        )

                                        DriverTab.CURRENT -> DriverCurrentFocusedTab(
                                            uiState = uiState,
                                            isWide = isWide,
                                            geocodingService = driverViewModel.geocodingService,
                                            onCopyOrderNo = copyOrderNo,
                                            onToggleShare = {
                                                driverViewModel.toggleLocationSharing(
                                                    hasPermission = hasLocationPermission(),
                                                    onNeedPermission = requestLocationPermission,
                                                )
                                            },
                                            onOpenUrl = openExternalUrl,
                                            onDialPhone = dialPhone,
                                            onAdvanceStep = driverViewModel::advanceOrderStep,
                                            onBackToOrders = { driverViewModel.selectTab(DriverTab.ORDERS) },
                                        )

                                        DriverTab.EARNINGS -> DriverEarningsTab(
                                            uiState = uiState,
                                            isWide = isWide,
                                            onDoneOrderClick = driverViewModel::openDoneOrderDetails,
                                        )

                                        DriverTab.ACCOUNT -> DriverAccountTab(
                                            uiState = uiState,
                                            onBackToOrders = { driverViewModel.selectTab(DriverTab.ORDERS) },
                                            onToggleAvailability = driverViewModel::toggleAvailability,
                                            onSignOut = { driverViewModel.signOut(onSignedOut) },
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }

            WasaliNoticeToast(
                message = toastMessage,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp),
            )
        }
    }
}

@Composable
private fun DriverOrdersDashboard(
    uiState: DriverUiState,
    isWide: Boolean,
    geocodingService: com.example.data.GeocodingService,
    onCopyOrderNo: (String) -> Unit,
    onToggleShare: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onDialPhone: (String) -> Unit,
    onAdvanceStep: (com.example.data.OrderStatus) -> Unit,
    onAcceptOrder: (com.example.data.WasaliOrder) -> Unit,
    onDoneOrderClick: (com.example.data.WasaliOrder) -> Unit,
    onJumpIncoming: () -> Unit,
) {
    val firstName = uiState.account.fullName.trim().split(" ").firstOrNull().orEmpty()
    val greeting = if (firstName.isNotBlank() && firstName != "مندوب") {
        stringResource(id = R.string.drv_hello_fmt, firstName)
    } else {
        stringResource(id = R.string.drv_hello_fallback)
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = stringResource(id = R.string.drv_title),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (isWide) 25.sp else 22.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            Text(
                text = greeting,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    color = WasaliGrey,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }

        DriverStatsStrip(
            doneCount = uiState.doneCount,
            todayEarnings = uiState.todayEarnings,
            cashOnHand = uiState.cashOnHand,
            isWide = isWide,
        )

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1.25f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DriverCurrentOrderCard(
                        order = uiState.currentOrder,
                        isWide = isWide,
                        isLocationSharing = uiState.isLocationSharing,
                        courierPing = uiState.lastCourierPing,
                        updatingStep = uiState.updatingStep,
                        geocodingService = geocodingService,
                        onCopyOrderNo = onCopyOrderNo,
                        onToggleShare = onToggleShare,
                        onOpenUrl = onOpenUrl,
                        onDialPhone = onDialPhone,
                        onAdvanceStep = onAdvanceStep,
                        onJumpIncoming = onJumpIncoming,
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    DriverIncomingListSection(
                        uiState = uiState,
                        onAcceptOrder = onAcceptOrder,
                    )
                    DriverDoneListSection(
                        uiState = uiState,
                        onDoneOrderClick = onDoneOrderClick,
                    )
                }
            }
        } else {
            DriverCurrentOrderCard(
                order = uiState.currentOrder,
                isWide = isWide,
                isLocationSharing = uiState.isLocationSharing,
                courierPing = uiState.lastCourierPing,
                updatingStep = uiState.updatingStep,
                geocodingService = geocodingService,
                onCopyOrderNo = onCopyOrderNo,
                onToggleShare = onToggleShare,
                onOpenUrl = onOpenUrl,
                onDialPhone = onDialPhone,
                onAdvanceStep = onAdvanceStep,
                onJumpIncoming = onJumpIncoming,
            )
            DriverIncomingListSection(
                uiState = uiState,
                onAcceptOrder = onAcceptOrder,
            )
            DriverDoneListSection(
                uiState = uiState,
                onDoneOrderClick = onDoneOrderClick,
            )
        }
    }
}

@Composable
private fun DriverIncomingListSection(
    uiState: DriverUiState,
    onAcceptOrder: (com.example.data.WasaliOrder) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.drv_incoming_title),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(WasaliOrange, RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = WasaliFormatters.toArabicDigits(uiState.incomingOrders.size.toString()),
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

            if (uiState.incomingOrders.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = WasaliPeach,
                ) {
                    Text(
                        text = stringResource(id = R.string.drv_incoming_badge_new),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = WasaliOrange,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }
        }

        if (uiState.incomingOrders.isEmpty()) {
            DriverEmptySectionCard(
                iconRes = R.drawable.ic_service_parcel,
                iconTint = WasaliOrange,
                iconBg = WasaliPeach,
                title = stringResource(id = R.string.drv_incoming_empty_title),
                subtitle = stringResource(id = R.string.drv_incoming_empty_sub),
            )
        } else {
            uiState.incomingOrders.forEach { order ->
                DriverIncomingOrderCard(
                    order = order,
                    isAccepting = uiState.acceptingOrderUuid == order.uuid,
                    onAccept = { onAcceptOrder(order) },
                )
            }
        }
    }
}

@Composable
private fun DriverDoneListSection(
    uiState: DriverUiState,
    onDoneOrderClick: (com.example.data.WasaliOrder) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(id = R.string.drv_done_title),
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.5.sp,
                color = WasaliNavy,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
        )

        if (uiState.deliveredOrders.isEmpty()) {
            DriverEmptySectionCard(
                iconRes = R.drawable.ic_step_check,
                iconTint = WasaliPillGreenInk,
                iconBg = com.example.ui.theme.WasaliPillGreenBg,
                title = stringResource(id = R.string.drv_done_empty_title),
                subtitle = stringResource(id = R.string.drv_done_empty_sub),
            )
        } else {
            uiState.deliveredOrders.forEach { order ->
                DriverDoneOrderCard(
                    order = order,
                    onClick = { onDoneOrderClick(order) },
                )
            }
        }
    }
}

@Composable
private fun DriverCurrentFocusedTab(
    uiState: DriverUiState,
    isWide: Boolean,
    geocodingService: com.example.data.GeocodingService,
    onCopyOrderNo: (String) -> Unit,
    onToggleShare: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onDialPhone: (String) -> Unit,
    onAdvanceStep: (com.example.data.OrderStatus) -> Unit,
    onBackToOrders: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(id = R.string.drv_current_title),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onBackToOrders)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(id = R.string.drv_acc_back),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = WasaliOrange,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
        }

        DriverCurrentOrderCard(
            order = uiState.currentOrder,
            isWide = isWide,
            isLocationSharing = uiState.isLocationSharing,
            courierPing = uiState.lastCourierPing,
            updatingStep = uiState.updatingStep,
            geocodingService = geocodingService,
            onCopyOrderNo = onCopyOrderNo,
            onToggleShare = onToggleShare,
            onOpenUrl = onOpenUrl,
            onDialPhone = onDialPhone,
            onAdvanceStep = onAdvanceStep,
            onJumpIncoming = onBackToOrders,
        )
    }
}

@Composable
private fun DriverEarningsTab(
    uiState: DriverUiState,
    isWide: Boolean,
    onDoneOrderClick: (com.example.data.WasaliOrder) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = stringResource(id = R.string.drv_earnings_title),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            Text(
                text = stringResource(id = R.string.drv_earnings_sub),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = WasaliGrey,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }

        DriverStatsStrip(
            doneCount = uiState.doneCount,
            todayEarnings = uiState.todayEarnings,
            cashOnHand = uiState.cashOnHand,
            isWide = isWide,
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = WasaliWhite,
            border = BorderStroke(1.dp, WasaliOrdersCardBorder),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.drv_earnings_total_done),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Text(
                    text = WasaliFormatters.moneyText(uiState.totalEarningsAllTime),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = WasaliPillGreenInk,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
        }

        Text(
            text = stringResource(id = R.string.drv_earnings_history_title),
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.5.sp,
                color = WasaliNavy,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
        )

        if (uiState.deliveredOrders.isEmpty()) {
            DriverEmptySectionCard(
                iconRes = R.drawable.ic_step_check,
                iconTint = WasaliPillGreenInk,
                iconBg = com.example.ui.theme.WasaliPillGreenBg,
                title = stringResource(id = R.string.drv_done_empty_title),
                subtitle = stringResource(id = R.string.drv_done_empty_sub),
            )
        } else {
            uiState.deliveredOrders.forEach { order ->
                DriverDoneOrderCard(
                    order = order,
                    onClick = { onDoneOrderClick(order) },
                )
            }
        }
    }
}

@Composable
private fun DriverAccountTab(
    uiState: DriverUiState,
    onBackToOrders: () -> Unit,
    onToggleAvailability: () -> Unit,
    onSignOut: () -> Unit,
) {
    val account = uiState.account
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(20.dp), ambientColor = WasaliShadowWarm, spotColor = WasaliShadowWarm)
            .testTag("driver_account_card"),
        shape = RoundedCornerShape(20.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.drv_acc_title),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onBackToOrders)
                        .padding(horizontal = 6.dp)
                        .testTag("driver_account_back_btn"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(id = R.string.drv_acc_back),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = WasaliOrange,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }

            DriverAccountInfoRow(
                label = stringResource(id = R.string.drv_acc_lbl_name),
                value = account.fullName,
            )
            HorizontalDivider(thickness = 1.dp, color = WasaliDividerSoft)

            DriverAccountInfoRow(
                label = stringResource(id = R.string.drv_acc_lbl_phone),
                value = account.phone.ifBlank { "—" },
                forceLtrValue = true,
            )
            HorizontalDivider(thickness = 1.dp, color = WasaliDividerSoft)

            DriverAccountInfoRow(
                label = stringResource(id = R.string.drv_acc_lbl_code),
                value = account.code,
                forceLtrValue = true,
            )
            HorizontalDivider(thickness = 1.dp, color = WasaliDividerSoft)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.drv_acc_lbl_status),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Text(
                    text = stringResource(
                        id = if (account.active) R.string.drv_acc_status_open else R.string.drv_acc_status_suspended,
                    ),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = if (account.active) WasaliPillGreenInk else WasaliPillRedInk,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
            HorizontalDivider(thickness = 1.dp, color = WasaliDividerSoft)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(id = R.string.drv_acc_lbl_receive),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = WasaliGrey,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    Text(
                        text = stringResource(
                            id = if (uiState.isAvailable) R.string.drv_avail_on_title else R.string.drv_avail_off_title,
                        ),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = if (uiState.isAvailable) WasaliPillGreenInk else WasaliGrey,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleAvailability)
                        .testTag("driver_account_avail_toggle"),
                    shape = RoundedCornerShape(10.dp),
                    color = WasaliLocBtnBg,
                    border = BorderStroke(1.dp, WasaliLocBtnBorder),
                ) {
                    Text(
                        text = stringResource(id = R.string.drv_acc_toggle_btn),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            color = WasaliLocBtnInk,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }

            Text(
                text = stringResource(id = R.string.drv_acc_hint),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    lineHeight = 19.sp,
                    color = WasaliGrey,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
                modifier = Modifier.padding(top = 6.dp, bottom = 14.dp),
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = !uiState.signingOut, onClick = onSignOut)
                    .testTag("driver_sign_out_btn"),
                shape = RoundedCornerShape(12.dp),
                color = WasaliWhite,
                border = BorderStroke(1.5.dp, WasaliLogoutBorder),
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (uiState.signingOut) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = WasaliLogoutInk,
                        )
                    } else {
                        Text(
                            text = stringResource(id = R.string.drv_acc_sign_out),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = WasaliLogoutInk,
                                textAlign = TextAlign.Center,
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
private fun DriverAccountInfoRow(
    label: String,
    value: String,
    forceLtrValue: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = WasaliGrey,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
        )
        if (forceLtrValue) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = value,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
        } else {
            Text(
                text = value,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
    }
}
