package com.example.ui.pay

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PayMethodType
import com.example.data.PaymentSettings
import com.example.data.WasaliOrder
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliCardBorder
import com.example.ui.theme.WasaliCreamBg
import com.example.ui.theme.WasaliDashedDivider
import com.example.ui.theme.WasaliGradEnd
import com.example.ui.theme.WasaliGradMid
import com.example.ui.theme.WasaliGradStart
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliGrey2
import com.example.ui.theme.WasaliHoursClock
import com.example.ui.theme.WasaliInputBorder
import com.example.ui.theme.WasaliLine
import com.example.ui.theme.WasaliLocBtnBg
import com.example.ui.theme.WasaliLocBtnBorder
import com.example.ui.theme.WasaliLocBtnInk
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliOrdersCardBorder
import com.example.ui.theme.WasaliPeach
import com.example.ui.theme.WasaliPeach2
import com.example.ui.theme.WasaliPillGreenBg
import com.example.ui.theme.WasaliPillGreenBorder
import com.example.ui.theme.WasaliPillGreenDot
import com.example.ui.theme.WasaliPillGreenInk
import com.example.ui.theme.WasaliPillGreenInkLive
import com.example.ui.theme.WasaliPillRedInk
import com.example.ui.theme.WasaliPillYellowBg
import com.example.ui.theme.WasaliPillYellowBorder
import com.example.ui.theme.WasaliPillYellowInk
import com.example.ui.theme.WasaliPlaceholder
import com.example.ui.theme.WasaliRejectBg
import com.example.ui.theme.WasaliRejectBorder
import com.example.ui.theme.WasaliRejectDarkInk
import com.example.ui.theme.WasaliShadowWarm
import com.example.ui.theme.WasaliTrackShadow
import com.example.ui.theme.WasaliWarnInk
import com.example.ui.theme.WasaliWhite

@Composable
internal fun PayHeaderSection(
    order: WasaliOrder?,
    isCashRoute: Boolean,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("pay_back_button"),
                shape = CircleShape,
                color = WasaliWhite,
                border = BorderStroke(1.dp, WasaliLine),
                onClick = onBack,
            ) {
                Box(
                    modifier = Modifier.size(44.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_right),
                        contentDescription = stringResource(id = R.string.cd_back),
                        tint = WasaliNavy,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = R.string.pay_title),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        lineHeight = 30.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Text(
                    text = stringResource(
                        id = if (isCashRoute) R.string.pay_sub_cash else R.string.pay_sub_online,
                    ),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pay_order_chip"),
            shape = RoundedCornerShape(999.dp),
            color = WasaliWhite,
            border = BorderStroke(1.dp, WasaliLine),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_bag_orders),
                    contentDescription = null,
                    tint = WasaliOrange,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                val chipLabel = if (order != null) {
                    stringResource(
                        id = R.string.pay_chip_fmt,
                        order.shortId,
                        order.pickupAddress,
                    )
                } else {
                    stringResource(id = R.string.pay_chip_reading)
                }
                Text(
                    text = chipLabel,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
internal fun PayBannerAndActionsCard(
    uiState: PayUiState,
    onSelectRoute: (String) -> Unit,
    onAgreePrice: () -> Unit,
) {
    val priceFormatted = uiState.formattedPriceNum.ifBlank { "—" }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (uiState.showBanner) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pay_approved_banner"),
                shape = RoundedCornerShape(18.dp),
                color = WasaliPillGreenBg,
                border = BorderStroke(1.dp, WasaliPillGreenBorder),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(WasaliPillGreenDot),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_step_check),
                                contentDescription = null,
                                tint = WasaliWhite,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.pay_banner_title),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.5.sp,
                                    color = WasaliPillGreenInk,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                            Text(
                                text = stringResource(id = R.string.pay_banner_sub),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = WasaliPillGreenInk.copy(alpha = 0.85f),
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WasaliWhite,
                            border = BorderStroke(1.dp, WasaliPillGreenBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = stringResource(id = R.string.pay_banner_price_lbl),
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = WasaliPillGreenInk,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                                Text(
                                    text = "$priceFormatted ج.م",
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = WasaliPillGreenInkLive,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                            }
                        }
                    }

                    if (uiState.showRouteChooser) {
                        PayRouteToggleRow(
                            routeNow = uiState.routeNow,
                            cashEnabled = uiState.settings?.cashEnabled != false,
                            onSelectRoute = onSelectRoute,
                        )
                    }

                    if (uiState.stage == PayStage.REJECTED) {
                        val reason = uiState.order?.rejectionReason?.trim().orEmpty()
                            .ifBlank { "من غير سبب مسجل" }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WasaliRejectBg,
                            border = BorderStroke(1.dp, WasaliRejectBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pay_rejected_banner"),
                        ) {
                            Text(
                                text = stringResource(id = R.string.pay_rejected_prefix, reason),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    color = WasaliRejectDarkInk,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }

                    if (uiState.stage == PayStage.AGREE || uiState.stage == PayStage.PAY) {
                        val btnRes = if (uiState.stage == PayStage.PAY) {
                            R.string.pay_agree_btn_pay
                        } else {
                            R.string.pay_agree_btn_continue
                        }
                        PayGradientButton(
                            text = stringResource(id = btnRes),
                            enabled = !uiState.isMutating,
                            onClick = onAgreePrice,
                            testTag = "pay_agree_button",
                        )
                    }
                }
            }
        } else if (uiState.showRouteChooser) {
            PayRouteToggleRow(
                routeNow = uiState.routeNow,
                cashEnabled = uiState.settings?.cashEnabled != false,
                onSelectRoute = onSelectRoute,
            )
        }
    }
}

