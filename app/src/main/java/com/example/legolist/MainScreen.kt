package com.example.legolist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.example.legolist.DetailsPackage.model.DetailsUiModel
import com.example.legolist.DetailsPackage.screen.DetailsListScreen
import com.example.legolist.DetailsPackage.screen.DetailsScreenDialog
import com.example.legolist.DetailsPackage.screen.DetailsSettingDialog
//import com.example.legolist.DetailsPackage.screen.FilterScreen
import com.example.legolist.navigation.FilterRoute
import com.example.legolist.navigation.Route
import com.example.legolist.navigation.TopLevelBackStack
import org.koin.java.KoinJavaComponent.inject

interface TopLevelRoute:Route {
    val icon: ImageVector
}
data object Set: TopLevelRoute{
    override val icon = Icons.Default.Info
}
data object Details: TopLevelRoute{
    override val icon = Icons.Default.Menu
}

data class DetailsScreen(val details: DetailsUiModel) : Route

data object DetailsSettings : Route

@Composable
fun MainScreen(){
    val topLevelBackStack by inject<TopLevelBackStack<Route>>(clazz = TopLevelBackStack::class.java)
    val dialogStrategy = remember { DialogSceneStrategy<Route>() }

    Scaffold(bottomBar = {
        NavigationBar {
            listOf(Set, Details).forEach { route ->
                NavigationBarItem(
                    icon = { Icon(route.icon, null) },
                    selected = topLevelBackStack.topLevelKey == route,
                    onClick = {
                        topLevelBackStack.addTopLevel(route)
                    }
                )
            }
        }
    }
//        floatingActionButton = {
//            FloatingActionButton(
//                onClick = {
//                    topLevelBackStack.add(FilterRoute)
//                }
//            ) {
//                Icon(Icons.Default.Menu, contentDescription = "Filter")
//            }
//        }
    ) { padding ->
        NavDisplay(
            backStack = topLevelBackStack.backStack,
            modifier = Modifier.padding(padding),
            sceneStrategy = dialogStrategy,
            entryDecorators = listOf(
                rememberSavedStateNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {
                entry<Set>{
                    ContentBlue("Sets")
                }
                entry<Details>{
                    DetailsListScreen()
                }
                entry<DetailsScreen> (
                    metadata = DialogSceneStrategy.dialog(DialogProperties())
                ){
                    DetailsScreenDialog(it.details)
                }
                entry<DetailsSettings>(
                    metadata = DialogSceneStrategy.dialog(DialogProperties())
                ) {
                    DetailsSettingDialog()
                }
//                entry<FilterRoute>(
//                    metadata = DialogSceneStrategy.dialog(DialogProperties())
//                ) {
//                    FilterScreen(
//                        onApplyFilters = {
//                            topLevelBackStack.removeLast()
//                        }
//                    )
//                }
            }
        )
    }
}

@Composable
fun ContentBlue(text: String){
    Text(
        text = text,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Blue)
    )
}

@Composable
fun ContentGreen(text: String, content: @Composable () -> Unit){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Green)
    ){
        Text(text = text)
        content()
    }
}