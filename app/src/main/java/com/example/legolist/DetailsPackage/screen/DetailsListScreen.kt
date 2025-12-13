package com.example.legolist.DetailsPackage.screen

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.legolist.DetailsPackage.model.DetailsListFilter
import com.example.legolist.DetailsPackage.model.DetailsUiModel
import com.example.legolist.DetailsPackage.model.SetsListViewState
import com.example.legolist.DetailsPackage.viewModel.SetsListViewModel
import com.example.legolist.uikit.FullScreenError
import com.example.legolist.uikit.FullScreenLoading
import com.example.legolist.uikit.Spacing
import org.koin.androidx.compose.koinViewModel

@Composable
fun DetailsListScreen() {
    val listViewModel = koinViewModel<SetsListViewModel>()
    val state by listViewModel.viewState.collectAsStateWithLifecycle()

    DetailsListScreenContent(
        state = state,
        onSetsClick = listViewModel::onDetailsClick,
        onClickSettings = listViewModel::onSettingsClick,
        onFilterChange = listViewModel::onFilterChange,
        onToggleFavorite = listViewModel::onToggleFavorite,
        onRetryClick = listViewModel::onRetryClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun DetailsListScreenContent(
    state: SetsListViewState,
    onSetsClick: (DetailsUiModel) -> Unit = {},
    onRetryClick: () -> Unit = {},
    onClickSettings: () -> Unit = {},
    onFilterChange: (DetailsListFilter) -> Unit = {},
    onToggleFavorite: (DetailsUiModel) -> Unit = {}
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { onClickSettings() }) {
                Icon(Icons.Default.Settings, contentDescription = "Settings")
            }
        },
        topBar = {
            TopAppBar(
                title = { DetailsListFilter(state, onFilterChange) },
                scrollBehavior = scrollBehavior
            )
        },
        contentWindowInsets = WindowInsets(0.dp),
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    ) { paddingValues ->
        // Важно использовать paddingValues
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            when (state.listState) {
                SetsListViewState.State.Loading -> {
                    FullScreenLoading()
                }

                is SetsListViewState.State.Error -> {
                    FullScreenError(
                        retry = { onRetryClick() },
                        text = (state.listState as SetsListViewState.State.Error).error
                    )
                }

                is SetsListViewState.State.Success -> {
                    val data = (state.listState as SetsListViewState.State.Success).data

                    if (data.isEmpty() && state.currentFilter == DetailsListFilter.FAVORITES) {
                        EmptyFavoritesScreen()
                    } else {
                        LazyColumn {
                            items(data) { sets ->
                                DetailsListItem(
                                    details = sets,
                                    onDetailsClick = onSetsClick,
                                    onToggleFavorite = onToggleFavorite
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailsListFilter(
    state: SetsListViewState,
    onFilterChange: (DetailsListFilter) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        // Используем список фильтров из состояния
        state.filter.forEach { filter ->
            FilterChip(
                selected = filter == state.currentFilter,
                label = { Text(filter.text) },
                onClick = { onFilterChange(filter) },
            )
        }
    }
}

@Composable
fun DetailsListItem(
    details: DetailsUiModel,
    onDetailsClick: (DetailsUiModel) -> Unit = {},
    onToggleFavorite: (DetailsUiModel) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDetailsClick(details) }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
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
            }

            // Звездочка для избранного
            IconButton(
                onClick = { onToggleFavorite(details) }
            ) {
                Icon(
                    imageVector = if (details.isFavorite) Icons.Filled.Star else Icons.Outlined.Star,
                    contentDescription = if (details.isFavorite)
                        "Удалить из избранного"
                    else
                        "Добавить в избранное",
                    tint = if (details.isFavorite)
                        Color.Yellow
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        HorizontalDivider()
    }
}

@Composable
fun EmptyFavoritesScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.Clear,
            contentDescription = "Нет избранного",
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Нет избранных элементов",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "Добавьте элементы, нажав на звездочку",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}