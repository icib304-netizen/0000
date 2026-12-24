package com.example.ui.account

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SavedAddress
import com.example.ui.components.WasaliAutoRefreshEffect
import com.example.ui.components.WasaliPullToRefreshBox
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliAddBtnBorder
import com.example.ui.theme.WasaliAddBtnInk
import com.example.ui.theme.WasaliChevronSoft
import com.example.ui.theme.WasaliDividerSoft
import com.example.ui.theme.WasaliEditBorder
import com.example.ui.theme.WasaliEditInk
import com.example.ui.theme.WasaliGradEnd
import com.example.ui.theme.WasaliGradMid
import com.example.ui.theme.WasaliGradStart
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliHoursClock
import com.example.ui.theme.WasaliLocBtnBg
import com.example.ui.theme.WasaliLogoutBorder
import com.example.ui.theme.WasaliLogoutInk
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliOrdersCardBorder
import com.example.ui.theme.WasaliPeach
import com.example.ui.theme.WasaliPillGreenDot
import com.example.ui.theme.WasaliShadowWarm
import com.example.ui.theme.WasaliWhatsApp1
import com.example.ui.theme.WasaliWhatsApp2
import com.example.ui.theme.WasaliWhite

private val HOME_ADDR_REGEX = Regex("بيت|البيت")
private val WORK_ADDR_REGEX = Regex("شغل|الشغل")

