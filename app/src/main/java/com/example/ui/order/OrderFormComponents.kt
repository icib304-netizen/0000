package com.example.ui.order

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.WasaliFormatters
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliCardBorder
import com.example.ui.theme.WasaliErrorBg
import com.example.ui.theme.WasaliErrorBorder
import com.example.ui.theme.WasaliErrorInk
import com.example.ui.theme.WasaliFieldBg
import com.example.ui.theme.WasaliGradEnd
import com.example.ui.theme.WasaliGradMid
import com.example.ui.theme.WasaliGradStart
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliGrey2
import com.example.ui.theme.WasaliInputBorder
import com.example.ui.theme.WasaliLocAutoBg
import com.example.ui.theme.WasaliLocAutoBorder
import com.example.ui.theme.WasaliLocAutoInk
import com.example.ui.theme.WasaliLocBtnBg
import com.example.ui.theme.WasaliLocBtnBorder
import com.example.ui.theme.WasaliLocBtnInk
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliPeach
import com.example.ui.theme.WasaliPlaceholder
import com.example.ui.theme.WasaliShadowWarm
import com.example.ui.theme.WasaliWarnBg
import com.example.ui.theme.WasaliWarnBorder
import com.example.ui.theme.WasaliWarnInk
import com.example.ui.theme.WasaliWhite

/**
 * Warm rounded section card in the Wasali visual spirit grouping each HTML `.sect` block.
 */
@Composable
internal fun OrderSectionCard(
    title: String,
    iconRes: Int,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = WasaliShadowWarm,
                spotColor = WasaliShadowWarm,
            ),
        shape = RoundedCornerShape(18.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliCardBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(WasaliPeach, RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = WasaliOrange,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
            content()
        }
    }
}

/**
 * Exact HTML `.f` input field styled with Wasali warm rounded border and peach icon badge.
 */
@Composable
internal fun OrderInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    iconRes: Int,
    testTag: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorText: String? = null,
    isPhone: Boolean = false,
    imeAction: ImeAction = ImeAction.Next,
    onBlur: (() -> Unit)? = null,
    belowInput: (@Composable ColumnScope.() -> Unit)? = null,
) {
    var isFocused by remember { mutableStateOf(false) }
    var hadFocus by remember { mutableStateOf(false) }

    val borderColor = when {
        isError -> WasaliErrorBorder
        isFocused -> WasaliOrange
        else -> WasaliInputBorder
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = if (isError) WasaliErrorInk else WasaliOrange,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(if (isError) WasaliErrorBg else WasaliFieldBg, RoundedCornerShape(13.dp))
                .border(1.3.dp, borderColor, RoundedCornerShape(13.dp))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(WasaliPeach, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = WasaliOrange,
                    modifier = Modifier.size(15.dp),
                )
            }
            Spacer(modifier = Modifier.width(9.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp,
                            color = WasaliPlaceholder,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    cursorBrush = SolidColor(WasaliOrange),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (isPhone) KeyboardType.Phone else KeyboardType.Text,
                        imeAction = imeAction,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                hadFocus = true
                                isFocused = true
                            } else {
                                isFocused = false
                                if (hadFocus && onBlur != null) {
                                    onBlur()
                                }
                            }
                        }
                        .testTag(testTag),
                )
            }
        }
        if (isError && !errorText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = errorText,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = WasaliErrorInk,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
        if (belowInput != null) {
            Spacer(modifier = Modifier.height(7.dp))
            belowInput()
        }
    }
}

/**
 * Exact `.locauto` status pill + `.locbtn` ("حدد مكانك على الخريطة") from HTML pickup field.
 */