@Composable
private fun PayRouteToggleRow(
    routeNow: String,
    cashEnabled: Boolean,
    onSelectRoute: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val onlineActive = routeNow == "online"
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("pay_route_online"),
            shape = RoundedCornerShape(13.dp),
            color = if (onlineActive) WasaliOrange else WasaliWhite,
            border = BorderStroke(
                width = 1.5.dp,
                color = if (onlineActive) Color.Transparent else WasaliLine,
            ),
            onClick = { onSelectRoute("online") },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(id = R.string.pay_route_online),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = if (onlineActive) WasaliWhite else WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
        }

        if (cashEnabled) {
            val cashActive = routeNow == "cash"
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("pay_route_cash"),
                shape = RoundedCornerShape(13.dp),
                color = if (cashActive) WasaliOrange else WasaliWhite,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (cashActive) Color.Transparent else WasaliLine,
                ),
                onClick = { onSelectRoute("cash") },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(id = R.string.pay_route_cash),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = if (cashActive) WasaliWhite else WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
internal fun PayGateStatusBanner(
    stage: PayStage,
    priceFormatted: String,
) {
    val message = when (stage) {
        PayStage.NO_PRICE -> stringResource(id = R.string.pay_state_no_price)
        PayStage.AGREE -> stringResource(id = R.string.pay_state_agree)
        PayStage.WAITING -> stringResource(id = R.string.pay_state_waiting)
        PayStage.REJECTED -> stringResource(id = R.string.pay_state_rejected)
        PayStage.CANCELLED -> stringResource(id = R.string.pay_state_cancelled)
        PayStage.CASH_DONE -> if (priceFormatted.isNotBlank()) {
            stringResource(id = R.string.pay_state_cash_done_amt, priceFormatted)
        } else {
            stringResource(id = R.string.pay_state_cash_done_no_amt)
        }
        PayStage.DONE -> stringResource(id = R.string.pay_state_done)
        else -> ""
    }
    if (message.isBlank()) return

    val (bg, border, ink) = when (stage) {
        PayStage.CANCELLED -> Triple(WasaliRejectBg, WasaliRejectBorder, WasaliRejectDarkInk)
        PayStage.DONE, PayStage.CASH_DONE -> Triple(WasaliPillGreenBg, WasaliPillGreenBorder, WasaliPillGreenInk)
        else -> Triple(WasaliPillYellowBg, WasaliPillYellowBorder, WasaliPillYellowInk)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pay_gate_banner"),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                painter = painterResource(
                    id = if (stage == PayStage.DONE || stage == PayStage.CASH_DONE) {
                        R.drawable.ic_step_check
                    } else {
                        R.drawable.ic_clock
                    },
                ),
                contentDescription = null,
                tint = ink,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = message,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    lineHeight = 20.sp,
                    color = ink,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
    }
}

