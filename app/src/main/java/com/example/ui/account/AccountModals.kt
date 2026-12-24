package com.example.ui.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliGhostBorder
import com.example.ui.theme.WasaliGradEnd
import com.example.ui.theme.WasaliGradMid
import com.example.ui.theme.WasaliGradStart
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliInk
import com.example.ui.theme.WasaliModalCloseInk
import com.example.ui.theme.WasaliModalDim
import com.example.ui.theme.WasaliModalLabelInk
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliPillRedBg
import com.example.ui.theme.WasaliPillRedInk
import com.example.ui.theme.WasaliPlaceholder
import com.example.ui.theme.WasaliRailDoneBg
import com.example.ui.theme.WasaliRailLine
import com.example.ui.theme.WasaliRailTodoBg
import com.example.ui.theme.WasaliWhite

@Composable
internal fun AccountActionDialog(
    uiState: AccountUiState,
    onDismiss: () -> Unit,
    onDraftNameChange: (String) -> Unit,
    onDraftPhoneChange: (String) -> Unit,
    onDraftPlaceChange: (String) -> Unit,
    onDraftAddressLabelChange: (String) -> Unit,
    onDraftAddressDetailsChange: (String) -> Unit,
    onConfirm: () -> Unit,
) {
    val mode = uiState.modalMode ?: return

    val titleRes = when (mode) {
        AccountModalMode.EDIT_PROFILE -> R.string.acc_mdl_edit_title
        AccountModalMode.ADD_ADDRESS -> R.string.acc_mdl_add_addr_title
        AccountModalMode.LOGOUT_CONFIRM -> R.string.acc_mdl_logout_title
    }
    val confirmRes = if (mode == AccountModalMode.LOGOUT_CONFIRM) {
        R.string.acc_btn_logout_confirm
    } else {
        R.string.acc_btn_save
    }
    val errorText = when (uiState.modalError) {
        AccountModalError.NAME_TOO_SHORT -> stringResource(id = R.string.acc_err_name_short)
        AccountModalError.PHONE_INVALID -> stringResource(id = R.string.order_err_phone_invalid)
        AccountModalError.ADDRESS_LABEL_TOO_SHORT -> stringResource(id = R.string.acc_err_addr_label_short)
        AccountModalError.ADDRESS_DETAILS_TOO_SHORT -> stringResource(id = R.string.acc_err_addr_details_short)
        null -> null
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WasaliModalDim)
                .imePadding()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .testTag("account_modal_card"),
                shape = RoundedCornerShape(20.dp),
                color = WasaliWhite,
                shadowElevation = 20.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(id = titleRes),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = WasaliNavy,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(onClick = onDismiss)
                                .testTag("account_modal_close"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(WasaliRailTodoBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_close),
                                    contentDescription = stringResource(id = R.string.cd_close_modal),
                                    tint = WasaliModalCloseInk,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }

                    when (mode) {
                        AccountModalMode.EDIT_PROFILE -> {
                            ModalFieldLabel(text = stringResource(id = R.string.acc_lbl_name))
                            ModalInputField(
                                value = uiState.draftName,
                                onValueChange = onDraftNameChange,
                                placeholder = stringResource(id = R.string.acc_ph_name),
                                imeAction = ImeAction.Next,
                                testTag = "account_edit_name_input",
                            )
                            ModalFieldLabel(text = stringResource(id = R.string.acc_lbl_phone))
                            ModalInputField(
                                value = uiState.draftPhone,
                                onValueChange = onDraftPhoneChange,
                                placeholder = stringResource(id = R.string.order_ph_phone),
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next,
                                testTag = "account_edit_phone_input",
                            )
                            ModalFieldLabel(text = stringResource(id = R.string.acc_lbl_place))
                            ModalInputField(
                                value = uiState.draftPlace,
                                onValueChange = onDraftPlaceChange,
                                placeholder = stringResource(id = R.string.acc_ph_place),
                                imeAction = ImeAction.Done,
                                testTag = "account_edit_place_input",
                            )
                        }

                        AccountModalMode.ADD_ADDRESS -> {
                            ModalFieldLabel(text = stringResource(id = R.string.acc_lbl_addr_name))
                            ModalInputField(
                                value = uiState.draftAddressLabel,
                                onValueChange = onDraftAddressLabelChange,
                                placeholder = stringResource(id = R.string.acc_ph_addr_name),
                                imeAction = ImeAction.Next,
                                testTag = "account_addr_label_input",
                            )
                            ModalFieldLabel(text = stringResource(id = R.string.acc_lbl_addr_details))
                            ModalInputField(
                                value = uiState.draftAddressDetails,
                                onValueChange = onDraftAddressDetailsChange,
                                placeholder = stringResource(id = R.string.acc_ph_addr_details),
                                singleLine = false,
                                minHeightDp = 74,
                                imeAction = ImeAction.Default,
                                testTag = "account_addr_details_input",
                            )
                        }

                        AccountModalMode.LOGOUT_CONFIRM -> {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(id = R.string.acc_mdl_logout_desc),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.5.sp,
                                    lineHeight = 22.sp,
                                    color = WasaliGrey,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                    }

                    if (!errorText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(WasaliPillRedBg)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("account_modal_error"),
                        ) {
                            Text(
                                text = errorText,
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

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    Brush.linearGradient(listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd)),
                                )
                                .clickable(onClick = onConfirm)
                                .testTag("account_modal_save_btn"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(id = confirmRes),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = WasaliWhite,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(44.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .clickable(onClick = onDismiss)
                                .testTag("account_modal_cancel_btn"),
                            shape = RoundedCornerShape(11.dp),
                            color = WasaliWhite,
                            border = BorderStroke(1.5.dp, WasaliGhostBorder),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(id = R.string.acc_btn_cancel),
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
                    }
                }
            }
        }
    }
}

@Composable
private fun ModalFieldLabel(text: String) {
    Text(
        text = text,
        style = TextStyle(
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.5.sp,
            color = WasaliModalLabelInk,
            platformStyle = NoPaddingPlatformTextStyle,
        ),
        modifier = Modifier.padding(top = 10.dp, bottom = 5.dp),
    )
}

@Composable
private fun ModalInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    testTag: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    singleLine: Boolean = true,
    minHeightDp: Int = 44,
) {
    var focused by remember { mutableStateOf(false) }
    val borderColor = if (focused) WasaliOrange else WasaliRailLine
    val shape = RoundedCornerShape(11.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeightDp.dp)
            .clip(shape)
            .background(WasaliWhite)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 11.dp, vertical = 10.dp),
        contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = WasaliPlaceholder,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction,
            ),
            textStyle = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = WasaliInk,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
            cursorBrush = SolidColor(WasaliOrange),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused }
                .testTag(testTag),
        )
    }
}
