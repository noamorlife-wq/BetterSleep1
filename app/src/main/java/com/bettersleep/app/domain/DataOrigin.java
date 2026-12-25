package com.bettersleep.app.domain;

/** Explicitly distinguishes provenance so measured, estimated, and self-reported data are never confused. */
public enum DataOrigin {
    MANUAL_SELF_REPORT("MANUAL_SELF_REPORT", "Self-reported", false),
    HEALTH_CONNECT_ESTIMATE("HEALTH_CONNECT_ESTIMATE", "Health Connect · estimated", true),
    SENSOR_MEASURED("SENSOR_MEASURED", "Sensor measurement", false),
    DERIVED_CALCULATION("DERIVED_CALCULATION", "Calculated estimate", true);

    public final String code;
    public final String label;
    public final boolean isEstimated;

    DataOrigin(String code, String label, boolean isEstimated) {
        this.code = code;
        this.label = label;
        this.isEstimated = isEstimated;
    }

    public static DataOrigin fromCode(String code) {
        if (code == null) return MANUAL_SELF_REPORT;
        for (DataOrigin origin : values()) {
            if (origin.code.equals(code)) return origin;
        }
        return MANUAL_SELF_REPORT;
    }
}
