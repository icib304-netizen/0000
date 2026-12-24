package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.GeocodingService
import com.example.data.OrderKind
import com.example.data.WasaliRepository
import com.example.data.WasaliSupabaseClient
import com.example.ui.account.AccountModalMode
import com.example.ui.account.AccountScreen
import com.example.ui.account.AccountViewModel
import com.example.ui.admin.AdminRoot
import com.example.ui.admin.AdminViewModel
import com.example.ui.auth.AuthMode
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.AuthViewModel
import com.example.ui.components.WasaliBottomTabBar
import com.example.ui.components.WasaliEntryAnimationOverlay
import com.example.ui.components.WasaliNoticeToast
import com.example.ui.driver.DriverRoot
import com.example.ui.driver.DriverViewModel
import com.example.ui.home.HomeScreen
import com.example.ui.home.HomeViewModel
import com.example.ui.home.WasaliRoute
import com.example.ui.order.OrderScreen
import com.example.ui.order.OrderViewModel
import com.example.ui.orders.OrdersScreen
import com.example.ui.orders.OrdersViewModel
import com.example.ui.pay.PayScreen
import com.example.ui.pay.PayViewModel
import com.example.ui.theme.WasaliTheme
import com.example.ui.theme.WasaliWhite
import com.example.ui.track.TrackScreen
import com.example.ui.track.TrackViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = Color.WHITE,
                darkScrim = Color.WHITE,
            ),
        )

        val supabaseClient = WasaliSupabaseClient.getInstance(applicationContext)
        val repository = WasaliRepository(supabaseClient)
        val geocodingService = GeocodingService(applicationContext, supabaseClient)

        setContent {
            WasaliTheme {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = HomeViewModel.Factory(repository),
                )
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.Factory(repository),
                )
                val orderViewModel: OrderViewModel = viewModel(
                    factory = OrderViewModel.Factory(repository, geocodingService),
                )
                val ordersViewModel: OrdersViewModel = viewModel(
                    factory = OrdersViewModel.Factory(repository, geocodingService),
                )
                val trackViewModel: TrackViewModel = viewModel(
                    factory = TrackViewModel.Factory(repository, geocodingService),
                )
                val accountViewModel: AccountViewModel = viewModel(
                    factory = AccountViewModel.Factory(repository),
                )
                val payViewModel: PayViewModel = viewModel(
                    factory = PayViewModel.Factory(repository),
                )
                val driverViewModel: DriverViewModel = viewModel(
                    factory = DriverViewModel.Factory(repository, geocodingService),
                )
                val adminViewModel: AdminViewModel = viewModel(
                    factory = AdminViewModel.Factory(repository),
                )
                WasaliAppRoot(
                    repository = repository,
                    homeViewModel = homeViewModel,
                    authViewModel = authViewModel,
                    orderViewModel = orderViewModel,
                    ordersViewModel = ordersViewModel,
                    trackViewModel = trackViewModel,
                    accountViewModel = accountViewModel,
                    payViewModel = payViewModel,
                    driverViewModel = driverViewModel,
                    adminViewModel = adminViewModel,
                )
            }
        }
    }
}

