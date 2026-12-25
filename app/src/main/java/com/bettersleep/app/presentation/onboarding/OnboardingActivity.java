package com.bettersleep.app.presentation.onboarding;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.bettersleep.app.BaseAuthActivity;
import com.bettersleep.app.R;
import com.bettersleep.app.auth.SessionManager;
import com.bettersleep.app.data.ProfileRepository;
import com.bettersleep.app.database.entity.UserProfileEntity;
import com.bettersleep.app.domain.AgeBand;
import com.bettersleep.app.onboarding.OnboardingPlanGenerator;
import com.bettersleep.app.ui.GlassOptionPicker;
import com.bettersleep.app.ui.UiChrome;
import com.bettersleep.app.utils.AppExecutors;

/** Adaptive 5-step Warm Liquid Glass onboarding survey saving to Room `user_profiles`. */
public class OnboardingActivity extends BaseAuthActivity {
    private int step = 0; // 0..4
    private final OnboardingPlanGenerator.SurveyAnswers answers = new OnboardingPlanGenerator.SurveyAnswers();
    private final AgeBand[] ageBands = AgeBand.values();
    private final String[] goals = {"CONSISTENCY", "PATTERNS", "ROUTINE", "LEARN"};
    private final String[] learningStyles = {"SHORT_CARDS", "DEEP_SCIENCE", "VISUAL", "TIPS"};
    private final String[] schedules = {"SCHOOL", "WORK", "FLEXIBLE", "SHIFT"};
    private final String[] durations = {"UNDER_6", "6_TO_7", "7_TO_8", "8_TO_9", "OVER_9"};
    private final String[] mornings = {"REFRESHED", "NEUTRAL", "TIRED"};
    private final String[] awakenings = {"RARE", "SOMETIMES", "OFTEN"};
    private final String[] screens = {"RARE", "MODERATE", "FREQUENT"};
    private final String[] caffeine = {"NONE", "EARLY", "LATE", "SKIPPED"};
    private final String[] wearables = {"MANUAL", "HEALTH_CONNECT"};

    private String selectedLearning = "SHORT_CARDS";
    private String selectedSchedule = "WORK";
    private String selectedDuration = "7_TO_8";
    private boolean journalingEnabled = true;

    private View[] stepViews;
    private ProgressBar progressBar;
    private TextView stepLabel, titleView, subtitleView, summaryText;
    private Button nextBtn;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (redirectIfSignedOut()) return;
        setContentView(R.layout.activity_onboarding);

        UiChrome.applySystemBarPadding(findViewById(R.id.onboardingScroll), true, true, 16);
        progressBar = findViewById(R.id.onboardingProgress);
        stepLabel = findViewById(R.id.onboardingStepLabel);
        titleView = findViewById(R.id.onboardingTitle);
        subtitleView = findViewById(R.id.onboardingSubtitle);
        summaryText = findViewById(R.id.onbSummaryText);
        nextBtn = findViewById(R.id.onboardingNextBtn);

        stepViews = new View[]{
                findViewById(R.id.step1Container),
                findViewById(R.id.step2Container),
                findViewById(R.id.step3Container),
                findViewById(R.id.step4Container),
                findViewById(R.id.step5Container)
        };

        setupPickers();

        findViewById(R.id.onboardingBackBtn).setOnClickListener(v -> {
            if (step > 0) { step--; renderStep(); } else finish();
        });
        findViewById(R.id.onboardingSkipBtn).setOnClickListener(v -> finish());
        nextBtn.setOnClickListener(v -> {
            UiChrome.hapticTap(v);
            if (step < 4) {
                step++;
                renderStep();
            } else {
                saveAndFinish();
            }
        });

