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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.legolist.Details
import com.example.legolist.DetailsPackage.MockDate
import com.example.legolist.DetailsPackage.model.DetailsUiModel
import com.example.legolist.DetailsScreen
import com.example.legolist.navigation.Route
import com.example.legolist.navigation.TopLevelBackStack

@Composable
fun DetailsListScreen(topLevelBackStack: TopLevelBackStack<Route>) {
    val details = remember { MockDate.getDetailsInfo() }

    LazyColumn(){
        details.forEach {
            item(key = it.id){
                DetailsListItem(it) {topLevelBackStack.add(DetailsScreen(it))}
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
            text = details.idName,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = details.type,
            style = MaterialTheme.typography.titleMedium
        )

        if(!details.color.isNullOrBlank()){
            Text(
                text = details.color,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        HorizontalDivider()
    }
}

@Preview(showBackground = true)
@Composable
fun DetailsListPreview(){
    DetailsListScreen(TopLevelBackStack<Route>(Details))
}