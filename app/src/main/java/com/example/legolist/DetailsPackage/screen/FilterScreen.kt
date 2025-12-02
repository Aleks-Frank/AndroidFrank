package com.example.legolist.DetailsPackage.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.legolist.DetailsPackage.model.FilterViewModel
import com.example.legolist.navigation.Route
import org.koin.androidx.compose.koinViewModel

@Composable
fun FilterScreen(
    onApplyFilters: () -> Unit
) {
    val viewModel = koinViewModel<FilterViewModel>()
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Filter Settings",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Минимальное количество деталей
        OutlinedTextField(
            value = state.minParts?.toString() ?: "",
            onValueChange = { viewModel.updateMinParts(it.toIntOrNull()) },
            label = { Text("Minimum Parts") },
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Поиск по названию
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            label = { Text("Search by Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Сортировка
        Text(
            text = "Sort By",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            FilterChip(
                selected = state.sortBy == "name",
                onClick = { viewModel.updateSortBy("name") },
                label = { Text("Name") }
            )

            FilterChip(
                selected = state.sortBy == "parts",
                onClick = { viewModel.updateSortBy("parts") },
                label = { Text("Parts Count") }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Кнопки
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = {
                    viewModel.clearFilters()
                    onApplyFilters()
                }
            ) {
                Text("Clear All")
            }

            Button(
                onClick = onApplyFilters
            ) {
                Text("Apply Filters")
            }
        }
    }
}