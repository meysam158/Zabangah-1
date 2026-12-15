package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.repository.AuthResult
import com.example.ui.ZabangahUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountAuthScreen(
    uiState: ZabangahUiState,
    onRegister: (fullName: String, email: String, password: String, hint: String, recoveryWord: String, onResult: (AuthResult) -> Unit) -> Unit,
    onLogin: (email: String, password: String, onResult: (AuthResult) -> Unit) -> Unit,
    onRecoverPassword: (email: String, recoveryWord: String, newPassword: String, onResult: (AuthResult) -> Unit) -> Unit,
    onSwitchToGuest: () -> Unit,
    onBack: () -> Unit
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Register, 1 = Login, 2 = Recover
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var recoveryHint by remember { mutableStateOf("") }
    var recoveryWord by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("حساب کاربری و امنیت اطلاعات") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("auth_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "اطلاعات حساب با الگوریتم PBKDF2WithHmacSHA256 و Salt یکتا روی دستگاه ذخیره می‌شوند. سرور ابری خارجی پیکربندی نشده است، بنابراین همگام‌سازی فعلاً به‌صورت محلی و آفلاین انجام می‌شود.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = mode == 0,
                    onClick = { mode = 0; statusMessage = null },
                    modifier = Modifier.testTag("auth_mode_register"),
                    label = { Text("ثبت‌نام") }
                )
                FilterChip(
                    selected = mode == 1,
                    onClick = { mode = 1; statusMessage = null },
                    modifier = Modifier.testTag("auth_mode_login"),
                    label = { Text("ورود") }
                )
                FilterChip(
                    selected = mode == 2,
                    onClick = { mode = 2; statusMessage = null },
                    modifier = Modifier.testTag("auth_mode_recover"),
                    label = { Text("بازیابی رمز") }
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (mode == 0) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("نام و نام خانوادگی") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_fullname_input")
                        )
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("ایمیل") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_input")
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(if (mode == 2) "رمز عبور جدید (حداقل ۶ کاراکتر)" else "رمز عبور") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input")
                    )
                    if (mode == 0) {
                        OutlinedTextField(
                            value = recoveryHint,
                            onValueChange = { recoveryHint = it },
                            label = { Text("راهنمای سؤال بازیابی (اختیاری)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (mode == 0 || mode == 2) {
                        OutlinedTextField(
                            value = recoveryWord,
                            onValueChange = { recoveryWord = it },
                            label = { Text("عبارت امنیتی بازیابی رمز") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_recovery_input")
                        )
                    }

                    if (statusMessage != null) {
                        Text(
                            text = statusMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Button(
                        onClick = {
                            val callback: (AuthResult) -> Unit = { res ->
                                when (res) {
                                    is AuthResult.Success -> onBack()
                                    is AuthResult.Error -> statusMessage = res.messageFa
                                }
                            }
                            when (mode) {
                                0 -> onRegister(fullName, email, password, recoveryHint, recoveryWord, callback)
                                1 -> onLogin(email, password, callback)
                                else -> onRecoverPassword(email, recoveryWord, password, callback)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_submit_btn")
                    ) {
                        Text(
                            when (mode) {
                                0 -> if (uiState.account?.isGuest == true) "ارتقای حساب مهمان و ثبت‌نام" else "ایجاد حساب کاربری"
                                1 -> "ورود به حساب"
                                else -> "بازنشانی رمز عبور"
                            }
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            onSwitchToGuest()
                            onBack()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_guest_btn")
                    ) {
                        Text("ادامه در حالت مهمان")
                    }
                }
            }
        }
    }
}
