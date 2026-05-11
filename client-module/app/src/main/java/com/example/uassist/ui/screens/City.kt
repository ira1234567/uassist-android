package com.example.uassist.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.uassist.ui.components.CityCard
import com.example.uassist.ui.screens.routes.LocalNavController
import com.example.uassist.ui.screens.routes.Screen
import com.example.uassist.ui.theme.SkyBlueLight
import com.example.uassist.ui.theme.SkyWhite
import com.example.uassist.ui.views.CityEffect
import com.example.uassist.ui.views.CityUiState
import com.example.uassist.ui.views.CityViewModel
import kotlinx.serialization.builtins.LongArraySerializer

@Composable
fun City(
    onNavigateAfterSelect: () -> Unit,
    viewModel: CityViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is CityEffect.NavigateToHome -> onNavigateAfterSelect()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(SkyBlueLight, SkyWhite)))) {
        when (val s = state) {
            is CityUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is CityUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    item {
                        Text(
                            "Оберіть регіон",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(top = 75.dp, bottom = 16.dp)
                        )
                    }

                    items(s.cities) { city ->
                        CityCard(
                            city = city,
                            onClick = { viewModel.onCitySelected(city) }
                        )
                    }
                }

            }
            is CityUiState.Error -> {
                Column(modifier = Modifier.align(Alignment.Center)) {
                    Text(s.message)
                    Button(onClick = { viewModel.loadCities() }) { Text("Повторити") }
                }
            }
        }
    }
}