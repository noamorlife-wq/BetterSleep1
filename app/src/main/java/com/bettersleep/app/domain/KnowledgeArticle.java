package com.bettersleep.app.domain;

import java.util.List;

/** Structured, evidence-tagged educational sleep article with verifiable citations. */
public final class KnowledgeArticle {
    public static final class Citation {
        public final String org;
        public final String title;
        public final String url;

        public Citation(String org, String title, String url) {
            this.org = org;
            this.title = title;
            this.url = url;
        }
    }

    public final String id;
    public final String category;
    public final String title;
    public final String summary;
    public final String body;
    public final EvidenceTier evidenceTier;
    public final String population;
    public final String associationNote;
    public final String limitations;
    public final String publishedDate;
    public final String reviewedDate;
    public final int readingMinutes;
    public final boolean isMyth;
    public final List<Citation> citations;

    public KnowledgeArticle(String id, String category, String title, String summary, String body,
                            EvidenceTier evidenceTier, String population, String associationNote,
                            String limitations, String publishedDate, String reviewedDate,
                            int readingMinutes, boolean isMyth, List<Citation> citations) {
        this.id = id;
        this.category = category;
        this.title = title;
        this.summary = summary;
        this.body = body;
        this.evidenceTier = evidenceTier;
        this.population = population;
        this.associationNote = associationNote;
        this.limitations = limitations;
        this.publishedDate = publishedDate;
        this.reviewedDate = reviewedDate;
        this.readingMinutes = readingMinutes;
        this.isMyth = isMyth;
        this.citations = citations;
    }
}
