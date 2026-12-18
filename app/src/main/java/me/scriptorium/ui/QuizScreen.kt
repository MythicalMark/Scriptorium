package me.scriptorium.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import me.scriptorium.AppViewModel
import me.scriptorium.SUBJECTS

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(vm: AppViewModel) {
    var subject by remember { mutableStateOf("Sve") }
    var cardsMode by remember { mutableStateOf(true) }
    var ci by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    var qi by remember { mutableIntStateOf(0) }
    var sel by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }

    val cards = vm.cards.filter { subject == "Sve" || it.subject == subject }
    val qs = vm.questions.filter { subject == "Sve" || it.subject == subject }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenTitle("Quizzes", "Kartice i kviz po predmetima")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (listOf("Sve") + SUBJECTS).forEach {
                FilterChip(selected = subject == it, onClick = {
                    subject = it; ci = 0; qi = 0; sel = null; score = 0; flipped = false
                }, label = { Text(it) })
            }
        }
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            SegmentedButton(selected = cardsMode, onClick = { cardsMode = true },
                shape = SegmentedButtonDefaults.itemShape(0, 2)) { Text("Flash kartice") }
            SegmentedButton(selected = !cardsMode, onClick = { cardsMode = false },
                shape = SegmentedButtonDefaults.itemShape(1, 2)) { Text("Kviz") }
        }

        if (cardsMode) {
            if (cards.isEmpty()) {
                Text("Nema kartica za ovaj predmet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                val c = cards[ci % cards.size]
                Text("Kartica ${ci % cards.size + 1} od ${cards.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Card(
                    onClick = { flipped = !flipped },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (flipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        contentColor = if (flipped) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Box(Modifier.fillMaxWidth().heightIn(min = 220.dp).padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(if (flipped) "Odgovor" else "Pitanje · dodirni za okretanje", style = MaterialTheme.typography.labelMedium)
                            Text(if (flipped) c.back else c.front, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(onClick = { ci++; flipped = false }, modifier = Modifier.weight(1f)) { Text("Ne znam") }
                    Button(onClick = { ci++; flipped = false }, modifier = Modifier.weight(1f)) { Text("Znam") }
                }
            }
        } else {
            if (qs.isEmpty()) {
                Text("Nema pitanja za ovaj predmet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else if (qi >= qs.size) {
                Text("Rezultat: $score / ${qs.size}", style = MaterialTheme.typography.headlineSmall)
                Button(onClick = { qi = 0; sel = null; score = 0 }) { Text("Počni ponovo") }
            } else {
                val q = qs[qi]
                Text("Pitanje ${qi + 1} od ${qs.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                LinearProgressIndicator(progress = { (qi + 1f) / qs.size }, modifier = Modifier.fillMaxWidth())
                Text(q.text, style = MaterialTheme.typography.titleLarge)
                q.options.forEachIndexed { i, o ->
                    val chosen = sel
                    val bg = when {
                        chosen == null -> MaterialTheme.colorScheme.surface
                        i == q.correct -> Color(0x331F7A4D)
                        i == chosen -> MaterialTheme.colorScheme.error.copy(alpha = 0.18f)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    Card(
                        onClick = { if (sel == null) { sel = i; if (i == q.correct) score++ } },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = bg),
                    ) { Text(o, Modifier.padding(14.dp)) }
                }
                if (sel != null) {
                    if (q.explanation.isNotBlank()) Text(q.explanation, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = { qi++; sel = null }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (qi < qs.size - 1) "Sljedeće pitanje" else "Završi")
                    }
                }
            }
        }
    }
}