@Composable
internal fun PayCashCardSection(
    uiState: PayUiState,
    onConfirmCash: () -> Unit,
) {
    val priceFormatted = uiState.formattedPriceNum
    val hasPrice = uiState.validPrice != null

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = WasaliShadowWarm,
                    spotColor = WasaliShadowWarm,
                )
                .testTag("pay_cash_card"),
            shape = RoundedCornerShape(22.dp),
            color = WasaliWhite,
            border = BorderStroke(1.5.dp, WasaliLocBtnBorder),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(id = R.string.pay_cash_title),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = WasaliLocBtnInk,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(WasaliOrange),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_wallet),
                            contentDescription = null,
                            tint = WasaliWhite,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (hasPrice) {
                            stringResource(id = R.string.pay_cash_amt_fmt, priceFormatted)
                        } else {
                            stringResource(id = R.string.pay_cash_waiting_price)
                        },
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (hasPrice) 18.sp else 14.5.sp,
                            lineHeight = 26.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        textAlign = TextAlign.Center,
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = WasaliDashedDivider)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(WasaliPillGreenBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_cash),
                            contentDescription = null,
                            tint = WasaliPillGreenInkLive,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(id = R.string.pay_cash_title),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = WasaliNavy,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                        Text(
                            text = stringResource(id = R.string.pay_cash_desc),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = WasaliGrey,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }
                }
            }
        }

        // 3 Cash steps guided by the cash design
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CashStepBadge(
                iconRes = R.drawable.ic_cash,
                title = stringResource(id = R.string.pay_cash_step1_t),
                sub = stringResource(id = R.string.pay_cash_step1_s),
                modifier = Modifier.weight(1f),
            )
            CashStepBadge(
                iconRes = R.drawable.ic_step_bike,
                title = stringResource(id = R.string.pay_cash_step2_t),
                sub = stringResource(id = R.string.pay_cash_step2_s),
                modifier = Modifier.weight(1f),
            )
            CashStepBadge(
                iconRes = R.drawable.ic_step_check,
                title = stringResource(id = R.string.pay_cash_step3_t),
                sub = stringResource(id = R.string.pay_cash_step3_s),
                modifier = Modifier.weight(1f),
            )
        }

        // Friendly reminder card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = WasaliPeach,
            border = BorderStroke(1.dp, WasaliLine),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(WasaliWhite)
                        .border(1.dp, WasaliLine, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_shield_check),
                        contentDescription = null,
                        tint = WasaliOrange,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.pay_cash_tip_t),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    Text(
                        text = stringResource(id = R.string.pay_cash_tip_s),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            color = WasaliGrey,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }
        }

        if (uiState.stage == PayStage.CASH) {
            PayGradientButton(
                text = stringResource(id = R.string.pay_cash_confirm_btn),
                enabled = hasPrice && !uiState.isMutating,
                onClick = onConfirmCash,
                testTag = "pay_cash_confirm_button",
            )
        }
    }
}

