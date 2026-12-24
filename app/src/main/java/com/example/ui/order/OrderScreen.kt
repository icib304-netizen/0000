package com.example.ui.order

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.GeoPoint
import com.example.data.GeocodingService
import com.example.data.OrderErrorCode
import com.example.data.OrderKind
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliCardBorder
import com.example.ui.theme.WasaliCreamBg
import com.example.ui.theme.WasaliGradEnd
import com.example.ui.theme.WasaliGradMid
import com.example.ui.theme.WasaliGradStart
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliLine
import com.example.ui.theme.WasaliLocInk
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliPeach
import com.example.ui.theme.WasaliShadowWarm
import com.example.ui.theme.WasaliTabTrackBg
import com.example.ui.theme.WasaliWhite

/**
 * Native New Order screen (`طلب جديد` / `اشتري لي من محل` / `مشاوير`).
 * Strictly mirrors every single element in `wasali-order_2f49e7e8.html`
 * with warm Wasali visual styling and real GPS + interactive OSM map picker + live Supabase insert.
 */
@Composable
fun OrderScreen(
    uiState: OrderUiState,
    geocodingService: GeocodingService,
    scopeLabel: String,
    onBack: () -> Unit,
    onSelectKind: (OrderKind) -> Unit,
    onSelectPayment: (PayChoice) -> Unit,
    onPickupAddressChange: (String) -> Unit,
    onPickupLandmarkChange: (String) -> Unit,
    onPickupPhoneChange: (String) -> Unit,
    onPickupPhoneBlur: () -> Unit,
    onItemTitleChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onDropoffAddressChange: (String) -> Unit,
    onDropoffLandmarkChange: (String) -> Unit,
    onDropoffPhoneChange: (String) -> Unit,
    onDropoffPhoneBlur: () -> Unit,
    onOpenMap: () -> Unit,
    onCloseMap: () -> Unit,
    onConfirmMapLocation: (GeoPoint, String) -> Unit,
    onLocationDetecting: () -> Unit,
    onLocationPermissionDenied: () -> Unit,
    onLocationFailed: () -> Unit,
    onAutoLocationFix: (GeoPoint) -> Unit,
    onSubmitClick: (pickupLabel: String, itemLabel: String, dropoffLabel: String, dropoffPhoneLabel: String) -> Unit,
    onShowGlobalNotice: (String) -> Unit,
    onNoticeConsumed: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val triggerGpsFix = remember(context) {
        {
            onLocationDetecting()
            fetchBestSingleLocation(
                context = context,
                onSuccess = { point -> onAutoLocationFix(point) },
                onFailure = onLocationFailed,
            )
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            triggerGpsFix()
        } else {
            onLocationPermissionDenied()
        }
    }

    val requestLocationFlow = remember(context) {
        {
            val hasFine = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED
            val hasCoarse = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED
            if (hasFine || hasCoarse) {
                triggerGpsFix()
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

    // Attempt automatic location fix once when opening the screen
    LaunchedEffect(Unit) {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            triggerGpsFix()
        } else {
            onLocationPermissionDenied()
        }
    }

    // Format OrderNotice into exact Arabic toast messages from HTML
    val msgInvalidPhone = stringResource(id = R.string.order_err_phone_invalid)
    val msgPinRequired = stringResource(id = R.string.order_err_pin_required)
    val msgSessionOld = stringResource(id = R.string.order_err_session_old)
    val msgDuplicate = stringResource(id = R.string.order_err_duplicate)
    val msgStatusChanged = stringResource(id = R.string.order_err_status_changed)
    val msgGeneric = stringResource(id = R.string.order_err_generic)

    val formattedNotice = when (val n = uiState.notice) {
        null -> null
        is OrderNotice.MissingFields ->
            stringResource(id = R.string.order_err_missing_fields, n.fieldLabels.joinToString("، "))
        OrderNotice.PinRequired -> msgPinRequired
        OrderNotice.InvalidPhone -> msgInvalidPhone
        is OrderNotice.Created ->
            stringResource(id = R.string.order_success_toast, n.orderNo)
        is OrderNotice.SubmitError -> {
            val reason = when (n.code) {
                OrderErrorCode.SESSION_OLD -> msgSessionOld
                OrderErrorCode.DUPLICATE -> msgDuplicate
                OrderErrorCode.STATUS_CHANGED -> msgStatusChanged
                OrderErrorCode.SERVER_ARABIC -> n.rawMessage
                OrderErrorCode.GENERIC -> msgGeneric
            }
            stringResource(id = R.string.order_err_submit_prefix, reason)
        }
    }

    LaunchedEffect(uiState.noticeTick) {
        if (formattedNotice != null) {
            onShowGlobalNotice(formattedNotice)
            onNoticeConsumed()
        }
    }

    val isRide = uiState.kind == OrderKind.RIDE
    val isBuy = uiState.kind == OrderKind.BUY
    val fields = uiState.activeFields

    val screenTitle = when (uiState.kind) {
        OrderKind.DELIVER -> stringResource(id = R.string.order_title_deliver)
        OrderKind.BUY -> stringResource(id = R.string.order_title_buy)
        OrderKind.RIDE -> stringResource(id = R.string.order_title_ride)
    }

    val secPickupTitle = if (isRide) {
        stringResource(id = R.string.order_sec_pickup_ride)
    } else {
        stringResource(id = R.string.order_sec_pickup_default)
    }
    val lblPickup = if (isRide) {
        stringResource(id = R.string.order_lbl_pickup_ride)
    } else {
        stringResource(id = R.string.order_lbl_pickup_default)
    }
    val phPickup = if (isRide) {
        stringResource(id = R.string.order_ph_pickup_ride)
    } else {
        stringResource(id = R.string.order_ph_pickup_default)
    }
    val phPickupLandmark = if (isRide) {
        stringResource(id = R.string.order_ph_landmark_pickup_ride)
    } else {
        stringResource(id = R.string.order_ph_landmark_pickup_default)
    }

    val secWhatTitle = if (isRide) {
        stringResource(id = R.string.order_sec_what_ride)
    } else {
        stringResource(id = R.string.order_sec_what_default)
    }
    val lblItem = when (uiState.kind) {
        OrderKind.DELIVER -> stringResource(id = R.string.order_lbl_item_deliver)
        OrderKind.BUY -> stringResource(id = R.string.order_lbl_item_buy)
        OrderKind.RIDE -> stringResource(id = R.string.order_lbl_item_ride)
    }
    val phItem = when (uiState.kind) {
        OrderKind.DELIVER -> stringResource(id = R.string.order_ph_item_deliver)
        OrderKind.BUY -> stringResource(id = R.string.order_ph_item_buy)
        OrderKind.RIDE -> stringResource(id = R.string.order_ph_item_ride)
    }
    val itemIcon = when (uiState.kind) {
        OrderKind.DELIVER -> R.drawable.ic_service_parcel
        OrderKind.BUY -> R.drawable.ic_service_store
        OrderKind.RIDE -> R.drawable.ic_route_pin
    }

    val secDropoffTitle = if (isRide) {
        stringResource(id = R.string.order_sec_dropoff_ride)
    } else {
        stringResource(id = R.string.order_sec_dropoff_default)
    }
    val lblDropoff = if (isRide) {
        stringResource(id = R.string.order_lbl_dropoff_ride)
    } else {
        stringResource(id = R.string.order_lbl_dropoff_default)
    }
    val phDropoff = if (isRide) {
        stringResource(id = R.string.order_ph_dropoff_ride)
    } else {
        stringResource(id = R.string.order_ph_dropoff_default)
    }
    val lblDropoffPhone = if (isRide) {
        stringResource(id = R.string.order_lbl_phone_ride)
    } else {
        stringResource(id = R.string.order_lbl_phone_deliver)
    }

    // Payment labels strictly matching HTML JS `PAY` object (2 options ONLY)
    val onlineTitle = if (isBuy) {
        stringResource(id = R.string.order_pay_online_title_buy)
    } else {
        stringResource(id = R.string.order_pay_online_title_default)
    }
    val onlineDesc = if (isBuy) {
        stringResource(id = R.string.order_pay_online_desc_buy)
    } else {
        stringResource(id = R.string.order_pay_online_desc_default)
    }
    val cashTitle = if (isBuy) {
        stringResource(id = R.string.order_pay_cash_title_buy)
    } else {
        stringResource(id = R.string.order_pay_cash_title_default)
    }
    val cashDesc = if (isBuy) {
        stringResource(id = R.string.order_pay_cash_desc_buy)
    } else {
        stringResource(id = R.string.order_pay_cash_desc_default)
    }

    val displayScope = scopeLabel.ifBlank { stringResource(id = R.string.order_chip_default_scope) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(WasaliWhite, WasaliCreamBg, WasaliCreamBg),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header: Back arrow + Title (with orange underline) + Area scope chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .shadow(4.dp, CircleShape, ambientColor = WasaliShadowWarm)
                        .clip(CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("order_back_button"),
                    shape = CircleShape,
                    color = WasaliWhite,
                    border = BorderStroke(1.dp, WasaliCardBorder),
                ) {
                    Box(contentAlignment = Alignment.Center) {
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
                        text = screenTitle,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            lineHeight = 25.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    Icon(
                        painter = painterResource(id = R.drawable.ic_brand_line),
                        contentDescription = null,
                        tint = WasaliOrange,
                        modifier = Modifier
                            .width(44.dp)
                            .height(5.dp),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = WasaliPeach,
                    border = BorderStroke(1.dp, WasaliLine),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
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
                            text = displayScope,
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = WasaliLocInk,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Always 3 service tabs + scooter thumb (exact HTML `.tabsrow`)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .background(WasaliTabTrackBg, RoundedCornerShape(14.dp))
                        .border(1.dp, WasaliCardBorder, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    OrderTabButton(
                        selected = uiState.kind == OrderKind.DELIVER,
                        label = stringResource(id = R.string.order_tab_deliver),
                        iconRes = R.drawable.ic_service_parcel,
                        testTag = "order_tab_deliver",
                        onClick = { onSelectKind(OrderKind.DELIVER) },
                        modifier = Modifier.weight(1f),
                    )
                    OrderTabButton(
                        selected = uiState.kind == OrderKind.BUY,
                        label = stringResource(id = R.string.order_tab_buy),
                        iconRes = R.drawable.ic_service_store,
                        testTag = "order_tab_buy",
                        onClick = { onSelectKind(OrderKind.BUY) },
                        modifier = Modifier.weight(1f),
                    )
                    OrderTabButton(
                        selected = uiState.kind == OrderKind.RIDE,
                        label = stringResource(id = R.string.order_tab_ride),
                        iconRes = R.drawable.ic_route_pin,
                        testTag = "order_tab_ride",
                        onClick = { onSelectKind(OrderKind.RIDE) },
                        modifier = Modifier.weight(1f),
                    )
                }

                Box(
                    modifier = Modifier
                        .size(width = 48.dp, height = 46.dp)
                        .background(WasaliPeach, RoundedCornerShape(12.dp))
                        .border(1.dp, WasaliLine, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.hero_scooter),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp),
                    )
                }
            }

            // Section 1: أنا فين؟ / هتركب منين؟
            OrderSectionCard(
                title = secPickupTitle,
                iconRes = R.drawable.ic_pin_outline,
            ) {
                OrderInputField(
                    label = lblPickup,
                    value = fields.pickupAddress,
                    onValueChange = onPickupAddressChange,
                    placeholder = phPickup,
                    iconRes = R.drawable.ic_pin_outline,
                    testTag = "order_pickup_input",
                    belowInput = {
                        OrderLocationControls(
                            locAuto = uiState.locAuto,
                            onOpenMap = onOpenMap,
                            onRequestLocationPermission = requestLocationFlow,
                        )
                    },
                )
                OrderInputField(
                    label = stringResource(id = R.string.order_lbl_landmark),
                    value = fields.pickupLandmark,
                    onValueChange = onPickupLandmarkChange,
                    placeholder = phPickupLandmark,
                    iconRes = R.drawable.ic_flag,
                    testTag = "order_pickup_landmark_input",
                )
                OrderInputField(
                    label = stringResource(id = R.string.order_lbl_place_phone),
                    value = fields.pickupPhone,
                    onValueChange = onPickupPhoneChange,
                    placeholder = stringResource(id = R.string.order_ph_phone),
                    iconRes = R.drawable.ic_phone,
                    isPhone = true,
                    isError = uiState.phoneErrorField == "pickup_phone",
                    errorText = msgInvalidPhone,
                    onBlur = onPickupPhoneBlur,
                    testTag = "order_pickup_phone_input",
                )
            }

            // Section 2: عايز إيه؟ / تفاصيل المشوار
            OrderSectionCard(
                title = secWhatTitle,
                iconRes = itemIcon,
            ) {
                OrderInputField(
                    label = lblItem,
                    value = fields.itemTitle,
                    onValueChange = onItemTitleChange,
                    placeholder = phItem,
                    iconRes = if (isBuy) R.drawable.ic_service_parcel else itemIcon,
                    testTag = "order_item_input",
                )
                OrderInputField(
                    label = stringResource(id = R.string.order_lbl_notes),
                    value = fields.notes,
                    onValueChange = onNotesChange,
                    placeholder = stringResource(id = R.string.order_ph_notes),
                    iconRes = R.drawable.ic_notes,
                    testTag = "order_notes_input",
                )
                if (isBuy) {
                    OrderBuyWarningBanner()
                }
            }

            // Section 3: توصّل فين؟ / رايح فين؟
            OrderSectionCard(
                title = secDropoffTitle,
                iconRes = if (isRide) R.drawable.ic_flag else R.drawable.ic_pin_outline,
            ) {
                OrderInputField(
                    label = lblDropoff,
                    value = fields.dropoffAddress,
                    onValueChange = onDropoffAddressChange,
                    placeholder = phDropoff,
                    iconRes = R.drawable.ic_pin_outline,
                    testTag = "order_dropoff_input",
                )
                // Strictly matches HTML: NO landmark field on `ride` dropoff section
                if (!isRide) {
                    OrderInputField(
                        label = stringResource(id = R.string.order_lbl_landmark),
                        value = fields.dropoffLandmark,
                        onValueChange = onDropoffLandmarkChange,
                        placeholder = stringResource(id = R.string.order_ph_landmark_dropoff),
                        iconRes = R.drawable.ic_flag,
                        testTag = "order_dropoff_landmark_input",
                    )
                }
                OrderInputField(
                    label = lblDropoffPhone,
                    value = fields.dropoffPhone,
                    onValueChange = onDropoffPhoneChange,
                    placeholder = stringResource(id = R.string.order_ph_phone),
                    iconRes = R.drawable.ic_phone,
                    isPhone = true,
                    imeAction = ImeAction.Done,
                    isError = uiState.phoneErrorField == "dropoff_phone",
                    errorText = msgInvalidPhone,
                    onBlur = onDropoffPhoneBlur,
                    testTag = "order_dropoff_phone_input",
                )
            }

            // Payment Section: strictly 2 options matching HTML `.pay`
            OrderSectionCard(
                title = stringResource(id = R.string.order_lbl_payment),
                iconRes = R.drawable.ic_wallet,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OrderPaymentOptionCard(
                        selected = uiState.payment == PayChoice.ONLINE,
                        title = onlineTitle,
                        description = onlineDesc,
                        iconRes = R.drawable.ic_wallet,
                        testTag = "order_pay_online",
                        onClick = { onSelectPayment(PayChoice.ONLINE) },
                        modifier = Modifier.weight(1f),
                    )
                    OrderPaymentOptionCard(
                        selected = uiState.payment == PayChoice.CASH,
                        title = cashTitle,
                        description = cashDesc,
                        iconRes = R.drawable.ic_cash,
                        testTag = "order_pay_cash",
                        onClick = { onSelectPayment(PayChoice.CASH) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Terms text + Submit CTA + Assurance note
            Text(
                text = stringResource(id = R.string.order_terms_text),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    lineHeight = 18.sp,
                    color = WasaliGrey,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
            )

            OrderSubmitGradientButton(
                text = if (uiState.isSubmitting) {
                    stringResource(id = R.string.order_sending)
                } else {
                    stringResource(id = R.string.order_submit_btn)
                },
                isLoading = uiState.isSubmitting,
                onClick = {
                    onSubmitClick(lblPickup, lblItem, lblDropoff, lblDropoffPhone)
                },
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_shield_check),
                    contentDescription = null,
                    tint = WasaliOrange,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(id = R.string.order_submit_note),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
        }
    }

    if (uiState.mapDialogOpen) {
        OrderMapPickerDialog(
            geocodingService = geocodingService,
            initialCenter = uiState.pickupPoint
                ?: geocodingService.getLastPosition()
                ?: GeocodingService.DEFAULT_CENTER,
            initialAddress = fields.pickupAddress,
            gpsAccuracyMeters = uiState.mapGpsAccuracy,
            onRequestMyLocation = requestLocationFlow,
            onDismiss = onCloseMap,
            onConfirm = onConfirmMapLocation,
        )
    }
}

@Composable
private fun OrderTabButton(
    selected: Boolean,
    label: String,
    iconRes: Int,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgModifier = if (selected) {
        Modifier
            .shadow(6.dp, RoundedCornerShape(11.dp), ambientColor = Color(0x40FB6410))
            .background(
                Brush.linearGradient(listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd)),
                RoundedCornerShape(11.dp),
            )
    } else {
        Modifier.background(Color.Transparent, RoundedCornerShape(11.dp))
    }

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .clip(RoundedCornerShape(11.dp))
            .then(bgModifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val tint = if (selected) WasaliWhite else WasaliNavy
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = if (selected) WasaliWhite else WasaliOrange,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                color = tint,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@SuppressLint("MissingPermission")
private fun fetchBestSingleLocation(
    context: Context,
    onSuccess: (GeoPoint) -> Unit,
    onFailure: () -> Unit,
) {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    if (manager == null) {
        onFailure()
        return
    }

    val providers = listOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER,
    )
    var bestLast: Location? = null
    for (p in providers) {
        val loc = runCatching { manager.getLastKnownLocation(p) }.getOrNull() ?: continue
        if (bestLast == null || loc.time > bestLast.time) {
            bestLast = loc
        }
    }

    val isFresh = bestLast != null && (System.currentTimeMillis() - bestLast.time) < 120_000L
    if (bestLast != null && isFresh) {
        onSuccess(
            GeoPoint(
                lat = bestLast.latitude,
                lng = bestLast.longitude,
                accuracyMeters = if (bestLast.hasAccuracy()) bestLast.accuracy else null,
            ),
        )
        return
    }

    val activeProvider = when {
        runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ->
            LocationManager.GPS_PROVIDER
        runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) ->
            LocationManager.NETWORK_PROVIDER
        else -> null
    }

    if (activeProvider == null) {
        if (bestLast != null) {
            onSuccess(
                GeoPoint(
                    lat = bestLast.latitude,
                    lng = bestLast.longitude,
                    accuracyMeters = if (bestLast.hasAccuracy()) bestLast.accuracy else null,
                ),
            )
        } else {
            onFailure()
        }
        return
    }

    var delivered = false
    val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            if (delivered) return
            delivered = true
            runCatching { manager.removeUpdates(this) }
            onSuccess(
                GeoPoint(
                    lat = location.latitude,
                    lng = location.longitude,
                    accuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
                ),
            )
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {
            if (!delivered && bestLast != null) {
                delivered = true
                onSuccess(
                    GeoPoint(
                        lat = bestLast.latitude,
                        lng = bestLast.longitude,
                        accuracyMeters = if (bestLast.hasAccuracy()) bestLast.accuracy else null,
                    ),
                )
            }
        }
    }

    val started = runCatching {
        manager.requestLocationUpdates(
            activeProvider,
            0L,
            0f,
            listener,
            Looper.getMainLooper(),
        )
    }.isSuccess

    if (!started) {
        if (bestLast != null) {
            onSuccess(
                GeoPoint(
                    lat = bestLast.latitude,
                    lng = bestLast.longitude,
                    accuracyMeters = if (bestLast.hasAccuracy()) bestLast.accuracy else null,
                ),
            )
        } else {
            onFailure()
        }
    }
}
