package com.example.ui.driver

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CourierLocationPing
import com.example.data.GeoPoint
import com.example.data.GeocodingService
import com.example.data.OrderKind
import com.example.data.OrderStatus
import com.example.data.WasaliFormatters
import com.example.data.WasaliOrder
import com.example.ui.components.WasaliBrandLogo
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliApprWaitBg
import com.example.ui.theme.WasaliApprWaitBorder
import com.example.ui.theme.WasaliApprWaitInk
import com.example.ui.theme.WasaliBellInk
import com.example.ui.theme.WasaliCardBorder
import com.example.ui.theme.WasaliCreamBg
import com.example.ui.theme.WasaliDividerSoft
import com.example.ui.theme.WasaliGhostBorder
import com.example.ui.theme.WasaliGradEnd
import com.example.ui.theme.WasaliGradMid
import com.example.ui.theme.WasaliGradStart
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliGrey2
import com.example.ui.theme.WasaliGreyBadgeBg
import com.example.ui.theme.WasaliLine
import com.example.ui.theme.WasaliLiveBorder
import com.example.ui.theme.WasaliLocBtnInk
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliOrdersCardBorder
import com.example.ui.theme.WasaliPeach
import com.example.ui.theme.WasaliPeach2
import com.example.ui.theme.WasaliPillBlueBg
import com.example.ui.theme.WasaliPillBlueInk
import com.example.ui.theme.WasaliPillGreenBg
import com.example.ui.theme.WasaliPillGreenBorder
import com.example.ui.theme.WasaliPillGreenDot
import com.example.ui.theme.WasaliPillGreenInk
import com.example.ui.theme.WasaliPillOrangeBg
import com.example.ui.theme.WasaliPillOrangeBorder
import com.example.ui.theme.WasaliPillOrangeInk
import com.example.ui.theme.WasaliPillYellowBg
import com.example.ui.theme.WasaliPillYellowBorder
import com.example.ui.theme.WasaliPillYellowInk
import com.example.ui.theme.WasaliShadowWarm
import com.example.ui.theme.WasaliTabInactive
import com.example.ui.theme.WasaliTrackShadow
import com.example.ui.theme.WasaliWhite
import com.example.ui.track.TrackInteractiveOsmMap

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DriverTopBar(
    driverName: String,
    isAvailable: Boolean,
    unreadCount: Int,
    onToggleAvailability: () -> Unit,
    onBellClick: () -> Unit,
    onAccountClick: () -> Unit,
) {
    val cleanName = driverName.trim().ifBlank { "مندوب" }
    val avatarLetter = cleanName.take(1)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = WasaliWhite,
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Brand mark on start (right in RTL)
            Column(horizontalAlignment = Alignment.Start) {
                WasaliBrandLogo()
                Text(
                    text = stringResource(id = R.string.brand_tagline),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 9.sp,
                        color = WasaliGrey2,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    maxLines = 1,
                )
            }

            // Availability Toggle Pill
            DriverAvailabilityPill(
                isAvailable = isAvailable,
                onClick = onToggleAvailability,
                modifier = Modifier.align(Alignment.CenterVertically),
            )

            // Bell + Avatar Pill on end (left in RTL)
            Row(
                modifier = Modifier.align(Alignment.CenterVertically),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(
                            onClickLabel = stringResource(id = R.string.cd_notifications),
                            onClick = onBellClick,
                        )
                        .testTag("driver_bell_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = WasaliWhite,
                        border = BorderStroke(1.dp, WasaliLine),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_bell),
                                contentDescription = stringResource(id = R.string.cd_notifications),
                                tint = WasaliBellInk,
                                modifier = Modifier.size(18.dp),
                            )
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 7.dp, end = 7.dp)
                                        .size(8.dp)
                                        .background(WasaliOrange, CircleShape)
                                        .border(1.5.dp, WasaliWhite, CircleShape),
                                )
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onAccountClick)
                        .testTag("driver_avatar_pill"),
                    shape = RoundedCornerShape(999.dp),
                    color = WasaliWhite,
                    border = BorderStroke(1.dp, WasaliOrdersCardBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 6.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(
                                    Brush.linearGradient(
                                        listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd),
                                    ),
                                    CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = avatarLetter,
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = WasaliWhite,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                        Column {
                            Text(
                                text = cleanName.split(" ").firstOrNull().orEmpty().ifBlank { cleanName },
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
                                text = stringResource(id = R.string.drv_role_subtitle),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 9.5.sp,
                                    color = WasaliGrey,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                                maxLines = 1,
                            )
                        }
                        Icon(
                            painter = painterResource(id = R.drawable.ic_chevron_down),
                            contentDescription = null,
                            tint = WasaliGrey,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DriverAvailabilityPill(
    isAvailable: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (isAvailable) WasaliPillGreenBg else WasaliGreyBadgeBg,
        label = "avail_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isAvailable) WasaliPillGreenBorder else WasaliOrdersCardBorder,
        label = "avail_border",
    )
    val switchBg by animateColorAsState(
        targetValue = if (isAvailable) WasaliPillGreenDot else WasaliGrey2,
        label = "avail_sw",
    )

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("driver_availability_toggle"),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(38.dp)
                    .height(22.dp)
                    .background(switchBg, RoundedCornerShape(11.dp))
                    .padding(3.dp),
                contentAlignment = if (isAvailable) Alignment.CenterStart else Alignment.CenterEnd,
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(WasaliWhite, CircleShape),
                )
            }
            Column {
                Text(
                    text = stringResource(
                        id = if (isAvailable) R.string.drv_avail_on_title else R.string.drv_avail_off_title,
                    ),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        color = if (isAvailable) WasaliPillGreenInk else WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = stringResource(
                        id = if (isAvailable) R.string.drv_avail_on_sub else R.string.drv_avail_off_sub,
                    ),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 9.5.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun DriverStatsStrip(
    doneCount: Int,
    todayEarnings: Double,
    cashOnHand: Double,
    isWide: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        DriverStatTile(
            iconRes = R.drawable.ic_bag_orders,
            iconTint = WasaliOrange,
            iconBg = WasaliPeach,
            valueText = stringResource(
                id = R.string.drv_stat_done_fmt,
                WasaliFormatters.toArabicDigits(doneCount.toString()),
            ),
            labelText = stringResource(id = R.string.drv_stat_done_lbl),
            isWide = isWide,
            modifier = Modifier.weight(1f),
        )
        DriverStatTile(
            iconRes = R.drawable.ic_earnings,
            iconTint = WasaliPillGreenInk,
            iconBg = WasaliPillGreenBg,
            valueText = "${WasaliFormatters.moneyNum(todayEarnings)} ${stringResource(id = R.string.drv_currency_egp)}",
            labelText = stringResource(id = R.string.drv_stat_earn_lbl),
            isWide = isWide,
            modifier = Modifier.weight(1f),
        )
        DriverStatTile(
            iconRes = R.drawable.ic_cash,
            iconTint = WasaliLocBtnInk,
            iconBg = WasaliPeach2,
            valueText = "${WasaliFormatters.moneyNum(cashOnHand)} ${stringResource(id = R.string.drv_currency_egp)}",
            labelText = stringResource(id = R.string.drv_stat_cash_lbl),
            isWide = isWide,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DriverStatTile(
    iconRes: Int,
    iconTint: Color,
    iconBg: Color,
    valueText: String,
    labelText: String,
    isWide: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(16.dp), ambientColor = WasaliShadowWarm, spotColor = WasaliShadowWarm),
        shape = RoundedCornerShape(16.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        if (isWide) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(iconBg, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column {
                    Text(
                        text = valueText,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        text = labelText,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = WasaliGrey,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        maxLines = 1,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(iconBg, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(17.dp),
                    )
                }
                Text(
                    text = valueText,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = labelText,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DriverCurrentOrderCard(
    order: WasaliOrder?,
    isWide: Boolean,
    isLocationSharing: Boolean,
    courierPing: CourierLocationPing?,
    updatingStep: OrderStatus?,
    geocodingService: GeocodingService,
    onCopyOrderNo: (String) -> Unit,
    onToggleShare: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onDialPhone: (String) -> Unit,
    onAdvanceStep: (OrderStatus) -> Unit,
    onJumpIncoming: () -> Unit,
) {
    if (order == null) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("driver_current_empty_card"),
            shape = RoundedCornerShape(18.dp),
            color = WasaliWhite,
            border = BorderStroke(1.dp, WasaliOrdersCardBorder),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(WasaliPeach, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_step_bike),
                        contentDescription = null,
                        tint = WasaliOrange,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Text(
                    text = stringResource(id = R.string.drv_current_empty),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = WasaliGrey,
                        textAlign = TextAlign.Center,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(11.dp))
                        .background(WasaliPeach)
                        .clickable(onClick = onJumpIncoming)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("driver_empty_incoming_cta"),
                ) {
                    Text(
                        text = stringResource(id = R.string.drv_current_empty_cta),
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
        return
    }

    val pickupPoint = if (order.pickupLat != null && order.pickupLng != null) {
        GeoPoint(order.pickupLat, order.pickupLng)
    } else null
    val dropoffPoint = if (order.dropoffLat != null && order.dropoffLng != null) {
        GeoPoint(order.dropoffLat, order.dropoffLng)
    } else null
    val hasAnyPin = pickupPoint != null || dropoffPoint != null || courierPing != null

    val kindLabel = when (order.kind) {
        OrderKind.BUY -> stringResource(id = R.string.drv_kind_buy_full)
        OrderKind.RIDE -> stringResource(id = R.string.drv_kind_ride)
        OrderKind.DELIVER -> stringResource(id = R.string.drv_kind_deliver)
    }
    val stateLabel = when (order.status) {
        OrderStatus.CONFIRMED -> stringResource(id = R.string.drv_state_confirmed)
        OrderStatus.PREPARING, OrderStatus.PICKED_UP -> stringResource(id = R.string.drv_state_preparing)
        OrderStatus.ON_THE_WAY -> stringResource(id = R.string.drv_state_on_the_way)
        OrderStatus.ARRIVED -> stringResource(id = R.string.drv_state_arrived)
        OrderStatus.DELIVERED -> stringResource(id = R.string.drv_state_delivered)
        else -> order.status.arabicLabel
    }
    val methodLabel = when (order.paymentMethod) {
        "etisalat" -> stringResource(id = R.string.orders_method_etisalat)
        "vodafone" -> stringResource(id = R.string.orders_method_vodafone)
        "instapay" -> stringResource(id = R.string.orders_method_instapay)
        else -> stringResource(id = R.string.orders_method_cash)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(20.dp), ambientColor = WasaliShadowWarm, spotColor = WasaliShadowWarm)
            .testTag("driver_current_order_card"),
        shape = RoundedCornerShape(20.dp),
        color = WasaliWhite,
        border = BorderStroke(2.dp, WasaliLiveBorder),
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Card Header: "الطلب الحالي" + copyable #OrderNo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(WasaliPeach, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(
                                id = when (order.kind) {
                                    OrderKind.BUY -> R.drawable.ic_service_store
                                    OrderKind.RIDE -> R.drawable.ic_route_pin
                                    OrderKind.DELIVER -> R.drawable.ic_service_parcel
                                },
                            ),
                            contentDescription = null,
                            tint = WasaliOrange,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = stringResource(id = R.string.drv_current_title),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(id = R.string.drv_order_num_lbl),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = WasaliGrey,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(9.dp))
                            .clickable { onCopyOrderNo(order.displayOrderNo) }
                            .testTag("driver_copy_order_no"),
                        shape = RoundedCornerShape(9.dp),
                        color = WasaliCreamBg,
                        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = order.shortId,
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = WasaliNavy,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                            }
                            Icon(
                                painter = painterResource(id = R.drawable.ic_copy),
                                contentDescription = stringResource(id = R.string.pay_copy_btn),
                                tint = WasaliGrey,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
            }

            // Kind & State Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = WasaliPillOrangeBg,
                    border = BorderStroke(1.dp, WasaliPillOrangeBorder),
                ) {
                    Text(
                        text = kindLabel,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            color = WasaliPillOrangeInk,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = WasaliPillYellowBg,
                    border = BorderStroke(1.dp, WasaliPillYellowBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_pin_outline),
                            contentDescription = null,
                            tint = WasaliPillYellowInk,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = stateLabel,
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
            }

            // Embedded Interactive OSM Map + Live Location Sharing Banner
            if (hasAnyPin) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, WasaliOrdersCardBorder, RoundedCornerShape(14.dp)),
                ) {
                    TrackInteractiveOsmMap(
                        orderUuid = order.uuid,
                        pickup = pickupPoint,
                        dropoff = dropoffPoint,
                        courier = courierPing,
                        userLoc = null,
                        isWide = isWide,
                        geocodingService = geocodingService,
                        onRequestLocateMe = {},
                        onOpenPickupInMaps = {
                            pickupPoint?.let {
                                onOpenUrl("https://www.google.com/maps?q=${it.lat},${it.lng}")
                            }
                        },
                        mapHeightOverride = if (isWide) 210.dp else 165.dp,
                        showOpenMapsPill = false,
                        showLocateMeControl = false,
                        agentLabelRes = R.string.drv_pin_you,
                    )

                    // Overlaid GPS status strip matching design reference
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleShare),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isLocationSharing) {
                            WasaliPillGreenBg.copy(alpha = 0.94f)
                        } else {
                            WasaliGreyBadgeBg.copy(alpha = 0.95f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isLocationSharing) WasaliPillGreenBorder else WasaliOrdersCardBorder,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_navigation_arrow),
                                contentDescription = null,
                                tint = if (isLocationSharing) WasaliPillGreenInk else WasaliGrey,
                                modifier = Modifier.size(14.dp),
                            )
                            Column {
                                Text(
                                    text = stringResource(
                                        id = if (isLocationSharing) {
                                            R.string.drv_share_on_title
                                        } else {
                                            R.string.drv_share_off_title
                                        },
                                    ),
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = if (isLocationSharing) WasaliPillGreenInk else WasaliGrey,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                                Text(
                                    text = stringResource(
                                        id = if (isLocationSharing) {
                                            R.string.drv_share_on_sub
                                        } else {
                                            R.string.drv_share_off_sub
                                        },
                                    ),
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 9.5.sp,
                                        color = WasaliGrey,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            // Detail Rows: Pickup, Dropoff, Customer Phone, Payment & Items
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DriverAddressRow(
                    iconRes = R.drawable.ic_service_store,
                    iconBg = WasaliPeach,
                    iconTint = WasaliOrange,
                    label = stringResource(id = R.string.drv_lbl_pickup),
                    address = order.pickupAddress,
                    notes = order.pickupNotes,
                    onOpenMap = if (pickupPoint != null) {
                        { onOpenUrl("https://www.google.com/maps?q=${pickupPoint.lat},${pickupPoint.lng}") }
                    } else null,
                )

                HorizontalDivider(thickness = 1.dp, color = WasaliDividerSoft)

                DriverAddressRow(
                    iconRes = R.drawable.ic_pin_outline,
                    iconBg = WasaliPillGreenBg,
                    iconTint = WasaliPillGreenInk,
                    label = stringResource(id = R.string.drv_lbl_dropoff),
                    address = order.dropoffAddress,
                    notes = order.dropoffNotes,
                    onOpenMap = if (dropoffPoint != null) {
                        { onOpenUrl("https://www.google.com/maps?q=${dropoffPoint.lat},${dropoffPoint.lng}") }
                    } else null,
                )

                if (order.customerPhone.isNotBlank()) {
                    HorizontalDivider(thickness = 1.dp, color = WasaliDividerSoft)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(WasaliPillBlueBg, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_phone),
                                contentDescription = null,
                                tint = WasaliPillBlueInk,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.drv_lbl_phone),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                    color = WasaliGrey,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = order.customerPhone,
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
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(9.dp))
                                .clickable { onDialPhone(order.customerPhone) }
                                .testTag("driver_row_call_customer"),
                            shape = RoundedCornerShape(9.dp),
                            color = WasaliPillGreenBg,
                            border = BorderStroke(1.dp, WasaliPillGreenBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_phone),
                                    contentDescription = null,
                                    tint = WasaliPillGreenInk,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = stringResource(id = R.string.drv_call_short),
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp,
                                        color = WasaliPillGreenInk,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                            }
                        }
                    }
                }

                // Payment & Items Strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = WasaliCreamBg,
                    border = BorderStroke(1.dp, WasaliOrdersCardBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(WasaliPeach2, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_cash),
                                contentDescription = null,
                                tint = WasaliOrange,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = methodLabel,
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = WasaliLocBtnInk,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                            Text(
                                text = order.title,
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = WasaliGrey,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (order.price != null) {
                            Text(
                                text = WasaliFormatters.moneyText(order.price),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = WasaliNavy,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                    }
                }
            }

            // Secondary Contact / Map Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (order.customerPhone.isNotBlank()) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(11.dp))
                            .clickable { onDialPhone(order.customerPhone) }
                            .testTag("driver_call_customer_btn"),
                        shape = RoundedCornerShape(11.dp),
                        color = WasaliPillGreenBg,
                        border = BorderStroke(1.dp, WasaliPillGreenBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_phone),
                                contentDescription = null,
                                tint = WasaliPillGreenInk,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(id = R.string.drv_call_customer),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = WasaliPillGreenInk,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }

                if (!order.shopPhone.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(11.dp))
                            .clickable { onDialPhone(order.shopPhone) }
                            .testTag("driver_call_shop_btn"),
                        shape = RoundedCornerShape(11.dp),
                        color = WasaliPillOrangeBg,
                        border = BorderStroke(1.dp, WasaliPillOrangeBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_phone),
                                contentDescription = null,
                                tint = WasaliPillOrangeInk,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(id = R.string.drv_call_shop),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = WasaliPillOrangeInk,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }

                if (pickupPoint != null) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(11.dp))
                            .clickable {
                                onOpenUrl("https://www.google.com/maps?q=${pickupPoint.lat},${pickupPoint.lng}")
                            }
                            .testTag("driver_open_pickup_btn"),
                        shape = RoundedCornerShape(11.dp),
                        color = WasaliWhite,
                        border = BorderStroke(1.5.dp, WasaliGhostBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_pin_outline),
                                contentDescription = null,
                                tint = WasaliNavy,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = stringResource(id = R.string.drv_open_pickup_map),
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
                        }
                    }
                }
            }

            // Step-Chain Progression Buttons (strictly enabling only immediate next step)
            DriverStepChainButtons(
                currentStatus = order.status,
                updatingStep = updatingStep,
                onAdvanceStep = onAdvanceStep,
            )

            // Bottom Location Share Row (.dshare)
            HorizontalDivider(thickness = 1.dp, color = WasaliDividerSoft)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleShare)
                        .testTag("driver_share_location_btn"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (isLocationSharing) WasaliPillGreenBg else WasaliGreyBadgeBg,
                    border = BorderStroke(
                        1.dp,
                        if (isLocationSharing) WasaliPillGreenBorder else WasaliOrdersCardBorder,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_navigation_arrow),
                            contentDescription = null,
                            tint = if (isLocationSharing) WasaliPillGreenInk else WasaliGrey,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = stringResource(
                                id = if (isLocationSharing) {
                                    R.string.drv_share_on_title
                                } else {
                                    R.string.drv_share_off_title
                                },
                            ),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                color = if (isLocationSharing) WasaliPillGreenInk else WasaliGrey,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }
                }

                Text(
                    text = stringResource(id = R.string.drv_share_hint),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    modifier = Modifier.align(Alignment.CenterVertically),
                )
            }
        }
    }
}

