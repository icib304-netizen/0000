package com.example.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.WasaliSession
import com.example.ui.components.WasaliBrandLogo
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoPaddingPlatformTextStyle
import com.example.ui.theme.WasaliCourierBorder
import com.example.ui.theme.WasaliCourierText
import com.example.ui.theme.WasaliCurveTint
import com.example.ui.theme.WasaliErrorBg
import com.example.ui.theme.WasaliErrorBorder
import com.example.ui.theme.WasaliErrorInk
import com.example.ui.theme.WasaliGradEnd
import com.example.ui.theme.WasaliGradMid
import com.example.ui.theme.WasaliGradStart
import com.example.ui.theme.WasaliGrey
import com.example.ui.theme.WasaliInk
import com.example.ui.theme.WasaliInputBorder
import com.example.ui.theme.WasaliNavy
import com.example.ui.theme.WasaliOrange
import com.example.ui.theme.WasaliPeach
import com.example.ui.theme.WasaliPlaceholder
import com.example.ui.theme.WasaliShadowWarm
import com.example.ui.theme.WasaliTrackShadow
import com.example.ui.theme.WasaliWhite

@Composable
fun AuthScreen(
    uiState: AuthUiState,
    onModeChange: (AuthMode) -> Unit,
    onFullNameChanged: (String) -> Unit,
    onIdentifierChanged: (String) -> Unit,
    onCourierCodeChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    // Back from Sign Up or Courier mode returns to Login mode smoothly
    if (uiState.mode != AuthMode.LOGIN) {
        BackHandler { onModeChange(AuthMode.LOGIN) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WasaliWhite),
    ) {
        // Subtle decorative warm peach curves matching the attached Sign Up design spirit
        Canvas(modifier = Modifier.fillMaxSize()) {
            val topPath = Path().apply {
                moveTo(size.width * 0.72f, 0f)
                cubicTo(
                    size.width * 0.80f, size.height * 0.08f,
                    size.width * 0.94f, size.height * 0.14f,
                    size.width, size.height * 0.22f,
                )
            }
            drawPath(
                path = topPath,
                color = WasaliCurveTint,
                style = Stroke(width = 18.dp.toPx()),
            )
            val botPath = Path().apply {
                moveTo(0f, size.height * 0.84f)
                cubicTo(
                    size.width * 0.08f, size.height * 0.92f,
                    size.width * 0.16f, size.height * 0.96f,
                    size.width * 0.24f, size.height,
                )
            }
            drawPath(
                path = botPath,
                color = WasaliCurveTint,
                style = Stroke(width = 22.dp.toPx()),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(if (uiState.mode == AuthMode.SIGNUP) 14.dp else 22.dp))

                // Unified Wasali logo matching Home screen identity
                WasaliBrandLogo()

                Spacer(modifier = Modifier.height(if (uiState.mode == AuthMode.SIGNUP) 8.dp else 14.dp))

                // Exact centered scooter illustration cropped cleanly from the attached Login design
                Image(
                    painter = painterResource(id = R.drawable.auth_scooter),
                    contentDescription = stringResource(id = R.string.cd_auth_scooter),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(if (uiState.mode == AuthMode.SIGNUP) 0.58f else 0.68f)
                        .aspectRatio(518f / 353f),
                )

                Spacer(modifier = Modifier.height(if (uiState.mode == AuthMode.SIGNUP) 6.dp else 10.dp))

                AnimatedContent(
                    targetState = uiState.mode,
                    transitionSpec = {
                        (fadeIn() + slideInHorizontally { it / 6 })
                            .togetherWith(fadeOut() + slideOutHorizontally { -it / 6 })
                    },
                    label = "auth_mode_content",
                ) { mode ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val titleRes = when (mode) {
                            AuthMode.LOGIN -> R.string.auth_login_title
                            AuthMode.SIGNUP -> R.string.auth_signup_title
                            AuthMode.COURIER -> R.string.auth_courier_title
                        }
                        val subtitleRes = when (mode) {
                            AuthMode.LOGIN -> R.string.auth_login_subtitle
                            AuthMode.SIGNUP -> R.string.auth_signup_subtitle
                            AuthMode.COURIER -> R.string.auth_courier_subtitle
                        }
                        val underlineWidth = when (mode) {
                            AuthMode.LOGIN -> 58.dp
                            AuthMode.SIGNUP -> 88.dp
                            AuthMode.COURIER -> 104.dp
                        }

                        // Page Title
                        Text(
                            text = stringResource(id = titleRes),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 31.sp,
                                lineHeight = 46.sp,
                                letterSpacing = 0.sp,
                                color = WasaliNavy,
                            ),
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // Orange rounded underline pill bar
                        Box(
                            modifier = Modifier
                                .width(underlineWidth)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(WasaliOrange),
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Subtitle
                        Text(
                            text = stringResource(id = subtitleRes),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.5.sp,
                                lineHeight = 21.sp,
                                color = WasaliGrey,
                                platformStyle = NoPaddingPlatformTextStyle,
                            ),
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(if (mode == AuthMode.SIGNUP) 16.dp else 22.dp))

                        // Inline error or info banner
                        AnimatedVisibility(visible = uiState.error != null) {
                            val errText = when (val err = uiState.error) {
                                is AuthError.Resource -> stringResource(id = err.resId)
                                is AuthError.ServerText -> err.message
                                null -> ""
                            }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .testTag("auth_error_banner"),
                                shape = RoundedCornerShape(12.dp),
                                color = WasaliErrorBg,
                                border = BorderStroke(1.dp, WasaliErrorBorder),
                            ) {
                                Text(
                                    text = errText,
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        lineHeight = 19.sp,
                                        color = WasaliErrorInk,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                )
                            }
                        }

                        AnimatedVisibility(visible = uiState.infoResId != null) {
                            val infoText = uiState.infoResId?.let { stringResource(id = it) }.orEmpty()
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = WasaliPeach,
                                border = BorderStroke(1.dp, WasaliOrange.copy(alpha = 0.4f)),
                            ) {
                                Text(
                                    text = infoText,
                                    style = TextStyle(
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        lineHeight = 19.sp,
                                        color = WasaliCourierText,
                                        platformStyle = NoPaddingPlatformTextStyle,
                                    ),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                )
                            }
                        }

                        // Fields
                        if (mode == AuthMode.SIGNUP) {
                            WasaliAuthField(
                                label = stringResource(id = R.string.auth_label_name),
                                placeholder = stringResource(id = R.string.auth_hint_name),
                                value = uiState.fullName,
                                onValueChange = onFullNameChanged,
                                leadingIconRes = R.drawable.ic_person,
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next,
                                testTag = "auth_name_input",
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (mode == AuthMode.COURIER) {
                            WasaliAuthField(
                                label = stringResource(id = R.string.auth_label_courier_code),
                                placeholder = stringResource(id = R.string.auth_hint_courier_code),
                                value = uiState.courierCode,
                                onValueChange = onCourierCodeChanged,
                                leadingIconRes = R.drawable.ic_badge_code,
                                keyboardType = KeyboardType.Ascii,
                                imeAction = ImeAction.Next,
                                testTag = "auth_courier_code_input",
                            )
                        } else {
                            WasaliAuthField(
                                label = stringResource(id = R.string.auth_label_identifier),
                                placeholder = stringResource(id = R.string.auth_hint_identifier),
                                value = uiState.identifier,
                                onValueChange = onIdentifierChanged,
                                leadingIconRes = R.drawable.ic_mail,
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next,
                                testTag = "auth_identifier_input",
                            )
                        }

                        Spacer(modifier = Modifier.height(if (mode == AuthMode.SIGNUP) 12.dp else 14.dp))

                        WasaliAuthField(
                            label = stringResource(id = R.string.auth_label_password),
                            placeholder = stringResource(id = R.string.auth_hint_password),
                            value = uiState.password,
                            onValueChange = onPasswordChanged,
                            leadingIconRes = R.drawable.ic_lock,
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                            isPassword = true,
                            passwordVisible = uiState.passwordVisible,
                            onTogglePasswordVisibility = onTogglePasswordVisibility,
                            onDone = {
                                focusManager.clearFocus()
                                onSubmit()
                            },
                            testTag = "auth_password_input",
                        )

                        Spacer(modifier = Modifier.height(if (mode == AuthMode.SIGNUP) 20.dp else 24.dp))

                        // Primary Gradient Action Button
                        val ctaTextRes = when (mode) {
                            AuthMode.LOGIN -> R.string.auth_btn_login
                            AuthMode.SIGNUP -> R.string.auth_btn_signup
                            AuthMode.COURIER -> R.string.auth_btn_courier_submit
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .shadow(
                                    elevation = 14.dp,
                                    shape = RoundedCornerShape(14.dp),
                                    ambientColor = WasaliTrackShadow,
                                    spotColor = WasaliTrackShadow,
                                )
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(WasaliGradStart, WasaliGradMid, WasaliGradEnd),
                                    ),
                                )
                                .clickable(enabled = !uiState.isLoading) {
                                    focusManager.clearFocus()
                                    onSubmit()
                                }
                                .testTag("auth_submit_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    color = WasaliWhite,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(24.dp),
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        text = stringResource(id = ctaTextRes),
                                        style = TextStyle(
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 17.sp,
                                            lineHeight = 26.sp,
                                            letterSpacing = 0.sp,
                                            color = WasaliWhite,
                                        ),
                                    )
                                    if (mode == AuthMode.SIGNUP) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.22f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_arrow_left),
                                                contentDescription = null,
                                                tint = WasaliWhite,
                                                modifier = Modifier.size(15.dp),
                                            )
                                        }
                                    } else {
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

                        Spacer(modifier = Modifier.height(14.dp))

                        // Switch mode link
                        when (mode) {
                            AuthMode.LOGIN -> {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = stringResource(id = R.string.auth_no_account),
                                        style = TextStyle(
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            color = WasaliNavy,
                                            platformStyle = NoPaddingPlatformTextStyle,
                                        ),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onModeChange(AuthMode.SIGNUP) }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                            .testTag("auth_switch_signup"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = stringResource(id = R.string.auth_go_signup),
                                            style = TextStyle(
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.5.sp,
                                                color = WasaliOrange,
                                                platformStyle = NoPaddingPlatformTextStyle,
                                            ),
                                        )
                                    }
                                }
                            }

                            AuthMode.SIGNUP -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onModeChange(AuthMode.LOGIN) }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                        .testTag("auth_switch_login"),
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.auth_have_account),
                                        style = TextStyle(
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            color = WasaliNavy,
                                            platformStyle = NoPaddingPlatformTextStyle,
                                        ),
                                    )
                                    Text(
                                        text = stringResource(id = R.string.auth_go_login),
                                        style = TextStyle(
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = WasaliOrange,
                                            platformStyle = NoPaddingPlatformTextStyle,
                                        ),
                                    )
                                }
                            }

                            AuthMode.COURIER -> {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onModeChange(AuthMode.LOGIN) }
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                        .testTag("auth_back_customer"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.auth_back_customer),
                                        style = TextStyle(
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = WasaliOrange,
                                            platformStyle = NoPaddingPlatformTextStyle,
                                        ),
                                    )
                                }
                            }
                        }

                        // Outlined Courier Login button on both Login & Sign Up screens
                        if (mode != AuthMode.COURIER) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onModeChange(AuthMode.COURIER) }
                                    .testTag("auth_courier_button"),
                                shape = RoundedCornerShape(12.dp),
                                color = WasaliWhite,
                                border = BorderStroke(1.2.dp, WasaliCourierBorder),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.align(Alignment.Center),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_step_bike),
                                            contentDescription = null,
                                            tint = WasaliOrange,
                                            modifier = Modifier.size(21.dp),
                                        )
                                        Text(
                                            text = stringResource(id = R.string.auth_btn_courier),
                                            style = TextStyle(
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.5.sp,
                                                color = WasaliCourierText,
                                                platformStyle = NoPaddingPlatformTextStyle,
                                            ),
                                        )
                                    }
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_chevron_left),
                                        contentDescription = null,
                                        tint = WasaliCourierText,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .align(Alignment.CenterEnd),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun WasaliAuthField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    leadingIconRes: Int,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    testTag: String,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePasswordVisibility: () -> Unit = {},
    onDone: () -> Unit = {},
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor = if (isFocused) WasaliOrange else WasaliInputBorder
    val borderWidth = if (isFocused) 1.5.dp else 1.2.dp
    val shape = RoundedCornerShape(12.dp)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.5.sp,
                lineHeight = 18.sp,
                color = WasaliNavy,
                platformStyle = NoPaddingPlatformTextStyle,
            ),
            modifier = Modifier.padding(bottom = 7.dp, start = 2.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .shadow(
                    elevation = if (isFocused) 6.dp else 2.dp,
                    shape = shape,
                    ambientColor = WasaliShadowWarm,
                    spotColor = WasaliShadowWarm,
                )
                .clip(shape)
                .background(WasaliWhite)
                .border(borderWidth, borderColor, shape)
                .padding(start = 10.dp, end = if (isPassword) 2.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Warm peach circle icon matching the Wasali design language
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(WasaliPeach),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = leadingIconRes),
                    contentDescription = null,
                    tint = WasaliOrange,
                    modifier = Modifier.size(16.dp),
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.5.sp,
                            color = WasaliPlaceholder,
                            platformStyle = NoPaddingPlatformTextStyle,
                        ),
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = WasaliInk,
                        platformStyle = NoPaddingPlatformTextStyle,
                    ),
                    cursorBrush = SolidColor(WasaliOrange),
                    visualTransformation = if (isPassword && !passwordVisible) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = keyboardType,
                        imeAction = imeAction,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { onDone() },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
                        .testTag(testTag),
                )
            }

            if (isPassword) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onTogglePasswordVisibility)
                        .testTag("auth_toggle_password"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(
                            id = if (passwordVisible) R.drawable.ic_eye_off else R.drawable.ic_eye,
                        ),
                        contentDescription = stringResource(id = R.string.cd_toggle_password),
                        tint = WasaliPlaceholder,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}