@Composable
private fun WasaliAppRoot(
    repository: WasaliRepository,
    homeViewModel: HomeViewModel,
    authViewModel: AuthViewModel,
    orderViewModel: OrderViewModel,
    ordersViewModel: OrdersViewModel,
    trackViewModel: TrackViewModel,
    accountViewModel: AccountViewModel,
    payViewModel: PayViewModel,
    driverViewModel: DriverViewModel,
    adminViewModel: AdminViewModel,
) {
    var isAuthenticated by remember { mutableStateOf(repository.currentSession() != null) }
    var sessionRole by remember {
        mutableStateOf(repository.currentSession()?.role?.lowercase().orEmpty())
    }
    var showEntryOverlay by rememberSaveable { mutableStateOf(true) }
    val rootScale by animateFloatAsState(
        targetValue = if (showEntryOverlay) 0.97f else 1f,
        animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing),
        label = "root_entry_scale",
    )

    val homeUiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val orderUiState by orderViewModel.uiState.collectAsStateWithLifecycle()
    val ordersUiState by ordersViewModel.uiState.collectAsStateWithLifecycle()
    val trackUiState by trackViewModel.uiState.collectAsStateWithLifecycle()
    val accountUiState by accountViewModel.uiState.collectAsStateWithLifecycle()
    val payUiState by payViewModel.uiState.collectAsStateWithLifecycle()

    val rootBranch = when {
        !isAuthenticated -> "auth"
        sessionRole == "admin" -> "admin"
        sessionRole == "courier" || sessionRole == "driver" -> "driver"
        else -> "customer"
    }

    Box(modifier = Modifier.fillMaxSize().background(WasaliWhite)) {
        Box(modifier = Modifier.fillMaxSize().scale(rootScale)) {
            AnimatedContent(
                targetState = rootBranch,
                transitionSpec = {
                    (fadeIn(tween(340, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.985f, animationSpec = tween(340, easing = FastOutSlowInEasing)))
                        .togetherWith(fadeOut(tween(240, easing = FastOutSlowInEasing)))
                },
                label = "wasali_root_branch",
            ) { branch ->
                when (branch) {
                    "auth" -> {
                        AuthScreen(
                            uiState = authUiState,
                            onModeChange = authViewModel::switchMode,
                            onFullNameChanged = authViewModel::onFullNameChanged,
                            onIdentifierChanged = authViewModel::onIdentifierChanged,
                            onCourierCodeChanged = authViewModel::onCourierCodeChanged,
                            onPasswordChanged = authViewModel::onPasswordChanged,
                            onTogglePasswordVisibility = authViewModel::togglePasswordVisibility,
                            onSubmit = {
                                authViewModel.submit { session ->
                                    val normalizedRole = session.role.lowercase()
                                    sessionRole = normalizedRole
                                    if (normalizedRole == "admin") {
                                        adminViewModel.prepareInitialLoad()
                                    } else if (normalizedRole == "courier" || normalizedRole == "driver") {
                                        driverViewModel.prepareInitialLoad()
                                    } else {
                                        homeViewModel.prepareInitialLoad()
                                        ordersViewModel.refresh(userInitiated = false)
                                        accountViewModel.refresh()
                                    }
                                    isAuthenticated = true
                                }
                            },
                        )
                    }

                    "admin" -> {
                        AdminRoot(
                            adminViewModel = adminViewModel,
                            onSignedOut = {
                                authViewModel.switchMode(AuthMode.LOGIN)
                                sessionRole = ""
                                isAuthenticated = false
                            },
                        )
                    }

                    "driver" -> {
                        DriverRoot(
                            driverViewModel = driverViewModel,
                            onSignedOut = {
                                authViewModel.switchMode(AuthMode.COURIER)
                                sessionRole = ""
                                isAuthenticated = false
                            },
                        )
                    }

                    else -> {
                        var currentRoute by remember { mutableStateOf<WasaliRoute>(WasaliRoute.Home) }
                        var noticeMessage by remember { mutableStateOf<String?>(null) }
                        var noticeTrigger by remember { mutableStateOf(0) }

                        val noNotificationsText = stringResource(id = R.string.notice_no_notifications)

                        LaunchedEffect(noticeTrigger) {
                            if (noticeMessage != null) {
                                delay(4000L)
                                noticeMessage = null
                            }
                        }

                        Scaffold(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(WasaliWhite),
                            containerColor = WasaliWhite,
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            bottomBar = {
                                WasaliBottomTabBar(
                                    currentRoute = currentRoute,
                                    onSelectRoute = { route -> currentRoute = route },
                                )
                            },
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                                    .windowInsetsPadding(WindowInsets.statusBars),
                            ) {
                                AnimatedContent(
                                    targetState = currentRoute,
                                    transitionSpec = {
                                        (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                                            slideInVertically(tween(240, easing = FastOutSlowInEasing)) { it / 32 })
                                            .togetherWith(fadeOut(tween(170, easing = FastOutSlowInEasing)))
                                    },
                                    label = "wasali_customer_route",
                                ) { route ->
                                    when (route) {
                                        WasaliRoute.Home -> {
                                            HomeScreen(
                                                uiState = homeUiState,
                                                onPullRefresh = { homeViewModel.refresh(userInitiated = true) },
                                                onAutoRefresh = { homeViewModel.refresh(userInitiated = false) },
                                                onLocationClick = { currentRoute = WasaliRoute.Account },
                                                onBellClick = {
                                                    noticeMessage = noNotificationsText
                                                    noticeTrigger++
                                                },
                                                onAccountClick = { currentRoute = WasaliRoute.Account },
                                                onTrackClick = { orderNo ->
                                                    currentRoute = WasaliRoute.Track(orderNo)
                                                },
                                                onServiceClick = { kind ->
                                                    currentRoute = WasaliRoute.CreateOrder(kind)
                                                },
                                            )
                                        }

                                        WasaliRoute.Orders -> {
                                            LaunchedEffect(Unit) {
                                                ordersViewModel.refresh(userInitiated = false)
                                            }
                                            OrdersScreen(
                                                uiState = ordersUiState,
                                                geocodingService = ordersViewModel.geocodingService,
                                                onPullRefresh = { ordersViewModel.refresh(userInitiated = true) },
                                                onAutoRefresh = { ordersViewModel.refresh(userInitiated = false) },
                                                onBackHome = { currentRoute = WasaliRoute.Home },
                                                onCreateOrder = { kind -> currentRoute = WasaliRoute.CreateOrder(kind) },
                                                onOpenTrack = { orderNo -> currentRoute = WasaliRoute.Track(orderNo) },
                                                onOpenPay = { orderNo -> currentRoute = WasaliRoute.Pay(orderNo) },
                                                onAgreePrice = { order ->
                                                    ordersViewModel.agreePrice(
                                                        order = order,
                                                        onGoTrack = { no ->
                                                            homeViewModel.refresh()
                                                            currentRoute = WasaliRoute.Track(no)
                                                        },
                                                        onGoPay = { no ->
                                                            homeViewModel.refresh()
                                                            currentRoute = WasaliRoute.Pay(no)
                                                        },
                                                    )
                                                },
                                                onCancelOrder = { order ->
                                                    ordersViewModel.cancelOrder(order) {
                                                        homeViewModel.refresh()
                                                    }
                                                },
                                                onSeeAllClick = ordersViewModel::showSeeAllNotice,
                                                onLocatingUser = ordersViewModel::onLocatingUser,
                                                onUserLocationFound = ordersViewModel::onUserLocationFound,
                                                onUserLocationDenied = ordersViewModel::onUserLocationDenied,
                                                onShowGlobalNotice = { message ->
                                                    noticeMessage = message
                                                    noticeTrigger++
                                                },
                                                onNoticeConsumed = ordersViewModel::clearNotice,
                                            )
                                        }

                WasaliRoute.Account -> {
                    LaunchedEffect(Unit) {
                        accountViewModel.refresh(userInitiated = false)
                    }
                    AccountScreen(
                        uiState = accountUiState,
                        onPullRefresh = { accountViewModel.refresh(userInitiated = true) },
                        onAutoRefresh = { accountViewModel.refresh(userInitiated = false) },
                        onBackHome = { currentRoute = WasaliRoute.Home },
                        onOpenOrders = { currentRoute = WasaliRoute.Orders },
                        onOpenEditProfile = accountViewModel::openEditModal,
                        onOpenAddAddress = accountViewModel::openAddAddressModal,
                        onOpenLogoutConfirm = accountViewModel::openLogoutModal,
                        onDismissModal = accountViewModel::closeModal,
                        onDraftNameChange = accountViewModel::onDraftNameChange,
                        onDraftPhoneChange = accountViewModel::onDraftPhoneChange,
                        onDraftPlaceChange = accountViewModel::onDraftPlaceChange,
                        onDraftAddressLabelChange = accountViewModel::onDraftAddressLabelChange,
                        onDraftAddressDetailsChange = accountViewModel::onDraftAddressDetailsChange,
                        onConfirmModal = {
                            when (accountUiState.modalMode) {
                                AccountModalMode.EDIT_PROFILE -> accountViewModel.saveProfile {
                                    homeViewModel.refresh()
                                }
                                AccountModalMode.ADD_ADDRESS -> accountViewModel.saveNewAddress()
                                AccountModalMode.LOGOUT_CONFIRM -> accountViewModel.confirmSignOut {
                                    authViewModel.switchMode(AuthMode.LOGIN)
                                    sessionRole = ""
                                    currentRoute = WasaliRoute.Home
                                    isAuthenticated = false
                                }
                                null -> Unit
                            }
                        },
                        onShowGlobalNotice = { message ->
                            noticeMessage = message
                            noticeTrigger++
                        },
                        onNoticeConsumed = accountViewModel::clearNotice,
                    )
                }

                is WasaliRoute.Track -> {
                    LaunchedEffect(route.orderNo) {
                        trackViewModel.load(route.orderNo)
                    }
                    DisposableEffect(Unit) {
                        onDispose { trackViewModel.stopWatching() }
                    }
                    TrackScreen(
                        uiState = trackUiState,
                        geocodingService = trackViewModel.geocodingService,
                        onPullRefresh = { trackViewModel.refreshNow(userInitiated = true) },
                        onAutoRefresh = { trackViewModel.refreshNow(userInitiated = false) },
                        onBackOrders = { currentRoute = WasaliRoute.Orders },
                        onSelectOrder = { orderNo -> currentRoute = WasaliRoute.Track(orderNo) },
                        onCreateNewOrder = { currentRoute = WasaliRoute.CreateOrder(OrderKind.DELIVER) },
                        onOpenPay = { orderNo -> currentRoute = WasaliRoute.Pay(orderNo) },
                        onAgreePrice = {
                            trackViewModel.agreePrice(
                                onGoPay = { orderNo -> currentRoute = WasaliRoute.Pay(orderNo) },
                                onOrderMutated = {
                                    homeViewModel.refresh()
                                    ordersViewModel.refresh()
                                },
                            )
                        },
                        onRequestCancel = trackViewModel::requestCancel,
                        onDismissCancelConfirm = trackViewModel::dismissCancelConfirm,
                        onConfirmCancel = {
                            trackViewModel.confirmCancel {
                                homeViewModel.refresh()
                                ordersViewModel.refresh()
                            }
                        },
                        onLocatingUser = trackViewModel::onLocatingUser,
                        onUserLocationFound = trackViewModel::onUserLocationFound,
                        onUserLocationDenied = trackViewModel::onUserLocationDenied,
                        onShowGlobalNotice = { message ->
                            noticeMessage = message
                            noticeTrigger++
                        },
                        onNoticeConsumed = trackViewModel::clearNotice,
                    )
                }

                is WasaliRoute.Pay -> {
                    LaunchedEffect(route.orderNo) {
                        payViewModel.load(
                            orderNo = route.orderNo,
                            onRedirectOrders = { currentRoute = WasaliRoute.Orders },
                        )
                    }
                    PayScreen(
                        uiState = payUiState,
                        onPullRefresh = {
                            payViewModel.refreshNow(
                                userInitiated = true,
                                onRedirectOrders = { currentRoute = WasaliRoute.Orders },
                            )
                        },
                        onAutoRefresh = {
                            payViewModel.refreshNow(
                                userInitiated = false,
                                onRedirectOrders = { currentRoute = WasaliRoute.Orders },
                            )
                        },
                        onBackOrders = { currentRoute = WasaliRoute.Orders },
                        onSelectRoute = payViewModel::selectRoute,
                        onSelectMethod = payViewModel::selectMethod,
                        onAgreePrice = {
                            payViewModel.agreePrice(
                                onOrderMutated = {
                                    homeViewModel.refresh()
                                    ordersViewModel.refresh()
                                },
                                onNavigateTrack = { orderNo ->
                                    currentRoute = WasaliRoute.Track(orderNo)
                                },
                            )
                        },
                        onConfirmCash = {
                            payViewModel.confirmCashOrder(
                                onOrderMutated = {
                                    homeViewModel.refresh()
                                    ordersViewModel.refresh()
                                },
                                onNavigateTrack = { orderNo ->
                                    currentRoute = WasaliRoute.Track(orderNo)
                                },
                            )
                        },
                        onSwitchToCash = {
                            payViewModel.switchToCashFromOnline(
                                onOrderMutated = {
                                    homeViewModel.refresh()
                                    ordersViewModel.refresh()
                                },
                                onNavigateTrack = { orderNo ->
                                    currentRoute = WasaliRoute.Track(orderNo)
                                },
                            )
                        },
                        onReceiptUriPicked = payViewModel::onReceiptPicked,
                        onDeleteReceipt = payViewModel::clearReceipt,
                        onSenderPhoneChange = payViewModel::onSenderPhoneChange,
                        onSubmitTransfer = {
                            payViewModel.submitTransfer(
                                onOrderMutated = {
                                    homeViewModel.refresh()
                                    ordersViewModel.refresh()
                                },
                                onNavigateTrack = { orderNo ->
                                    currentRoute = WasaliRoute.Track(orderNo)
                                },
                            )
                        },
                        onShowCopied = payViewModel::showCopiedNotice,
                        onShowGlobalNotice = { message ->
                            noticeMessage = message
                            noticeTrigger++
                        },
                        onNoticeConsumed = payViewModel::clearNotice,
                    )
                }

                is WasaliRoute.CreateOrder -> {
                    LaunchedEffect(route.kind) {
                        orderViewModel.setInitialKind(route.kind)
                    }
                    OrderScreen(
                        uiState = orderUiState,
                        geocodingService = orderViewModel.geocodingService,
                        scopeLabel = stringResource(id = R.string.order_chip_default_scope),
                        onBack = { currentRoute = WasaliRoute.Home },
                        onSelectKind = orderViewModel::selectKind,
                        onSelectPayment = orderViewModel::selectPayment,
                        onPickupAddressChange = orderViewModel::onPickupAddressChange,
                        onPickupLandmarkChange = orderViewModel::onPickupLandmarkChange,
                        onPickupPhoneChange = orderViewModel::onPickupPhoneChange,
                        onPickupPhoneBlur = orderViewModel::onPickupPhoneBlur,
                        onItemTitleChange = orderViewModel::onItemTitleChange,
                        onNotesChange = orderViewModel::onNotesChange,
                        onDropoffAddressChange = orderViewModel::onDropoffAddressChange,
                        onDropoffLandmarkChange = orderViewModel::onDropoffLandmarkChange,
                        onDropoffPhoneChange = orderViewModel::onDropoffPhoneChange,
                        onDropoffPhoneBlur = orderViewModel::onDropoffPhoneBlur,
                        onOpenMap = orderViewModel::openMapDialog,
                        onCloseMap = orderViewModel::closeMapDialog,
                        onConfirmMapLocation = orderViewModel::confirmMapLocation,
                        onLocationDetecting = orderViewModel::onLocationDetecting,
                        onLocationPermissionDenied = orderViewModel::onLocationPermissionDenied,
                        onLocationFailed = orderViewModel::onLocationFailed,
                        onAutoLocationFix = orderViewModel::onAutoLocationFix,
                        onSubmitClick = { pickupLbl, itemLbl, dropoffLbl, dropoffPhoneLbl ->
                            orderViewModel.submitOrder(
                                pickupLabel = pickupLbl,
                                itemLabel = itemLbl,
                                dropoffLabel = dropoffLbl,
                                dropoffPhoneLabel = dropoffPhoneLbl,
                                onCreated = { orderNo ->
                                    homeViewModel.refresh()
                                    currentRoute = WasaliRoute.Track(orderNo)
                                },
                            )
                        },
                        onShowGlobalNotice = { message ->
                            noticeMessage = message
                            noticeTrigger++
                        },
                        onNoticeConsumed = orderViewModel::clearNotice,
                    )
                                        }
                                    }
                                }

                                WasaliNoticeToast(
                                    message = noticeMessage,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 14.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        WasaliEntryAnimationOverlay(
            visible = showEntryOverlay,
            onFinished = { showEntryOverlay = false },
        )
    }
}
