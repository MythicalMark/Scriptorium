package me.scriptorium.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import me.scriptorium.AppViewModel
import me.scriptorium.ThemeMode

private val PRESETS = listOf(
    "mock" to "Probni režim (bez interneta)",
    "gemini" to "Google Gemini",
    "groq" to "Groq",
    "openrouter" to "OpenRouter",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: AppViewModel, onBack: () -> Unit) {
    var preset by remember { mutableStateOf(vm.preset) }
    var key by remember { mutableStateOf(vm.apiKey) }
    var menu by remember { mutableStateOf(false) }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Nazad") }
        Text("Settings", style = MaterialTheme.typography.headlineLarge)

        Section("Izgled")
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf(ThemeMode.LIGHT to "Svijetla", ThemeMode.DARK to "Tamna", ThemeMode.AUTO to "Auto")
                .forEachIndexed { i, (m, label) ->
                    SegmentedButton(
                        selected = vm.themeMode == m, onClick = { vm.updateTheme(m) },
                        shape = SegmentedButtonDefaults.itemShape(i, 3),
                    ) { Text(label) }
                }
        }

        Section("Notifikacije")
        SwitchRow("Podsjetnici za učenje", "Svaki dan u 19:00", vm.remind, vm::updateRemind)
        SwitchRow("Obrada dokumenta završena", "", vm.doneNotif, vm::updateDoneNotif)

        Section("Podaci")
        SwitchRow("Otpremaj samo preko Wi-Fi mreže", "", vm.wifiOnly, vm::updateWifiOnly)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Obriši sve skripte i pitanja", Modifier.weight(1f))
            FilledTonalButton(onClick = vm::clearData) { Text("Obriši") }
        }

        Section("AI servis")
        Box {
            OutlinedButton(onClick = { menu = true }, modifier = Modifier.fillMaxWidth()) {
                Text(PRESETS.first { it.first == preset }.second)
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                PRESETS.forEach { (id, label) ->
                    DropdownMenuItem(text = { Text(label) }, onClick = { preset = id; menu = false })
                }
            }
        }
        OutlinedTextField(
            key, { key = it }, label = { Text("API ključ") }, singleLine = true,
            enabled = preset != "mock", visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            "Bez ključa aplikacija radi u probnom režimu.",
            color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall,
        )
        Button(onClick = { vm.saveProvider(preset, key) }, modifier = Modifier.fillMaxWidth()) { Text("Sačuvaj") }

        Section("O aplikaciji")
        Row(Modifier.fillMaxWidth()) {
            Text("Verzija", Modifier.weight(1f))
            Text("0.1 prototip", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Section(title: String) {
    HorizontalDivider(Modifier.padding(top = 8.dp))
    Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title)
            if (subtitle.isNotEmpty()) Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
