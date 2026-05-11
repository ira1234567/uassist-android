package com.example.uassist.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.uassist.R

@Composable
fun IconImg(){
    Image(
        painter = painterResource(R.drawable.uassist_logo),
        contentDescription = "UAssist logo",
        modifier = Modifier
            .size(200.dp)
            .clip(RoundedCornerShape(30.dp))
    )
}