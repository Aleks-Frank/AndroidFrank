package com.example.legolist.DetailsPackage.screen

import android.telecom.Call
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.legolist.Details
import com.example.legolist.DetailsPackage.MockDate
import com.example.legolist.DetailsPackage.model.DetailsUiModel
import com.example.legolist.DetailsPackage.model.FilterViewModel
import com.example.legolist.DetailsPackage.model.SetsListViewState
import com.example.legolist.DetailsPackage.viewModel.SetsListViewModel
import com.example.legolist.DetailsScreen
import com.example.legolist.navigation.Route
import com.example.legolist.navigation.TopLevelBackStack
import com.example.legolist.uikit.FullScreenError
import com.example.legolist.uikit.FullScreenLoading
import org.koin.androidx.compose.koinViewModel

@Composable
fun DetailsListScreen() {
    val listViewModel = koinViewModel<SetsListViewModel>()
    val filterViewModel = koinViewModel<FilterViewModel>()
    val state by listViewModel.viewState.collectAsStateWithLifecycle()
    val filterState by filterViewModel.state.collectAsState()

    val hasActiveFilters = filterState.minParts != null ||
            filterState.searchQuery.isNotBlank() ||
            filterState.sortBy != "name"

    DetailsListScreenContent(
        state.state,
        hasActiveFilters = hasActiveFilters,
        onSetsClick = listViewModel::onDetailsClick,
        onOpenFilter = {
            // Открываем экран фильтра через навигацию
            // или через локальный диалог
        }
    )
}


@Composable
fun DetailsListScreenContent(
    state: SetsListViewState.State,
    hasActiveFilters: Boolean,  // Добавляем параметр
    onSetsClick: (DetailsUiModel) -> Unit = {},
    onRetryClick: () -> Unit = {},
    onOpenFilter: () -> Unit = {}  // Добавляем колбэк для открытия фильтра
) {
    when (state) {
        SetsListViewState.State.Loading -> {
            FullScreenLoading()
        }

        is SetsListViewState.State.Error -> {
            FullScreenError(
                retry = { onRetryClick() },
                text = state.error
            )
        }

        is SetsListViewState.State.Success -> {
            Column {
                // Панель с информацией о фильтрах
                if (hasActiveFilters) {
                    FilterInfoBar(
                        onOpenFilter = onOpenFilter,
                        onClearFilters = { /* очистить фильтры */ }
                    )
                }

                LazyColumn {
                    state.data.forEach { sets ->
                        item {
                            DetailsListItem(sets) { onSetsClick(it) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilterInfoBar(
    onOpenFilter: () -> Unit,
    onClearFilters: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Filters are active",
                style = MaterialTheme.typography.labelMedium
            )

            Row {
                IconButton(onClick = onOpenFilter) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit filters")
                }
                IconButton(onClick = onClearFilters) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear filters")
                }
            }
        }
    }
}

@Composable
fun DetailsListItem(details: DetailsUiModel, onDetailsClick: (DetailsUiModel) -> Unit){
    Column(
        modifier = Modifier
            .clickable{ onDetailsClick(details) }
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = details.type,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = details.idName,
            style = MaterialTheme.typography.titleMedium
        )

        HorizontalDivider()
    }
}

@Preview(showBackground = true)
@Composable
fun DetailsListPreview(){
    DetailsListScreen()
}