package com.bettersleep.app.data;

import android.content.Context;

import com.bettersleep.app.SleepSession;
import com.bettersleep.app.analytics.SleepScoreCalculatorV2;
import com.bettersleep.app.auth.SessionManager;
import com.bettersleep.app.database.BetterSleepDatabase;
import com.bettersleep.app.database.dao.SleepSessionDao;
import com.bettersleep.app.database.entity.ScoreSnapshotEntity;
import com.bettersleep.app.database.entity.SleepSessionEntity;
import com.bettersleep.app.database.entity.SleepStageEntity;
import com.bettersleep.app.database.entity.UserProfileEntity;
import com.bettersleep.app.domain.AgeBand;
import com.bettersleep.app.domain.DataOrigin;
import com.bettersleep.app.domain.ScoreBreakdown;
import com.bettersleep.app.health.HealthConnectBridge;
import com.bettersleep.app.utils.AppConstants;

import java.util.ArrayList;
import java.util.List;

/**
 * Backward-compatible repository facade now backed solely by Room `BetterSleepDatabase` v5.
 * Preserves all public signatures while also storing derived score snapshots and sleep stages.
 */
public final class SleepHistoryStore {
    private SleepHistoryStore() { }

    public static void saveSession(Context context, SleepSession session) {
        saveSessionAndReturnId(context, session);
    }

    public static long saveSessionAndReturnId(Context context, SleepSession session) {
        long userId = SessionManager.getUserId(context);
        if (userId <= 0) return -1L;

        BetterSleepDatabase db = BetterSleepDatabase.getInstance(context);
        SleepSessionDao dao = db.sleepSessionDao();

        long now = System.currentTimeMillis();
        long startMillis = now - session.getDurationMinutes() * 60_000L;

        UserProfileEntity profile = db.userProfileDao().getProfile(userId);
        AgeBand band = AgeBand.fromCode(profile != null ? profile.ageBand : null);
        ScoreBreakdown breakdown = SleepScoreCalculatorV2.calculate(
                session.getDurationMinutes(),
                session.getLatencyMinutes(),
                session.getAwakenings(),
                session.getRefreshRating(),
                band);

        SleepSessionEntity entity = new SleepSessionEntity();
        entity.dateText = session.getDate();
        entity.durationMinutes = session.getDurationMinutes();
        entity.latencyMinutes = session.getLatencyMinutes();
        entity.awakenings = session.getAwakenings();
        entity.refreshRating = session.getRefreshRating();
        entity.sleepScore = breakdown.totalScore;
        entity.userId = userId;
        entity.source = "manual";
        entity.startTimeMillis = startMillis;
        entity.endTimeMillis = now;
        entity.dataOrigin = DataOrigin.MANUAL_SELF_REPORT.code;
        entity.updatedAt = now;

        long id = dao.insert(entity);

        ScoreSnapshotEntity snap = new ScoreSnapshotEntity();
        snap.sessionId = id;
        snap.algorithmVersion = breakdown.algorithmVersion;
        snap.ageBand = breakdown.ageBand.code;
        snap.durationSubscore = breakdown.durationScore;
        snap.latencySubscore = breakdown.latencyScore;
        snap.awakeningsSubscore = breakdown.awakeningsScore;
        snap.refreshSubscore = breakdown.refreshScore;
        snap.totalScore = breakdown.totalScore;
        snap.isEstimated = false;
        snap.computedAt = now;
        dao.insertSnapshot(snap);

        dao.pruneUserRows(userId, AppConstants.MAX_SESSIONS_PER_USER);
        return id;
    }

    public static boolean upsertHealthSession(Context context, long userId, String sourceId,
                                              String dateText, long startMillis, long endMillis,
                                              int durationMinutes, Integer efficiencyPercent) {
        return upsertHealthSession(context, userId, sourceId, null, dateText, startMillis,
                endMillis, durationMinutes, efficiencyPercent, null);
    }

