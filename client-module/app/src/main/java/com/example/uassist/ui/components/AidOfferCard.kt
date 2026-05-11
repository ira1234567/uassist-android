package com.example.uassist.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uassist.data.remote.dto.AidOfferResponse
import com.example.uassist.ui.theme.DeepBlack

@Composable
fun AidOfferCard(offer: AidOfferResponse, onClick: () -> Unit) {
    val isApplied = offer.userStatus != null

    Surface(
        onClick = { if (!isApplied) onClick() },
        modifier = Modifier.fillMaxWidth().alpha(if (isApplied) 0.6f else 1f),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(offer.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    text = if (isApplied) "Статус: ${offer.userStatus.toUkrainianStatus()}" else offer.description,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.Gray
                )
              //  if (offer.adminComment != null) {
              //      Text(" ${offer.adminComment}", color = DeepBlack, fontWeight = FontWeight.SemiBold)
              //  }
            }
            Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray)
        }
    }
}



fun String?.toUkrainianStatus() = when (this) {
    "PENDING" -> "На розгляді"
    "APPROVED" -> "Схвалено"
    "REJECTED" -> "Відхилено"
    "RECEIVED" -> "Отримано"
    else -> null
}