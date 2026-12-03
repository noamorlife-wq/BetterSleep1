# BetterSleep — Screen flow

```text
HomeActivity
  ├── QuestionnaireActivity ──> ResultActivity ──> HistoryActivity
  │                                  └────────────> QuestionnaireActivity (again)
  ├── HistoryActivity
  ├── EnvironmentActivity
  ├── InsightsActivity
  └── SettingsActivity ──> DatabaseActivity
```

## Main user journey
1. User completes a self-reported sleep questionnaire.
2. `SleepScoreCalculator` calculates an educational 0–100 score.
3. `ResultActivity` presents the score, inputs and gentle suggestions.
4. `SleepHistoryStore` persists the session in SQLite.
5. History and database screens read saved rows.
