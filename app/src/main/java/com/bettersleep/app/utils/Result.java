package com.bettersleep.app.utils;

import androidx.annotation.Nullable;

/** Lightweight typed outcome wrapper for repository and use-case operations. */
public final class Result<T> {
    @Nullable private final T data;
    @Nullable private final String errorMessage;
    @Nullable private final Throwable error;
    private final boolean success;

    private Result(boolean success, @Nullable T data, @Nullable String errorMessage, @Nullable Throwable error) {
        this.success = success;
        this.data = data;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public static <T> Result<T> success(@Nullable T data) {
        return new Result<>(true, data, null, null);
    }

    public static <T> Result<T> failure(String message) {
        return new Result<>(false, null, message, null);
    }

    public static <T> Result<T> failure(Throwable error) {
        String msg = error != null && error.getMessage() != null ? error.getMessage() : "Unexpected error";
        return new Result<>(false, null, msg, error);
    }

    public boolean isSuccess() { return success; }
    @Nullable public T getData() { return data; }
    @Nullable public String getErrorMessage() { return errorMessage; }
    @Nullable public Throwable getError() { return error; }
}
