package com.example.ui.admin

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AdminCourierItem
import com.example.data.AdminCustomerItem
import com.example.data.OrderStatus
import com.example.data.WasaliFormatters
import com.example.data.WasaliOrder
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliFieldBg
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliGrey2
import com.example.ui.theme.WasaliInputBorder
import com.example.ui.theme.WasaliLine
import com.example.ui.theme.WasaliLogoutBorder
import com.example.ui.theme.WasaliLogoutInk
import com.example.ui.theme.WasaliModalCloseInk
import com.example.ui.theme.WasaliModalDim
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliOrdersCardBorder
import com.example.ui.theme.WasaliPeach
import com.example.ui.theme.WasaliPeach2
import com.example.ui.theme.WasaliPillGreenBg
import com.example.ui.theme.WasaliPillGreenBorder
import com.example.ui.theme.WasaliPillGreenInk
import com.example.ui.theme.WasaliPillRedInk
import com.example.ui.theme.WasaliPlaceholder
import com.example.ui.theme.WasaliShadowWarm
import com.example.ui.theme.WasaliWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminManageSectionTabs(
    selected: AdminManageSection,
    onSelect: (AdminManageSection) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ManageChip(
            label = stringResource(id = R.string.adm_team_title),
            selected = selected == AdminManageSection.COURIERS,
            onClick = { onSelect(AdminManageSection.COURIERS) },
            modifier = Modifier.weight(1f),
        )
        ManageChip(
            label = stringResource(id = R.string.adm_cust_title),
            selected = selected == AdminManageSection.CUSTOMERS,
            onClick = { onSelect(AdminManageSection.CUSTOMERS) },
            modifier = Modifier.weight(1f),
        )
        ManageChip(
            label = stringResource(id = R.string.adm_quick_settings),
            selected = selected == AdminManageSection.SETTINGS,
            onClick = { onSelect(AdminManageSection.SETTINGS) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ManageChip(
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
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp,
                    color = if (selected) WasaliWhite else WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
        }
    }
}

@Composable
fun AdminCouriersCard(
    couriers: List<AdminCourierItem>,
    onAddClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = WasaliShadowWarm, spotColor = WasaliShadowWarm),
        shape = RoundedCornerShape(18.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.adm_team_title),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                Button(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WasaliOrange),
                    modifier = Modifier.height(48.dp).testTag("admin_add_courier_inline"),
                ) {
                    Text(
                        text = stringResource(id = R.string.adm_team_add_btn),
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

            if (couriers.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.adm_team_empty),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        color = WasaliGrey,
                    ),
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            } else {
                couriers.forEachIndexed { index, courier ->
                    if (index > 0) HorizontalDivider(color = WasaliLine, thickness = 1.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(WasaliPeach2, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = courier.name.trim().firstOrNull()?.toString() ?: "م",
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = WasaliOrange,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = courier.name,
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = WasaliNavy,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                            val meta = listOf(courier.phone, courier.vehicle).filter { it.isNotBlank() }.joinToString(" • ")
                            if (meta.isNotBlank()) {
                                Text(
                                    text = meta,
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        color = WasaliGrey2,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (courier.available) WasaliPillGreenBg else WasaliPeach,
                            border = BorderStroke(1.dp, if (courier.available) WasaliPillGreenBorder else WasaliLine),
                        ) {
                            Text(
                                text = if (courier.available) {
                                    stringResource(id = R.string.adm_team_available)
                                } else {
                                    stringResource(id = R.string.adm_team_busy)
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                    color = if (courier.available) WasaliPillGreenInk else WasaliGrey,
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

@Composable
fun AdminCustomersCard(
    customers: List<AdminCustomerItem>,
    orders: List<WasaliOrder>,
) {
    val statsByCustomer = orders.groupBy { it.customerId.orEmpty() }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = WasaliShadowWarm, spotColor = WasaliShadowWarm),
        shape = RoundedCornerShape(18.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(id = R.string.adm_cust_title),
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.5.sp,
                    color = WasaliNavy,
                    platformStyle = NoPaddingPlatformTextStyle,
                ),
            )
            if (customers.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.adm_cust_empty),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        color = WasaliGrey,
                    ),
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            } else {
                customers.forEachIndexed { index, customer ->
                    if (index > 0) HorizontalDivider(color = WasaliLine, thickness = 1.dp)
                    val custOrders = statsByCustomer[customer.id].orEmpty()
                    val spent = custOrders.filter { it.status == OrderStatus.DELIVERED }.sumOf { it.price ?: 0.0 }
                    val latest = custOrders.maxByOrNull { WasaliFormatters.parseIsoMillis(it.createdAtRaw) ?: 0L }
                    val latestDate = latest?.createdAtRaw?.let { raw ->
                        WasaliFormatters.parseIsoMillis(raw)?.let { ms ->
                            runCatching {
                                SimpleDateFormat("d MMM", Locale("ar", "EG")).format(Date(ms))
                            }.getOrNull()
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(WasaliPillGreenBg, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = customer.name.trim().firstOrNull()?.toString() ?: "ع",
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = WasaliPillGreenInk,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = customer.name,
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = WasaliNavy,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                                Text(
                                    text = customer.phone.ifBlank { stringResource(id = R.string.adm_cust_no_phone) },
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        color = WasaliGrey2,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                            }
                            Text(
                                text = if (latest != null && latest.dropoffAddress.isNotBlank()) {
                                    stringResource(id = R.string.adm_cust_last_addr_fmt, latest.dropoffAddress)
                                } else {
                                    stringResource(id = R.string.adm_cust_no_addr)
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontSize = 11.sp,
                                    color = WasaliGrey,
                                    platformStyle = NoPaddingPlatformTextStyle,
                                ),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = stringResource(
                                        id = R.string.adm_cust_orders_fmt,
                                        WasaliFormatters.toArabicDigits(custOrders.size.toString()),
                                    ),
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = WasaliNavy,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                                Text(
                                    text = WasaliFormatters.moneyText(spent),
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = WasaliOrange,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                )
                                Text(
                                    text = latestDate ?: stringResource(id = R.string.adm_cust_no_orders),
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        color = WasaliGrey2,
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
fun AdminSettingsCard(
    form: AdminSettingsForm,
    onChange: ((AdminSettingsForm) -> AdminSettingsForm) -> Unit,
    onSave: () -> Unit,
    onSignOut: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = WasaliShadowWarm, spotColor = WasaliShadowWarm),
        shape = RoundedCornerShape(18.dp),
        color = WasaliWhite,
        border = BorderStroke(1.dp, WasaliOrdersCardBorder),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.adm_set_title),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = WasaliNavy,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
                if (form.savedOnce) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = WasaliPillGreenBg,
                        border = BorderStroke(1.dp, WasaliPillGreenBorder),
                    ) {
                        Text(
                            text = stringResource(id = R.string.adm_set_saved_badge),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                color = WasaliPillGreenInk,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                        )
                    }
                }
            }

            AdminLabeledField(
                label = stringResource(id = R.string.adm_set_holder),
                value = form.holderName,
                placeholder = stringResource(id = R.string.adm_set_holder_ph),
                onValueChange = { v -> onChange { it.copy(holderName = v) } },
            )
            AdminLabeledField(
                label = stringResource(id = R.string.adm_set_etisalat),
                value = form.etisalatNumber,
                placeholder = stringResource(id = R.string.pay_sender_hint),
                keyboardType = KeyboardType.Phone,
                onValueChange = { v -> onChange { it.copy(etisalatNumber = v.filter(Char::isDigit).take(11)) } },
            )
            AdminLabeledField(
                label = stringResource(id = R.string.adm_set_vodafone),
                value = form.vodafoneNumber,
                placeholder = stringResource(id = R.string.pay_sender_hint),
                keyboardType = KeyboardType.Phone,
                onValueChange = { v -> onChange { it.copy(vodafoneNumber = v.filter(Char::isDigit).take(11)) } },
            )
            AdminLabeledField(
                label = stringResource(id = R.string.adm_set_instapay),
                value = form.instapayHandle,
                placeholder = stringResource(id = R.string.adm_set_instapay_ph),
                onValueChange = { v -> onChange { it.copy(instapayHandle = v) } },
            )
            AdminLabeledField(
                label = stringResource(id = R.string.adm_set_area),
                value = form.serviceArea,
                placeholder = stringResource(id = R.string.adm_set_area_ph),
                onValueChange = { v -> onChange { it.copy(serviceArea = v) } },
            )
            AdminLabeledField(
                label = stringResource(id = R.string.adm_set_scope),
                value = form.deliveryScope,
                placeholder = stringResource(id = R.string.adm_set_scope_ph),
                onValueChange = { v -> onChange { it.copy(deliveryScope = v) } },
            )
            AdminLabeledField(
                label = stringResource(id = R.string.adm_set_hours),
                value = form.workingHours,
                placeholder = stringResource(id = R.string.adm_set_hours_ph),
                onValueChange = { v -> onChange { it.copy(workingHours = v) } },
            )
            AdminLabeledField(
                label = stringResource(id = R.string.adm_set_whatsapp),
                value = form.whatsappNumber,
                placeholder = stringResource(id = R.string.adm_set_whatsapp_ph),
                keyboardType = KeyboardType.Phone,
                onValueChange = { v -> onChange { it.copy(whatsappNumber = v.filter(Char::isDigit).take(15)) } },
            )

            if (!form.errorMessage.isNullOrBlank()) {
                Text(
                    text = form.errorMessage,
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = WasaliPillRedInk,
                    ),
                )
            }

            Button(
                onClick = onSave,
                enabled = !form.isSaving,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WasaliOrange),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("admin_save_settings_btn"),
            ) {
                if (form.isSaving) {
                    CircularProgressIndicator(color = WasaliWhite, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                } else {
                    Text(
                        text = stringResource(id = R.string.adm_set_save_btn),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            color = WasaliWhite,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
            }

            HorizontalDivider(color = WasaliLine, thickness = 1.dp)

            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, WasaliLogoutBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_sign_out_btn"),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_logout),
                    contentDescription = null,
                    tint = WasaliLogoutInk,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = stringResource(id = R.string.adm_sign_out),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = WasaliLogoutInk,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                )
            }
        }
    }
}

@Composable
private fun AdminLabeledField(
    label: String,
    value: String,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    onValueChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = WasaliNavy,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = TextStyle(fontFamily = CairoFontFamily, fontSize = 12.sp, color = WasaliPlaceholder),
                )
            },
            singleLine = true,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = WasaliOrange,
                unfocusedBorderColor = WasaliInputBorder,
                focusedContainerColor = WasaliFieldBg,
                unfocusedContainerColor = WasaliFieldBg,
                focusedTextColor = WasaliNavy,
                unfocusedTextColor = WasaliNavy,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun AdminCreateCourierDialog(
    form: AdminCreateCourierForm,
    onChange: ((AdminCreateCourierForm) -> AdminCreateCourierForm) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(22.dp),
            color = WasaliWhite,
            border = BorderStroke(1.dp, WasaliOrdersCardBorder),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(id = R.string.adm_create_title),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = WasaliNavy,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_close),
                            contentDescription = stringResource(id = R.string.cd_close_modal),
                            tint = WasaliModalCloseInk,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                AdminLabeledField(
                    label = stringResource(id = R.string.adm_create_name),
                    value = form.fullName,
                    placeholder = stringResource(id = R.string.acc_ph_name),
                    onValueChange = { v -> onChange { it.copy(fullName = v) } },
                )
                AdminLabeledField(
                    label = stringResource(id = R.string.adm_create_phone),
                    value = form.phone,
                    placeholder = stringResource(id = R.string.pay_sender_hint),
                    keyboardType = KeyboardType.Phone,
                    onValueChange = { v -> onChange { it.copy(phone = v.filter(Char::isDigit).take(11)) } },
                )
                AdminLabeledField(
                    label = stringResource(id = R.string.adm_create_code),
                    value = form.code,
                    placeholder = stringResource(id = R.string.adm_create_code_ph),
                    onValueChange = { v -> onChange { it.copy(code = v) } },
                )
                AdminLabeledField(
                    label = stringResource(id = R.string.adm_create_vehicle),
                    value = form.vehicle,
                    placeholder = stringResource(id = R.string.adm_create_vehicle_ph),
                    onValueChange = { v -> onChange { it.copy(vehicle = v) } },
                )
                AdminLabeledField(
                    label = stringResource(id = R.string.adm_create_password),
                    value = form.password,
                    placeholder = "••••••",
                    isPassword = true,
                    onValueChange = { v -> onChange { it.copy(password = v) } },
                )

                Text(
                    text = stringResource(id = R.string.adm_create_hint),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontSize = 11.5.sp,
                        color = WasaliGrey,
                    ),
                )

                if (!form.message.isNullOrBlank()) {
                    Text(
                        text = form.message,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (form.isSuccess) WasaliPillGreenInk else WasaliPillRedInk,
                        ),
                    )
                }

                Button(
                    onClick = onSubmit,
                    enabled = !form.isSubmitting,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WasaliOrange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_create_courier_submit"),
                ) {
                    if (form.isSubmitting) {
                        CircularProgressIndicator(color = WasaliWhite, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    } else {
                        Text(
                            text = stringResource(id = R.string.adm_create_submit),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = WasaliWhite,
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
fun AdminReceiptPreviewDialog(
    bitmap: Bitmap,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WasaliModalDim)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .heightIn(max = 560.dp),
                shape = RoundedCornerShape(20.dp),
                color = WasaliWhite,
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(id = R.string.adm_cd_receipt),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = WasaliNavy,
                            ),
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_close),
                                contentDescription = stringResource(id = R.string.cd_close_modal),
                                tint = WasaliModalCloseInk,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = stringResource(id = R.string.adm_cd_receipt),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 240.dp, max = 460.dp),
                    )
                }
            }
        }
    }
}
