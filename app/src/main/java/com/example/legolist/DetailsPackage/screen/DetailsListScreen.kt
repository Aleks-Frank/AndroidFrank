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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
        state,
        onSetsClick = listViewModel::onDetailsClick,
        onClickSettings = listViewModel::onSettingsClick,
        onFilterChange = listViewModel::onFilterChange,
    )
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun DetailsListScreenContent(
    state: SetsListViewState,
    onSetsClick: (DetailsUiModel) -> Unit = {},
    onRetryClick: () -> Unit = {},
    onClickSettings: () -> Unit = {},
    onFilterChange: (DetailsListFilter) -> Unit = {},
    onRefresh: () -> Unit = {}, // функция для обновления
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState()) // Поведение скролла

    val pullRefreshState = rememberPullRefreshState(
        refreshing = state.listState is SetsListViewState.State.Loading, // Обновляется если Loading
        onRefresh = onRefresh // При вызове вызывает onRefresh
    )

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
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .pullRefresh(pullRefreshState)
        ) {
            when (state.listState) { // Switch по состоянию
                SetsListViewState.State.Loading -> {
                    FullScreenLoading(text = "Loading from network...") // Загрузка с сети
                }
                SetsListViewState.State.LoadingFromCache -> {
                    FullScreenLoading(text = "Loading from cache...") // Загрузка из кэша
                }
                is SetsListViewState.State.Error -> { // Ошибка
                    FullScreenError(
                        retry = onRetryClick, // Кнопка повтора
                        text = state.listState.error // Текст сообщения
                    )
                }
                is SetsListViewState.State.Success -> { // Сессия
                    LazyColumn( // Список
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item { // Первый элемент LazyColumn
                            if (state.listState.data.isNotEmpty()) { // Проверяем есть ли данные
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color.LightGray.copy(alpha = 0.3f)
                                    )
                                ) {
                                    Text(
                                        text = "Loaded from cache. Pull to refresh for latest data.",
                                        modifier = Modifier.padding(8.dp),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        items( // Элементы LazyColumn
                            items = state.listState.data, // список данных
                            key = { it.id } // Ключ для стабильной идентификации
                        ) { details -> // Для каждого элемента
                            DetailsListItem(details) { onSetsClick(it) } // создаем LazyColumn
                        }
                    }
                }
            }

            PullRefreshIndicator( // Индикатор обновления
                refreshing = state.listState is SetsListViewState.State.Loading, // Форма загрузки
                state = pullRefreshState, // Передаем состояние
                modifier = Modifier.align(Alignment.TopCenter) // Выравнивание по центру
            )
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

//Отображение отдельного элемента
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

@Composable
fun FullScreenLoading(text: String = "Loading...") {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = text)
        }
    }
}

@Composable
fun FullScreenError(
    retry: () -> Unit,
    text: String
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Error: $text")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = retry) {
                Text("Retry")
            }
        }
    }
}