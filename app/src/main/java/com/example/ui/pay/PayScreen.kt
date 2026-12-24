package com.example.ui.pay

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PayMethodType
import com.example.ui.components.WasaliAutoRefreshEffect
import com.example.ui.components.WasaliLoadingView
import com.example.ui.components.WasaliPullToRefreshBox
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliWhite

@Composable
fun PayScreen(
    uiState: PayUiState,
    onPullRefresh: () -> Unit,
    onAutoRefresh: () -> Unit,
    onBackOrders: () -> Unit,
    onSelectRoute: (String) -> Unit,
    onSelectMethod: (PayMethodType) -> Unit,
    onAgreePrice: () -> Unit,
    onConfirmCash: () -> Unit,
    onSwitchToCash: () -> Unit,
    onReceiptUriPicked: (Context, android.net.Uri) -> Unit,
    onDeleteReceipt: () -> Unit,
    onSenderPhoneChange: (String) -> Unit,
    onSubmitTransfer: () -> Unit,
    onShowCopied: (Boolean) -> Unit,
    onShowGlobalNotice: (String) -> Unit,
    onNoticeConsumed: () -> Unit,
) {
    BackHandler { onBackOrders() }

    WasaliAutoRefreshEffect(
        intervalMs = 8_000L,
        key = uiState.requestedOrderNo,
        onRefresh = onAutoRefresh,
    )

    val context = LocalContext.current

    val noticeText = when (val n = uiState.notice) {
        is PayNotice.Resource -> if (n.arg != null) {
            stringResource(id = n.resId, n.arg)
        } else {
            stringResource(id = n.resId)
        }
        is PayNotice.Text -> n.message
        null -> null
    }

    LaunchedEffect(uiState.notice) {
        if (!noticeText.isNullOrBlank()) {
            onShowGlobalNotice(noticeText)
            onNoticeConsumed()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onReceiptUriPicked(context, uri)
        }
    }

    WasaliPullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onPullRefresh,
        modifier = Modifier
            .fillMaxSize()
            .background(WasaliWhite)
            .testTag("pay_screen"),
    ) {
        if (uiState.stage == PayStage.LOADING) {
            WasaliLoadingView(
                isFullScreen = false,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            )
            return@WasaliPullToRefreshBox
        }

        if (uiState.stage == PayStage.MISSING) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 48.dp)
                    .testTag("pay_missing_state"),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(id = R.string.pay_missing_title),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(id = R.string.pay_missing_desc),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            lineHeight = 22.sp,
                            color = WasaliGrey,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    PayGradientButton(
                        text = stringResource(id = R.string.pay_missing_cta),
                        enabled = true,
                        onClick = onBackOrders,
                        testTag = "pay_missing_cta_button",
                    )
                }
            }
            return@WasaliPullToRefreshBox
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                PayHeaderSection(
                    order = uiState.order,
                    isCashRoute = uiState.stage == PayStage.CASH || uiState.stage == PayStage.CASH_DONE,
                    onBack = onBackOrders,
                )

                if (!uiState.showOnlineForm && uiState.stage != PayStage.CASH) {
                    PayGateStatusBanner(
                        stage = uiState.stage,
                        priceFormatted = uiState.formattedPriceNum,
                    )
                }

                PayBannerAndActionsCard(
                    uiState = uiState,
                    onSelectRoute = onSelectRoute,
                    onAgreePrice = onAgreePrice,
                )

                if (uiState.stage == PayStage.CASH || uiState.stage == PayStage.CASH_DONE) {
                    PayCashCardSection(
                        uiState = uiState,
                        onConfirmCash = onConfirmCash,
                    )
                }

                if (uiState.showOnlineForm) {
                    PayOnlineFormSection(
                        uiState = uiState,
                        onSelectMethod = onSelectMethod,
                        onCopyNumber = { text ->
                            copyToClipboard(context, "wallet", text)
                            onShowCopied(false)
                        },
                        onCopyAmount = { text ->
                            copyToClipboard(context, "amount", text)
                            onShowCopied(true)
                        },
                        onPickScreenshot = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        onDeleteScreenshot = onDeleteReceipt,
                        onSenderPhoneChange = onSenderPhoneChange,
                        onSubmitTransfer = onSubmitTransfer,
                        onSwitchToCash = onSwitchToCash,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}