    public static boolean upsertHealthSession(Context context, long userId, String sourceId,
                                              String sourcePackage, String dateText, long startMillis,
                                              long endMillis, int durationMinutes, Integer efficiencyPercent,
                                              List<HealthConnectBridge.StageInterval> stages) {
        if (userId <= 0 || sourceId == null || sourceId.trim().isEmpty() || durationMinutes <= 0) return false;
        BetterSleepDatabase db = BetterSleepDatabase.getInstance(context);
        SleepSessionDao dao = db.sleepSessionDao();

        UserProfileEntity profile = db.userProfileDao().getProfile(userId);
        AgeBand band = AgeBand.fromCode(profile != null ? profile.ageBand : null);
        ScoreBreakdown breakdown = SleepScoreCalculatorV2.estimateFromWearable(durationMinutes, efficiencyPercent, band);
        long now = System.currentTimeMillis();

        SleepSessionEntity existing = dao.findBySourceId(userId, sourceId);
        long sessionId;
        if (existing != null) {
            existing.dateText = dateText;
            existing.durationMinutes = durationMinutes;
            existing.sleepScore = breakdown.totalScore;
            existing.startTimeMillis = startMillis;
            existing.endTimeMillis = endMillis;
            existing.sleepEfficiencyPercent = efficiencyPercent;
            existing.dataOrigin = DataOrigin.HEALTH_CONNECT_ESTIMATE.code;
            existing.sourcePackage = sourcePackage;
            existing.updatedAt = now;
            dao.update(existing);
            sessionId = existing.id;
        } else {
            SleepSessionEntity entity = new SleepSessionEntity();
            entity.dateText = dateText;
            entity.durationMinutes = durationMinutes;
            entity.latencyMinutes = 0;
            entity.awakenings = 0;
            entity.refreshRating = 0;
            entity.sleepScore = breakdown.totalScore;
            entity.userId = userId;
            entity.source = "health_connect";
            entity.sourceId = sourceId;
            entity.sourcePackage = sourcePackage;
            entity.startTimeMillis = startMillis;
            entity.endTimeMillis = endMillis;
            entity.sleepEfficiencyPercent = efficiencyPercent;
            entity.dataOrigin = DataOrigin.HEALTH_CONNECT_ESTIMATE.code;
            entity.updatedAt = now;
            sessionId = dao.insert(entity);
        }

        if (stages != null && !stages.isEmpty()) {
            dao.deleteStagesForSession(sessionId);
            List<SleepStageEntity> stageEntities = new ArrayList<>(stages.size());
            for (HealthConnectBridge.StageInterval interval : stages) {
                SleepStageEntity se = new SleepStageEntity();
                se.sessionId = sessionId;
                se.stageType = interval.getStageType();
                se.startTimeMillis = interval.getStartMillis();
                se.endTimeMillis = interval.getEndMillis();
                se.isEstimated = true;
                stageEntities.add(se);
            }
            dao.insertStages(stageEntities);
        }

        ScoreSnapshotEntity snap = new ScoreSnapshotEntity();
        snap.sessionId = sessionId;
        snap.algorithmVersion = breakdown.algorithmVersion;
        snap.ageBand = breakdown.ageBand.code;
        snap.durationSubscore = breakdown.durationScore;
        snap.totalScore = breakdown.totalScore;
        snap.isEstimated = true;
        snap.computedAt = now;
        dao.insertSnapshot(snap);

        dao.pruneUserRows(userId, AppConstants.MAX_SESSIONS_PER_USER);
        return true;
    }

    public static List<SleepSession> loadSessions(Context context) {
        long userId = SessionManager.getUserId(context);
        if (userId <= 0) return new ArrayList<>();
        List<SleepSessionEntity> entities = BetterSleepDatabase.getInstance(context)
                .sleepSessionDao().getSessionsForUser(userId, AppConstants.MAX_SESSIONS_PER_USER);
        List<SleepSession> sessions = new ArrayList<>(entities.size());
        for (SleepSessionEntity e : entities) {
            sessions.add(new SleepSession(
                    e.id, e.dateText, e.durationMinutes, e.latencyMinutes,
                    e.awakenings, e.refreshRating, e.sleepScore, e.source, e.sourceId,
                    e.sleepEfficiencyPercent, e.endTimeMillis,
                    DataOrigin.fromCode(e.dataOrigin), e.sourcePackage));
        }
        return sessions;
    }

    public static List<SleepStageEntity> loadStages(Context context, long sessionId) {
        return BetterSleepDatabase.getInstance(context).sleepSessionDao().getStagesForSession(sessionId);
    }

    public static ScoreSnapshotEntity loadLatestSnapshot(Context context, long sessionId) {
        return BetterSleepDatabase.getInstance(context).sleepSessionDao().getLatestSnapshot(sessionId);
    }

    public static int deleteHealthConnectSessions(Context context) {
        long userId = SessionManager.getUserId(context);
        if (userId <= 0) return 0;
        return BetterSleepDatabase.getInstance(context).sleepSessionDao().deleteHealthConnectForUser(userId);
    }

    public static void deleteAll(Context context) {
        long userId = SessionManager.getUserId(context);
        if (userId <= 0) return;
        BetterSleepDatabase.getInstance(context).sleepSessionDao().deleteAllForUser(userId);
    }
}
