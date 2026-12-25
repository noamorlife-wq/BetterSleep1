package com.bettersleep.app.domain;

/** Scientific evidence classification distinguishing guideline consensus from emerging models. */
public enum EvidenceTier {
    A_GUIDELINE("A_GUIDELINE", "Tier A · Clinical Guideline"),
    B_META_ANALYSIS("B_META_ANALYSIS", "Tier B · Systematic Review"),
    C_COHORT("C_COHORT", "Tier C · Observational Cohort"),
    D_THEORETICAL("D_THEORETICAL", "Tier D · Lab / Emerging Model");

    public final String code;
    public final String badgeLabel;

    EvidenceTier(String code, String badgeLabel) {
        this.code = code;
        this.badgeLabel = badgeLabel;
    }

    public static EvidenceTier fromCode(String code) {
        if (code == null) return C_COHORT;
        for (EvidenceTier t : values()) {
            if (t.code.equals(code)) return t;
        }
        return C_COHORT;
    }
}
