package com.bettersleep.app;

import com.bettersleep.app.domain.AgeBand;
import com.bettersleep.app.domain.RecommendationItem;
import com.bettersleep.app.onboarding.OnboardingPlanGenerator;
import com.bettersleep.app.recommendations.RecommendationEngine;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.Assert.*;

/** Verifies recommendation traceability, onboarding branching, and knowledge seed integrity. */
public class Phase2And3UnitTest {

    @Test
    public void recommendationsCoverRiskFactorsAndLinkToValidArticles() throws Exception {
        String seed = loadKnowledgeSeed();
        RecommendationEngine.RoomContext room = new RecommendationEngine.RoomContext(true, 3, 2, 2, 2, 2);
        List<RecommendationItem> recs = RecommendationEngine.buildRecommendations(
                360, 40, 3, 2, AgeBand.ADULT_26_64, room);
        assertTrue("Expected multiple targeted recommendations", recs.size() >= 6);
        for (RecommendationItem item : recs) {
            assertNotNull(item.evidenceTier);
            assertNotNull(item.articleId);
            assertTrue("Seed JSON missing articleId: " + item.articleId,
                    seed.contains("\"id\": \"" + item.articleId + "\""));
        }
    }

    @Test
    public void optimalNightReturnsPositiveSteadyGuidance() {
        List<RecommendationItem> recs = RecommendationEngine.buildRecommendations(
                480, 10, 0, 5, AgeBand.ADULT_26_64, null);
        assertEquals(1, recs.size());
        assertEquals("rec_steady", recs.get(0).id);
    }

    @Test
    public void onboardingPlanAdaptsForTeenAndCareNote() throws Exception {
        String seed = loadKnowledgeSeed();
        OnboardingPlanGenerator.SurveyAnswers a = new OnboardingPlanGenerator.SurveyAnswers();
        a.ageBand = AgeBand.TEEN_13_17;
        a.goal = "ROUTINE";
        a.awakeningsFreq = "OFTEN";
        a.morningFeeling = "TIRED";
        a.wearableMode = "HEALTH_CONNECT";
        a.caffeineHabit = "LATE";

        OnboardingPlanGenerator.StartingPlan plan = OnboardingPlanGenerator.generate(a);
        assertTrue(plan.targetLabel.contains("8–10"));
        assertTrue(plan.showClinicalCareNote);
        assertTrue(plan.suggestHealthConnect);
        for (String id : plan.recommendedArticleIds) {
            assertTrue("Seed JSON missing recommended article: " + id,
                    seed.contains("\"id\": \"" + id + "\""));
        }
    }

    @Test
    public void knowledgeSeedUsesVerifiedHttpsCitations() throws Exception {
        String seed = loadKnowledgeSeed();
        assertTrue(seed.contains("pubmed.ncbi.nlm.nih.gov"));
        assertTrue(seed.contains("cdc.gov/sleep"));
        assertTrue(seed.contains("nhlbi.nih.gov"));
        assertTrue(seed.contains("journals.plos.org"));
        assertFalse("Seed should not contain placeholder URLs", seed.contains("example.com"));
    }

    private String loadKnowledgeSeed() throws Exception {
        Path p = Paths.get("src", "main", "assets", "knowledge_seed.json");
        if (!Files.exists(p)) {
            p = Paths.get("app", "src", "main", "assets", "knowledge_seed.json");
        }
        return new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
    }
}
