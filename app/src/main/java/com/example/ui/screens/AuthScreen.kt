package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ReUseBrandLogo
import com.example.ui.theme.*
import com.example.viewmodel.ReUseViewModel

@Composable
fun AuthScreen(
    viewModel: ReUseViewModel,
    onAuthSuccess: (name: String, email: String, username: String, isNewUser: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var isLoginTab by remember { mutableStateOf(true) }
    var fullName by remember { mutableStateOf("") }
    var emailOrPhone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var agreeTerms by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF9F9F6),
                        ReUseBackground
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Official ReUse Brand Logo
            ReUseBrandLogo(
                width = 210.dp,
                height = 72.dp,
                showCardContainer = true
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isLoginTab) "Selamat Datang Kembali! 👋" else "Buat Akun Baru ReUse 🌱",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = ReUseTextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (isLoginTab) {
                    "Masuk untuk mulai jual beli barang bekas terverifikasi AI & kumpulkan ReUse Points"
                } else {
                    "Daftar sekarang dan dapatkan bonus +100 ReUse Points untuk pengguna pertama!"
                },
                fontSize = 13.sp,
                color = ReUseTextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Login / Register Segmented Tab Switcher
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFE2E8F0),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isLoginTab) ReUseSurface else Color.Transparent,
                        shadowElevation = if (isLoginTab) 2.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable {
                                isLoginTab = true
                                errorMessage = null
                            }
                            .testTag("tab_login")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Masuk (Login)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isLoginTab) ReUsePrimary else ReUseTextSecondary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (!isLoginTab) ReUseSurface else Color.Transparent,
                        shadowElevation = if (!isLoginTab) 2.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable {
                                isLoginTab = false
                                errorMessage = null
                            }
                            .testTag("tab_register")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Daftar (Register)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (!isLoginTab) ReUsePrimary else ReUseTextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Main Form Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Error Banner if any
                    AnimatedVisibility(visible = errorMessage != null) {
                        errorMessage?.let { err ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFFEE2E2),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = null,
                                        tint = Color(0xFFDC2626),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = err,
                                        fontSize = 12.sp,
                                        color = Color(0xFFB91C1C),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    if (!isLoginTab) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                errorMessage = null
                            },
                            label = { Text("Nama Lengkap") },
                            placeholder = { Text("Contoh: Andika Pratama") },
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = ReUseTextMuted)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_auth_name")
                        )
                    }

                    OutlinedTextField(
                        value = emailOrPhone,
                        onValueChange = {
                            emailOrPhone = it
                            errorMessage = null
                        },
                        label = { Text("Email atau Nomor HP") },
                        placeholder = { Text("andika@reuse.id / 0812xxxx") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = ReUseTextMuted)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_auth_email")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorMessage = null
                        },
                        label = { Text("Kata Sandi") },
                        placeholder = { Text("Minimal 6 karakter") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = ReUseTextMuted)
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Lihat Sandi",
                                    tint = ReUseTextMuted
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_auth_password")
                    )

                    if (!isLoginTab) {
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                errorMessage = null
                            },
                            label = { Text("Konfirmasi Kata Sandi") },
                            placeholder = { Text("Ulangi kata sandi") },
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.VerifiedUser, contentDescription = null, tint = ReUseTextMuted)
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_auth_confirm_password")
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked = agreeTerms,
                                onCheckedChange = { agreeTerms = it },
                                colors = CheckboxDefaults.colors(checkedColor = ReUseGreenDark)
                            )
                            Text(
                                text = "Saya menyetujui Syarat & Ketentuan serta Kebijakan Privasi ReUse Escrow",
                                fontSize = 11.sp,
                                color = ReUseTextSecondary,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (emailOrPhone.isBlank()) {
                                errorMessage = "Mohon isi Email atau Nomor HP terlebih dahulu."
                                return@Button
                            }
                            if (password.length < 4) {
                                errorMessage = "Kata sandi minimal 4 karakter."
                                return@Button
                            }
                            if (!isLoginTab) {
                                if (fullName.isBlank()) {
                                    errorMessage = "Mohon isi Nama Lengkap kamu."
                                    return@Button
                                }
                                if (confirmPassword.isNotEmpty() && confirmPassword != password) {
                                    errorMessage = "Konfirmasi kata sandi tidak cocok."
                                    return@Button
                                }
                                if (!agreeTerms) {
                                    errorMessage = "Harap setujui Syarat & Ketentuan ReUse."
                                    return@Button
                                }
                            }

                            val finalName = if (!isLoginTab && fullName.isNotBlank()) {
                                fullName.trim()
                            } else {
                                val raw = emailOrPhone.substringBefore("@").trim()
                                if (raw.isNotEmpty() && !raw.all { it.isDigit() }) {
                                    raw.replaceFirstChar { it.uppercase() }
                                } else {
                                    "Andika Pratama"
                                }
                            }
                            val handle = "@" + finalName.lowercase().replace(" ", "_")
                            onAuthSuccess(finalName, emailOrPhone.trim(), handle, !isLoginTab)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ReUseGreenDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_auth_submit")
                    ) {
                        Text(
                            text = if (isLoginTab) "Masuk Sekarang" else "Daftar & Klaim +100 Poin",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Demo / Social Login Options
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = ReUseCardBorder)
                Text(
                    text = "  atau masuk cepat dengan  ",
                    fontSize = 12.sp,
                    color = ReUseTextMuted
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = ReUseCardBorder)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onAuthSuccess("Andika Pratama", "andika@gmail.com", "@andika_reuse", false)
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = ReUseSurface),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_google_auth")
                ) {
                    Text("🌐 Google", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ReUseTextPrimary)
                }

                OutlinedButton(
                    onClick = {
                        onAuthSuccess("Andika Pratama", "andika@reuse.id", "@andika_reuse", false)
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseGreen),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = ReUseGreenLight),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_guest_demo_auth")
                ) {
                    Text("⚡ Akun Demo", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ReUseGreenDark)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Security Guarantee Footer
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF0FDF4),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBBF7D0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color(0xFF16A34A),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Data akun & seluruh transaksi jual-beli dienkripsi dan dilindungi oleh ReUse Escrow Protection.",
                        fontSize = 11.sp,
                        color = Color(0xFF166534),
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}
