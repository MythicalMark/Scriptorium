# Scriptorium v0.1 (prototip)

Android aplikacija za studente: iz bilješki i dokumenata pravi skripte, kviz pitanja i flash kartice uz AI.
Napravljena u Android Studiju: Kotlin (Jetpack Compose) za ekrane, Python 3.12 (Chaquopy) za logiku.

## Šta radi u ovoj verziji
- **Upload:** izbor `.txt` datoteke ili zalijepljen tekst, izbor predmeta i vrste materijala (skripta, kviz, kartice)
- **Scripts:** lista skripti sa pretragom i filterom po predmetu, pregled skripte sa ključnim pojmovima
- **AI Chat:** razgovor sa AI-jem, uz mogućnost da kontekst bude izabrana skripta
- **Quizzes:** flash kartice (okretanje, "Znam / Ne znam") i kviz sa bodovanjem
- **User:** profil, statistika i ekran **Settings** (tema svijetla / tamna / auto, notifikacije, podaci, AI servis)
- **Probni režim:** radi bez interneta i bez API ključa. Pravi AI se uključuje unosom ključa (Gemini, Groq ili OpenRouter)

## Šta još ne radi
- Trajno čuvanje podataka (nestaju pri zatvaranju aplikacije)
- PDF i DOCX, kamera, galerija i link (označeno kao "uskoro")
- Prijava korisnika i stvarne notifikacije (prekidači su samo izgled)

## Pokretanje
Otvori folder u Android Studiju (potreban i Python 3.12 na računaru), sačekaj Gradle sync i pokreni. Detalji su u `README.md`.

## Sljedeći koraci
1. Room baza za trajno čuvanje
2. Ekstrakcija teksta iz PDF i DOCX
3. Sigurno čuvanje API ključa
4. Notifikacije i prijava korisnika
