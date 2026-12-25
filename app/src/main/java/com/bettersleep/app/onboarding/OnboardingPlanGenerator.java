package com.bettersleep.app.onboarding;

import com.bettersleep.app.domain.AgeBand;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure-Java adaptive onboarding plan generator.
 * Translates coarse survey answers into age-aware starting goals & curated science reads
 * without ever making medical diagnoses.
 */
public final class OnboardingPlanGenerator {
    public static final class SurveyAnswers {
        public AgeBand ageBand = AgeBand.ADULT_26_64;
        public String goal = "CONSISTENCY"; // CONSISTENCY | PATTERNS | ROUTINE | LEARN
        public String morningFeeling = "NEUTRAL"; // REFRESHED | NEUTRAL | TIRED
        public String awakeningsFreq = "SOMETIMES"; // RARE | SOMETIMES | OFTEN
        public String eveningScreen = "MODERATE"; // RARE | MODERATE | FREQUENT
        public String caffeineHabit = "SKIPPED"; // NONE | EARLY | LATE | SKIPPED
        public String activityHabit = "MODERATE"; // LOW | MODERATE | HIGH
        public boolean weekendDiffers = false;
        public String wearableMode = "MANUAL"; // MANUAL | HEALTH_CONNECT
    }

    public static final class StartingPlan {
        public final AgeBand ageBand;
        public final String targetLabel;
        public final String focusHeadline;
        public final String starterHabit;
        public final List<String> recommendedArticleIds;
        public final boolean showClinicalCareNote;
        public final boolean suggestHealthConnect;

        public StartingPlan(AgeBand ageBand, String targetLabel, String focusHeadline,
                            String starterHabit, List<String> recommendedArticleIds,
                            boolean showClinicalCareNote, boolean suggestHealthConnect) {
            this.ageBand = ageBand;
            this.targetLabel = targetLabel;
            this.focusHeadline = focusHeadline;
            this.starterHabit = starterHabit;
            this.recommendedArticleIds = recommendedArticleIds;
            this.showClinicalCareNote = showClinicalCareNote;
            this.suggestHealthConnect = suggestHealthConnect;
        }
    }

    private OnboardingPlanGenerator() { }

    public static StartingPlan generate(SurveyAnswers a) {
        AgeBand band = a.ageBand != null ? a.ageBand : AgeBand.ADULT_26_64;
        List<String> picks = new ArrayList<>();
        picks.add("art_duration_age");

        String focus;
        String starter;
        if ("CONSISTENCY".equals(a.goal) || a.weekendDiffers) {
            focus = "Anchor a steadier daily rhythm";
            starter = "Keep your wake-up time within a 30–60 minute window on most days.";
            picks.add("art_regularity");
        } else if ("ROUTINE".equals(a.goal)) {
            focus = "Build a calm evening wind-down";
            starter = "Dim overhead lights and try 20 quiet minutes before bed.";
            picks.add("art_light_exposure");
        } else if ("LEARN".equals(a.goal)) {
            focus = "Explore evidence-based sleep science";
            starter = "Start with one 3-minute Science Library guide each evening.";
            picks.add("art_stages_cycles");
        } else {
            focus = "Spot your personal sleep patterns";
            starter = "Log 3 nights in a row so trends and consistency curves appear.";
            picks.add("art_circadian_pressure");
        }

        if ("LATE".equals(a.caffeineHabit)) picks.add("art_caffeine");
        else if ("FREQUENT".equals(a.eveningScreen)) picks.add("art_screens");
        else if ("HEALTH_CONNECT".equals(a.wearableMode)) picks.add("art_wearable_limits");
        else picks.add("art_environment");

        boolean clinicalNote = "OFTEN".equals(a.awakeningsFreq) && "TIRED".equals(a.morningFeeling);
        boolean suggestHc = "HEALTH_CONNECT".equals(a.wearableMode);

        return new StartingPlan(
                band,
                band.getRangeLabel() + " (" + band.displayLabel + ")",
                focus,
                starter,
                picks,
                clinicalNote,
                suggestHc
        );
    }
}
