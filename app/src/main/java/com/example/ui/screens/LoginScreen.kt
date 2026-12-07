package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.SafeRideTheme
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    maskedPhoneLast4: String = "3210",
    onLogin: (schoolCode: String, admissionNumber: String) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val extended = SafeRideTheme.extendedColors

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.DirectionsBus,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = extended.mutedText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            StudentVerificationCard(
                cardTitle = stringResource(R.string.login_button),
                submitButtonLabel = stringResource(R.string.login_button),
                admissionPlaceholder = stringResource(R.string.admission_number_hint),
                demoSchoolCode = "DPS-402",
                demoAdmissionNumber = "ADM-2026-104",
                maskedPhoneLast4 = maskedPhoneLast4,
                snackbarHostState = snackbarHostState,
                tagPrefix = "login",
                onSubmit = onLogin
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun StudentVerificationCard(
    cardTitle: String,
    submitButtonLabel: String,
    admissionPlaceholder: String,
    demoSchoolCode: String,
    demoAdmissionNumber: String,
    maskedPhoneLast4: String,
    snackbarHostState: SnackbarHostState,
    tagPrefix: String,
    onSubmit: (schoolCode: String, admissionNumber: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var schoolCode by rememberSaveable(tagPrefix) { mutableStateOf("") }
    var admissionNumber by rememberSaveable(tagPrefix) { mutableStateOf("") }
    var otp by rememberSaveable(tagPrefix) { mutableStateOf("") }

    var schoolCodeError by remember { mutableStateOf<Int?>(null) }
    var admissionError by remember { mutableStateOf<Int?>(null) }
    var otpError by remember { mutableStateOf<Int?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val otpFocusRequester = remember { FocusRequester() }
    val haptics = LocalHapticFeedback.current
    val extended = SafeRideTheme.extendedColors
    val safeLast4 = maskedPhoneLast4.filter { it.isDigit() }.takeLast(4).ifBlank { "3210" }

    fun submitForm() {
        val cleanSchool = schoolCode.trim()
        val cleanAdmission = admissionNumber.trim()
        val cleanOtp = otp.filter { it.isDigit() }

        schoolCodeError = if (cleanSchool.isEmpty()) R.string.error_school_code_required else null
        admissionError = if (cleanAdmission.isEmpty()) R.string.error_admission_required else null
        otpError = if (cleanOtp.length !in 4..6) R.string.error_otp_invalid else null

        if (schoolCodeError == null && admissionError == null && otpError == null) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onSubmit(cleanSchool, cleanAdmission)
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = cardTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(
                    onClick = {
                        schoolCode = demoSchoolCode
                        admissionNumber = demoAdmissionNumber
                        otp = "1234"
                        schoolCodeError = null
                        admissionError = null
                        otpError = null
                    },
                    modifier = Modifier.testTag("${tagPrefix}_fill_demo_button")
                ) {
                    Text(
                        text = stringResource(R.string.fill_demo_credentials),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            OutlinedTextField(
                value = schoolCode,
                onValueChange = {
                    schoolCode = it
                    if (schoolCodeError != null) schoolCodeError = null
                },
                label = { Text(stringResource(R.string.school_code_label)) },
                placeholder = { Text(stringResource(R.string.school_code_hint)) },
                leadingIcon = { Icon(Icons.Default.Apartment, contentDescription = null) },
                isError = schoolCodeError != null,
                supportingText = schoolCodeError?.let { err -> { Text(stringResource(err)) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${tagPrefix}_school_code_input")
            )

            OutlinedTextField(
                value = admissionNumber,
                onValueChange = {
                    admissionNumber = it
                    if (admissionError != null) admissionError = null
                },
                label = { Text(stringResource(R.string.admission_number_label)) },
                placeholder = { Text(admissionPlaceholder) },
                leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                isError = admissionError != null,
                supportingText = admissionError?.let { err -> { Text(stringResource(err)) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { otpFocusRequester.requestFocus() }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${tagPrefix}_admission_input")
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.otp_masked_notice_fmt, safeLast4),
                        style = MaterialTheme.typography.bodySmall,
                        color = extended.mutedText,
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalButton(
                        onClick = {
                            val cleanSchool = schoolCode.trim()
                            val cleanAdmission = admissionNumber.trim()
                            schoolCodeError = if (cleanSchool.isEmpty()) R.string.error_school_code_required else null
                            admissionError = if (cleanAdmission.isEmpty()) R.string.error_admission_required else null
                            if (schoolCodeError == null && admissionError == null) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                otpFocusRequester.requestFocus()
                                coroutineScope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(
                                        context.getString(R.string.demo_otp_sent_snackbar, safeLast4)
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("${tagPrefix}_get_code_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = extended.blueBg,
                            contentColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.get_code_action),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            OutlinedTextField(
                value = otp,
                onValueChange = { input ->
                    otp = input.filter { it.isDigit() }.take(6)
                    if (otpError != null) otpError = null
                },
                label = { Text(stringResource(R.string.otp_label)) },
                placeholder = { Text(stringResource(R.string.otp_hint)) },
                leadingIcon = { Icon(Icons.Default.Pin, contentDescription = null) },
                isError = otpError != null,
                supportingText = otpError?.let { err -> { Text(stringResource(err)) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        submitForm()
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(otpFocusRequester)
                    .testTag("${tagPrefix}_otp_input")
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = { submitForm() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("${tagPrefix}_submit_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = submitButtonLabel,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Text(
                text = stringResource(R.string.login_demo_notice),
                style = MaterialTheme.typography.labelSmall,
                color = extended.mutedText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
