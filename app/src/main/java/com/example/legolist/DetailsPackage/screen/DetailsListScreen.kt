package com.example.legolist.DetailsPackage.screen

import android.telecom.Call
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.legolist.Details
import com.example.legolist.DetailsPackage.MockDate
import com.example.legolist.DetailsPackage.model.DetailsUiModel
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
    val viewModel = koinViewModel<SetsListViewModel>()
    val state by viewModel.viewState.collectAsStateWithLifecycle()

    DetailsListScreenContent(
        state.state,
        viewModel::onDetailsClick,
//        viewModel::onRetryClick

    )
}


@Composable
private fun DetailsListScreenContent(
    state: SetsListViewState.State,
    onSetsClick: (DetailsUiModel) -> Unit = {},
    onRetryClick: () -> Unit = {}
) {
    when(state){
        SetsListViewState.State.Loading -> {
            FullScreenLoading()
        }
        is SetsListViewState.State.Error -> {
            FullScreenError(
                retry = {onRetryClick()},
                text = state.error
            )
        }
        is SetsListViewState.State.Success -> {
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