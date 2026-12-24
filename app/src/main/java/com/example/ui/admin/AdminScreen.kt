package com.example.ui.admin

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.WasaliFormatters
import com.example.ui.components.WasaliAutoRefreshEffect
import com.example.ui.components.WasaliLoadingView
import com.example.ui.components.WasaliNoticeToast
import com.example.ui.components.WasaliPullToRefreshBox
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliCreamBg
import com.example.ui.theme.WasaliFieldBg
import com.example.ui.theme.WasaliGrey2
import com.example.ui.theme.WasaliInputBorder
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliOrdersCardBorder
import com.example.ui.theme.WasaliPlaceholder
import com.example.ui.theme.WasaliWhite
import kotlinx.coroutines.delay

@Composable
fun AdminRoot(
    adminViewModel: AdminViewModel,
    onSignedOut: () -> Unit,
) {
    val uiState by adminViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = uiState.currentTab != AdminTab.HOME) {
        adminViewModel.selectTab(AdminTab.HOME)
    }

    LaunchedEffect(uiState.noticeTrigger) {
        if (uiState.noticeMessage != null) {
            delay(3600L)
            adminViewModel.clearNotice()
        }
    }

    WasaliAutoRefreshEffect(intervalMs = 15_000L) {
        adminViewModel.refresh(userInitiated = false)
    }

    val openDialer: (String) -> Unit = { phone ->
        val clean = phone.filter { it.isDigit() || it == '+' }
        if (clean.isNotBlank()) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")))
            }
        }
    }

    val bellEmptyText = stringResource(id = R.string.adm_toast_bell_empty)
    val bellFmt = stringResource(
        id = R.string.adm_toast_bell_fmt,
        WasaliFormatters.toArabicDigits(uiState.stats.pendingPriceCount.toString()),
        WasaliFormatters.toArabicDigits(uiState.stats.pendingTransferCount.toString()),
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(WasaliCreamBg),
        containerColor = WasaliCreamBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AdminBottomBar(
                currentTab = uiState.currentTab,
                newOrdersCount = uiState.stats.pendingPriceCount,
                pendingTransfersCount = uiState.stats.pendingTransferCount,
                onSelectTab = adminViewModel::selectTab,
                onAddCourierClick = adminViewModel::openCreateCourierSheet,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(WasaliWhite, WasaliCreamBg, WasaliCreamBg),
                    ),
                )
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            if (uiState.isInitialLoading) {
                WasaliLoadingView()
            } else {
                WasaliPullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = { adminViewModel.refresh(userInitiated = true) },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp)
                            .align(Alignment.TopCenter),
                    ) {
                        AdminTopBar(
                            areaLabel = uiState.settingsForm.serviceArea,
                            adminName = uiState.adminFullName,
                            hasAlerts = uiState.stats.pendingPriceCount > 0 || uiState.stats.pendingTransferCount > 0,
                            onBellClick = {
                                val msg = if (uiState.stats.pendingPriceCount > 0 || uiState.stats.pendingTransferCount > 0) {
                                    bellFmt
                                } else {
                                    bellEmptyText
                                }
                                adminViewModel.showNotice(msg)
                            },
                            onAvatarClick = { adminViewModel.openManageSection(AdminManageSection.SETTINGS) },
                        )

                        AnimatedContent(
                            targetState = uiState.currentTab,
                            transitionSpec = {
                                (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                                    slideInVertically(tween(220, easing = FastOutSlowInEasing)) { it / 36 })
                                    .togetherWith(fadeOut(tween(150, easing = FastOutSlowInEasing)))
                            },
                            label = "admin_tab_transition",
                            modifier = Modifier.weight(1f),
                        ) { tab ->
                            when (tab) {
                                AdminTab.HOME -> AdminHomeTabContent(
                                    uiState = uiState,
                                    onSeeAllOrders = {
                                        adminViewModel.selectOrderFilter(AdminOrderFilter.NEW)
                                        adminViewModel.selectTab(AdminTab.ORDERS)
                                    },
                                    onSeeAllPayments = { adminViewModel.selectTab(AdminTab.PAYMENTS) },
                                    onOpenManage = adminViewModel::openManageSection,
                                    onSendPrice = { uuid, raw -> adminViewModel.sendOrderPrice(uuid, raw) },
                                    onCallCustomer = openDialer,
                                    onPreviewReceipt = adminViewModel::openReceiptPreview,
                                    onApproveProof = adminViewModel::approvePaymentProof,
                                    onRejectProof = adminViewModel::rejectPaymentProof,
                                )

                                AdminTab.ORDERS -> AdminOrdersTabContent(
                                    uiState = uiState,
                                    onSearchChange = adminViewModel::onSearchQueryChange,
                                    onFilterSelect = adminViewModel::selectOrderFilter,
                                    onSendPrice = { uuid, raw -> adminViewModel.sendOrderPrice(uuid, raw) },
                                    onCallCustomer = openDialer,
                                )

                                AdminTab.PAYMENTS -> AdminPaymentsTabContent(
                                    uiState = uiState,
                                    onSearchChange = adminViewModel::onSearchQueryChange,
                                    onPreviewReceipt = adminViewModel::openReceiptPreview,
                                    onApproveProof = adminViewModel::approvePaymentProof,
                                    onRejectProof = adminViewModel::rejectPaymentProof,
                                )

                                AdminTab.MANAGE -> AdminManageTabContent(
                                    uiState = uiState,
                                    onSelectSection = adminViewModel::openManageSection,
                                    onOpenCreateCourier = adminViewModel::openCreateCourierSheet,
                                    onUpdateSettings = adminViewModel::updateSettingsForm,
                                    onSaveSettings = adminViewModel::savePaymentSettings,
                                    onSignOut = { adminViewModel.signOut(onSignedOut) },
                                )
                            }
                        }
                    }
                }
            }

            WasaliNoticeToast(
                message = uiState.noticeMessage,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp),
            )
        }
    }

    if (uiState.showCreateCourierSheet) {
        AdminCreateCourierDialog(
            form = uiState.createCourierForm,
            onChange = adminViewModel::updateCreateCourierForm,
            onSubmit = adminViewModel::submitCreateCourier,
            onDismiss = adminViewModel::dismissCreateCourierSheet,
        )
    }

    val previewOrderId = uiState.previewReceiptOrderId
    val previewBitmap = previewOrderId?.let { uiState.receiptsByOrderId[it]?.bitmap }
    if (previewBitmap != null) {
        AdminReceiptPreviewDialog(
            bitmap = previewBitmap,
            onDismiss = adminViewModel::closeReceiptPreview,
        )
    }
}

