package com.example.uassist.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.uassist.ui.components.AuthTextField
import com.example.uassist.ui.components.GoogleSignInButton
import com.example.uassist.ui.components.IconImg
import com.example.uassist.ui.screens.routes.LocalNavController
import com.example.uassist.ui.screens.routes.Screen
import com.example.uassist.ui.theme.DeepBlack
import com.example.uassist.ui.theme.SkyBlueLight
import com.example.uassist.ui.theme.SkyWhite
import com.example.uassist.ui.views.AuthViewModel
import com.example.uassist.ui.views.AuthViewModel.*


@Composable
fun LoginScreen(
     viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val navController = LocalNavController.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is LoginEffect.NavigateToHome -> navController.navigate(Screen.News.route)
                is LoginEffect.NavigateToSelectCity -> navController.navigate(Screen.City.route)
                is LoginEffect.ShowError -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(SkyBlueLight, SkyWhite)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            IconImg()
            Spacer(modifier = Modifier.height(50.dp))

            AuthTextField(
                value = state.email,
                onValueChange = {viewModel.onEmailChange(it)},
                label = "Email",
                icon = Icons.Default.Email
            )

            Spacer(modifier = Modifier.height(16.dp))
            AuthTextField(
                value = state.password,
                onValueChange = { viewModel.onPasswordChange(it) },
                label = "Пароль",
                icon = Icons.Default.Lock,
                isPassword = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Забули пароль?",
                    color = Color.Gray,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .clickable {navController.navigate(Screen.ForgotPassword.route)}
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                    onClick = { viewModel.onLoginClick() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepBlack,
                        contentColor = SkyWhite
                    ),
                    shape = RoundedCornerShape(50)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator()
                    }else
                        Text("Увійти", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

            Spacer(modifier = Modifier.height(16.dp))
            GoogleSignInButton(onClick = {/* onGoogleClick()*/ }, modifier = Modifier)

            Spacer(modifier = Modifier.height(32.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Ще не маєте акаунту? ", color = Color.Gray)
                    Text(
                        text = "Зареєструватися",
                        color = DeepBlack,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {navController.navigate(Screen.Register.route)}
                    )
                }
            }
        }
    }