package com.example.legolist.DetailsPackage.screen

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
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
        state,
        onSetsClick = listViewModel::onDetailsClick,
        onClickSettings = listViewModel::onSettingsClick,
        onFilterChange = listViewModel::onFilterChange,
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
                title = { DetailsListFilter(state, onFilterChange)},
                scrollBehavior = scrollBehavior
            )
        },
        contentWindowInsets = WindowInsets(0.dp),
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    ) {
        when (state.listState) {
            SetsListViewState.State.Loading -> {
                FullScreenLoading()
            }

            is SetsListViewState.State.Error -> {
                FullScreenError(
                    retry = { onRetryClick() },
                    text = state.listState.error
                )
            }

            is SetsListViewState.State.Success -> {
                LazyColumn {
                    state.listState.data.forEach { sets ->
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
private fun DetailsListFilter(
    state: SetsListViewState,
    onFilterChange: (DetailsListFilter) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        state.filter.forEach { filter ->
            FilterChip(
                selected = filter == state.currentFilter,
                label = {Text(filter.text)},
                onClick = {onFilterChange(filter)},
            )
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