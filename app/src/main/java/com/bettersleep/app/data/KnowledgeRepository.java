package com.bettersleep.app.data;

import android.content.Context;

import com.bettersleep.app.domain.EvidenceTier;
import com.bettersleep.app.domain.GlossaryTerm;
import com.bettersleep.app.domain.KnowledgeArticle;
import com.bettersleep.app.utils.AppConstants;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Loads and caches the curated, citation-verified scientific sleep library from bundled assets. */
public final class KnowledgeRepository {
    private static volatile KnowledgeRepository INSTANCE;
    private final List<KnowledgeArticle> articles = new ArrayList<>();
    private final List<GlossaryTerm> glossary = new ArrayList<>();
    private String reviewedDate = "";

    private KnowledgeRepository(Context context) {
        loadSeed(context.getApplicationContext());
    }

    public static KnowledgeRepository getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (KnowledgeRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new KnowledgeRepository(context);
                }
            }
        }
        return INSTANCE;
    }

    private void loadSeed(Context context) {
        try (InputStream in = context.getAssets().open(AppConstants.KNOWLEDGE_SEED_ASSET);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line).append('\n');

            JSONObject root = new JSONObject(sb.toString());
            reviewedDate = root.optString("reviewedDate", "");

            JSONArray arr = root.optJSONArray("articles");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    List<KnowledgeArticle.Citation> citations = new ArrayList<>();
                    JSONArray cArr = o.optJSONArray("citations");
                    if (cArr != null) {
                        for (int j = 0; j < cArr.length(); j++) {
                            JSONObject c = cArr.getJSONObject(j);
                            citations.add(new KnowledgeArticle.Citation(
                                    c.optString("org"), c.optString("title"), c.optString("url")));
                        }
                    }
                    articles.add(new KnowledgeArticle(
                            o.optString("id"),
                            o.optString("category"),
                            o.optString("title"),
                            o.optString("summary"),
                            o.optString("body"),
                            EvidenceTier.fromCode(o.optString("evidenceTier")),
                            o.optString("population"),
                            o.optString("associationNote"),
                            o.optString("limitations"),
                            o.optString("publishedDate"),
                            reviewedDate,
                            o.optInt("readingMinutes", 3),
                            o.optBoolean("isMyth", false),
                            Collections.unmodifiableList(citations)
                    ));
                }
            }

            JSONArray gArr = root.optJSONArray("glossary");
            if (gArr != null) {
                for (int i = 0; i < gArr.length(); i++) {
                    JSONObject g = gArr.getJSONObject(i);
                    glossary.add(new GlossaryTerm(g.optString("key"), g.optString("term"), g.optString("def")));
                }
            }
        } catch (Exception ignored) {
            // Leave empty lists if asset cannot be read; UI renders empty state safely.
        }
    }

    public List<KnowledgeArticle> getAllArticles() {
        return Collections.unmodifiableList(articles);
    }

    public List<KnowledgeArticle> getMyths() {
        List<KnowledgeArticle> out = new ArrayList<>();
        for (KnowledgeArticle a : articles) if (a.isMyth) out.add(a);
        return out;
    }

    public List<KnowledgeArticle> searchArticles(String query, boolean mythsOnly) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<KnowledgeArticle> out = new ArrayList<>();
        for (KnowledgeArticle a : articles) {
            if (mythsOnly && !a.isMyth) continue;
            if (!mythsOnly && a.isMyth && q.isEmpty()) continue;
            if (q.isEmpty()
                    || a.title.toLowerCase(Locale.ROOT).contains(q)
                    || a.summary.toLowerCase(Locale.ROOT).contains(q)
                    || a.category.toLowerCase(Locale.ROOT).contains(q)
                    || a.body.toLowerCase(Locale.ROOT).contains(q)) {
                out.add(a);
            }
        }
        return out;
    }

    public KnowledgeArticle findById(String id) {
        if (id == null) return null;
        for (KnowledgeArticle a : articles) {
            if (id.equals(a.id)) return a;
        }
        return null;
    }

    public List<GlossaryTerm> searchGlossary(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<GlossaryTerm> out = new ArrayList<>();
        for (GlossaryTerm t : glossary) {
            if (q.isEmpty()
                    || t.term.toLowerCase(Locale.ROOT).contains(q)
                    || t.definition.toLowerCase(Locale.ROOT).contains(q)) {
                out.add(t);
            }
        }
        return out;
    }
}