@Composable
private fun AdminHomeTabContent(
    uiState: AdminUiState,
    onSeeAllOrders: () -> Unit,
    onSeeAllPayments: () -> Unit,
    onOpenManage: (AdminManageSection) -> Unit,
    onSendPrice: (String, String) -> Unit,
    onCallCustomer: (String) -> Unit,
    onPreviewReceipt: (String) -> Unit,
    onApproveProof: (String) -> Unit,
    onRejectProof: (String, String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            AdminHeroHeader(adminFirstName = uiState.adminFirstName)
        }

        item {
            AdminStatsRow(stats = uiState.stats)
        }

        item {
            AdminSectionHeader(
                title = stringResource(id = R.string.adm_sec_new_orders),
                badgeCount = uiState.newOrders.size,
                iconRes = R.drawable.ic_bag_orders,
                actionText = stringResource(id = R.string.adm_see_all),
                onActionClick = onSeeAllOrders,
            )
        }

        val previewOrders = uiState.newOrders.take(3)
        if (previewOrders.isEmpty()) {
            item {
                AdminEmptyCard(
                    text = stringResource(id = R.string.adm_ord_empty_new),
                    iconRes = R.drawable.ic_bag_orders,
                )
            }
        } else {
            itemsIndexed(previewOrders, key = { _, o -> o.uuid }) { idx, order ->
                AdminOrderCard(
                    order = order,
                    initiallyExpanded = idx == 0,
                    isPricing = order.uuid in uiState.pricingOrderUuids,
                    onSendPrice = { raw -> onSendPrice(order.uuid, raw) },
                    onCallCustomer = onCallCustomer,
                )
            }
        }

        item {
            AdminSectionHeader(
                title = stringResource(id = R.string.adm_sec_payments),
                badgeCount = uiState.pendingTransferOrders.size,
                iconRes = R.drawable.ic_wallet,
                actionText = stringResource(id = R.string.adm_see_all),
                onActionClick = onSeeAllPayments,
            )
        }

        val previewTransfers = uiState.pendingTransferOrders.take(2)
        if (previewTransfers.isEmpty()) {
            item {
                AdminEmptyCard(
                    text = stringResource(id = R.string.adm_pay_empty),
                    iconRes = R.drawable.ic_wallet,
                )
            }
        } else {
            itemsIndexed(previewTransfers, key = { _, o -> "pay_${o.uuid}" }) { _, order ->
                AdminPaymentProofCard(
                    order = order,
                    proof = uiState.pendingProofsByOrderId[order.uuid],
                    receiptState = uiState.receiptsByOrderId[order.uuid],
                    isBusy = order.uuid in uiState.busyProofIds,
                    onPreviewReceipt = { onPreviewReceipt(order.uuid) },
                    onApprove = { onApproveProof(order.uuid) },
                    onReject = { reason -> onRejectProof(order.uuid, reason) },
                )
            }
        }

        item {
            AdminSectionHeader(title = stringResource(id = R.string.adm_sec_quick))
        }

        item {
            AdminQuickManageStrip(
                onCouriersClick = { onOpenManage(AdminManageSection.COURIERS) },
                onCustomersClick = { onOpenManage(AdminManageSection.CUSTOMERS) },
                onPaymentsClick = onSeeAllPayments,
                onSettingsClick = { onOpenManage(AdminManageSection.SETTINGS) },
            )
        }
    }
}

