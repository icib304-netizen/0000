package com.example.ui.track

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.OrderKind
import com.example.data.OrderStatus
import com.example.data.WasaliFormatters
import com.example.data.WasaliOrder
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliDashedDivider
import com.example.ui.theme.WasaliGhostBorder
import com.example.ui.theme.WasaliGradEnd
import com.example.ui.theme.WasaliGradMid
import com.example.ui.theme.WasaliGradStart
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliGrey2
import com.example.ui.theme.WasaliGreyBadgeBg
import com.example.ui.theme.WasaliHoursClock
import com.example.ui.theme.WasaliLocBtnInk
import com.example.ui.theme.WasaliLogoutBorder
import com.example.ui.theme.WasaliLogoutInk
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliOrangeDeep
import com.example.ui.theme.WasaliOrdersCardBorder
import com.example.ui.theme.WasaliPeach
import com.example.ui.theme.WasaliPeach2
import com.example.ui.theme.WasaliPillGreenDot
import com.example.ui.theme.WasaliPillRedBg
import com.example.ui.theme.WasaliPillRedInk
import com.example.ui.theme.WasaliShadowWarm
import com.example.ui.theme.WasaliTrackShadow
import com.example.ui.theme.WasaliWhite

@Composable
internal fun TrackCourierCard(
    loaded: TrackContentState.Loaded,
    modifier: Modifier = Modifier,
    onOpenUrl: (String) -> Unit,
) {
    val context = LocalContext.current
    val courier = loaded.courier
    val cleanPhone = courier.phone.filter { it.isDigit() || it == '+' }
    val digitsOnly = cleanPhone.trimStart('+')
    val hasRating = !courier.rating.isNullOrBlank() && courier.rating != "—"

    TrackCardContainer(modifier = modifier) {
        TrackCardHeader(
            iconRes = R.drawable.ic_person,
            title = stringResource(id = R.string.track_card_courier),
            trailingDotColor = if (courier.isAssigned) WasaliPillGreenDot else WasaliOrange,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(modifier = Modifier.size(48.dp)) {
                    if (courier.isAssigned) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .shadow(6.dp, CircleShape, ambientColor = WasaliTrackShadow, spotColor = WasaliTrackShadow)
                                .background(
                                    Brush.linearGradient(listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd)),
                                    CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = courier.letter,
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 19.sp,
                                    color = WasaliWhite,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .size(13.dp)
                                .background(WasaliPillGreenDot, CircleShape)
                                .border(2.dp, WasaliWhite, CircleShape),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(WasaliGreyBadgeBg, CircleShape)
                                .border(1.dp, WasaliOrdersCardBorder, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_person),
                                contentDescription = null,
                                tint = WasaliGrey2,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = courier.name,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    if (hasRating) {
                        Text(
                            text = stringResource(
                                id = R.string.track_courier_rating_fmt,
                                courier.rating.orEmpty(),
                                courier.reviews ?: "—",
                            ),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = WasaliGrey,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        if (!courier.isAssigned) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_bell),
                                contentDescription = null,
                                tint = WasaliHoursClock,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                        Text(
                            text = courier.vehicle,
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

            if (!courier.isAssigned) {
                Box(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(width = 86.dp, height = 56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(WasaliPeach.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.auth_scooter),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(width = 76.dp, height = 50.dp)
                            .alpha(0.58f),
                    )
                }
            }
        }

        if (cleanPhone.isNotBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(44.dp)
                        .shadow(8.dp, RoundedCornerShape(12.dp), ambientColor = WasaliTrackShadow, spotColor = WasaliTrackShadow)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd)))
                        .clickable {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:+$digitsOnly")),
                                )
                            }
                        }
                        .testTag("track_call_courier_btn"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_phone),
                            contentDescription = null,
                            tint = WasaliWhite,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = stringResource(id = R.string.track_btn_call),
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

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenUrl("https://wa.me/$digitsOnly") }
                        .testTag("track_chat_courier_btn"),
                    shape = RoundedCornerShape(12.dp),
                    color = WasaliWhite,
                    border = BorderStroke(1.5.dp, WasaliGhostBorder),
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_chat_bubble),
                            contentDescription = null,
                            tint = WasaliOrangeDeep,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = stringResource(id = R.string.track_btn_chat),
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

        Spacer(modifier = Modifier.height(14.dp))
        TrackDashedDivider()
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(id = R.string.track_order_no_prefix),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    color = WasaliGrey2,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = loaded.order.displayOrderNo,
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

