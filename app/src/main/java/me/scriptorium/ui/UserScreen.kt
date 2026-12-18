package me.scriptorium.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import me.scriptorium.AppViewModel

@Composable
fun UserScreen(vm: AppViewModel) {
    var settings by remember { mutableStateOf(false) }
    BackHandler(enabled = settings) { settings = false }
    if (settings) { SettingsScreen(vm) { settings = false }; return }

    val primary = MaterialTheme.colorScheme.primary
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenTitle("User")
        Card(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(64.dp).clip(CircleShape).background(primary), contentAlignment = Alignment.Center) {
                    Text("MS", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary)
                }
                Column {
                    Text("Marko Student", style = MaterialTheme.typography.titleMedium)
                    Text("marko@student.me", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Prirodno-matematički fakultet · 3. godina", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Stat(vm.scripts.size.toString(), "Skripte", Modifier.weight(1f))
            Stat(vm.questions.size.toString(), "Pitanja", Modifier.weight(1f))
            Stat(vm.cards.size.toString(), "Kartice", Modifier.weight(1f))
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Ova sedmica", style = MaterialTheme.typography.titleMedium)
                Row(Modifier.fillMaxWidth().height(80.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                    listOf(.3f, .55f, .2f, .7f, .9f, .4f, .1f).forEachIndexed { i, h ->
                        Box(Modifier.weight(1f).fillMaxHeight(h).clip(RoundedCornerShape(5.dp))
                            .background(if (i == 4) primary else MaterialTheme.colorScheme.primaryContainer))
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("P", "U", "S", "Č", "P", "S", "N").forEach { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
        }
        Column {
            MenuRow(Icons.Outlined.Settings, "Settings") { settings = true }
            HorizontalDivider()
            MenuRow(Icons.Outlined.Info, "Pomoć i česta pitanja") { vm.message = "Pomoć: uskoro" }
            HorizontalDivider()
            MenuRow(Icons.Outlined.Email, "Pošalji povratnu informaciju") { vm.message = "Povratne informacije: uskoro" }
            HorizontalDivider()
            MenuRow(Icons.AutoMirrored.Outlined.Logout, "Odjavi se", MaterialTheme.colorScheme.error) { vm.message = "Odjava: uskoro" }
        }
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    Card(modifier) {
        Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MenuRow(icon: ImageVector, label: String, tint: Color? = null, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(label, color = tint ?: MaterialTheme.colorScheme.onSurface) },
        leadingContent = { Icon(icon, null, tint = tint ?: MaterialTheme.colorScheme.primary) },
        trailingContent = { Icon(Icons.Outlined.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick),
    )
}
