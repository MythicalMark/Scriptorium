package me.scriptorium.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.scriptorium.AppViewModel

@Composable
fun ChatScreen(vm: AppViewModel) {
    var input by remember { mutableStateOf("") }
    val state = rememberLazyListState()
    LaunchedEffect(vm.chat.size, vm.chatBusy) {
        state.animateScrollToItem((vm.chat.size + if (vm.chatBusy) 1 else 0).coerceAtLeast(1) - 1)
    }
    fun send(t: String) { vm.sendChat(t); input = "" }

    Column(Modifier.fillMaxSize().imePadding()) {
        Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 18.dp)) {
            ScreenTitle("AI Chat")
            vm.context?.let {
                AssistChip(onClick = { vm.context = null }, label = { Text("Kontekst: ${it.title}  ✕") })
            }
        }
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(), state = state,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(vm.chat) { m ->
                Box(Modifier.fillMaxWidth(), contentAlignment = if (m.fromMe) Alignment.CenterEnd else Alignment.CenterStart) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (m.fromMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        contentColor = if (m.fromMe) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        border = if (m.fromMe) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.widthIn(max = 300.dp),
                    ) { Text(m.text, Modifier.padding(12.dp)) }
                }
            }
            if (vm.chatBusy) item { Text("AI piše…", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Sažmi skriptu", "Daj mi 5 pitanja", "Objasni jednostavnije").forEach {
                AssistChip(onClick = { send(it) }, label = { Text(it) })
            }
        }
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                input, { input = it }, placeholder = { Text("Napiši poruku") },
                modifier = Modifier.weight(1f), shape = RoundedCornerShape(24.dp), maxLines = 3,
            )
            IconButton(onClick = { send(input) }, enabled = input.isNotBlank() && !vm.chatBusy) {
                Icon(Icons.AutoMirrored.Outlined.Send, "Pošalji", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
