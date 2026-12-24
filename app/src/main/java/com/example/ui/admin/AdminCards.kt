package com.example.ui.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AdminStatsSnapshot
import com.example.data.OrderKind
import com.example.data.OrderStatus
import com.example.data.PendingPaymentProof
import com.example.data.WasaliConfig
import com.example.data.WasaliFormatters
import com.example.data.WasaliOrder
import com.example.ui.components.WasaliBrandLogo
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliBellInk
import com.example.ui.theme.WasaliCardBorder
import com.example.ui.theme.WasaliChevronSoft
import com.example.ui.theme.WasaliFieldBg
import com.example.ui.theme.WasaliGradEnd
import com.example.ui.theme.WasaliGradMid
import com.example.ui.theme.WasaliGradStart
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliGrey2
import com.example.ui.theme.WasaliInputBorder
import com.example.ui.theme.WasaliLine
import com.example.ui.theme.WasaliLocInk
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliOrdersCardBorder
import com.example.ui.theme.WasaliPeach
import com.example.ui.theme.WasaliPeach2
import com.example.ui.theme.WasaliPillBlueBg
import com.example.ui.theme.WasaliPillBlueBorder
import com.example.ui.theme.WasaliPillBlueInk
import com.example.ui.theme.WasaliPillGreenBg
import com.example.ui.theme.WasaliPillGreenBorder
import com.example.ui.theme.WasaliPillGreenInk
import com.example.ui.theme.WasaliPillOrangeBg
import com.example.ui.theme.WasaliPillOrangeBorder
import com.example.ui.theme.WasaliPillOrangeInk
import com.example.ui.theme.WasaliPillRedBg
import com.example.ui.theme.WasaliPillRedBorder
import com.example.ui.theme.WasaliPillRedInk
import com.example.ui.theme.WasaliPillYellowBg
import com.example.ui.theme.WasaliPillYellowBorder
import com.example.ui.theme.WasaliPillYellowInk
import com.example.ui.theme.WasaliPlaceholder
import com.example.ui.theme.WasaliShadowWarm
import com.example.ui.theme.WasaliTabInactive
import com.example.ui.theme.WasaliTrackShadow
import com.example.ui.theme.WasaliWhite