@Composable
private fun CashStepBadge(
    iconRes: Int,
    title: String,
    sub: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliCardBorder),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(WasaliPeach),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = WasaliOrange,
                    modifier = Modifier.size(17.dp),
                )
            }
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.5.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = sub,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    color = WasaliGrey,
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
internal fun PayOnlineFormSection(
    uiState: PayUiState,
    onSelectMethod: (PayMethodType) -> Unit,
    onCopyNumber: (String) -> Unit,
    onCopyAmount: (String) -> Unit,
    onPickScreenshot: () -> Unit,
    onDeleteScreenshot: () -> Unit,
    onSenderPhoneChange: (String) -> Unit,
    onSubmitTransfer: () -> Unit,
    onSwitchToCash: () -> Unit,
) {
    val settings = uiState.settings ?: PaymentSettings()
    val visibleMethods = PayMethodType.entries.filter { method ->
        settings.isValidFor(method) || method == uiState.selectedMethod
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(id = R.string.pay_choose_method),
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = WasaliNavy,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
        )

        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            visibleMethods.forEach { method ->
                val isSelected = method == uiState.selectedMethod
                val labelRes = when (method) {
                    PayMethodType.ETISALAT -> R.string.pay_tab_etisalat
                    PayMethodType.INSTAPAY -> R.string.pay_tab_instapay
                    PayMethodType.VODAFONE -> R.string.pay_tab_vodafone
                }
                val accent = when (method) {
                    PayMethodType.ETISALAT -> Color(0xFFD71920)
                    PayMethodType.INSTAPAY -> Color(0xFF6C2BD9)
                    PayMethodType.VODAFONE -> Color(0xFFE60000)
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pay_method_${method.key}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) Color(0xFFFFF8F4) else WasaliWhite,
                    border = BorderStroke(
                        width = 1.6.dp,
                        color = if (isSelected) WasaliOrange else WasaliLine,
                    ),
                    onClick = { onSelectMethod(method) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(accent),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = labelRes),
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
        }

        // Card 1: Wallet Number + Amount + 3 steps
        WalletTransferCard(
            selectedMethod = uiState.selectedMethod,
            settings = settings,
            priceFormatted = uiState.formattedPriceNum,
            rawPrice = uiState.validPrice,
            onCopyNumber = onCopyNumber,
            onCopyAmount = onCopyAmount,
        )

        // Card 2: Screenshot Upload
        ReceiptUploadCard(
            pickedReceipt = uiState.pickedReceipt,
            onPickScreenshot = onPickScreenshot,
            onDeleteScreenshot = onDeleteScreenshot,
        )

        // Courier note
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFFFF6EE),
            border = BorderStroke(1.dp, Color(0xFFF7DFC9)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_bag_orders),
                    contentDescription = null,
                    tint = WasaliOrange,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(id = R.string.pay_note_courier),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                        color = WasaliWarnInk,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
        }

        // Sender phone input
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Text(
                text = stringResource(id = R.string.pay_sender_label),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = uiState.senderPhone,
                    onValueChange = onSenderPhoneChange,
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.pay_sender_hint),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = WasaliPlaceholder,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done,
                    ),
                    textStyle = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = WasaliNavy,
                        textAlign = TextAlign.Start,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WasaliOrange,
                        unfocusedBorderColor = WasaliInputBorder,
                        focusedContainerColor = WasaliWhite,
                        unfocusedContainerColor = WasaliWhite,
                        cursorColor = WasaliOrange,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pay_sender_phone_input"),
                )
            }
        }

        // Submit Transfer Button + helper text
        val canSubmit = uiState.pickedReceipt != null && !uiState.isMutating
        PayGradientButton(
            text = stringResource(
                id = if (uiState.isMutating) R.string.pay_sending_btn else R.string.pay_send_btn,
            ),
            enabled = canSubmit,
            iconRes = R.drawable.ic_send,
            onClick = onSubmitTransfer,
            testTag = "pay_send_transfer_button",
        )

        Text(
            text = stringResource(
                id = if (uiState.pickedReceipt != null) R.string.pay_why_ready else R.string.pay_why_pick,
            ),
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp,
                color = WasaliGrey,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        // Cash fallback link strictly shown only on PayStage.PAY matching HTML show('#cashLink', stt === 'pay')
        if (uiState.stage == PayStage.PAY && settings.cashEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(enabled = !uiState.isMutating) { onSwitchToCash() }
                    .padding(vertical = 8.dp)
                    .testTag("pay_cash_switch_link"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(id = R.string.pay_cash_link),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = WasaliNavy,
                        textDecoration = TextDecoration.Underline,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
        }
    }
}

