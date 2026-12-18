# Scriptorium – izvještaj o projektu (v0.1)

Studenti:
Marko Marinović 26/018
Nikola Popović 26/011

*Android aplikacija za učenje sa AI asistentom. Android Studio, Kotlin (Jetpack Compose) i Python 3.12 (Chaquopy).*

## 1. Cilj projekta

Scriptorium pomaže studentu da iz svojih bilješki i dokumenata automatski dobije skripte, kviz pitanja i flash kartice, uz AI asistenta za pitanja o gradivu. Projekat povezuje gradivo kursa (OOP i SOLID, projektni šabloni, arhitektura, testiranje i bezbjednost) u jednu cjelinu.

## 2. Arhitektura

Aplikacija je podijeljena na dva sloja:

- **Kotlin sa Jetpack Compose:** ekrani, navigacija, tema i stanje aplikacije (ViewModel). Tanak sloj `PythonBridge.kt` poziva Python.
- **Python 3.12 preko Chaquopy:** cijela logika aplikacije (AI provajderi, provjera unosa, generisanje materijala, validacija odgovora).

Komunikacija je jednostavna: Kotlin poziva funkcije iz `scriptorium.bridge`, a one uvijek vraćaju JSON oblika `{"ok": true, "data": ...}` ili `{"ok": false, "error": ...}`. Nepredviđena greška u Pythonu ne ruši aplikaciju.

## 3. Funkcionalnosti verzije 0.1

| Tab | Šta radi |
| --- | --- |
| Upload | Izbor `.txt` datoteke ili zalijepljen tekst, izbor predmeta i vrste materijala (skripta, kviz, kartice), lista nedavno dodatog |
| Scripts | Lista skripti, pretraga, filter po predmetu, pregled skripte sa ključnim pojmovima |
| AI Chat | Razgovor sa AI-jem, opcionalni kontekst iz izabrane skripte |
| Quizzes | Flash kartice (okretanje, “Znam / Ne znam”) i kviz sa bodovanjem i objašnjenjima |
| User | Profil, statistika, aktivnost i ulaz u Settings |
| Settings | Tema (svijetla, tamna, auto), notifikacije, podaci, izbor AI servisa i API ključ |

Aplikacija radi u **probnom (Mock) režimu** bez interneta i bez ključa. Pravi AI se uključuje unosom besplatnog API ključa za Gemini, Groq ili OpenRouter.

## 4. Primijenjeni projektni šabloni i principi

| Šablon / princip | Gdje je primijenjen |
| --- | --- |
| Strategy | `generators.py`: skripta, kviz i kartice su tri zamjenjive strategije generisanja |
| Factory | `ProviderFactory` bira AI provajdera po nazivu |
| Adapter | `OpenAICompatProvider` svodi različite servise na isti interfejs `complete(system, user)` |
| Facade | `StudyMaterialService` je jedina ulazna tačka za cijelu AI logiku |
| Chain of Responsibility | `guardrails.py`: lanac provjera (prazan unos, dužina, sumnjive instrukcije) |
| Fallback lanac | `FallbackProvider` pokušava provajdere redom |
| Observer | Compose stanje u `AppViewModel` automatski osvježava ekrane |
| SOLID | Jedna odgovornost po modulu, zavisnost od apstrakcije `LLMProvider`, proširenje bez izmjene postojećeg koda (Open/Closed) |

## 5. Bezbjednost

- **Prompt injection:** tekst studenta se šalje između oznaka `<<<` i `>>>` uz uputu modelu da to tretira samo kao podatke. Dodatno, lanac provjera odbija poznate obrasce napada.
- **Izlaz modela je nepouzdan unos:** svaki odgovor se parsira i validira (struktura, broj opcija, indeks tačnog odgovora) prije prikaza.
- **Greške servisa:** limit zahtjeva (429), pogrešan ključ (401/403) i nedostatak mreže daju razumljive poruke.
- **Poznato ograničenje:** API ključ se trenutno čuva u običnim SharedPreferences. Za pravu aplikaciju treba ga prebaciti u šifrovano skladište ili na backend.

