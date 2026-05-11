package com.example.uassist.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.uassist.ui.components.MenuActionItem
import com.example.uassist.ui.components.ProfileInputField
import com.example.uassist.ui.theme.DeepBlack
import com.example.uassist.ui.theme.SkyBlueLight
import com.example.uassist.ui.theme.SkyWhite
import com.example.uassist.ui.views.ProfileViewModel

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    onNavigateToChangeCity: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(SkyWhite, SkyBlueLight)
                )
            )
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(20.dp))

        ProfileInputField(
            value = state.name,
            onValueChange = { viewModel.onNameChange(it) },
            label = "Прізвище Ім'я По батькові",
            icon = Icons.Default.Badge
        )

        Spacer(Modifier.height(16.dp))

        ProfileInputField(
            value = state.phone,
            onValueChange = { viewModel.onPhoneChange(it) },
            label = "Контактний телефон",
            icon = Icons.Default.Phone,
            keyboardType = KeyboardType.Phone
        )

        Spacer(Modifier.height(16.dp))

        ProfileInputField(
            value = state.vpoNumber,
            onValueChange = { viewModel.onVpoChange(it) },
            label = "Номер довідки ВПО",
            icon = Icons.Default.Description
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { viewModel.saveChanges() },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DeepBlack),
            shape = RoundedCornerShape(16.dp),
            enabled = !state.isLoading
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Зберегти зміни", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(40.dp))

        Text(
            "Налаштування",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelLarge,
            color = Color.Gray
        )

        Spacer(Modifier.height(12.dp))

        MenuActionItem(
            title = "Змінити регіон",
            icon = Icons.Default.LocationCity,
            onClick = onNavigateToChangeCity
        )

        Spacer(Modifier.height(24.dp))

        TextButton(onClick = onLogout) {
            Text("Вийти з акаунту", color = Color.Red, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(32.dp))
    }
}

