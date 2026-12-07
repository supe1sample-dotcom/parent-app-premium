package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.SafeRideBackTopBar
import kotlinx.coroutines.launch

@Composable
fun AddStudentScreen(
    maskedPhoneLast4: String,
    onAddStudent: (schoolCode: String, admissionNumber: String) -> Boolean,
    onNavigate: (String) -> Unit
) {
    BackHandler { onNavigate("settings") }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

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
        ) {
            SafeRideBackTopBar(
                title = stringResource(R.string.add_student),
                subtitle = stringResource(R.string.add_student_desc),
                backContentDescription = stringResource(R.string.cd_back_settings),
                backTestTag = "add_student_back_button",
                onBack = { onNavigate("settings") }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                StudentVerificationCard(
                    cardTitle = stringResource(R.string.add_student),
                    submitButtonLabel = stringResource(R.string.add_student),
                    admissionPlaceholder = stringResource(R.string.add_student_admission_hint),
                    demoSchoolCode = "DPS-402",
                    demoAdmissionNumber = "ADM-2026-119",
                    maskedPhoneLast4 = maskedPhoneLast4,
                    snackbarHostState = snackbarHostState,
                    tagPrefix = "add_student",
                    onSubmit = { schoolCode, admissionNumber ->
                        val added = onAddStudent(schoolCode, admissionNumber)
                        if (added) {
                            onNavigate("settings")
                        } else {
                            coroutineScope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(
                                    context.getString(
                                        R.string.student_already_added_snackbar,
                                        admissionNumber.trim().uppercase()
                                    )
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}
