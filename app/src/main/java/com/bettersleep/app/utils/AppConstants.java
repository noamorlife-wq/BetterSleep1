package com.bettersleep.app.utils;

/** Centralized configuration and constants for BetterSleep. */
public final class AppConstants {
    public static final String DATABASE_NAME = "bettersleep.db";
    public static final int DATABASE_VERSION = 5;
    public static final int MAX_SESSIONS_PER_USER = 365;
    public static final int HEALTH_CONNECT_LOOKBACK_DAYS = 30;
    public static final String SCORE_ALGORITHM_V2 = "v2_age_aware_heuristic";
    public static final String KNOWLEDGE_SEED_ASSET = "knowledge_seed.json";
    public static final int MIN_DURATION_MINUTES = 15;
    public static final int MAX_DURATION_MINUTES = 1200; // 20h sanity cap
    public static final int MAX_LATENCY_MINUTES = 360;
    public static final int MAX_AWAKENINGS = 30;

    private AppConstants() { }
}
