package com.example.legolist.DetailsPackage.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.legolist.DetailsPackage.model.DetailsSettingsState
import com.example.legolist.DetailsPackage.viewModel.DetailsSettingsViewModel
import com.example.legolist.uikit.Spacing
import org.koin.androidx.compose.koinViewModel

@Composable
fun DetailsSettingDialog(){
    val viewModel = koinViewModel<DetailsSettingsViewModel>()

    val state by viewModel.viewState.collectAsStateWithLifecycle()

    DetailsSettingsDialog(
        state,
        viewModel::onDetailsCheckerChange,
        viewModel::onBack,
        viewModel::onSaveClicked
    )

}

@Composable
fun DetailsSettingsDialog(
    state: DetailsSettingsState,
    onDetailsCheckerChange: (Boolean) -> Unit = {},
    onBack: () -> Unit = {},
    onSaveClicked: () -> Unit = {}
) {
    Dialog(
        onDismissRequest = { onBack() }
    ) {
        Column(
            Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.background)
                .padding(Spacing.medium)
        ) {
            Text(
                text = "Настройки",
                style = MaterialTheme.typography.titleMedium
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = state.shouldSortByName, // Boolean значение
                    onCheckedChange = { onDetailsCheckerChange(it) }
                )

                Spacer(Modifier.width(Spacing.medium))

                Text(
                    text = "Сортировать по имени"
                )
            }

            TextButton(
                onClick = onSaveClicked,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(text = "Сохранить")
            }
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//fun DetailsSettingsDialogPreview(){
//    DetailsSettingDialog(state = DetailsSettingsState(true))
//}