@Composable
private fun AdminOrdersTabContent(
    uiState: AdminUiState,
    onSearchChange: (String) -> Unit,
    onFilterSelect: (AdminOrderFilter) -> Unit,
    onSendPrice: (String, String) -> Unit,
    onCallCustomer: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            AdminSearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchChange,
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OrderFilterPill(
                    label = stringResource(id = R.string.adm_filter_new),
                    selected = uiState.orderFilter == AdminOrderFilter.NEW,
                    onClick = { onFilterSelect(AdminOrderFilter.NEW) },
                    modifier = Modifier.weight(1f),
                )
                OrderFilterPill(
                    label = stringResource(id = R.string.adm_filter_active),
                    selected = uiState.orderFilter == AdminOrderFilter.ACTIVE,
                    onClick = { onFilterSelect(AdminOrderFilter.ACTIVE) },
                    modifier = Modifier.weight(1f),
                )
                OrderFilterPill(
                    label = stringResource(id = R.string.adm_filter_all),
                    selected = uiState.orderFilter == AdminOrderFilter.ALL,
                    onClick = { onFilterSelect(AdminOrderFilter.ALL) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        val list = uiState.filteredOrders
        if (list.isEmpty()) {
            item {
                AdminEmptyCard(
                    text = if (uiState.orderFilter == AdminOrderFilter.NEW && uiState.searchQuery.isBlank()) {
                        stringResource(id = R.string.adm_ord_empty_new)
                    } else {
                        stringResource(id = R.string.adm_ord_empty_all)
                    },
                    iconRes = R.drawable.ic_bag_orders,
                )
            }
        } else {
            itemsIndexed(list, key = { _, o -> o.uuid }) { idx, order ->
                AdminOrderCard(
                    order = order,
                    initiallyExpanded = idx == 0,
                    isPricing = order.uuid in uiState.pricingOrderUuids,
                    onSendPrice = { raw -> onSendPrice(order.uuid, raw) },
                    onCallCustomer = onCallCustomer,
                )
            }
        }
    }
}

@Composable
private fun AdminPaymentsTabContent(
    uiState: AdminUiState,
    onSearchChange: (String) -> Unit,
    onPreviewReceipt: (String) -> Unit,
    onApproveProof: (String) -> Unit,
    onRejectProof: (String, String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            AdminSectionHeader(
                title = stringResource(id = R.string.adm_sec_payments_long),
                badgeCount = uiState.pendingTransferOrders.size,
                iconRes = R.drawable.ic_wallet,
            )
        }
        item {
            AdminSearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchChange,
            )
        }

        val transfers = uiState.filteredPendingTransfers
        if (transfers.isEmpty()) {
            item {
                AdminEmptyCard(
                    text = stringResource(id = R.string.adm_pay_empty),
                    iconRes = R.drawable.ic_wallet,
                )
            }
        } else {
            itemsIndexed(transfers, key = { _, o -> o.uuid }) { _, order ->
                AdminPaymentProofCard(
                    order = order,
                    proof = uiState.pendingProofsByOrderId[order.uuid],
                    receiptState = uiState.receiptsByOrderId[order.uuid],
                    isBusy = order.uuid in uiState.busyProofIds,
                    onPreviewReceipt = { onPreviewReceipt(order.uuid) },
                    onApprove = { onApproveProof(order.uuid) },
                    onReject = { reason -> onRejectProof(order.uuid, reason) },
                )
            }
        }
    }
}

