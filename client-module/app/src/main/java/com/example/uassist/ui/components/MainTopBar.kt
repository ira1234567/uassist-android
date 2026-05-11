package com.example.uassist.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uassist.ui.theme.Bl
import com.example.uassist.ui.theme.ServiceCardIconBackground
import com.example.uassist.ui.theme.Yl

@Composable
fun MainTopBar(
    userName: String?,
    hasNotifications: Boolean,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(64.dp)
            .padding(horizontal = 24.dp)
    ) {
        Row(
            modifier = Modifier.align(Alignment.CenterStart).offset((-1).dp),
            verticalAlignment = Alignment.Bottom
        ) {
                Text("U", color = Bl, fontWeight = FontWeight.Bold, fontSize = 34.sp)
                Text("A", color = Yl, fontWeight = FontWeight.Bold, fontSize = 34.sp)
                Text("ssist", color = ServiceCardIconBackground, fontWeight = FontWeight.Bold, fontSize = 24.sp)
        }

        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .clickable { onNotificationClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    modifier = Modifier.size(42.dp),
                    tint = ServiceCardIconBackground
                )
                if (hasNotifications) {
                    Box(
                        modifier = Modifier
                            .size(15.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = (-6).dp, y = 4.dp)
                            .background(Color.Red, CircleShape)
                            .border(2.dp, Color.White, CircleShape)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(ServiceCardIconBackground)
                    .clickable { onProfileClick() },
                contentAlignment = Alignment.Center
            ) {
                if (!userName.isNullOrBlank()) {
                    Text(
                        text = userName.trim().first().uppercase(),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Профіль",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}