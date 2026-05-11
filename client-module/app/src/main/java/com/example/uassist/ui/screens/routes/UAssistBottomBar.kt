package com.example.uassist.ui.screens.routes

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun UAssistBottomBar(currentRoute: String?) {
    val navController = LocalNavController.current

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 5.dp,
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(20.dp))
            .shadow(5.dp, RoundedCornerShape(20.dp))
    )  {

        val items = listOf(
            Screen.News to Icons.Default.Newspaper,
            Screen.Services to Icons.Default.Map,
            Screen.Aid to Icons.Default.VolunteerActivism,
            Screen.Profile to Icons.Default.Person
        )

        items.forEach { (screen, icon) ->
            val isSelected = currentRoute == screen.route

            NavigationBarItem(
                selected = isSelected,
                label = { Text(screen.getTitle())},
                icon = { Icon(icon, contentDescription = null) },
                onClick = {

                    if (!isSelected) {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}