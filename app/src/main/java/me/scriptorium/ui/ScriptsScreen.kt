package me.scriptorium.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.scriptorium.AppViewModel
import me.scriptorium.SUBJECTS
import me.scriptorium.Script

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScriptsScreen(vm: AppViewModel, go: (Int) -> Unit) {
    var open by remember { mutableStateOf<Script?>(null) }
    var query by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Sve") }
    BackHandler(enabled = open != null) { open = null }

    val s = open
    if (s != null) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IconButton(onClick = { open = null }) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Nazad") }
            Text(s.title, style = MaterialTheme.typography.headlineSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Tag(s.subject)
                Text(s.date, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(s.summary, style = MaterialTheme.typography.bodyLarge)
            s.sections.forEach { (h, t) ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(h, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(t)
                    }
                }
            }
            Text("Ključni pojmovi", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                s.terms.forEach { Tag(it) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { go(3) }, modifier = Modifier.weight(1f)) { Text("Napravi kviz") }
                FilledTonalButton(onClick = { vm.context = s; go(2) }, modifier = Modifier.weight(1f)) { Text("Pitaj AI") }
            }
        }
        return
    }

    val list = vm.scripts.filter {
        (subject == "Sve" || it.subject == subject) && it.title.contains(query, ignoreCase = true)
    }
    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ScreenTitle("Scripts", "${vm.scripts.size} skripti napravljenih iz tvojih dokumenata")
        OutlinedTextField(query, { query = it }, placeholder = { Text("Pretraži skripte") },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (listOf("Sve") + SUBJECTS).forEach {
                FilterChip(selected = subject == it, onClick = { subject = it }, label = { Text(it) })
            }
        }
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (list.isEmpty()) Text("Nema skripti. Dodaj dokument na tabu Upload.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            list.forEach { sc ->
                Card(onClick = { open = sc }, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        DropCap(sc.title.take(1).uppercase())
                        Column(Modifier.weight(1f)) {
                            Text(sc.title, style = MaterialTheme.typography.titleMedium)
                            Text("${sc.subject} · ${sc.sections.size} dijelova", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(sc.date, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
