package me.scriptorium.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.TextSnippet
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.RowScope
import me.scriptorium.AppViewModel
import me.scriptorium.SUBJECTS

@Composable
fun UploadScreen(vm: AppViewModel) {
    val ctx = LocalContext.current
    var text by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("") }
    var showPaste by remember { mutableStateOf(false) }
    var subject by remember { mutableStateOf(SUBJECTS[0]) }
    var menu by remember { mutableStateOf(false) }
    var kinds by remember { mutableStateOf(setOf("script", "quiz")) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val type = ctx.contentResolver.getType(uri) ?: ""
            if (type.startsWith("text/")) {
                text = ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                source = uri.lastPathSegment ?: "dokument.txt"
            } else {
                vm.message = "PDF i DOCX stižu u sljedećem koraku. Za sada izaberi .txt ili zalijepi tekst."
            }
        }
    }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenTitle("Scriptorium", "Dodaj dokument, a skriptu napravimo mi.")

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Outlined.UploadFile, null, Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary)
                Text("Dodaj dokument", style = MaterialTheme.typography.titleLarge)
                Text("TXT ili zalijepljen tekst (PDF i DOCX uskoro)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Button(onClick = { picker.launch(arrayOf("*/*")) }) { Text("Izaberi datoteku") }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SourceTile(Icons.Outlined.CameraAlt, "Kamera") { vm.message = "Kamera: uskoro" }
            SourceTile(Icons.Outlined.Image, "Galerija") { vm.message = "Galerija: uskoro" }
            SourceTile(Icons.Outlined.TextSnippet, "Tekst") { showPaste = true }
            SourceTile(Icons.Outlined.Link, "Link") { vm.message = "Link: uskoro" }
        }

        if (text.isNotBlank()) {
            Text(
                "Spremno: ${source.ifBlank { "Zalijepljeni tekst" }} (${text.length} znakova)",
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Card {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Šta da napravimo?", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("script" to "Skripta", "quiz" to "Kviz", "cards" to "Kartice").forEach { (k, label) ->
                        FilterChip(
                            selected = k in kinds,
                            onClick = { kinds = if (k in kinds) kinds - k else kinds + k },
                            label = { Text(label) },
                        )
                    }
                }
                Text("Predmet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Box {
                    OutlinedButton(onClick = { menu = true }) { Text(subject) }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        SUBJECTS.forEach {
                            DropdownMenuItem(text = { Text(it) }, onClick = { subject = it; menu = false })
                        }
                    }
                }
            }
        }

        Button(
            onClick = { vm.generate(text, subject, kinds, source.ifBlank { "Zalijepljeni tekst" }) },
            enabled = text.isNotBlank() && kinds.isNotEmpty() && !vm.busy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (vm.busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            else Text("Napravi materijal")
        }

        Text("Nedavno dodato", style = MaterialTheme.typography.headlineSmall)
        vm.recent.forEach { Card(Modifier.fillMaxWidth()) { Text(it, Modifier.padding(14.dp)) } }
    }

    if (showPaste) {
        var draft by remember { mutableStateOf(text) }
        AlertDialog(
            onDismissRequest = { showPaste = false },
            title = { Text("Zalijepi tekst") },
            text = {
                OutlinedTextField(draft, { draft = it }, minLines = 6, maxLines = 10, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                TextButton(onClick = { text = draft; source = "Zalijepljeni tekst"; showPaste = false }) { Text("Sačuvaj") }
            },
            dismissButton = { TextButton(onClick = { showPaste = false }) { Text("Otkaži") } },
        )
    }
}

@Composable
private fun RowScope.SourceTile(icon: ImageVector, label: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.weight(1f)) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}
