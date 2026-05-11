package com.example.uassist.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.uassist.data.remote.dto.AidOfferResponse
import com.example.uassist.ui.components.AidOfferCard
import com.example.uassist.ui.screens.routes.LocalNavController
import com.example.uassist.ui.screens.routes.Screen
import com.example.uassist.ui.theme.DeepBlack
import com.example.uassist.ui.theme.SkyBlueLight
import com.example.uassist.ui.theme.SkyWhite
import com.example.uassist.ui.views.AidViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AidScreen(modifier: Modifier = Modifier,viewModel: AidViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val userWithCity by viewModel.userProfile.collectAsState(initial = null)

    val navController = LocalNavController.current
    var showSheet by remember { mutableStateOf(false) }
    var selectedOffer by remember { mutableStateOf<AidOfferResponse?>(null) }
    var selectedPointId by remember { mutableStateOf<Long?>(null) }
    var expanded by remember { mutableStateOf(false) }



        Box(
            modifier = modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(
                        SkyWhite,
                        SkyBlueLight
                    )
                )
            )
        ) {
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = { viewModel.loadOffers() },
                modifier = Modifier.fillMaxSize()
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                    Text(
                        "Допомога",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(top = 24.dp)
                    )


                    LazyRow(
                        modifier = Modifier.padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.categories) { cat ->
                            FilterChip(
                                selected = state.selectedCategory == cat,
                                onClick = { viewModel.selectCategory(cat) },
                                label = { Text(cat) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val filtered = if (state.selectedCategory == "Всі") state.offers
                        else state.offers.filter { it.category == mapToEnum(state.selectedCategory) }

                        items(filtered) { offer ->
                            AidOfferCard(offer) {
                                selectedOffer = offer
                                selectedPointId = null
                                viewModel.loadPoints(offer.id)
                                showSheet = true
                            }
                        }
                    }
                }
            }
        }

    if (showSheet && selectedOffer != null) {
        ModalBottomSheet(onDismissRequest = { showSheet = false }) {
            Column(
                modifier = Modifier.padding(24.dp).fillMaxWidth().navigationBarsPadding()
            ) {
                Text(
                    text = selectedOffer!!.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                if (selectedOffer!!.endDate != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Icon(
                            Icons.Default.Event,
                            null,
                            tint = Color.Red,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Діє до: ${selectedOffer!!.endDate}",
                            color = Color.Red,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))

                Text(
                    text = selectedOffer!!.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF5F6FA), RoundedCornerShape(16.dp))
                        .padding(top = 8.dp)
                        .verticalScroll(rememberScrollState())
                )

                Spacer(Modifier.height(24.dp))

                //ПЕРЕВІРКА ПРОФІЛЮ (Ім'я та Телефон обов'язкові)
                val name = userWithCity?.user?.name ?: ""
                val phone = userWithCity?.user?.phone ?: ""
                val vpo = userWithCity?.user?.vpoNumber?:""
                val isProfileComplete = name.isNotBlank() && phone.isNotBlank() && vpo.isNotBlank()

                if (!isProfileComplete) {
                    Surface(
                        color = Color(0xFFFFF3E0),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "У вашому профілі не вказано ПІБ або номер телефону. Без цих даних ми не зможемо обробити заявку.",
                                color = Color(0xFFE65100),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    showSheet = false

                                    navController.navigate(Screen.Profile.route) {
                                        popUpTo(navController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(
                                        0xFFE65100
                                    )
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Заповнити профіль")
                            }
                        }
                    }
                } else {
                    //ЯКЩО ПРОФІЛЬ ОК — показуємо вибір пункту видачі
                    Text("Подати заявку", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Перевірте ваші дані:", color = Color.Gray)

                    //Автозаповнені дані з Room
                    Text("👤 $name")
                    Text("📞 $phone")
                    Text("🆔 $vpo")

                    Spacer(Modifier.height(20.dp))

                    Text(
                        "Де вам зручно забрати допомогу?",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Gray
                    )
                    Spacer(Modifier.height(8.dp))
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }) {
                        OutlinedTextField(
                            value = state.points.find { it.id == selectedPointId }?.address
                                ?: "Оберіть адресу",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }) {
                            state.points.forEach { point ->
                                DropdownMenuItem(
                                    text = { Text(point.address) },
                                    onClick = {
                                        selectedPointId = point.id
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = {
                            selectedPointId?.let { viewModel.applyForAid(selectedOffer!!.id, it) }
                            showSheet = false
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBlack),
                        enabled = selectedPointId != null
                    ) {
                        Text("Підтвердити заявку")
                    }
                }
            }
        }
    }
}
private fun mapToEnum(ukCategory: String): String {
    return when (ukCategory) {
        "Харчування" -> "FOOD"
        "Одяг" -> "CLOTHES"
        "Медицина" -> "MEDICINE"
        "Інше" -> "OTHER"
        else -> "ALL"
    }
}