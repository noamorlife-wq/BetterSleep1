package com.bettersleep.app.presentation.home;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bettersleep.app.SleepSession;
import com.bettersleep.app.analytics.ConsistencyCalculator;
import com.bettersleep.app.data.ProfileRepository;
import com.bettersleep.app.data.SleepHistoryStore;
import com.bettersleep.app.database.entity.UserProfileEntity;
import com.bettersleep.app.domain.AgeBand;
import com.bettersleep.app.utils.AppExecutors;

import java.util.List;

/** Lifecycle-safe ViewModel loading dashboard sessions, profile goal, and consistency off-main-thread. */
public class HomeViewModel extends AndroidViewModel {
    public static final class DashboardState {
        public final List<SleepSession> sessions;
        public final AgeBand ageBand;
        public final boolean onboardingCompleted;
        public final ConsistencyCalculator.ConsistencyResult consistency;

        public DashboardState(List<SleepSession> sessions, AgeBand ageBand,
                              boolean onboardingCompleted, ConsistencyCalculator.ConsistencyResult consistency) {
            this.sessions = sessions;
            this.ageBand = ageBand;
            this.onboardingCompleted = onboardingCompleted;
            this.consistency = consistency;
        }
    }

    private final MutableLiveData<DashboardState> state = new MutableLiveData<>();

    public HomeViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<DashboardState> getState() {
        return state;
    }

    public void refresh() {
        Application app = getApplication();
        AppExecutors.diskIO().execute(() -> {
            List<SleepSession> sessions = SleepHistoryStore.loadSessions(app);
            UserProfileEntity profile = new ProfileRepository(app).getProfileBlocking(app);
            AgeBand band = AgeBand.fromCode(profile != null ? profile.ageBand : null);
            boolean completed = profile != null && profile.onboardingCompletedAt > 0;
            ConsistencyCalculator.ConsistencyResult consistency = ConsistencyCalculator.compute(sessions);
            state.postValue(new DashboardState(sessions, band, completed, consistency));
        });
    }
}
