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
- **Wersjonowanie:** Git + GitHub (`seweryn-mlodawski/FitDom`, `https://github.com/seweryn-mlodawski/FitDom`).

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

### [2026-12-28] Rozbudowa funkcji po MVP (widget, zdjęcia, mikroprzerwy, żywienie, backup, kreator planów)
- **Zaktualizowano repozytorium (`git pull`):** pobrano 12 kolejnych par ilustracji AI (łącznie 23 z 32 ćwiczeń gotowych; pozostało 9 ćwiczeń: `a6w_4..6`, `stretch_child`, `stretch_hamstring`, `stretch_quad`, `stretch_hip_flexor`, `stretch_chest`, `stretch_shoulder`).
- **Widget na ekran główny (Jetpack Glance):** dodano `FitDomWidget` (`FitDomWidget.kt`), `fitdom_widget_info.xml` oraz rejestrację `FitDomWidgetReceiver` w `AndroidManifest.xml` (zależności `glance-appwidget:1.1.1`, `glance-material3:1.1.1`).
- **Zdjęcia sylwetki „przed i po”:** dodano `BeforeAfterPhotosSection.kt` w `ProgressScreen.kt` z prywatnym zapisem lokalnym w `filesDir/progress_photos/`.
- **Mikroprzerwy na rozciąganie:** dodano `MicroBreakWorker.kt` oraz `scheduleMicroBreaks()` / `cancelMicroBreaks()` w `ReminderScheduler.kt`.
- **Wskazówki żywieniowe i eksport JSON:** dodano `NutritionAdvisor.kt` (cel deficytu, białko, nawodnienie) oraz `BackupExporter.kt` (zapis kopii zapasowej JSON).
- **Kreator własnych planów:** dodano `createCustomPlan()` w `PlansViewModel.kt`.
- **Projekt ikony aplikacji:** przygotowano opis słowny ikony (grafit `#1A1F1D` + limonkowy `#5DC23E` motyw domu i sylwetki w ruchu).
- **Weryfikacja:** `assembleDebug` oraz `testDebugUnitTest` zakończone sukcesem (`BUILD SUCCESSFUL`).

### [2026-12-27] Przekazanie / Kontynuacja na drugim komputerze + 11 par ilustracji AI
- **Utworzono repozytorium GitHub:** `https://github.com/seweryn-mlodawski/FitDom` (branch `master`, podpięte jako `origin`).
- **Ustalenia z użytkownikiem (`pytania_doprecyzowujace.md`):**
  - Dodano w `GoalForecast` ocenę bezpiecznego tempa redukcji (`0,2–0,65 kg/tydz.` jako zdrowe tempo, ostrzeżenie przy `> 0,8 kg/tydz.`).
  - Dodano wskazówkę trenerską w `ProfileScreen`: optymalny układ dni **Pn/Śr/Pt** (obwody z 48 h regeneracją) + **Wt/Cz** (rozciąganie) oraz godzina **18:00**; poprawiono zawijanie przycisku `20:00`.
- **Ilustracje AI (stan bieżący — 23 z 32 ćwiczeń gotowych, 46 plików `.jpg` w `app/src/main/res/drawable-nodpi/`):**
  - **Gotowe pary (`a` + `b`):** `squat`, `pushup_knee`, `plank`, `stretch_cat_cow`, `stretch_cobra`, `jumping_jacks`, `pushup_wall`, `pushup_classic`, `glute_bridge`, `lunge`, `side_plank`, `mountain_climbers`, `high_knees`, `burpee_step`, `superman`, `dead_bug`, `bird_dog`, `leg_raise`, `crunch`, `bicycle_crunch`, `a6w_1`, `a6w_2`, `a6w_3`.
  - **Pozostałe 9 ćwiczeń (18 obrazów do wygenerowania po resecie tygodniowego limitu HTTP 429 — reset za ok. 133h 36m od 2026-12-28 05:30 PL):**
    `a6w_4`, `a6w_5`, `a6w_6`, `stretch_child`, `stretch_hamstring`, `stretch_quad`, `stretch_hip_flexor`, `stretch_chest`, `stretch_shoulder`.
  - **Wytyczne stylu dla kolejnego agenta:** używać `ex_pushup_knee_a.jpg` i `ex_squat_a.jpg` jako referencji w `image-generator` (ta sama postać: limonkowa koszulka `#5DC23E`, ciemnoszare spodenki `#2A3531`, tło `#F4F7F5`, cienka linia podłogi, 1:1, zero tekstu; wklejać do `drawable-nodpi` tylko kompletne pary `A`+`B`; generować pojedynczo po 1 ćwiczeniu na raz, bo równoległe wywołania na `gemini-nano-banana-3` często zwracają `503`).