@Composable
private fun AdminManageTabContent(
    uiState: AdminUiState,
    onSelectSection: (AdminManageSection) -> Unit,
    onOpenCreateCourier: () -> Unit,
    onUpdateSettings: ((AdminSettingsForm) -> AdminSettingsForm) -> Unit,
    onSaveSettings: () -> Unit,
    onSignOut: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            AdminManageSectionTabs(
                selected = uiState.manageSection,
                onSelect = onSelectSection,
            )
        }

        item {
            when (uiState.manageSection) {
                AdminManageSection.COURIERS -> AdminCouriersCard(
                    couriers = uiState.couriers,
                    onAddClick = onOpenCreateCourier,
                )

                AdminManageSection.CUSTOMERS -> AdminCustomersCard(
                    customers = uiState.customers,
                    orders = uiState.orders,
                )

                AdminManageSection.SETTINGS -> AdminSettingsCard(
                    form = uiState.settingsForm,
                    onChange = onUpdateSettings,
                    onSave = onSaveSettings,
                    onSignOut = onSignOut,
                )
            }
        }
    }
}

@Composable
private fun AdminSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        leadingIcon = {
            Icon(
                painter = painterResource(id = R.drawable.ic_search),
                contentDescription = null,
                tint = WasaliGrey2,
                modifier = Modifier.size(18.dp),
            )
        },
        placeholder = {
            Text(
                text = stringResource(id = R.string.adm_search_hint),
                style = TextStyle(fontFamily = CairoFontFamily, fontSize = 12.5.sp, color = WasaliPlaceholder),
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = WasaliOrange,
            unfocusedBorderColor = WasaliInputBorder,
            focusedContainerColor = WasaliFieldBg,
            unfocusedContainerColor = WasaliWhite,
            focusedTextColor = WasaliNavy,
            unfocusedTextColor = WasaliNavy,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("admin_search_input"),
    )
}

@Composable
private fun OrderFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) WasaliOrange else WasaliWhite,
        border = BorderStroke(1.dp, if (selected) WasaliOrange else WasaliOrdersCardBorder),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                maxLines = 1,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (selected) WasaliWhite else WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
    }
}