@Composable
internal fun OrderLocationControls(
    locAuto: LocAutoState,
    onOpenMap: () -> Unit,
    onRequestLocationPermission: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val (bg, border, ink, label) = when (locAuto) {
            LocAutoState.Detecting -> Quad(
                WasaliPeach,
                WasaliLocBtnBorder,
                WasaliLocBtnInk,
                stringResource(id = R.string.order_loc_detecting),
            )
            LocAutoState.Detected -> Quad(
                WasaliLocAutoBg,
                WasaliLocAutoBorder,
                WasaliLocAutoInk,
                stringResource(id = R.string.order_loc_detected),
            )
            is LocAutoState.WeakAccuracy -> Quad(
                WasaliWarnBg,
                WasaliWarnBorder,
                WasaliWarnInk,
                stringResource(
                    id = R.string.order_loc_weak,
                    WasaliFormatters.toArabicDigits(locAuto.accuracyMeters.toString()),
                ),
            )
            LocAutoState.NeedPermission -> Quad(
                WasaliWarnBg,
                WasaliWarnBorder,
                WasaliWarnInk,
                stringResource(id = R.string.order_loc_need_perm),
            )
            LocAutoState.Failed -> Quad(
                WasaliErrorBg,
                WasaliErrorBorder,
                WasaliErrorInk,
                stringResource(id = R.string.order_loc_failed),
            )
        }

        Surface(
            modifier = Modifier
                .weight(1f)
                .then(
                    if (locAuto is LocAutoState.NeedPermission) {
                        Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onRequestLocationPermission)
                    } else {
                        Modifier
                    },
                )
                .testTag("order_loc_auto_pill"),
            shape = RoundedCornerShape(10.dp),
            color = bg,
            border = BorderStroke(1.dp, border),
        ) {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp,
                    color = ink,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            )
        }

        Surface(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenMap)
                .testTag("order_open_map_button"),
            shape = RoundedCornerShape(10.dp),
            color = WasaliLocBtnBg,
            border = BorderStroke(1.2.dp, WasaliLocBtnBorder),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_crosshair),
                    contentDescription = null,
                    tint = WasaliLocBtnInk,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = stringResource(id = R.string.order_loc_btn),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = WasaliLocBtnInk,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Exact `.special` warning banner shown ONLY on the `buy` tab.
 */
@Composable
internal fun OrderBuyWarningBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = WasaliWarnBg,
        border = BorderStroke(1.dp, WasaliWarnBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_warning),
                contentDescription = null,
                tint = WasaliWarnInk,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(17.dp),
            )
            Text(
                text = stringResource(id = R.string.order_buy_special_note),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    lineHeight = 18.sp,
                    color = WasaliWarnInk,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
    }
}

/**
 * Payment radio option card — strictly 2 options matching HTML `.pay__o`.
 */
@Composable
internal fun OrderPaymentOptionCard(
    selected: Boolean,
    title: String,
    description: String,
    iconRes: Int,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .shadow(
                elevation = if (selected) 8.dp else 2.dp,
                shape = RoundedCornerShape(14.dp),
                ambientColor = WasaliShadowWarm,
                spotColor = WasaliShadowWarm,
            )
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) WasaliPeach else WasaliWhite,
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.1.dp,
            color = if (selected) WasaliOrange else WasaliInputBorder,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .background(
                        if (selected) WasaliOrange else Color.Transparent,
                        CircleShape,
                    )
                    .border(
                        width = 1.6.dp,
                        color = if (selected) WasaliOrange else WasaliPlaceholder,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_step_check),
                        contentDescription = null,
                        tint = WasaliWhite,
                        modifier = Modifier.size(11.dp),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    maxLines = 2,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 9.5.sp,
                        lineHeight = 13.sp,
                        color = WasaliGrey2,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    maxLines = 2,
                )
            }

            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = WasaliOrange,
                modifier = Modifier.size(21.dp),
            )
        }
    }
}

/**
 * Primary orange gradient submit button matching `.submit`.
 */
@Composable
internal fun OrderSubmitGradientButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(14.dp),
                ambientColor = Color(0x66F4520C),
                spotColor = Color(0x66F4520C),
            )
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd),
                ),
            )
            .clickable(enabled = !isLoading, onClick = onClick)
            .testTag("order_submit_button"),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = WasaliWhite,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            if (!isLoading) {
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

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