### [2026-12-26] Budowa pełnego MVP FitDom + pierwsze ilustracje AI (Etapy 1–8)
- Ustalono wymagania i decyzje z użytkownikiem (grafiki AI 2-klatkowe, poziom początkujący, MVP + lista dodatków, organizacja wzorowana na `Radio_Dell`).
- Sprawdzono środowisko: Android SDK (`android-36`, `android-36.1`, build-tools `36.0.0`/`36.1.0`/`37.0.0`), JBR Android Studio (OpenJDK 21.0.10), emulator `Pixel_8`.
- **Przeniesienie projektu:** z powodu błędu AGP `Your project path contains non-ASCII characters` (znak `ń` w `Apka do cwiczeń`) projekt skopiowano z pełną historią Git do `D:\ANTYGRAVITY_PROJECTS\FitDom`.
- **Etap 2 (commit `2542247`):** szkielet Gradle (AGP 9.0.1, Kotlin 2.3.20 z built-in Kotlin, KSP 2.3.6, Hilt 2.61, Room 2.8.5, Compose BOM 2026.03.01, Navigation Compose 2.9.6, DataStore 1.2.0, WorkManager 2.10.5, Coil 3.2.0), motyw Material 3 (ciemna paleta grafit + limonka), nawigacja dolna 5 zakładek.
- **Etapy 3–7 (commit `6f69962`):**
  - Baza Room + schemat JSON (`app/schemas/.../1.json`) + seed 32 ćwiczeń (`assets/exercises.json`) i 3 planów (`assets/plans.json`: „Start: kondycja + brzuch 8 tyg.”, „Aerobiczna 6 Weidera (opcja)”, „Rozciąganie 10 min codziennie”).
  - Biblioteka ćwiczeń z wyszukiwarką i filtrami + Szczegóły ćwiczenia z 2-klatkową animacją `Crossfade` (i automatycznym fallbackiem na rysowane sylwetki placeholder).
  - Onboarding (wzrost, waga obecna/docelowa, talia, test sprawności) + Profil i ustawienia (edycja celu, TTS PL z wykrywaniem braku głosu polskiego, dźwięk, codzienne przypomnienia WorkManager z uprawnieniem `POST_NOTIFICATIONS`, wskazówki o deficycie kalorycznym).
  - Postępy: wykresy liniowe wagi i talii w Compose `Canvas` z linią celu, BMI, prognoza daty celu (`GoalForecast`), rekordy osobiste, testy sprawności, historia sesji.
  - Plany i kalendarz tygodniowy + ekran Dziś (seria dni / streak, ankieta samopoczucia z trybem lżejszym 70% objętości, szybkie rozciąganie 10 min).
  - Tryb treningu (timer pracy/przerwy, pauza, pomijanie przerwy, TTS PL, sygnał dźwiękowy `ToneGenerator`, `FLAG_KEEP_SCREEN_ON`, ocena RPE, zapis rekordów i auto-progresji przez `ProgressionEngine`).
  - Testy jednostkowe `DomainCalculatorsTest` (9/9 przeszło: `ProgressionEngine`, `CalorieEstimator`, `GoalForecast`, `StreakCalculator`).
- **Etap 8:** wygenerowano 5 kompletnych par ilustracji AI (10 plików w `app/src/main/res/drawable-nodpi/`: `ex_squat_a/b.jpg`, `ex_pushup_knee_a/b.jpg`, `ex_plank_a/b.jpg`, `ex_stretch_cat_cow_a/b.jpg`, `ex_stretch_cobra_a/b.jpg`). W drugiej partii pozostałe ćwiczenia zatrzymał limit zapytań generatora (HTTP 429, reset za ok. 5 h). `assembleDebug` przeszedł w 20 s.

