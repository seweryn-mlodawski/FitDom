# Zasady Sesji i Wersjonowania (FitDom — Apka do ćwiczeń)

## Start Sesji
Przed rozpoczęciem prac w nowej sesji:
1. Odczytaj plik `PROJECT_KNOWLEDGE.md` (szczególnie sekcje *Do Wykonania (Backlog)* oraz ostatnie wpisy w *Historia Zmian*).
2. Sprawdź stan repozytorium Git (`git status`), aby upewnić się na jakim etapie znajduje się kod.

## Koniec Sesji („kończymy sesję”)
Gdy użytkownik zasygnalizuje zakończenie sesji (np. „kończymy sesję”):
1. **Zaktualizuj `PROJECT_KNOWLEDGE.md`**:
   - Zapisz przebieg prac z danej sesji w sekcji `Historia Zmian`.
   - Zapisz napotkane i rozwiązane problemy w `Rozwiązane Problemy & Receptury`.
   - Zaktualizuj sekcję `Do Wykonania (Backlog)`.
2. **Git Commit & Push**:
   - Wykonaj `git add .` (sprawdź wcześniej, by nie wrzucać lokalnych sekretów ani `local.properties`).
   - Wykonaj commit z czytelnym opisem podsumowującym sesję.
   - Wypchnij zmiany na GitHub (`git push`), jeśli remote `origin` jest już skonfigurowany.

## Środowisko pracy
Użytkownik korzysta z **Google Antigravity IDE** na systemie Windows. W razie pytań o interfejs IDE (skróty, panele, terminal, Git) udzielaj wsparcia dopasowanego do tego narzędzia.
Przed uruchomieniem `./gradlew.bat` pamiętaj o ustawieniu `JAVA_HOME` (np. `C:\Program Files\Android\Android Studio\jbr`), jeśli `java` nie jest w PATH.
