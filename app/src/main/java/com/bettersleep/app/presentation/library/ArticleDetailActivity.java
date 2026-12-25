package com.bettersleep.app.presentation.library;

import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.bettersleep.app.BaseAuthActivity;
import com.bettersleep.app.R;
import com.bettersleep.app.data.KnowledgeRepository;
import com.bettersleep.app.domain.KnowledgeArticle;
import com.bettersleep.app.ui.GlassCardLayout;
import com.bettersleep.app.ui.UiChrome;

/** Detailed reading screen with evidence tier badge, limitations, and clickable source URLs. */
public class ArticleDetailActivity extends BaseAuthActivity {
    public static final String EXTRA_ARTICLE_ID = "article_id";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_article_detail);

        UiChrome.applySystemBarPadding(findViewById(R.id.articleScroll), true, true, 16);
        findViewById(R.id.articleBackButton).setOnClickListener(v -> finish());

        String id = getIntent().getStringExtra(EXTRA_ARTICLE_ID);
        KnowledgeArticle article = KnowledgeRepository.getInstance(this).findById(id);
        if (article == null) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.articleCategoryEyebrow)).setText(article.category);
        ((TextView) findViewById(R.id.articleTierBadge)).setText(article.evidenceTier.badgeLabel);
        ((TextView) findViewById(R.id.articleTitle)).setText(article.title);
        ((TextView) findViewById(R.id.articleMeta)).setText(
                article.readingMinutes + " min read  ·  Source date: " + article.publishedDate
                        + "  ·  Reviewed: " + article.reviewedDate);
        ((TextView) findViewById(R.id.articleBody)).setText(article.body);
        ((TextView) findViewById(R.id.articleEvidenceDetails)).setText(
                "Population: " + article.population
                        + "\nEvidence type: " + article.associationNote
                        + "\nLimitations: " + article.limitations
                        + "\n\nEducational wellness content only — not medical advice or diagnosis.");

        LinearLayout citationsBox = findViewById(R.id.articleCitationsContainer);
        float d = getResources().getDisplayMetrics().density;
        int pad = Math.round(14 * d);
        int gap = Math.round(8 * d);
        Typeface strong = ResourcesCompat.getFont(this, R.font.manrope_700);
        Typeface reg = ResourcesCompat.getFont(this, R.font.manrope_400);

        for (KnowledgeArticle.Citation c : article.citations) {
            GlassCardLayout card = new GlassCardLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(pad, pad, pad, pad);
            card.setClickable(true);
            card.setFocusable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = gap;
            card.setLayoutParams(lp);

            TextView org = new TextView(this);
            org.setText(c.org + "  ↗");
            org.setTextSize(13.5f);
            org.setTextColor(ContextCompat.getColor(this, R.color.accent_primary));
            if (strong != null) org.setTypeface(strong);

            TextView title = new TextView(this);
            title.setText(c.title);
            title.setTextSize(12.5f);
            title.setPadding(0, Math.round(3 * d), 0, 0);
            title.setTextColor(ContextCompat.getColor(this, R.color.ink_secondary));
            if (reg != null) title.setTypeface(reg);

            card.addView(org);
            card.addView(title);
            card.setOnClickListener(v -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(c.url)));
                } catch (Exception ignored) { }
            });
            citationsBox.addView(card);
        }
        UiChrome.animateEntrance(findViewById(R.id.articleContent));
    }
}
