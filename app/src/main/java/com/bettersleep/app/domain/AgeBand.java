package com.bettersleep.app.domain;

/**
 * Age-aware sleep duration guidance anchored to AASM/SRS (Watson 2015),
 * AASM Pediatric Consensus (Paruthi 2016), and CDC (2024) public health ranges.
 */
public enum AgeBand {
    TEEN_13_17("TEEN_13_17", "13–17 years", 480, 600, 540,
            "AASM Pediatric Consensus (Paruthi et al., 2016) & CDC (2024): 8–10 hours per night."),
    YOUNG_ADULT_18_25("YOUNG_ADULT_18_25", "18–25 years", 420, 540, 480,
            "AASM/SRS Joint Consensus (Watson et al., 2015) & CDC (2024): 7+ hours (commonly 7–9 hours)."),
    ADULT_26_64("ADULT_26_64", "26–64 years", 420, 540, 480,
            "AASM/SRS Joint Consensus (Watson et al., 2015) & CDC (2024): 7 or more hours regularly."),
    OLDER_ADULT_65_PLUS("OLDER_ADULT_65_PLUS", "65+ years", 420, 480, 450,
            "CDC (2024) guidance for older adults: typically 7–8 hours per night.");

    public final String code;
    public final String displayLabel;
    public final int minMinutes;
    public final int maxMinutes;
    public final int midpointMinutes;
    public final String citationNote;

    AgeBand(String code, String displayLabel, int minMinutes, int maxMinutes,
            int midpointMinutes, String citationNote) {
        this.code = code;
        this.displayLabel = displayLabel;
        this.minMinutes = minMinutes;
        this.maxMinutes = maxMinutes;
        this.midpointMinutes = midpointMinutes;
        this.citationNote = citationNote;
    }

    public String getRangeLabel() {
        return (minMinutes / 60) + "–" + (maxMinutes / 60) + " hrs";
    }

    public static AgeBand fromCode(String code) {
        if (code == null) return ADULT_26_64;
        for (AgeBand band : values()) {
            if (band.code.equals(code)) return band;
        }
        return ADULT_26_64;
    }
}
