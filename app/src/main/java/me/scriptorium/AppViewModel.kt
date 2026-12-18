package me.scriptorium

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("scriptorium", Context.MODE_PRIVATE)

    val scripts = mutableStateListOf<Script>()
    val cards = mutableStateListOf<Card>()
    val questions = mutableStateListOf<Question>()
    val recent = mutableStateListOf<String>()
    val chat = mutableStateListOf(ChatMsg(false, "Zdravo! Pitaj me bilo šta o svojim skriptama."))

    var busy by mutableStateOf(false); private set
    var chatBusy by mutableStateOf(false); private set
    var message by mutableStateOf<String?>(null)
    var context by mutableStateOf<Script?>(null)

    var themeMode by mutableStateOf(ThemeMode.valueOf(prefs.getString("theme", "AUTO")!!)); private set
    var remind by mutableStateOf(prefs.getBoolean("remind", true)); private set
    var doneNotif by mutableStateOf(prefs.getBoolean("done", true)); private set
    var wifiOnly by mutableStateOf(prefs.getBoolean("wifi", true)); private set
    var preset by mutableStateOf(prefs.getString("preset", "mock")!!); private set
    var apiKey by mutableStateOf(prefs.getString("apiKey", "")!!); private set

    init {
        seed()
        viewModelScope.launch { PythonBridge.configure(preset, apiKey) }
    }

    private fun today() = SimpleDateFormat("d. MMM", Locale.getDefault()).format(Date())

    fun updateTheme(m: ThemeMode) { themeMode = m; prefs.edit().putString("theme", m.name).apply() }
    fun updateRemind(v: Boolean) { remind = v; prefs.edit().putBoolean("remind", v).apply() }
    fun updateDoneNotif(v: Boolean) { doneNotif = v; prefs.edit().putBoolean("done", v).apply() }
    fun updateWifiOnly(v: Boolean) { wifiOnly = v; prefs.edit().putBoolean("wifi", v).apply() }

    fun saveProvider(newPreset: String, newKey: String) {
        preset = newPreset; apiKey = newKey.trim()
        // TODO: za pravu aplikaciju čuvaj ključ u EncryptedSharedPreferences ili na backendu
        prefs.edit().putString("preset", preset).putString("apiKey", apiKey).apply()
        viewModelScope.launch {
            PythonBridge.configure(preset, apiKey)
                .onSuccess { message = "Podešavanja AI-ja su sačuvana." }
                .onFailure { message = it.message }
        }
    }

    fun clearData() {
        scripts.clear(); cards.clear(); questions.clear(); recent.clear()
        message = "Podaci su obrisani."
    }

    fun generate(text: String, subject: String, kinds: Set<String>, source: String) {
        if (busy) return
        viewModelScope.launch {
            busy = true
            var failed: String? = null
            for (k in kinds) {
                PythonBridge.generate(k, text, subject)
                    .onSuccess { d ->
                        when (k) {
                            "script" -> scripts.add(0, parseScript(d, subject, today()))
                            "quiz" -> questions.addAll(parseQuiz(d, subject))
                            "cards" -> cards.addAll(parseCards(d, subject))
                        }
                    }
                    .onFailure { failed = it.message }
            }
            recent.add(0, source + if (failed == null) " · gotovo" else " · greška")
            message = failed ?: "Materijal je spreman."
            busy = false
        }
    }

    fun sendChat(text: String) {
        if (text.isBlank() || chatBusy) return
        chat.add(ChatMsg(true, text))
        viewModelScope.launch {
            chatBusy = true
            val ctx = context?.let { s ->
                s.title + "\n" + s.summary + "\n" + s.sections.joinToString("\n") { it.second }
            } ?: ""
            PythonBridge.chat(text, ctx)
                .onSuccess { chat.add(ChatMsg(false, it)) }
                .onFailure { chat.add(ChatMsg(false, "Greška: ${it.message}")) }
            chatBusy = false
        }
    }

    private fun seed() {
        val s = "Softverski inženjering"
        scripts.add(Script(
            "SOLID principi i OOP", s, "12. dec",
            "Pet principa objektno orijentisanog dizajna koji čine kod lakšim za održavanje.",
            listOf(
                "Single Responsibility" to "Klasa ima samo jedan razlog za promjenu.",
                "Open/Closed" to "Klase su otvorene za proširenje, a zatvorene za izmjenu.",
                "Dependency Inversion" to "Moduli zavise od apstrakcija, a ne od konkretnih klasa.",
            ),
            listOf("Apstrakcija", "Polimorfizam", "Interfejs"),
        ))
        scripts.add(Script(
            "Observer i Strategy", s, "8. dec",
            "Dva šablona ponašanja: obavještavanje o promjenama i zamjenjivi algoritmi.",
            listOf("Observer" to "Objekti se pretplate i dobijaju obavještenja o događajima.",
                   "Strategy" to "Algoritam se zamjenjuje bez izmjene klase koja ga koristi."),
            listOf("Pretplata", "Događaj"),
        ))
        cards.add(Card("Šta je Dependency Inversion?", "Moduli visokog nivoa zavise od apstrakcija.", s))
        cards.add(Card("Šta radi Factory šablon?", "Kreira objekte bez izlaganja konkretne klase.", s))
        cards.add(Card("Šta ograničava zakon Amdahla?", "Ubrzanje ograničava sekvencijalni dio programa.", "HPC"))
        questions.add(Question("Koje slovo u SOLID-u označava jednu odgovornost?",
            listOf("S", "O", "L", "I"), 0, "S je Single Responsibility.", s))
        questions.add(Question("Koji šablon omogućava zamjenu algoritma u toku rada?",
            listOf("Singleton", "Strategy", "Builder", "Facade"), 1, "To je Strategy.", s))
        recent.add("Nedjelja_04_Sabloni_II.pptx · gotovo")
    }
}