@Composable
private fun WalletTransferCard(
    selectedMethod: PayMethodType,
    settings: PaymentSettings,
    priceFormatted: String,
    rawPrice: Double?,
    onCopyNumber: (String) -> Unit,
    onCopyAmount: (String) -> Unit,
) {
    val walletValue = settings.valueFor(selectedMethod)
    val isValid = settings.isValidFor(selectedMethod)
    val prefixRes = when (selectedMethod) {
        PayMethodType.ETISALAT -> R.string.pay_wallet_prefix_etisalat
        PayMethodType.VODAFONE -> R.string.pay_wallet_prefix_vodafone
        PayMethodType.INSTAPAY -> R.string.pay_wallet_prefix_instapay
    }
    val prefix = stringResource(id = prefixRes)
    val holderSubtitle = if (settings.holderName.isNotBlank()) {
        stringResource(id = R.string.pay_wallet_holder_fmt, prefix, settings.holderName.trim())
    } else {
        prefix
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = WasaliShadowWarm,
                spotColor = WasaliShadowWarm,
            ),
        shape = RoundedCornerShape(20.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(id = R.string.pay_wallet_card_title),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            Text(
                text = holderSubtitle,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = WasaliGrey,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )

            if (isValid) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pay_wallet_number_card"),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFFF4EC),
                    border = BorderStroke(1.dp, Color(0xFFF7DCCB)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(
                                id = if (selectedMethod == PayMethodType.INSTAPAY) {
                                    R.string.pay_wallet_handle_lbl
                                } else {
                                    R.string.pay_wallet_num_lbl
                                },
                            ),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = WasaliGrey,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = walletValue,
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp,
                                    letterSpacing = 0.5.sp,
                                    color = WasaliNavy,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                                textAlign = TextAlign.Center,
                            )
                        }
                        SmallCopyButton(
                            label = stringResource(id = R.string.pay_copy_num),
                            onClick = { onCopyNumber(walletValue) },
                            testTag = "pay_copy_number_button",
                        )
                    }
                }
            } else {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pay_wallet_missing_notice"),
                    shape = RoundedCornerShape(11.dp),
                    color = WasaliPillYellowBg,
                    border = BorderStroke(1.dp, WasaliPillYellowBorder),
                ) {
                    Text(
                        text = stringResource(id = R.string.pay_num_missing),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = WasaliPillYellowInk,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }

            // Amount Box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFFF4EC),
                border = BorderStroke(1.dp, Color(0xFFF7DCCB)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = stringResource(id = R.string.pay_amount_lbl),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = WasaliGrey,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                        Text(
                            text = "${priceFormatted.ifBlank { "—" }} ج.م",
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                color = WasaliNavy,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }
                    if (rawPrice != null) {
                        val copyStr = if ((rawPrice * 100.0).toLong() % 100L == 0L) {
                            rawPrice.toLong().toString()
                        } else {
                            rawPrice.toString()
                        }
                        SmallCopyButton(
                            label = stringResource(id = R.string.pay_copy_btn),
                            onClick = { onCopyAmount(copyStr) },
                            testTag = "pay_copy_amount_button",
                        )
                    }
                }
            }

            // 3 numbered steps
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NumberedStepItem(num = "١", text = stringResource(id = R.string.pay_step1), modifier = Modifier.weight(1f))
                NumberedStepItem(num = "٢", text = stringResource(id = R.string.pay_step2), modifier = Modifier.weight(1f))
                NumberedStepItem(num = "٣", text = stringResource(id = R.string.pay_step3), modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SmallCopyButton(
    label: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
        shape = RoundedCornerShape(9.dp),
        color = WasaliWhite,
        border = BorderStroke(1.3.dp, Color(0xFFF3C9B4)),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_copy),
                contentDescription = null,
                tint = WasaliOrange,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.5.sp,
                    color = WasaliOrange,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
    }
}

