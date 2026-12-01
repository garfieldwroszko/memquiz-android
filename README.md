# MemQuiz – Android (szkielet)

## 1. Nowy projekt w Android Studio
- New Project → **Empty Activity** (Compose)
- Name: `MemQuiz`, Package name: `com.example.memquiz`, Language: Kotlin, Minimum SDK: API 26

## 2. Zależności – `app/build.gradle.kts`, w bloku `dependencies { ... }`
```kotlin
implementation("androidx.navigation:navigation-compose:2.8.5")
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
implementation("com.squareup.retrofit2:retrofit:2.11.0")
implementation("com.squareup.retrofit2:converter-gson:2.11.0")
```
Potem **Sync Now**. Jeśli Android Studio podkreśli wersje i zaproponuje nowsze, można je zaktualizować.

## 3. Uprawnienie do internetu – `app/src/main/AndroidManifest.xml`
Nad znacznikiem `<application ...>`:
```xml
<uses-permission android:name="android.permission.INTERNET" />
```

## 4. Pliki źródłowe
Skopiuj zawartość `app/src/main/java/com/example/memquiz/` do tego samego folderu w projekcie
(zastąp wygenerowany `MainActivity.kt`). Folder `ui/theme` wygenerowany przez Android Studio może zostać.

## Struktura
```
com/example/memquiz/
├── MainActivity.kt        – aktywność + nawigacja między ekranami
├── data/
│   ├── Question.kt        – model pytania i wyniku
│   ├── QuestionApi.kt     – pobieranie questions.json z GitHuba (Retrofit)
│   └── ResultsStorage.kt  – zapis historii wyników (SharedPreferences)
└── ui/
    ├── QuizViewModel.kt   – logika quizu (losowanie 10 pytań, punkty, podpowiedzi)
    ├── StartScreen.kt     – ekran startowy
    ├── QuizScreen.kt      – ekran pytania
    └── ResultsScreen.kt   – ekran wyników (miejsce na wykres)
```

## Do zrobienia w kolejnych krokach
- Sensory: potrząśnięcie → `showHint()`, przechylenie w lewo/prawo → `answer(1)` / `answer(0)` przy pytaniach prawda/fałsz
- Wykres postępów (MPAndroidChart) w `ResultsScreen.kt`
