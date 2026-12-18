# Scriptorium (Android Studio + Python)

Aplikacija za bilješke i učenje: iz dokumenata pravi skripte, kviz pitanja i flash kartice uz AI.

**Arhitektura:** Kotlin + Jetpack Compose (ekrani) i Python 3.12 preko Chaquopy (cijela logika).

## Pokretanje
1. Instaliraj **Android Studio** (Ladybug ili novije) i **Python 3.12** na računar (Chaquopy ga koristi tokom build-a).
2. `File > Open` i izaberi folder `Scriptorium`. Sačekaj Gradle sync (prvi put traje nekoliko minuta).
3. Ako Gradle javi da ne nalazi Python, u `app/build.gradle.kts` odkomentariši `buildPython(...)` i upiši putanju.
4. Pokreni na emulatoru (x86_64) ili telefonu (arm64).

Aplikacija odmah radi u **probnom režimu** (bez interneta i bez ključa). Za pravi AI: `User > Settings > AI servis`, izaberi provajdera (Gemini, Groq, OpenRouter) i unesi besplatni API ključ.

## Struktura
```
app/src/main/python/scriptorium/
  providers.py    Adapter + Factory + Fallback (Mock, OpenAI-kompatibilni servisi)
  guardrails.py   Chain of Responsibility (provjera unosa, prompt injection)
  generators.py   Strategy (skripta, kviz, kartice) + validacija JSON-a
  service.py      Facade (StudyMaterialService)
  bridge.py       funkcije koje poziva Kotlin
app/src/main/java/me/scriptorium/
  PythonBridge.kt, AppViewModel.kt, Models.kt, MainActivity.kt, ScriptoriumApp.kt
  ui/             Upload, Scripts, Chat, Quiz, User, Settings ekrani i tema
backend_tests/    pytest testovi Python logike (pokreću se na računaru)
```
Testovi: `pip install pytest` pa `pytest backend_tests`.

## Šta je sljedeće
- Room baza (trajno čuvanje skripti, kartica i pitanja)
- Ekstrakcija teksta iz PDF/DOCX (Python paketi preko `pip { install(...) }`)
- Čuvanje API ključa u EncryptedSharedPreferences, notifikacije, backend (FastAPI) ako ključ treba sakriti
- Napomena: nazive modela u `providers.py` (PRESETS) provjeri u dokumentaciji servisa, jer se mijenjaju.
