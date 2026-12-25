package com.bettersleep.app.recommendations;

import com.bettersleep.app.domain.AgeBand;
import com.bettersleep.app.domain.EvidenceTier;
import com.bettersleep.app.domain.RecommendationItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure-Java, traceable recommendation engine decoupled from UI code.
 * Every suggestion maps to a verified Science Library article and evidence tier.
 */
public final class RecommendationEngine {
    public static final class RoomContext {
        public final boolean present;
        public final int temperature;
        public final int light;
        public final int noise;
        public final int screen;
        public final int caffeine;

        public RoomContext(boolean present, int temperature, int light, int noise, int screen, int caffeine) {
            this.present = present;
            this.temperature = temperature;
            this.light = light;
            this.noise = noise;
            this.screen = screen;
            this.caffeine = caffeine;
        }
    }

    private RecommendationEngine() { }

    public static List<RecommendationItem> buildRecommendations(
            int durationMinutes, int latencyMinutes, int awakenings, int refreshRating,
            AgeBand ageBand, RoomContext room) {
        AgeBand band = ageBand == null ? AgeBand.ADULT_26_64 : ageBand;
        List<RecommendationItem> out = new ArrayList<>();

        if (durationMinutes < band.minMinutes) {
            out.add(new RecommendationItem("rec_duration_short",
                    "Protect a bit more sleep time",
                    "For " + band.displayLabel + ", guidelines recommend " + band.getRangeLabel()
                            + ". Even 20–30 minutes earlier wind-down can help move toward that range.",
                    EvidenceTier.A_GUIDELINE, "art_duration_age"));
        } else if (durationMinutes > band.maxMinutes + 60) {
            out.add(new RecommendationItem("rec_duration_long",
                    "Notice how rested you feel",
                    "Longer nights occasionally happen during recovery. If long sleep regularly leaves you tired, check in with a doctor.",
                    EvidenceTier.A_GUIDELINE, "art_duration_age"));
        }

        if (latencyMinutes > 30) {
            out.add(new RecommendationItem("rec_latency",
                    "Ease into sleep gradually",
                    "Dimming lights 1–3 hours before bed and choosing a calm offline wind-down can help lower pre-sleep arousal.",
                    EvidenceTier.A_GUIDELINE, "art_light_exposure"));
        }

        if (awakenings >= 2) {
            out.add(new RecommendationItem("rec_awakenings",
                    "Spot nighttime disruptors",
                    "Track whether room warmth, light leakage, noise, or late caffeine coincides with disrupted nights.",
                    EvidenceTier.B_META_ANALYSIS, "art_environment"));
        }

        if (refreshRating <= 2) {
            out.add(new RecommendationItem("rec_regularity",
                    "Anchor your morning wake-up",
                    "Consistent wake-up times help align your circadian clock. Note that wellness tips alone are not insomnia therapy.",
                    EvidenceTier.A_GUIDELINE, "art_regularity"));
        }

        if (room != null && room.present) {
            if (room.temperature >= 2 && room.temperature <= 3) {
                out.add(new RecommendationItem("rec_room_temp",
                        "Cool your sleeping space",
                        "You logged a warm or hot room. Excess heat is linked with lower sleep efficiency and more awakenings.",
                        EvidenceTier.B_META_ANALYSIS, "art_environment"));
            }
            if (room.light == 2) {
                out.add(new RecommendationItem("rec_room_light",
                        "Darken nighttime light",
                        "Bright light at night disrupts circadian cues. Blackout curtains or an eye mask may help.",
                        EvidenceTier.A_GUIDELINE, "art_light_exposure"));
            }
            if (room.screen == 2) {
                out.add(new RecommendationItem("rec_screens",
                        "Soften late screen habits",
                        "Screen-sleep links work both ways—dim brightness and step away from stimulating feeds before bed.",
                        EvidenceTier.D_THEORETICAL, "art_screens"));
            }
            if (room.caffeine == 1 || room.caffeine == 2) {
                out.add(new RecommendationItem("rec_caffeine",
                        "Test an earlier caffeine cutoff",
                        "A 24-study meta-analysis linked typical coffee doses with shorter sleep even ~8+ hours before bed. Individual sensitivity varies.",
                        EvidenceTier.B_META_ANALYSIS, "art_caffeine"));
            }
        }

        if (out.isEmpty()) {
            out.add(new RecommendationItem("rec_steady",
                    "Keep your gentle rhythm steady",
                    "Your answers align well with general healthy-sleep guidelines. Consistency over weeks tells the clearest story.",
                    EvidenceTier.A_GUIDELINE, "art_regularity"));
        }
        return out;
    }
}
