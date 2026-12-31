package com.bettersleep.app.presentation.library;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.bettersleep.app.BaseAuthActivity;
import com.bettersleep.app.R;
import com.bettersleep.app.data.KnowledgeRepository;
import com.bettersleep.app.domain.GlossaryTerm;
import com.bettersleep.app.domain.KnowledgeArticle;
import com.bettersleep.app.ui.GlassCardLayout;
import com.bettersleep.app.ui.GlassOptionPicker;
import com.bettersleep.app.ui.UiChrome;

import java.util.List;

/** Searchable Warm Liquid Glass Sleep Science Library: Articles, Myth-Busters & Glossary. */
public class ScienceLibraryActivity extends BaseAuthActivity {
    public static final String EXTRA_INITIAL_TAB = "initial_tab"; // 0=Articles, 1=Myths, 2=Glossary
    private KnowledgeRepository repo;
    private LinearLayout listContainer;
    private TextView emptyText;
    private EditText searchInput;
    private int currentTab = 0;

    private Typeface titleFont;
    private Typeface bodyFont;
    private Typeface boldFont;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_science_library);

        titleFont = ResourcesCompat.getFont(this, R.font.plus_jakarta_sans_600);
        bodyFont = ResourcesCompat.getFont(this, R.font.manrope_400);
        boldFont = ResourcesCompat.getFont(this, R.font.manrope_700);

        UiChrome.applySystemBarPadding(findViewById(R.id.libraryScroll), true, true, 16);
        UiChrome.animateEntrance(findViewById(R.id.libraryContent));
        findViewById(R.id.libraryBackButton).setOnClickListener(v -> finish());

        repo = KnowledgeRepository.getInstance(this);
        listContainer = findViewById(R.id.libraryListContainer);
        emptyText = findViewById(R.id.libraryEmptyText);
        searchInput = findViewById(R.id.librarySearchInput);
        GlassOptionPicker tabs = findViewById(R.id.libraryTabPicker);

        currentTab = getIntent().getIntExtra(EXTRA_INITIAL_TAB, 0);
        tabs.setOptions(new String[]{"Science Articles", "Myths vs Facts", "Glossary"},
                currentTab, idx -> {
                    currentTab = idx;
                    render();
                });

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { render(); }
            @Override public void afterTextChanged(Editable s) { }
        });

        render();
    }

    private void render() {
        listContainer.removeAllViews();
        String query = searchInput.getText() == null ? "" : searchInput.getText().toString();
        float d = getResources().getDisplayMetrics().density;
        int pad = Math.round(16 * d);
        int marginBottom = Math.round(11 * d);

        if (currentTab == 2) {
            List<GlossaryTerm> terms = repo.searchGlossary(query);
            emptyText.setVisibility(terms.isEmpty() ? View.VISIBLE : View.GONE);
            for (GlossaryTerm t : terms) {
                GlassCardLayout card = new GlassCardLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(pad, pad, pad, pad);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = marginBottom;
                card.setLayoutParams(lp);

                TextView termView = new TextView(this);
                termView.setText(t.term);
                termView.setTextSize(15.5f);
                termView.setTextColor(ContextCompat.getColor(this, R.color.ink_primary));
                if (titleFont != null) termView.setTypeface(titleFont);

                TextView defView = new TextView(this);
                defView.setText(t.definition);
                defView.setTextSize(13.5f);
                defView.setPadding(0, Math.round(5 * d), 0, 0);
                defView.setTextColor(ContextCompat.getColor(this, R.color.ink_secondary));
                if (bodyFont != null) defView.setTypeface(bodyFont);

                card.addView(termView);
                card.addView(defView);
                listContainer.addView(card);
            }
            return;
        }

        List<KnowledgeArticle> items = repo.searchArticles(query, currentTab == 1);
        emptyText.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        for (KnowledgeArticle a : items) {
            GlassCardLayout card = new GlassCardLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(pad, pad, pad, pad);
            card.setClickable(true);
            card.setFocusable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = marginBottom;
            card.setLayoutParams(lp);

            TextView badge = new TextView(this);
            badge.setText(a.evidenceTier.badgeLabel + "  ·  " + a.readingMinutes + " min read");
            badge.setTextSize(11f);
            badge.setTextColor(ContextCompat.getColor(this, R.color.accent_primary));
            if (boldFont != null) badge.setTypeface(boldFont);

            TextView title = new TextView(this);
            title.setText(a.title);
            title.setTextSize(16.5f);
            title.setPadding(0, Math.round(6 * d), 0, 0);
            title.setTextColor(ContextCompat.getColor(this, R.color.ink_primary));
            if (titleFont != null) title.setTypeface(titleFont);

            TextView summary = new TextView(this);
            summary.setText(a.summary);
            summary.setTextSize(13.5f);
            summary.setPadding(0, Math.round(4 * d), 0, 0);
            summary.setTextColor(ContextCompat.getColor(this, R.color.ink_secondary));
            if (bodyFont != null) summary.setTypeface(bodyFont);

            card.addView(badge);
            card.addView(title);
            card.addView(summary);
            card.setOnClickListener(v -> {
                UiChrome.hapticTap(v);
                Intent i = new Intent(this, ArticleDetailActivity.class);
                i.putExtra(ArticleDetailActivity.EXTRA_ARTICLE_ID, a.id);
                startActivity(i);
            });
            listContainer.addView(card);
        }
    }
}