@Composable
internal fun TrackPriceCard(
    loaded: TrackContentState.Loaded,
    modifier: Modifier = Modifier,
    onAgreePrice: () -> Unit,
    onRequestCancel: () -> Unit,
    onDismissCancelConfirm: () -> Unit,
    onConfirmCancel: () -> Unit,
) {
    val order = loaded.order
    val effStatus = if (loaded.cancelledConfirmed) OrderStatus.CANCELLED else order.status
    val priceStr = WasaliFormatters.moneyNum(order.price).ifBlank { "—" }

    val showAgree = effStatus == OrderStatus.AWAITING_PAYMENT || loaded.priceAgreedConfirmed
    val showCancel = loaded.cancelledConfirmed || effStatus in listOf(
        OrderStatus.PENDING_PRICE,
        OrderStatus.AWAITING_PAYMENT,
        OrderStatus.PENDING_TRANSFER,
        OrderStatus.REJECTED,
        OrderStatus.CONFIRMED,
    )

    TrackCardContainer(modifier = modifier) {
        TrackCardHeader(
            iconRes = R.drawable.ic_cash,
            title = stringResource(id = R.string.track_card_price),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = priceStr,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp,
                        lineHeight = 30.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Text(
                    text = stringResource(id = R.string.track_currency_egp),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }

            loaded.drivingLeg?.let { leg ->
                Text(
                    text = stringResource(
                        id = R.string.track_distance_label,
                        TrackFormatters.formatDistanceArabic(leg.distanceMeters),
                    ),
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

        if (showAgree || showCancel) {
            Spacer(modifier = Modifier.height(14.dp))
            TrackDashedDivider()
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (showAgree) {
                    val enabled = !loaded.isMutating && !loaded.priceAgreedConfirmed
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(44.dp)
                            .alpha(if (loaded.priceAgreedConfirmed) 0.85f else 1f)
                            .shadow(8.dp, RoundedCornerShape(12.dp), ambientColor = WasaliTrackShadow, spotColor = WasaliTrackShadow)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd)))
                            .clickable(enabled = enabled, onClick = onAgreePrice)
                            .testTag("track_agree_price_btn"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_step_check),
                                contentDescription = null,
                                tint = WasaliWhite,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = stringResource(
                                    id = if (loaded.priceAgreedConfirmed) R.string.track_btn_agreed else R.string.track_btn_agree,
                                ),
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

                if (showCancel) {
                    val enabled = !loaded.isMutating && !loaded.cancelledConfirmed
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(44.dp)
                            .alpha(if (loaded.cancelledConfirmed) 0.7f else 1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = enabled, onClick = onRequestCancel)
                            .testTag("track_cancel_order_btn"),
                        shape = RoundedCornerShape(12.dp),
                        color = WasaliWhite,
                        border = BorderStroke(1.3.dp, WasaliLogoutBorder),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .border(1.3.dp, WasaliLogoutInk, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_close),
                                    contentDescription = null,
                                    tint = WasaliLogoutInk,
                                    modifier = Modifier.size(11.dp),
                                )
                            }
                            Text(
                                text = stringResource(
                                    id = if (loaded.cancelledConfirmed) R.string.track_btn_cancelled else R.string.track_btn_cancel,
                                ),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = WasaliLogoutInk,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                    }
                }
            }
        }

        if (loaded.showCancelConfirm) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = WasaliPillRedBg,
                border = BorderStroke(1.dp, WasaliLogoutBorder),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(id = R.string.track_cancel_confirm_q),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = WasaliPillRedInk,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(WasaliPillRedInk)
                                .clickable(enabled = !loaded.isMutating, onClick = onConfirmCancel)
                                .testTag("track_cancel_yes_btn"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(id = R.string.track_cancel_confirm_yes),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp,
                                    color = WasaliWhite,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !loaded.isMutating, onClick = onDismissCancelConfirm)
                                .testTag("track_cancel_no_btn"),
                            shape = RoundedCornerShape(10.dp),
                            color = WasaliWhite,
                            border = BorderStroke(1.dp, WasaliLogoutBorder),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(id = R.string.track_cancel_confirm_no),
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp,
                                        color = WasaliPillRedInk,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun TrackSummaryCard(
    order: WasaliOrder,
    modifier: Modifier = Modifier,
) {
    val typeLabel = when (order.kind) {
        OrderKind.RIDE -> stringResource(id = R.string.order_tab_ride)
        OrderKind.BUY -> stringResource(id = R.string.track_type_buy)
        OrderKind.DELIVER -> stringResource(id = R.string.order_tab_deliver)
    }
    val priceStr = WasaliFormatters.moneyNum(order.price).ifBlank { "—" }

    TrackCardContainer(modifier = modifier) {
        TrackCardHeader(
            iconRes = R.drawable.ic_step_box,
            title = stringResource(id = R.string.track_card_summary),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = order.title,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.5.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .background(WasaliPeach, RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = typeLabel,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp,
                        color = WasaliLocBtnInk,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
        }

        TrackSummaryRow(
            iconRes = R.drawable.ic_pin_outline,
            label = stringResource(id = R.string.track_sum_from),
            value = order.pickupAddress,
        )
        TrackSummaryRow(
            iconRes = R.drawable.ic_pin_outline,
            label = stringResource(id = R.string.track_sum_to),
            value = order.dropoffAddress,
        )
        TrackSummaryRow(
            iconRes = R.drawable.ic_phone,
            label = stringResource(id = R.string.track_sum_phone),
            value = order.customerPhone.ifBlank { "—" },
        )

        Spacer(modifier = Modifier.height(14.dp))
        TrackDashedDivider()
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(id = R.string.track_card_price),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = priceStr,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = WasaliOrangeDeep,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Text(
                    text = stringResource(id = R.string.track_currency_egp),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
        }
    }
}

@Composable
private fun TrackSummaryRow(
    iconRes: Int,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(WasaliPeach, RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = WasaliOrange,
                modifier = Modifier.size(14.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.5.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            Text(
                text = value,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 19.sp,
                    color = WasaliGrey,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
    }
}

@Composable
internal fun TrackCardContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.shadow(
            elevation = 10.dp,
            shape = RoundedCornerShape(20.dp),
            ambientColor = WasaliShadowWarm,
            spotColor = WasaliShadowWarm,
        ),
        shape = RoundedCornerShape(20.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            content()
        }
    }
}

@Composable
internal fun TrackCardHeader(
    iconRes: Int,
    title: String,
    trailingDotColor: androidx.compose.ui.graphics.Color? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(WasaliPeach2, RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = WasaliOrange,
                    modifier = Modifier.size(15.dp),
                )
            }
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
        if (trailingDotColor != null) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(trailingDotColor, CircleShape),
            )
        }
    }
}

@Composable
internal fun TrackDashedDivider() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp),
    ) {
        drawLine(
            color = WasaliDashedDivider,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
        )
    }
}