@Composable
private fun NumberedStepItem(
    num: String,
    text: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = num,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = WasaliWhite,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
        Text(
            text = text,
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = WasaliGrey,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ReceiptUploadCard(
    pickedReceipt: PickedReceipt?,
    onPickScreenshot: () -> Unit,
    onDeleteScreenshot: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = WasaliShadowWarm,
                spotColor = WasaliShadowWarm,
            ),
        shape = RoundedCornerShape(20.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_upload),
                    contentDescription = null,
                    tint = WasaliOrange,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(id = R.string.pay_upload_card_title),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }

            if (pickedReceipt == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFFFBF8))
                        .drawBehind {
                            drawRoundRect(
                                color = Color(0xFFF3C9B4),
                                style = Stroke(
                                    width = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
                                ),
                                cornerRadius = CornerRadius(16.dp.toPx()),
                            )
                        }
                        .clickable { onPickScreenshot() }
                        .padding(horizontal = 14.dp, vertical = 20.dp)
                        .testTag("pay_upload_dropzone"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(WasaliPeach2),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_photo),
                                contentDescription = null,
                                tint = WasaliOrange,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Text(
                            text = stringResource(id = R.string.pay_upload_card_title),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = WasaliNavy,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                        Text(
                            text = stringResource(id = R.string.pay_upload_formats),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = WasaliGrey,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                        Surface(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("pay_pick_image_button"),
                            shape = RoundedCornerShape(10.dp),
                            color = WasaliWhite,
                            border = BorderStroke(1.4.dp, Color(0xFFF5C6AE)),
                            onClick = onPickScreenshot,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_upload),
                                    contentDescription = null,
                                    tint = WasaliOrange,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = stringResource(id = R.string.pay_upload_pick),
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = WasaliOrange,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                            }
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pay_picked_file_row"),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFFFBF8),
                    border = BorderStroke(1.dp, WasaliOrdersCardBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(WasaliPeach2),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_photo),
                                contentDescription = null,
                                tint = WasaliOrange,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pickedReceipt.fileName,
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
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = pickedReceipt.sizeMbLabel,
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        color = WasaliGrey,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                            }
                        }
                        IconButton(
                            onClick = onDeleteScreenshot,
                            modifier = Modifier.testTag("pay_delete_image_button"),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_trash),
                                contentDescription = stringResource(id = R.string.cd_delete_screenshot),
                                tint = WasaliPillRedInk,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(11.dp),
                color = WasaliPillYellowBg,
                border = BorderStroke(1.dp, WasaliPillYellowBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_clock),
                        contentDescription = null,
                        tint = WasaliPillYellowInk,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(id = R.string.pay_upload_waiting_badge),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            color = WasaliPillYellowInk,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }

            Text(
                text = stringResource(id = R.string.pay_upload_review_hint),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = WasaliGrey,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
    }
}

@Composable
internal fun PayGradientButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
    iconRes: Int? = null,
) {
    val brush = if (enabled) {
        Brush.horizontalGradient(colors = listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd))
    } else {
        Brush.horizontalGradient(colors = listOf(Color(0xFFE9DFD9), Color(0xFFE9DFD9)))
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .then(
                if (enabled) {
                    Modifier.shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(14.dp),
                        ambientColor = WasaliTrackShadow,
                        spotColor = WasaliTrackShadow,
                    )
                } else {
                    Modifier
                },
            )
            .clip(RoundedCornerShape(14.dp))
            .background(brush)
            .clickable(enabled = enabled) { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = if (enabled) WasaliWhite else Color(0xFF9A8C84),
                    modifier = Modifier.size(17.dp),
                )
            }
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = if (enabled) WasaliWhite else Color(0xFF9A8C84),
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
    }
}