---

## Rozwiązane Problemy & Receptury
- **`java` nie jest w PATH:** w sesji PowerShell przed uruchomieniem Gradle ustawiać `$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"` (lub JDK 17 z `%USERPROFILE%\.gradle\jdks`).
- **Ścieżka projektu z polskim znakiem (`Apka do cwiczeń`):** AGP 9.0.1 zgłasza `StopExecutionException: Your project path contains non-ASCII characters`. Projekt przeniesiono do `D:\ANTYGRAVITY_PROJECTS\FitDom` (bez polskich znaków i spacji).
- **Konflikt wersji AndroidX pod `compileSdk 36` / AGP 9.0.1:** najnowsze wersje `navigation-compose:2.10.2`, `hilt-navigation-compose:1.4.0` i `coil-compose:3.7.0` ciągnęły tranzytywnie `core:1.19.0`, `lifecycle:2.11.0`, `compose.ui:1.13.0` wymagające SDK 37 / AGP 9.1. Przypięcie `navigation-compose:2.9.6`, `hilt-navigation-compose:1.2.0`, `coil:3.2.0`, `datastore:1.2.0`, `work:2.10.5` rozwiązało problem czysto.
- **AGP 9.0.1 + Kotlin:** AGP 9 ma wbudowaną obsługę Kotlina — nie stosujemy osobnego pluginu `org.jetbrains.kotlin.android`.
- **Obrazy AI w `drawable-nodpi`:** `ExerciseAnimationView` ładuje zasoby dynamicznie przez `resources.getIdentifier(...)` (działa dla `.jpg`, `.png`, `.webp`) i wymaga obu klatek `A` i `B`, inaczej bezpiecznie pokazuje animowany placeholder wektorowy.

---

## 📌 Do Wykonania (Backlog)
### Dokończenie MVP
- [x] Szkielet Gradle + Compose + Hilt + Navigation + Material 3 motyw
- [x] Room + seed JSON (32 ćwiczenia, 3 gotowe plany) + Biblioteka i Szczegóły ćwiczenia
- [x] Onboarding/profil (waga obecna/docelowa, wzrost, talia, test sprawności) + Pomiary + Postępy (wykresy)
- [x] Plany + Kalendarz tygodniowy + ekran Dziś
- [x] Tryb treningu (timer, przerwy, TTS PL, `keepScreenOn`, RPE) + `ProgressionEngine` + rekordy + testy jednostkowe (9/9)
- [x] Przypomnienia (WorkManager, `POST_NOTIFICATIONS`) + ankieta samopoczucia (tryb 70%)
- [ ] Uzupełnienie ilustracji AI dla pozostałych 9 ćwiczeń (18 obrazów: `a6w_4..6`, `stretch_child`, `stretch_hamstring`, `stretch_quad`, `stretch_hip_flexor`, `stretch_chest`, `stretch_shoulder`) — po resecie limitu tygodniowego `gemini-nano-banana-3` (~133h 36m od 2026-12-28 05:30 PL)
- [x] Utworzenie repozytorium GitHub (`https://github.com/seweryn-mlodawski/FitDom`) i `git push`
- [ ] Zamknięcie/usunięcie starego katalogu `d:\ANTYGRAVITY_PROJECTS\Apka do cwiczeń` po przełączeniu IDE na `D:\ANTYGRAVITY_PROJECTS\FitDom`

### Kolejne etapy (po MVP)
- [x] Zdjęcia sylwetki „przed i po” (prywatny zapis lokalny w katalogu aplikacji + porównanie obok siebie)
- [x] Mikroprzerwy na rozciąganie (2–3 minuty, osobne powiadomienia w ciągu dnia)
- [x] Rozbudowane szacowanie kalorii i praktyczne wskazówki dietetyczne (deficyt, białko, nawodnienie)
- [x] Widget na ekran główny (Jetpack Glance: „Dziś: trening, czas”)
- [x] Kreator własnych planów treningowych (logika `PlansViewModel`)
- [ ] Opcjonalna integracja z Health Connect (waga, kroki)
- [x] Eksport / kopia zapasowa danych (JSON)