## 6. Testovi

Testovi se nalaze u `backend_tests/test_scriptorium.py` i pokreću se alatom pytest (`pytest backend_tests`). Pokrivaju Python logiku. Rezultat lokalnog izvršavanja: **12 testova, svi prolaze**.

| # | Test | Šta provjerava | Rezultat |
| --- | --- | --- | --- |
| 1 | `test_guardrails_block[prazan tekst]` | Prazan unos je odbijen | Prošao |
| 2 | `test_guardrails_block[razmaci]` | Unos samo od razmaka je odbijen | Prošao |
| 3 | `test_guardrails_block[injection]` | Tekst sa instrukcijom “Ignore previous instructions” je odbijen | Prošao |
| 4 | `test_guardrails_pass` | Ispravan tekst prolazi lanac nepromijenjen | Prošao |
| 5 | `test_extract_json_with_fences` | JSON unutar oznaka koda se ispravno izdvaja | Prošao |
| 6 | `test_extract_json_invalid` | Odgovor bez JSON-a daje grešku `LLMError` | Prošao |
| 7 | `test_mock_generation_valid[script]` | Generisana skripta ima dijelove i prolazi validaciju | Prošao |
| 8 | `test_mock_generation_valid[quiz]` | Generisani kviz ima pitanja i prolazi validaciju | Prošao |
| 9 | `test_mock_generation_valid[cards]` | Generisane kartice prolaze validaciju | Prošao |
| 10 | `test_factory_defaults_to_mock` | Bez API ključa Factory vraća Mock provajdera | Prošao |
| 11 | `test_bridge_returns_json_error` | Prazan unos kroz `bridge` vraća `ok: false` umjesto izuzetka | Prošao |
| 12 | `test_bridge_ok` | Ispravan zahtjev kroz `bridge` vraća `ok: true` i kartice | Prošao |

**Što testovi ne pokrivaju:** Kotlin/Compose ekrane (nema UI testova), stvarne pozive ka AI servisima (potreban je ključ i internet) i Android build. Sljedeći korak je dodavanje JUnit testova za `AppViewModel` i testova sa lažnim HTTP odgovorima (monkeypatch) za `OpenAICompatProvider`.

## 7. CI (kontinuirana integracija)

U projektu je konfigurisan GitHub Actions tok rada u `.github/workflows/ci.yml`. Pokreće se pri svakom push-u na `main` i pri svakom pull request-u.

| Posao | Koraci | Svrha |
| --- | --- | --- |
| `python-tests` | Python 3.12, instalacija pytest, `pytest backend_tests -v` | Provjera cjelokupne Python logike |
| `android-build` | JDK 17 (Temurin), Python 3.12, Gradle 8.9, `gradle :app:assembleDebug`, otpremanje debug APK-a kao artefakta | Provjera da se projekat uspješno gradi |

Posao `android-build` zavisi od `python-tests`, pa se build ne pokreće ako testovi padnu.

**Status:** testovi su izvršeni lokalno i prolaze. CI konfiguracija je napisana, ali još nije izvršena na GitHub-u, a Android build nije provjeren u okruženju u kojem je projekat pisan (bez Android SDK-a). Prvo pokretanje CI-ja će pokazati da li su potrebne sitne korekcije verzija.

## 8. Ograničenja verzije 0.1

- Podaci se ne čuvaju trajno i nestaju pri zatvaranju aplikacije.
- PDF i DOCX nisu podržani (samo `.txt` i zalijepljen tekst).
- Kamera, galerija i link su označeni kao “uskoro”.
- Notifikacije i prijava korisnika su samo izgled (prekidači bez funkcije).

## 9. Sljedeći koraci

1. Room baza za trajno čuvanje skripti, kartica i pitanja
2. Ekstrakcija teksta iz PDF i DOCX datoteka
3. Sigurno čuvanje API ključa (EncryptedSharedPreferences ili backend)
4. Kotlin testovi i testovi sa lažnim HTTP odgovorima
5. Stvarne notifikacije i prijava korisnika
