# Dziennik Projektu & Baza Wiedzy (FitDom — Apka do ćwiczeń)

## O Projekcie
Natywna aplikacja Android (Kotlin + Jetpack Compose) do ćwiczeń w domu bez sprzętu: kalistenika, opcjonalnie Aerobiczna 6 Weidera (A6W), rozciąganie oraz lekkie cardio/obwody kondycyjne.

- **Cel użytkownika:** poprawa kondycji i redukcja tkanki tłuszczowej w okolicach brzucha (waga docelowa + obwód talii), regularne realizowanie planu treningowego w domu.
- **Poziom startowy:** początkujący (łagodne plany + test sprawności na starcie).
- **Ważna uwaga:** aplikacja nie daje obietnic medycznych. Redukcja tłuszczu z brzucha wymaga ujemnego bilansu kalorycznego (dieta + ruch), o czym informuje ekran celu i wskazówki.
- **Nazwa aplikacji (robocza):** FitDom (`pl.sewer.cwiczenia`).
- **Język UI i treści:** polski (100% offline).

---

## Architektura i Konfiguracja (Środowisko)
- **Platforma / Język:** Android, Kotlin 2.x, minSdk 26, compileSdk/targetSdk 36.
- **UI:** Jetpack Compose + Material 3 (dynamic color, ciemny motyw), Navigation Compose, Coil (grafiki), Vico (wykresy).
- **Architektura:** jeden moduł `app`, pakiety `data/`, `domain/`, `ui/`, wzorzec MVVM + `StateFlow`, DI: Hilt.
- **Dane lokalne:** Room (KSP) + DataStore Preferences. Pliki startowe w `app/src/main/assets/exercises.json` i `plans.json` (import przy pierwszym starcie).
- **Zadania w tle / audio:** WorkManager (przypomnienia, `POST_NOTIFICATIONS`), Android `TextToSpeech` (Locale `pl-PL` z fallbackiem).
- **Grafiki ćwiczeń:** `res/drawable-nodpi/ex_<id>_a.webp` / `_b.webp` (2 klatki start/koniec, crossfade co ~1 s) z bezpiecznym fallbackiem na rysowany placeholder, gdy plik jeszcze nie istnieje.
- **Lokalizacja projektu:** `D:\ANTYGRAVITY_PROJECTS\FitDom` (przeniesiony z `Apka do cwiczeń` z powodu znaku nie-ASCII `ń` blokującego AGP).
- **Środowisko deweloperskie:** Windows, Google Antigravity IDE, Android SDK w `%LOCALAPPDATA%\Android\Sdk`, JDK/JBR z Android Studio (`C:\Program Files\Android\Android Studio\jbr`).
- **Wersjonowanie:** Git (docelowo GitHub — repozytorium do podpięcia po utworzeniu przez użytkownika).

### Struktura pakietów (`pl.sewer.cwiczenia`)
- `data/db` — encje Room (`Exercise`, `WorkoutPlan`, `PlanDay`, `PlanDayExercise`, `WorkoutSession`, `SessionSet`, `BodyMeasurement`, `PersonalRecord`, `FitnessTest`), DAO, baza danych.
- `data/seed` — importer JSON z `assets/` przy pierwszym uruchomieniu.
- `data/prefs` — DataStore (profil, waga docelowa, wzrost, preferencje TTS, przypomnienia, aktywny plan).
- `data/repository` — repozytoria dla ekranów i logiki domenowej.
- `domain` — `ProgressionEngine`, `CalorieEstimator`, `GoalForecast`.
- `notifications` — WorkManager worker + helper powiadomień.
- `tts` — wrapper `TextToSpeech` z kontrolą dostępności języka `pl-PL`.
- `ui/theme` — kolory, typografia, motyw Material 3.
- `ui/components` — współdzielone komponenty (animacja 2-klatkowa ćwiczenia, placeholder, wykresy, paski postępu).
- `ui/screens/...` — `onboarding`, `today`, `plans`, `library`, `workout`, `progress`, `profile`.

---

## Historia Zmian & „Walka z materią”

### [2026-12-26] Inicjalizacja projektu FitDom (Etap 1)
- Ustalono wymagania i decyzje z użytkownikiem (grafiki AI 2-klatkowe, poziom początkujący, MVP + lista dodatków, organizacja wzorowana na `Radio_Dell`).
- Sprawdzono środowisko: Android SDK (`android-36`, `android-36.1`, build-tools `36.0.0`/`36.1.0`/`37.0.0`), JBR Android Studio oraz JDK 17 w cache Gradle.
- Utworzono dokumentację projektową (`PROJECT_KNOWLEDGE.md`, `.agents/AGENTS.md`, `pytania_doprecyzowujace.md`, `.gitignore`) i lokalne repozytorium Git.

---

## Rozwiązane Problemy & Receptury
- **`java` nie jest w PATH:** w sesji PowerShell przed uruchomieniem Gradle ustawiać `$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"` (lub JDK 17 z `%USERPROFILE%\.gradle\jdks`).
- **Ścieżka projektu z polskim znakiem (`Apka do cwiczeń`):** AGP 9.0.1 zgłasza `StopExecutionException: Your project path contains non-ASCII characters`. Projekt przeniesiono do `D:\ANTYGRAVITY_PROJECTS\FitDom` (bez polskich znaków i spacji).

---

## 📌 Do Wykonania (Backlog)
### MVP (bieżąca realizacja)
- [ ] Szkielet Gradle + Compose + Hilt + Navigation + Material 3 motyw
- [ ] Room + seed JSON (~30 ćwiczeń, 3 gotowe plany) + Biblioteka i Szczegóły ćwiczenia (placeholdery)
- [ ] Onboarding/profil (waga obecna/docelowa, wzrost, talia, test sprawności) + Pomiary + Postępy (wykresy)
- [ ] Plany + Kalendarz tygodniowy + ekran Dziś
- [ ] Tryb treningu (krok po kroku, timer pracy/przerwy, TTS PL, `keepScreenOn`, RPE) + `ProgressionEngine` + rekordy + testy jednostkowe
- [ ] Przypomnienia (WorkManager, `POST_NOTIFICATIONS`) + ankieta samopoczucia → lżejszy trening (70% objętości)
- [ ] Generowanie grafik AI (2 klatki A/B na ćwiczenie, jednolity styl postaci) partiami
- [ ] Podpięcie zdalnego repozytorium GitHub i `git push`

### Kolejne etapy (po MVP)
- [ ] Zdjęcia sylwetki „przed i po” (prywatny zapis lokalny w katalogu aplikacji + porównanie obok siebie)
- [ ] Mikroprzerwy na rozciąganie (2–3 minuty, osobne powiadomienia w ciągu dnia)
- [ ] Rozbudowane szacowanie kalorii i praktyczne wskazówki dietetyczne (deficyt, białko, nawodnienie)
- [ ] Widget na ekran główny (Jetpack Glance: „Dziś: trening, czas”)
- [ ] Kreator własnych planów treningowych
- [ ] Opcjonalna integracja z Health Connect (waga, kroki)
- [ ] Eksport / kopia zapasowa danych (JSON)