@Composable
private fun DriverAddressRow(
    iconRes: Int,
    iconBg: Color,
    iconTint: Color,
    label: String,
    address: String,
    notes: String?,
    onOpenMap: (() -> Unit)?,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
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
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    color = WasaliGrey,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            Text(
                text = address,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            if (!notes.isNullOrBlank()) {
                Text(
                    text = notes,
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
        if (onOpenMap != null) {
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(9.dp))
                    .clickable(onClick = onOpenMap),
                shape = RoundedCornerShape(9.dp),
                color = WasaliWhite,
                border = BorderStroke(1.dp, WasaliGhostBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_external_map),
                        contentDescription = null,
                        tint = WasaliOrange,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = stringResource(id = R.string.drv_open_btn),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun DriverStepChainButtons(
    currentStatus: OrderStatus,
    updatingStep: OrderStatus?,
    onAdvanceStep: (OrderStatus) -> Unit,
) {
    val normalized = if (currentStatus == OrderStatus.PICKED_UP) OrderStatus.PREPARING else currentStatus
    val currentIndex = DriverViewModel.CHAIN.indexOf(normalized)
    if (currentIndex < 0) return

    val upcoming = DriverViewModel.CHAIN.drop(currentIndex + 1)
    if (upcoming.isEmpty()) return

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        upcoming.forEachIndexed { idx, step ->
            val isNext = idx == 0
            val isBusy = updatingStep == step
            val labelRes = when (step) {
                OrderStatus.PREPARING -> R.string.drv_step_preparing
                OrderStatus.ON_THE_WAY -> R.string.drv_step_on_the_way
                OrderStatus.ARRIVED -> R.string.drv_step_arrived
                OrderStatus.DELIVERED -> R.string.drv_step_delivered
                else -> R.string.drv_step_delivered
            }

            if (isNext) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(12.dp),
                            ambientColor = WasaliTrackShadow,
                            spotColor = WasaliTrackShadow,
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd),
                            ),
                        )
                        .clickable(enabled = updatingStep == null) { onAdvanceStep(step) }
                        .padding(vertical = 12.dp, horizontal = 16.dp)
                        .testTag("driver_step_next_${step.dbValue}"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = WasaliWhite,
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_step_check),
                                contentDescription = null,
                                tint = WasaliWhite,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(id = labelRes),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = WasaliWhite,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(0.48f)
                        .testTag("driver_step_future_${step.dbValue}"),
                    shape = RoundedCornerShape(11.dp),
                    color = WasaliWhite,
                    border = BorderStroke(1.2.dp, WasaliGhostBorder),
                ) {
                    Text(
                        text = stringResource(id = labelRes),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = WasaliGrey,
                            textAlign = TextAlign.Center,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun DriverIncomingOrderCard(
    order: WasaliOrder,
    isAccepting: Boolean,
    onAccept: () -> Unit,
) {
    val kindLabel = when (order.kind) {
        OrderKind.BUY -> stringResource(id = R.string.drv_kind_buy)
        OrderKind.RIDE -> stringResource(id = R.string.drv_kind_ride)
        OrderKind.DELIVER -> stringResource(id = R.string.drv_kind_deliver)
    }
    val (kindBg, kindInk) = when (order.kind) {
        OrderKind.BUY -> WasaliPillBlueBg to WasaliPillBlueInk
        OrderKind.RIDE -> Color(0xFFF3EBFF) to Color(0xFF6C2BD9)
        OrderKind.DELIVER -> WasaliPillOrangeBg to WasaliPillOrangeInk
    }
    val isApproved = order.approved || order.status == OrderStatus.CONFIRMED
    val timeText = WasaliFormatters.formatArabicClockTime(order.createdAtRaw)
        .ifBlank { stringResource(id = R.string.orders_when_today) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(16.dp), ambientColor = WasaliShadowWarm, spotColor = WasaliShadowWarm)
            .testTag("driver_incoming_card_${order.displayOrderNo}"),
        shape = RoundedCornerShape(16.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = kindBg,
                    ) {
                        Text(
                            text = kindLabel,
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                color = kindInk,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = order.shortId,
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                color = WasaliNavy,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_clock),
                        contentDescription = null,
                        tint = WasaliGrey,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = timeText,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = WasaliGrey,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(id = R.string.drv_incoming_from_prefix),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Text(
                    text = order.pickupAddress,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(id = R.string.drv_incoming_to_prefix),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Text(
                    text = order.dropoffAddress,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }

            if (order.price != null) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = WasaliCreamBg,
                    border = BorderStroke(1.dp, WasaliCardBorder),
                ) {
                    Text(
                        text = stringResource(
                            id = R.string.drv_incoming_price_fmt,
                            WasaliFormatters.moneyNum(order.price),
                        ),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (isApproved) WasaliPillGreenBg else WasaliApprWaitBg,
                border = BorderStroke(1.dp, if (isApproved) WasaliPillGreenBorder else WasaliApprWaitBorder),
            ) {
                Text(
                    text = stringResource(
                        id = if (isApproved) R.string.drv_incoming_appr_ok else R.string.drv_incoming_appr_wait,
                    ),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = if (isApproved) WasaliPillGreenInk else WasaliApprWaitInk,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .alpha(if (isApproved) 1f else 0.5f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.linearGradient(listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd)),
                    )
                    .clickable(enabled = isApproved && !isAccepting, onClick = onAccept)
                    .padding(vertical = 11.dp, horizontal = 14.dp)
                    .testTag("driver_accept_btn_${order.displayOrderNo}"),
                contentAlignment = Alignment.Center,
            ) {
                if (isAccepting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = WasaliWhite,
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = stringResource(
                                id = if (isApproved) R.string.drv_incoming_accept_btn else R.string.drv_incoming_appr_wait,
                            ),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = WasaliWhite,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                        if (isApproved) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_chevron_left),
                                contentDescription = null,
                                tint = WasaliWhite,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DriverDoneOrderCard(
    order: WasaliOrder,
    onClick: () -> Unit,
) {
    val kindLabel = when (order.kind) {
        OrderKind.BUY -> stringResource(id = R.string.drv_kind_buy)
        OrderKind.RIDE -> stringResource(id = R.string.drv_kind_ride)
        OrderKind.DELIVER -> stringResource(id = R.string.drv_kind_deliver)
    }
    val (kindBg, kindInk) = when (order.kind) {
        OrderKind.BUY -> WasaliPillBlueBg to WasaliPillBlueInk
        OrderKind.RIDE -> Color(0xFFF3EBFF) to Color(0xFF6C2BD9)
        OrderKind.DELIVER -> WasaliPillOrangeBg to WasaliPillOrangeInk
    }
    val timeText = WasaliFormatters.formatArabicClockTime(order.deliveredAt ?: order.createdAtRaw)
        .ifBlank { stringResource(id = R.string.orders_when_today) }
    val pricePart = order.price?.let { WasaliFormatters.moneyText(it) }.orEmpty()
    val metaText = listOfNotNull(pricePart.takeIf { it.isNotBlank() }, timeText).joinToString(" • ")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("driver_done_card_${order.displayOrderNo}"),
        shape = RoundedCornerShape(16.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = RoundedCornerShape(8.dp), color = kindBg) {
                    Text(
                        text = kindLabel,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            color = kindInk,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = stringResource(id = R.string.drv_done_badge),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        color = WasaliPillGreenInk,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
            Text(
                text = order.title,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = WasaliCreamBg,
                border = BorderStroke(1.dp, WasaliCardBorder),
            ) {
                Text(
                    text = metaText,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                )
            }
        }
    }
}

@Composable
fun DriverEmptySectionCard(
    iconRes: Int,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(iconBg, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
            }
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    color = WasaliNavy,
                    textAlign = TextAlign.Center,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            Text(
                text = subtitle,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    color = WasaliGrey,
                    textAlign = TextAlign.Center,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
    }
}

@Composable
fun DriverOrderDetailDialog(
    order: WasaliOrder,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WasaliWhite,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.drv_detail_title),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = order.displayOrderNo,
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
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = order.title,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Text(
                    text = "${stringResource(id = R.string.drv_lbl_pickup)}: ${order.pickupAddress}",
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Text(
                    text = "${stringResource(id = R.string.drv_lbl_dropoff)}: ${order.dropoffAddress}",
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                if (order.price != null) {
                    Text(
                        text = "${stringResource(id = R.string.drv_lbl_amount)}: ${WasaliFormatters.moneyText(order.price)}",
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = WasaliPillGreenInk,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(id = R.string.drv_detail_close),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = WasaliOrange,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
        },
    )
}

private data class DriverNavItem(
    val tab: DriverTab,
    val labelRes: Int,
    val iconRes: Int,
    val testTag: String,
)

@Composable
fun DriverBottomNavBar(
    selectedTab: DriverTab,
    onSelectTab: (DriverTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = listOf(
        DriverNavItem(DriverTab.ORDERS, R.string.drv_nav_orders, R.drawable.ic_nav_orders, "driver_tab_orders"),
        DriverNavItem(DriverTab.CURRENT, R.string.drv_nav_current, R.drawable.ic_route_pin, "driver_tab_current"),
        DriverNavItem(DriverTab.EARNINGS, R.string.drv_nav_earnings, R.drawable.ic_earnings, "driver_tab_earnings"),
        DriverNavItem(DriverTab.ACCOUNT, R.string.drv_nav_account, R.drawable.ic_person, "driver_tab_account"),
    )

    Surface(
        modifier = modifier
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val selected = selectedTab == item.tab
                    val tint = if (selected) WasaliOrange else WasaliTabInactive
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clickable { onSelectTab(item.tab) }
                            .testTag(item.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(3.dp)
                                .background(
                                    if (selected) WasaliOrange else Color.Transparent,
                                    RoundedCornerShape(999.dp),
                                ),
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Icon(
                            painter = painterResource(id = item.iconRes),
                            contentDescription = stringResource(id = item.labelRes),
                            tint = tint,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(id = item.labelRes),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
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
