package me.scriptorium

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import me.scriptorium.ui.ChatScreen
import me.scriptorium.ui.QuizScreen
import me.scriptorium.ui.ScriptsScreen
import me.scriptorium.ui.UploadScreen
import me.scriptorium.ui.UserScreen

private data class Tab(val label: String, val icon: ImageVector)

private val TABS = listOf(
    Tab("Upload", Icons.Outlined.UploadFile),
    Tab("Scripts", Icons.Outlined.Description),
    Tab("AI Chat", Icons.Outlined.ChatBubbleOutline),
    Tab("Quizzes", Icons.Outlined.Style),
    Tab("User", Icons.Outlined.Person),
)

@Composable
fun ScriptoriumApp(vm: AppViewModel) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val snack = remember { SnackbarHostState() }

    LaunchedEffect(vm.message) {
        vm.message?.let { snack.showSnackbar(it); vm.message = null }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snack) },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                TABS.forEachIndexed { i, t ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { Text(t.label) },
                    )
                }
            }
        },
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (tab) {
                0 -> UploadScreen(vm)
                1 -> ScriptsScreen(vm) { tab = it }
                2 -> ChatScreen(vm)
                3 -> QuizScreen(vm)
                else -> UserScreen(vm)
            }
        }
    }
}
