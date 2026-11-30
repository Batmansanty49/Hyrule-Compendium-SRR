package com.example.hyrulecompendiumsrr.ui.screens

import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hyrulecompendiumsrr.R
import com.example.hyrulecompendiumsrr.ui.theme.*

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorResId by remember { mutableStateOf<Int?>(null) }

    val validEmail = stringResource(R.string.valid_email)
    val validPassword = stringResource(R.string.valid_password)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.fondo_zelda),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .blur(8.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ForestDarkBg.copy(alpha = 0.68f))
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_zelda_sinfondo),
                contentDescription = stringResource(R.string.app_logo_desc),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(18.dp))
            )

            Text(
                text = stringResource(R.string.app_name),
                color = TriforceGold,
                fontSize = 56.sp,
                lineHeight = 58.sp,
                textAlign = TextAlign.Center,
                fontFamily = ZeldaFontFamily,
                modifier = Modifier.fillMaxWidth()
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.login_subtitle1),
                    color = HeroGreen,
                    fontSize = 34.sp,
                    lineHeight = 36.sp,
                    textAlign = TextAlign.Center,
                    fontFamily = ZeldaFontFamily,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = stringResource(R.string.login_subtitle2),
                    color = ParchmentWhite,
                    fontSize = 22.sp,
                    lineHeight = 26.sp,
                    textAlign = TextAlign.Center,
                    fontFamily = ZeldaFontFamily,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errorResId = null },
                label = { Text(stringResource(R.string.email_label)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TriforceGold,
                    unfocusedBorderColor = MossMuted,
                    focusedContainerColor = TunicSurface.copy(alpha = 0.85f),
                    unfocusedContainerColor = TunicSurface.copy(alpha = 0.72f),
                    focusedTextColor = ParchmentWhite,
                    unfocusedTextColor = ParchmentWhite,
                    focusedLabelColor = TriforceGold,
                    unfocusedLabelColor = MossMuted
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errorResId = null },
                label = { Text(stringResource(R.string.password_label)) },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = MossMuted
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    autoCorrectEnabled = false
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TriforceGold,
                    unfocusedBorderColor = MossMuted,
                    focusedContainerColor = TunicSurface.copy(alpha = 0.85f),
                    unfocusedContainerColor = TunicSurface.copy(alpha = 0.72f),
                    focusedTextColor = ParchmentWhite,
                    unfocusedTextColor = ParchmentWhite,
                    focusedLabelColor = TriforceGold,
                    unfocusedLabelColor = MossMuted
                ),
                modifier = Modifier.fillMaxWidth()
            )

            errorResId?.let { resId ->
                Text(
                    text = stringResource(resId),
                    color = HeartRubyRed,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                onClick = {
                    val trimmedEmail = email.trim()
                    val trimmedPassword = password.trim()
                    when {
                        trimmedEmail.isEmpty() || trimmedPassword.isEmpty() -> {
                            errorResId = R.string.error_empty_fields
                        }
                        !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> {
                            errorResId = R.string.error_invalid_email
                        }
                        trimmedEmail == validEmail && trimmedPassword == validPassword -> {
                            onLoginSuccess()
                        }
                        else -> {
                            errorResId = R.string.error_invalid_credentials
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = HeroGreen,
                    contentColor = ForestDarkBg
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = stringResource(R.string.login_button),
                    fontFamily = ZeldaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(12.dp)
        ) {
            MusicToggleButton()
        }
    }
}