@Composable
fun AdminTopBar(
    areaLabel: String,
    adminName: String,
    hasAlerts: Boolean,
    onBellClick: () -> Unit,
    onAvatarClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            WasaliBrandLogo()
            Text(
                text = stringResource(id = R.string.brand_tagline),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 8.5.sp,
                    color = WasaliGrey,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = WasaliPeach,
            border = BorderStroke(1.dp, WasaliCardBorder),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_pin_outline),
                    contentDescription = null,
                    tint = WasaliOrange,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = areaLabel.ifBlank { WasaliConfig.DEFAULT_AREA },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = WasaliLocInk,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Box {
                IconButton(
                    onClick = onBellClick,
                    modifier = Modifier.testTag("admin_bell_button"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = WasaliWhite,
                        border = BorderStroke(1.dp, WasaliCardBorder),
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_bell),
                                contentDescription = stringResource(id = R.string.cd_notifications),
                                tint = WasaliBellInk,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
                if (hasAlerts) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-8).dp, y = 8.dp)
                            .size(9.dp)
                            .background(WasaliOrange, CircleShape)
                            .border(1.5.dp, WasaliWhite, CircleShape),
                    )
                }
            }

            IconButton(
                onClick = onAvatarClick,
                modifier = Modifier.testTag("admin_avatar_button"),
            ) {
                val initial = adminName.trim().firstOrNull()?.toString() ?: "أ"
                Surface(
                    shape = CircleShape,
                    color = WasaliPeach2,
                    border = BorderStroke(1.5.dp, WasaliOrange.copy(alpha = 0.45f)),
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initial,
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = WasaliOrange,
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
fun AdminHeroHeader(
    adminFirstName: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(id = R.string.adm_title),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 23.sp,
                    lineHeight = 29.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            Text(
                text = stringResource(id = R.string.adm_subtitle),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.5.sp,
                    color = WasaliGrey,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = WasaliPeach,
                border = BorderStroke(1.dp, WasaliCardBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(id = R.string.adm_hello_fmt, adminFirstName),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    Text(
                        text = stringResource(id = R.string.adm_hello_sub),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp,
                            color = WasaliGrey,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .size(96.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(WasaliPeach2, WasaliPeach.copy(alpha = 0.25f), Color.Transparent),
                    ),
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.hero_scooter),
                contentDescription = stringResource(id = R.string.cd_hero_scooter),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(90.dp),
            )
        }
    }
}

@Composable
fun AdminStatsRow(stats: AdminStatsSnapshot) {
    val todayVal = stringResource(
        id = R.string.adm_stat_orders_val_fmt,
        WasaliFormatters.toArabicDigits(stats.todayOrdersCount.toString()),
    )
    val todaySub = when {
        stats.todayOrdersCount == 0 -> stringResource(id = R.string.adm_stat_orders_empty)
        stats.todayNeedPriceCount > 0 -> stringResource(
            id = R.string.adm_stat_orders_need_fmt,
            WasaliFormatters.toArabicDigits(stats.todayNeedPriceCount.toString()),
        )
        else -> stringResource(id = R.string.adm_stat_orders_priced)
    }

    val moneyVal = WasaliFormatters.moneyText(stats.confirmedTodayAmount)
    val moneySub = when {
        stats.pendingTransferCount > 0 -> stringResource(
            id = R.string.adm_stat_money_pending_fmt,
            WasaliFormatters.toArabicDigits(stats.pendingTransferCount.toString()),
        )
        stats.confirmedTodayCount > 0 -> stringResource(
            id = R.string.adm_stat_money_paid_fmt,
            WasaliFormatters.toArabicDigits(stats.confirmedTodayCount.toString()),
        )
        else -> stringResource(id = R.string.adm_stat_money_empty)
    }

    val cashVal = WasaliFormatters.moneyText(stats.cashWithCouriersAmount)
    val cashSub = if (stats.cashWithCouriersCount > 0) {
        stringResource(
            id = R.string.adm_stat_cash_count_fmt,
            WasaliFormatters.toArabicDigits(stats.cashWithCouriersCount.toString()),
        )
    } else {
        stringResource(id = R.string.adm_stat_cash_empty)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AdminKpiCard(
            iconRes = R.drawable.ic_bag_orders,
            iconTint = WasaliOrange,
            iconBg = WasaliPeach2,
            value = todayVal,
            label = stringResource(id = R.string.adm_stat_orders_lbl),
            sub = todaySub,
            subBg = if (stats.todayNeedPriceCount > 0) WasaliPillOrangeBg else WasaliPillGreenBg,
            subInk = if (stats.todayNeedPriceCount > 0) WasaliPillOrangeInk else WasaliPillGreenInk,
            modifier = Modifier.weight(1f),
        )
        AdminKpiCard(
            iconRes = R.drawable.ic_earnings,
            iconTint = WasaliPillGreenInk,
            iconBg = WasaliPillGreenBg,
            value = moneyVal,
            label = stringResource(id = R.string.adm_stat_money_lbl),
            sub = moneySub,
            subBg = if (stats.pendingTransferCount > 0) WasaliPillBlueBg else WasaliPeach,
            subInk = if (stats.pendingTransferCount > 0) WasaliPillBlueInk else WasaliGrey,
            modifier = Modifier.weight(1f),
        )
        AdminKpiCard(
            iconRes = R.drawable.ic_wallet,
            iconTint = WasaliPillYellowInk,
            iconBg = WasaliPillYellowBg,
            value = cashVal,
            label = stringResource(id = R.string.adm_stat_cash_lbl),
            sub = cashSub,
            subBg = WasaliPeach,
            subInk = WasaliGrey,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun AdminKpiCard(
    iconRes: Int,
    iconTint: Color,
    iconBg: Color,
    value: String,
    label: String,
    sub: String,
    subBg: Color,
    subInk: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.shadow(4.dp, RoundedCornerShape(16.dp), ambientColor = WasaliShadowWarm, spotColor = WasaliShadowWarm),
        shape = RoundedCornerShape(16.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(iconBg, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = value,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    color = WasaliGrey,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = subBg,
            ) {
                Text(
                    text = sub,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = subInk,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
        }
    }
}

@Composable
fun AdminSectionHeader(
    title: String,
    badgeCount: Int? = null,
    iconRes: Int? = null,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = WasaliOrange,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            if (badgeCount != null && badgeCount > 0) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = WasaliPeach2,
                    border = BorderStroke(1.dp, WasaliPillOrangeBorder),
                ) {
                    Text(
                        text = WasaliFormatters.toArabicDigits(badgeCount.toString()),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = WasaliOrange,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }
        }

        if (actionText != null && onActionClick != null) {
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = actionText,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = WasaliOrange,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_left),
                    contentDescription = null,
                    tint = WasaliOrange,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
fun AdminOrderCard(
    order: WasaliOrder,
    initiallyExpanded: Boolean,
    isPricing: Boolean,
    onSendPrice: (String) -> Unit,
    onCallCustomer: (String) -> Unit,
) {
    var expanded by remember(order.uuid, initiallyExpanded) { mutableStateOf(initiallyExpanded) }
    var priceDraft by remember(order.uuid, order.price) {
        mutableStateOf(order.price?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }.orEmpty())
    }

    val (kindLabel, kindBg, kindInk) = when (order.kind) {
        OrderKind.DELIVER -> Triple(stringResource(id = R.string.drv_kind_deliver), WasaliPillOrangeBg, WasaliPillOrangeInk)
        OrderKind.BUY -> Triple(stringResource(id = R.string.drv_kind_buy), WasaliPillBlueBg, WasaliPillBlueInk)
        OrderKind.RIDE -> Triple(stringResource(id = R.string.drv_kind_ride), WasaliPillGreenBg, WasaliPillGreenInk)
    }

    val canPrice = order.status == OrderStatus.PENDING_PRICE
    val pricePill = order.price?.takeIf { it > 0 }?.let { WasaliFormatters.moneyText(it) }
        ?: stringResource(id = R.string.adm_ord_waiting_price)
    val clockTime = WasaliFormatters.formatArabicClockTime(order.createdAtRaw)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = WasaliShadowWarm, spotColor = WasaliShadowWarm)
            .testTag("admin_order_card_${order.shortId.removePrefix("#")}"),
        shape = RoundedCornerShape(18.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, if (canPrice) WasaliPillOrangeBorder else WasaliOrdersCardBorder),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = order.shortId,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    Surface(shape = RoundedCornerShape(999.dp), color = kindBg) {
                        Text(
                            text = kindLabel,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = kindInk,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (clockTime.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_clock),
                                contentDescription = null,
                                tint = WasaliGrey2,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = clockTime,
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.5.sp,
                                    color = WasaliGrey2,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (canPrice) WasaliPillOrangeBg else WasaliPillGreenBg,
                        border = BorderStroke(1.dp, if (canPrice) WasaliPillOrangeBorder else WasaliPillGreenBorder),
                    ) {
                        Text(
                            text = if (canPrice) stringResource(id = R.string.adm_ord_new_badge) else order.status.arabicLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                color = if (canPrice) WasaliPillOrangeInk else WasaliPillGreenInk,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_down),
                        contentDescription = null,
                        tint = WasaliChevronSoft,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Pickup & Dropoff summary (matches reference card)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_pin_outline),
                    contentDescription = null,
                    tint = WasaliOrange,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "${stringResource(id = R.string.adm_ord_from_lbl)} ${order.pickupAddress}",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_step_box),
                    contentDescription = null,
                    tint = WasaliGrey,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "${stringResource(id = R.string.adm_ord_to_lbl)} ${order.dropoffAddress}",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = WasaliLine, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = order.customerName.ifBlank { stringResource(id = R.string.adm_ord_customer_fallback) },
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = WasaliNavy,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                        if (order.title.isNotBlank()) {
                            Text(
                                text = order.title,
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = WasaliGrey,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                    }

                    if (order.customerPhone.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = WasaliPillGreenBg,
                            border = BorderStroke(1.dp, WasaliPillGreenBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onCallCustomer(order.customerPhone) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_phone),
                                    contentDescription = stringResource(id = R.string.drv_call_customer),
                                    tint = WasaliPillGreenInk,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = order.customerPhone,
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = WasaliPillGreenInk,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            if (canPrice) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = priceDraft,
                        onValueChange = { next ->
                            if (next.length <= 6 && next.all { it.isDigit() || it == '.' }) {
                                priceDraft = next
                            }
                        },
                        placeholder = {
                            Text(
                                text = stringResource(id = R.string.adm_ord_price_lbl),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    color = WasaliPlaceholder,
                                ),
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = WasaliOrange,
                            unfocusedBorderColor = WasaliInputBorder,
                            focusedContainerColor = WasaliFieldBg,
                            unfocusedContainerColor = WasaliFieldBg,
                            focusedTextColor = WasaliNavy,
                            unfocusedTextColor = WasaliNavy,
                        ),
                        modifier = Modifier
                            .weight(0.95f)
                            .testTag("admin_price_input_${order.shortId.removePrefix("#")}"),
                    )

                    Button(
                        onClick = { onSendPrice(priceDraft) },
                        enabled = !isPricing,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WasaliOrange),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(50.dp)
                            .testTag("admin_send_price_btn_${order.shortId.removePrefix("#")}"),
                    ) {
                        if (isPricing) {
                            CircularProgressIndicator(
                                color = WasaliWhite,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Text(
                                text = stringResource(id = R.string.adm_ord_send_price),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = WasaliWhite,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(id = R.string.adm_ord_price_lbl),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp,
                            color = WasaliGrey,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = WasaliPeach,
                        border = BorderStroke(1.dp, WasaliCardBorder),
                    ) {
                        Text(
                            text = pricePill,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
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

@Composable
fun AdminPaymentProofCard(
    order: WasaliOrder,
    proof: PendingPaymentProof?,
    receiptState: AdminReceiptPreviewState?,
    isBusy: Boolean,
    onPreviewReceipt: () -> Unit,
    onApprove: () -> Unit,
    onReject: (String) -> Unit,
) {
    var rejectMode by remember(order.uuid) { mutableStateOf(false) }
    var rejectReason by remember(order.uuid) { mutableStateOf("") }

    val methodLabel = when (order.paymentMethod.lowercase()) {
        "instapay" -> stringResource(id = R.string.adm_pay_wallet_instapay)
        "vodafone" -> stringResource(id = R.string.adm_pay_wallet_vodafone)
        else -> stringResource(id = R.string.adm_pay_wallet_etisalat)
    }

    val hasShot = !proof?.receiptPath.isNullOrBlank()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = WasaliShadowWarm, spotColor = WasaliShadowWarm)
            .testTag("admin_payment_card_${order.shortId.removePrefix("#")}"),
        shape = RoundedCornerShape(18.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WasaliPeach,
                    border = BorderStroke(1.dp, WasaliLine),
                    modifier = Modifier
                        .size(72.dp)
                        .clickable(enabled = receiptState?.bitmap != null) { onPreviewReceipt() },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        when {
                            receiptState?.bitmap != null -> {
                                Image(
                                    bitmap = receiptState.bitmap.asImageBitmap(),
                                    contentDescription = stringResource(id = R.string.adm_cd_receipt),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            receiptState?.isLoading == true -> {
                                CircularProgressIndicator(
                                    color = WasaliOrange,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            else -> {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_earnings),
                                    contentDescription = null,
                                    tint = WasaliOrange,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = methodLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = WasaliNavy,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                        Text(
                            text = WasaliFormatters.moneyText(order.price ?: 0.0),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = WasaliOrange,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }

                    Text(
                        text = "${order.shortId} • ${order.customerName.ifBlank { stringResource(id = R.string.adm_ord_customer_fallback) }} • ${order.customerPhone}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp,
                            color = WasaliGrey,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    Text(
                        text = "${stringResource(id = R.string.adm_pay_sender_lbl)} ${proof?.senderPhone?.ifBlank { "—" } ?: "—"}",
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )

                    val shotHint = when {
                        !hasShot -> stringResource(id = R.string.adm_pay_shot_none)
                        receiptState?.isLoading == true -> stringResource(id = R.string.adm_pay_shot_loading)
                        receiptState?.bitmap != null -> stringResource(id = R.string.adm_pay_shot_ready)
                        else -> receiptState?.error ?: stringResource(id = R.string.adm_pay_shot_failed)
                    }
                    Text(
                        text = shotHint,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            color = if (receiptState?.error != null) WasaliPillRedInk else WasaliGrey2,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    if (receiptState?.bitmap != null) {
                        Text(
                            text = stringResource(id = R.string.adm_pay_preview_btn),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onPreviewReceipt() }
                                .padding(vertical = 2.dp),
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

            AnimatedVisibility(visible = rejectMode) {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.adm_pay_reject_ph),
                            style = TextStyle(fontFamily = CairoFontFamily, fontSize = 12.sp, color = WasaliPlaceholder),
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WasaliPillRedInk,
                        unfocusedBorderColor = WasaliPillRedBorder,
                        focusedContainerColor = WasaliPillRedBg,
                        unfocusedContainerColor = WasaliFieldBg,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!rejectMode) {
                    Button(
                        onClick = onApprove,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WasaliOrange),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("admin_approve_proof_${order.shortId.removePrefix("#")}"),
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(color = WasaliWhite, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        } else {
                            Text(
                                text = stringResource(id = R.string.adm_pay_approve_btn),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    color = WasaliWhite,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { rejectMode = true },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, WasaliPillRedBorder),
                        modifier = Modifier
                            .weight(0.8f)
                            .height(48.dp),
                    ) {
                        Text(
                            text = stringResource(id = R.string.adm_pay_reject_btn),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = WasaliPillRedInk,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }
                } else {
                    Button(
                        onClick = { onReject(rejectReason) },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WasaliPillRedInk),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp),
                    ) {
                        Text(
                            text = stringResource(id = R.string.adm_pay_confirm_reject_btn),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp,
                                color = WasaliWhite,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            rejectMode = false
                            rejectReason = ""
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, WasaliInputBorder),
                        modifier = Modifier
                            .weight(0.8f)
                            .height(48.dp),
                    ) {
                        Text(
                            text = stringResource(id = R.string.adm_pay_cancel_btn),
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

@Composable
fun AdminQuickManageStrip(
    onCouriersClick: () -> Unit,
    onCustomersClick: () -> Unit,
    onPaymentsClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        QuickManageCard(
            title = stringResource(id = R.string.adm_quick_couriers),
            subtitle = stringResource(id = R.string.adm_quick_couriers_sub),
            iconRes = R.drawable.ic_step_bike,
            iconBg = WasaliPeach2,
            iconTint = WasaliOrange,
            onClick = onCouriersClick,
            modifier = Modifier.weight(1f),
            testTag = "admin_quick_couriers",
        )
        QuickManageCard(
            title = stringResource(id = R.string.adm_quick_customers),
            subtitle = stringResource(id = R.string.adm_quick_customers_sub),
            iconRes = R.drawable.ic_group,
            iconBg = WasaliPillGreenBg,
            iconTint = WasaliPillGreenInk,
            onClick = onCustomersClick,
            modifier = Modifier.weight(1f),
            testTag = "admin_quick_customers",
        )
        QuickManageCard(
            title = stringResource(id = R.string.adm_quick_payments),
            subtitle = stringResource(id = R.string.adm_quick_payments_sub),
            iconRes = R.drawable.ic_wallet,
            iconBg = WasaliPillBlueBg,
            iconTint = WasaliPillBlueInk,
            onClick = onPaymentsClick,
            modifier = Modifier.weight(1f),
            testTag = "admin_quick_payments",
        )
        QuickManageCard(
            title = stringResource(id = R.string.adm_quick_settings),
            subtitle = stringResource(id = R.string.adm_quick_settings_sub),
            iconRes = R.drawable.ic_settings,
            iconBg = WasaliPillYellowBg,
            iconTint = WasaliPillYellowInk,
            onClick = onSettingsClick,
            modifier = Modifier.weight(1f),
            testTag = "admin_quick_settings",
        )
    }
}

@Composable
private fun QuickManageCard(
    title: String,
    subtitle: String,
    iconRes: Int,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
) {
    Surface(
        modifier = modifier
            .shadow(3.dp, RoundedCornerShape(16.dp), ambientColor = WasaliShadowWarm, spotColor = WasaliShadowWarm)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(iconBg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp),
                )
            }
            Text(
                text = title,
                maxLines = 1,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            Text(
                text = subtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 9.sp,
                    color = WasaliGrey,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
    }
}

@Composable
fun AdminEmptyCard(
    text: String,
    iconRes: Int = R.drawable.ic_bag_orders,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(WasaliPeach, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = WasaliOrange.copy(alpha = 0.7f),
                    modifier = Modifier.size(22.dp),
                )
            }
            Text(
                text = text,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = WasaliGrey,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
    }
}

@Composable
fun AdminBottomBar(
    currentTab: AdminTab,
    newOrdersCount: Int,
    pendingTransfersCount: Int,
    onSelectTab: (AdminTab) -> Unit,
    onAddCourierClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, ambientColor = Color(0x14140F28), spotColor = Color(0x14140F28)),
        color = WasaliWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            HorizontalDivider(thickness = 1.dp, color = WasaliLine)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AdminBottomTabItem(
                        label = stringResource(id = R.string.adm_nav_home),
                        iconRes = R.drawable.ic_nav_home,
                        selected = currentTab == AdminTab.HOME,
                        badge = 0,
                        onClick = { onSelectTab(AdminTab.HOME) },
                        modifier = Modifier.weight(1f),
                        testTag = "admin_tab_home",
                    )
                    AdminBottomTabItem(
                        label = stringResource(id = R.string.adm_nav_orders),
                        iconRes = R.drawable.ic_nav_orders,
                        selected = currentTab == AdminTab.ORDERS,
                        badge = newOrdersCount,
                        onClick = { onSelectTab(AdminTab.ORDERS) },
                        modifier = Modifier.weight(1f),
                        testTag = "admin_tab_orders",
                    )
                    Spacer(modifier = Modifier.width(64.dp))
                    AdminBottomTabItem(
                        label = stringResource(id = R.string.adm_nav_payments),
                        iconRes = R.drawable.ic_wallet,
                        selected = currentTab == AdminTab.PAYMENTS,
                        badge = pendingTransfersCount,
                        onClick = { onSelectTab(AdminTab.PAYMENTS) },
                        modifier = Modifier.weight(1f),
                        testTag = "admin_tab_payments",
                    )
                    AdminBottomTabItem(
                        label = stringResource(id = R.string.adm_nav_manage),
                        iconRes = R.drawable.ic_settings,
                        selected = currentTab == AdminTab.MANAGE,
                        badge = 0,
                        onClick = { onSelectTab(AdminTab.MANAGE) },
                        modifier = Modifier.weight(1f),
                        testTag = "admin_tab_manage",
                    )
                }

                Box(
                    modifier = Modifier
                        .offset(y = (-14).dp)
                        .size(54.dp)
                        .shadow(10.dp, CircleShape, ambientColor = WasaliTrackShadow, spotColor = WasaliTrackShadow)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd),
                            ),
                        )
                        .border(3.dp, WasaliWhite, CircleShape)
                        .clickable(onClick = onAddCourierClick)
                        .testTag("admin_fab_add_courier"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_plus),
                        contentDescription = stringResource(id = R.string.adm_cd_add_courier),
                        tint = WasaliWhite,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminBottomTabItem(
    label: String,
    iconRes: Int,
    selected: Boolean,
    badge: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
) {
    val tint = if (selected) WasaliOrange else WasaliTabInactive
    Column(
        modifier = modifier
            .height(60.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(21.dp),
            )
            if (badge > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-4).dp)
                        .size(16.dp)
                        .background(WasaliOrange, CircleShape)
                        .border(1.5.dp, WasaliWhite, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (badge > 9) "9+" else WasaliFormatters.toArabicDigits(badge.toString()),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 8.5.sp,
                            color = WasaliWhite,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            maxLines = 1,
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 10.sp,
                color = tint,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
        )
    }
}
