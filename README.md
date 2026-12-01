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