        renderStep();
    }

    private void setupPickers() {
        ((GlassOptionPicker) findViewById(R.id.onbAgePicker)).setOptions(
                new String[]{"13–17", "18–25", "26–64", "65+"}, 2,
                i -> answers.ageBand = ageBands[i]);
        ((GlassOptionPicker) findViewById(R.id.onbGoalPicker)).setOptions(
                new String[]{"Consistency", "Understand patterns", "Bedtime routine", "Learn science"}, 0,
                i -> answers.goal = goals[i]);
        ((GlassOptionPicker) findViewById(R.id.onbLearningPicker)).setOptions(
                new String[]{"Short cards", "Deep science", "Visual", "Practical tips"}, 0,
                i -> selectedLearning = learningStyles[i]);

        ((GlassOptionPicker) findViewById(R.id.onbSchedulePicker)).setOptions(
                new String[]{"School", "Work", "Flexible", "Shift / variable"}, 1,
                i -> selectedSchedule = schedules[i]);
        View weekendFollow = findViewById(R.id.onbWeekendFollowUp);
        ((GlassOptionPicker) findViewById(R.id.onbWeekendPicker)).setOptions(
                new String[]{"Pretty similar", "Shifts on weekends"}, 0,
                i -> {
                    answers.weekendDiffers = (i == 1);
                    weekendFollow.setVisibility(answers.weekendDiffers ? View.VISIBLE : View.GONE);
                });
        ((GlassOptionPicker) findViewById(R.id.onbDurationPicker)).setOptions(
                new String[]{"<6h", "6–7h", "7–8h", "8–9h", "9h+"}, 2,
                i -> selectedDuration = durations[i]);

        View careFollow = findViewById(R.id.onbCareFollowUp);
        ((GlassOptionPicker) findViewById(R.id.onbMorningPicker)).setOptions(
                new String[]{"Refreshed", "Neutral", "Still tired"}, 1,
                i -> answers.morningFeeling = mornings[i]);
        ((GlassOptionPicker) findViewById(R.id.onbAwakeningsPicker)).setOptions(
                new String[]{"Rarely", "Sometimes", "Often"}, 1,
                i -> {
                    answers.awakeningsFreq = awakenings[i];
                    careFollow.setVisibility(i == 2 ? View.VISIBLE : View.GONE);
                });

        ((GlassOptionPicker) findViewById(R.id.onbScreenPicker)).setOptions(
                new String[]{"Rarely", "Some use", "Often right before bed"}, 1,
                i -> answers.eveningScreen = screens[i]);
        ((GlassOptionPicker) findViewById(R.id.onbCaffeinePicker)).setOptions(
                new String[]{"No caffeine", "Morning only", "Afternoon / late", "Skip"}, 3,
                i -> answers.caffeineHabit = caffeine[i]);
        ((GlassOptionPicker) findViewById(R.id.onbWearablePicker)).setOptions(
                new String[]{"Manual check-ins", "Health Connect watch"}, 0,
                i -> answers.wearableMode = wearables[i]);
        ((GlassOptionPicker) findViewById(R.id.onbJournalPicker)).setOptions(
                new String[]{"Yes, optional notes", "Not right now"}, 0,
                i -> journalingEnabled = (i == 0));
    }

    private void renderStep() {
        for (int i = 0; i < stepViews.length; i++) {
            stepViews[i].setVisibility(i == step ? View.VISIBLE : View.GONE);
        }
        progressBar.setProgress(step + 1);
        stepLabel.setText("Step " + (step + 1) + " of 5");

        switch (step) {
            case 0:
                titleView.setText("Welcome to BetterSleep");
                subtitleView.setText("Let's tailor your sleep range and science guides to your life.");
                nextBtn.setText("Continue");
                break;
            case 1:
                titleView.setText("Your usual rhythm");
                subtitleView.setText("Approximate answers are completely fine.");
                nextBtn.setText("Continue");
                break;
            case 2:
                titleView.setText("How sleep feels");
                subtitleView.setText("Self-reported context helps frame your patterns gently.");
                nextBtn.setText("Continue");
                break;
            case 3:
                titleView.setText("Habits & tracking");
                subtitleView.setText("You can skip caffeine or adjust integrations anytime in Settings.");
                nextBtn.setText("Review my plan");
                break;
            default:
                titleView.setText("Your starting plan");
                subtitleView.setText("An educational starting point — not a medical assessment.");
                nextBtn.setText("Save & go to dashboard");
                OnboardingPlanGenerator.StartingPlan plan = OnboardingPlanGenerator.generate(answers);
                StringBuilder sb = new StringBuilder();
                sb.append("• Target range: ").append(plan.targetLabel).append("\n");
                sb.append("• Focus: ").append(plan.focusHeadline).append("\n");
                sb.append("• Gentle first habit: ").append(plan.starterHabit).append("\n");
                sb.append("• Tracking mode: ").append(plan.suggestHealthConnect ? "Health Connect + manual" : "Manual check-ins").append("\n");
                sb.append("• Optional journaling: ").append(journalingEnabled ? "Enabled" : "Off").append("\n");
                if (plan.showClinicalCareNote) {
                    sb.append("\nNote: Because you reported frequent awakenings and feeling tired, consider mentioning persistent sleep trouble to a healthcare professional.");
                }
                sb.append("\n\n").append(plan.ageBand.citationNote);
                summaryText.setText(sb.toString());
                break;
        }
        UiChrome.animateEntrance(findViewById(R.id.onboardingCard));
    }

    private void saveAndFinish() {
        long userId = SessionManager.getUserId(this);
        if (userId <= 0) { finish(); return; }

        UserProfileEntity profile = new UserProfileEntity();
        profile.userId = userId;
        profile.ageBand = answers.ageBand.code;
        profile.goalsCsv = answers.goal;
        profile.scheduleType = selectedSchedule;
        profile.weekendDiffers = answers.weekendDiffers;
        profile.typicalDurationHours = selectedDuration;
        profile.morningFeeling = answers.morningFeeling;
        profile.awakeningsFreq = answers.awakeningsFreq;
        profile.eveningScreenHabit = answers.eveningScreen;
        profile.caffeineHabit = answers.caffeineHabit;
        profile.learningStyle = selectedLearning;
        profile.wearableMode = answers.wearableMode;
        profile.journalingEnabled = journalingEnabled;
        profile.onboardingCompletedAt = System.currentTimeMillis();

        AppExecutors.diskIO().execute(() -> {
            new ProfileRepository(getApplicationContext()).saveProfileBlocking(profile);
            AppExecutors.mainThread().execute(() -> {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(this, "Personalized plan saved", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}
