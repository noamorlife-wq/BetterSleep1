# Class responsibilities (initial UML notes)

```text
QuestionnaireActivity -> ResultActivity
ResultActivity -> SleepScoreCalculator
ResultActivity -> SleepSession
ResultActivity -> SleepHistoryStore -> SleepDatabaseHelper -> SQLite
HistoryActivity -> SleepHistoryStore -> SleepSession
HomeActivity -> SleepHistoryStore
InsightsActivity -> SleepHistoryStore
DatabaseActivity -> SleepHistoryStore
EnvironmentActivity -> SharedPreferences
SettingsActivity -> DatabaseActivity
```

Keep responsibilities separate: Activities handle interface events, `SleepScoreCalculator` handles score rules, `SleepSession` holds data, and the data layer handles SQLite. This is a starter class overview; turn it into a UML diagram and validate it with the teacher before final submission.

## Version 2.3 addition
`BaseAuthActivity` is the parent of every screen that needs a signed-in account (Home, Questionnaire, Result, History, Insights, Settings, Environment, Database). `LoginActivity`, `RegisterActivity` and `PermissionsRationaleActivity` extend `AppCompatActivity` directly.