@Composable
fun AccountScreen(
    uiState: AccountUiState,
    onPullRefresh: () -> Unit,
    onAutoRefresh: () -> Unit,
    onBackHome: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onOpenAddAddress: () -> Unit,
    onOpenLogoutConfirm: () -> Unit,
    onDismissModal: () -> Unit,
    onDraftNameChange: (String) -> Unit,
    onDraftPhoneChange: (String) -> Unit,
    onDraftPlaceChange: (String) -> Unit,
    onDraftAddressLabelChange: (String) -> Unit,
    onDraftAddressDetailsChange: (String) -> Unit,
    onConfirmModal: () -> Unit,
    onShowGlobalNotice: (String) -> Unit,
    onNoticeConsumed: () -> Unit,
) {
    BackHandler {
        if (uiState.modalMode != null) {
            onDismissModal()
        } else {
            onBackHome()
        }
    }

    WasaliAutoRefreshEffect(
        intervalMs = 20_000L,
        onRefresh = onAutoRefresh,
    )

    val context = LocalContext.current

    val noticeText = when (uiState.notice) {
        AccountNotice.PROFILE_SAVED -> stringResource(id = R.string.acc_toast_saved)
        AccountNotice.ADDRESS_ADDED -> stringResource(id = R.string.acc_toast_addr_added)
        AccountNotice.LOGGED_OUT -> stringResource(id = R.string.acc_toast_logged_out)
        null -> null
    }

    LaunchedEffect(uiState.notice) {
        if (!noticeText.isNullOrBlank()) {
            onShowGlobalNotice(noticeText)
            onNoticeConsumed()
        }
    }

    val openWhatsApp: () -> Unit = {
        val digits = uiState.whatsapp.filter { it.isDigit() }.ifBlank { "201065290347" }
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits"))
            context.startActivity(intent)
        }
    }

    WasaliPullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onPullRefresh,
        modifier = Modifier
            .fillMaxSize()
            .background(WasaliWhite),
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
        ) {
            val isTwoColumn = maxWidth >= 800.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(top = 14.dp, bottom = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = if (isTwoColumn) 980.dp else 600.dp),
                ) {
                    AccountHeader(
                        isSignedIn = uiState.isSignedIn,
                        firstName = uiState.firstName,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isTwoColumn) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(
                                modifier = Modifier.width(340.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                ProfileSummaryCard(
                                    uiState = uiState,
                                    onEditClick = onOpenEditProfile,
                                )
                                SupportAndLogoutCard(
                                    hours = uiState.hours,
                                    onWhatsAppClick = openWhatsApp,
                                    onLogoutClick = onOpenLogoutConfirm,
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                AddressesCard(
                                    addresses = uiState.addresses,
                                    onAddAddressClick = onOpenAddAddress,
                                )
                                AccountLinksCard(
                                    onOrdersClick = onOpenOrders,
                                    onHelpClick = openWhatsApp,
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ProfileSummaryCard(
                                uiState = uiState,
                                onEditClick = onOpenEditProfile,
                            )
                            SupportAndLogoutCard(
                                hours = uiState.hours,
                                onWhatsAppClick = openWhatsApp,
                                onLogoutClick = onOpenLogoutConfirm,
                            )
                            AddressesCard(
                                addresses = uiState.addresses,
                                onAddAddressClick = onOpenAddAddress,
                            )
                            AccountLinksCard(
                                onOrdersClick = onOpenOrders,
                                onHelpClick = openWhatsApp,
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.modalMode != null) {
        AccountActionDialog(
            uiState = uiState,
            onDismiss = onDismissModal,
            onDraftNameChange = onDraftNameChange,
            onDraftPhoneChange = onDraftPhoneChange,
            onDraftPlaceChange = onDraftPlaceChange,
            onDraftAddressLabelChange = onDraftAddressLabelChange,
            onDraftAddressDetailsChange = onDraftAddressDetailsChange,
            onConfirm = onConfirmModal,
        )
    }
}

@Composable
private fun AccountHeader(
    isSignedIn: Boolean,
    firstName: String,
) {
    val fallbackName = stringResource(id = R.string.acc_name_fallback)
    val subText = if (isSignedIn) {
        stringResource(id = R.string.acc_sub_welcome, firstName.ifBlank { fallbackName })
    } else {
        stringResource(id = R.string.acc_sub_default)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(id = R.string.acc_title),
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 23.sp,
                lineHeight = 30.sp,
                color = WasaliNavy,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
        )
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .width(68.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(WasaliOrange),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = subText,
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = WasaliGrey,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
        )
    }
}

@Composable
private fun AccountCardShell(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, shape, ambientColor = WasaliShadowWarm, spotColor = WasaliShadowWarm),
        shape = shape,
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        content()
    }
}

@Composable
private fun ProfileSummaryCard(
    uiState: AccountUiState,
    onEditClick: () -> Unit,
) {
    val displayName = uiState.fullName.ifBlank { stringResource(id = R.string.acc_name_fallback) }
    val displayPhone = uiState.phone.ifBlank { stringResource(id = R.string.acc_phone_missing) }
    val displayPlace = uiState.place.ifBlank { stringResource(id = R.string.default_area) }

    AccountCardShell(
        modifier = Modifier.testTag("account_profile_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.size(64.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .shadow(12.dp, CircleShape, ambientColor = WasaliOrange, spotColor = WasaliOrange)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd))),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = uiState.avatarLetter,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 26.sp,
                            color = WasaliWhite,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (-2).dp, y = 2.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(WasaliPillGreenDot)
                        .border(2.5.dp, WasaliWhite, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_step_check),
                        contentDescription = stringResource(id = R.string.cd_verified_account),
                        tint = WasaliWhite,
                        modifier = Modifier.size(11.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = displayName,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.5.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("account_profile_name"),
            )

            Spacer(modifier = Modifier.height(6.dp))

            ProfileInfoRow(
                iconRes = R.drawable.ic_phone,
                text = displayPhone,
                testTag = "account_profile_phone",
            )

            Spacer(modifier = Modifier.height(5.dp))

            ProfileInfoRow(
                iconRes = R.drawable.ic_pin_outline,
                text = displayPlace,
                testTag = "account_profile_place",
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(WasaliLocBtnBg)
                    .border(1.5.dp, WasaliEditBorder, RoundedCornerShape(12.dp))
                    .clickable(onClick = onEditClick)
                    .testTag("account_edit_btn"),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_edit),
                        contentDescription = null,
                        tint = WasaliEditInk,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = stringResource(id = R.string.acc_edit_btn),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            color = WasaliEditInk,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(
    iconRes: Int,
    text: String,
    testTag: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        modifier = Modifier.testTag(testTag),
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = WasaliOrange,
            modifier = Modifier.size(15.dp),
        )
        Text(
            text = text,
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = WasaliGrey,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SupportAndLogoutCard(
    hours: String,
    onWhatsAppClick: () -> Unit,
    onLogoutClick: () -> Unit,
) {
    AccountCardShell {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .fillMaxWidth()
                    .height(44.dp)
                    .shadow(10.dp, RoundedCornerShape(12.dp), ambientColor = WasaliWhatsApp2, spotColor = WasaliWhatsApp2)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(WasaliWhatsApp1, WasaliWhatsApp2)))
                    .clickable(onClick = onWhatsAppClick)
                    .testTag("account_whatsapp_btn"),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_whatsapp),
                        contentDescription = null,
                        tint = WasaliWhite,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(id = R.string.acc_whatsapp_btn),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = WasaliWhite,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(11.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_clock),
                    contentDescription = null,
                    tint = WasaliHoursClock,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = hours,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(WasaliWhite)
                    .border(1.5.dp, WasaliLogoutBorder, RoundedCornerShape(12.dp))
                    .clickable(onClick = onLogoutClick)
                    .testTag("account_logout_btn"),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_logout),
                        contentDescription = null,
                        tint = WasaliLogoutInk,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(id = R.string.acc_logout_btn),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            color = WasaliLogoutInk,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun AddressesCard(
    addresses: List<SavedAddress>,
    onAddAddressClick: () -> Unit,
) {
    AccountCardShell {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(id = R.string.acc_addresses_title),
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
                            .padding(top = 2.dp)
                            .width(54.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(WasaliOrange.copy(alpha = 0.9f)),
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(11.dp))
                        .clickable(onClick = onAddAddressClick)
                        .testTag("account_add_address_btn"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(WasaliLocBtnBg)
                            .border(1.5.dp, WasaliAddBtnBorder, RoundedCornerShape(11.dp))
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_plus),
                            contentDescription = null,
                            tint = WasaliAddBtnInk,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = stringResource(id = R.string.acc_add_address_btn),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                color = WasaliAddBtnInk,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (addresses.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.acc_addresses_empty),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = WasaliGrey,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    modifier = Modifier.padding(vertical = 10.dp),
                )
            } else {
                addresses.forEachIndexed { index, addr ->
                    if (index > 0) {
                        HorizontalDivider(thickness = 1.dp, color = WasaliDividerSoft)
                    }
                    val iconRes = when {
                        HOME_ADDR_REGEX.containsMatchIn(addr.label) -> R.drawable.ic_nav_home
                        WORK_ADDR_REGEX.containsMatchIn(addr.label) -> R.drawable.ic_briefcase
                        else -> R.drawable.ic_pin_outline
                    }
                    AccountRowItem(
                        iconRes = iconRes,
                        title = addr.label,
                        subtitle = addr.details,
                        onClick = null,
                        testTag = "account_address_row_$index",
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountLinksCard(
    onOrdersClick: () -> Unit,
    onHelpClick: () -> Unit,
) {
    AccountCardShell {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            AccountRowItem(
                iconRes = R.drawable.ic_bag_orders,
                title = stringResource(id = R.string.acc_row_orders_title),
                subtitle = stringResource(id = R.string.acc_row_orders_sub),
                onClick = onOrdersClick,
                testTag = "account_link_orders",
            )
            HorizontalDivider(thickness = 1.dp, color = WasaliDividerSoft)
            AccountRowItem(
                iconRes = R.drawable.ic_help_circle,
                title = stringResource(id = R.string.acc_row_help_title),
                subtitle = stringResource(id = R.string.acc_row_help_sub),
                onClick = onHelpClick,
                testTag = "account_link_help",
            )
        }
    }
}

@Composable
private fun AccountRowItem(
    iconRes: Int,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)?,
    testTag: String,
) {
    val baseMod = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
    val clickMod = if (onClick != null) {
        baseMod
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    } else {
        baseMod
    }

    Row(
        modifier = clickMod
            .padding(horizontal = 2.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(WasaliPeach),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = WasaliOrange,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    lineHeight = 17.sp,
                    color = WasaliGrey,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
        Icon(
            painter = painterResource(id = R.drawable.ic_chevron_left),
            contentDescription = null,
            tint = WasaliChevronSoft,
            modifier = Modifier.size(16.dp),
        )
    }
}
