package com.bettersleep.app.utils;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Shared background executors so database, crypto, and analytics work stay off the UI thread. */
public final class AppExecutors {
    private static final ExecutorService DISK_IO = Executors.newSingleThreadExecutor();
    private static final ExecutorService COMPUTATION = Executors.newFixedThreadPool(2);
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Executor MAIN_THREAD = MAIN_HANDLER::post;

    private AppExecutors() { }

    public static ExecutorService diskIO() { return DISK_IO; }
    public static ExecutorService computation() { return COMPUTATION; }
    public static Executor mainThread() { return MAIN_THREAD; }
}
