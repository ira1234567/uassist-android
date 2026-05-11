package com.example.uassist.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uassist.ui.screens.routes.LocalNavController
import com.example.uassist.ui.screens.routes.Screen
import com.example.uassist.ui.theme.DeepBlack
import com.example.uassist.ui.theme.SkyBlueLight
import com.example.uassist.ui.theme.SkyWhite

@Composable
fun EmailSentScreen(
) {
    val navConreller = LocalNavController.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(SkyBlueLight, SkyWhite)
                )
            )
    ) {
        IconButton(
            onClick = navConreller::popBackStack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .statusBarsPadding()
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Назад",
                tint = DeepBlack
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Icon(
                imageVector = Icons.Default.MarkEmailRead,
                contentDescription = null,
                modifier = Modifier.size(100.dp),
                tint = DeepBlack
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Перевірте вашу пошту",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = DeepBlack
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Ми надіслали лист із посиланням для активації акаунту.",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                color = DeepBlack
            )

            Text(
                text = "Будь ласка, перейдіть за посиланням у листі, а потім увійдіть у додаток.",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))
            Button(
                onClick = {navConreller.navigate(Screen.Login)},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepBlack,
                    contentColor = SkyWhite
                ),
                shape = RoundedCornerShape(50)
            ) {
                Text("Перейти до входу", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Вказали невірний емейл? ", color = Color.Gray)
                Text(
                    text = "Повернутися",
                    color = DeepBlack,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { navConreller.popBackStack() }
                )
            }
        }
    }
}
//@Preview(showBackground = true)
//@Composable
//fun ScreenPreview() {
//    EmailSentScreen() { }
//}

