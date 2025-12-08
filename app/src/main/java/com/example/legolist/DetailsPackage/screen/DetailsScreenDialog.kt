package com.example.legolist.DetailsPackage.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.legolist.DetailsPackage.DetailsViewModel
import com.example.legolist.DetailsPackage.MockDate
import com.example.legolist.DetailsPackage.model.DetailsUiModel
import com.example.legolist.DetailsPackage.model.DetailsViewState
import com.example.legolist.uikit.RatingBar
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreenDialog(
    details: DetailsUiModel,
) {
    val viewModel = koinViewModel<DetailsViewModel>{
        parametersOf( details)
    }

    val state by viewModel.state.collectAsState()

    ModalBottomSheet(
        onDismissRequest = { viewModel.onBack() },
    ) {
        DetailsContent(state, viewModel)
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun DetailsContent(
    state: DetailsViewState,
    viewModel: DetailsViewModel
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        var rating by remember(state.rating) {
            mutableFloatStateOf(state.rating)
        }

        Text(
            text = state.details.type,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = state.details.idName,
            style = MaterialTheme.typography.titleMedium
        )

        if (!state.details.countDetails.isNullOrBlank()) {
            Text(
                text = "Parts: ${state.details.countDetails}",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (!state.details.imageUrl.isNullOrBlank()) {
            GlideImage(
                model = state.details.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                contentScale = ContentScale.Fit
            )
        }

        RatingBar(
            rating = rating,
            onRatingChange = { newRating ->
                rating = newRating
                viewModel.onRatingChange(newRating)
            }
        )

    }
}

//@Preview(showBackground = true)
//@Composable
//fun DetailsDialogPreview(){
//    DetailsContent(
//        state = DetailsViewState(MockDate.getDetailsInfo().first(), viewModel {  })
//    )
//}
