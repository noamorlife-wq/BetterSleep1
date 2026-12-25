package com.bettersleep.app.domain;

/** Plain-language scientific sleep glossary entry. */
public final class GlossaryTerm {
    public final String key;
    public final String term;
    public final String definition;

    public GlossaryTerm(String key, String term, String definition) {
        this.key = key;
        this.term = term;
        this.definition = definition;
    }
}
