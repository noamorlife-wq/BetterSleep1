package com.bettersleep.app.domain;

/** Traceable, evidence-tagged wellness suggestion linked to a scientific article. */
public final class RecommendationItem {
    public final String id;
    public final String title;
    public final String message;
    public final EvidenceTier evidenceTier;
    public final String articleId;

    public RecommendationItem(String id, String title, String message,
                              EvidenceTier evidenceTier, String articleId) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.evidenceTier = evidenceTier;
        this.articleId = articleId;
    }
}
