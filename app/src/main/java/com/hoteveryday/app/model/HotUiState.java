package com.hoteveryday.app.model;

import java.util.Collections;
import java.util.List;

public final class HotUiState {
    private final Platform platform;
    private final List<HotItem> items;
    private final String updateTime;
    private final boolean loading;
    private final boolean stale;
    private final String error;

    private HotUiState(
            Platform platform,
            List<HotItem> items,
            String updateTime,
            boolean loading,
            boolean stale,
            String error
    ) {
        this.platform = platform;
        this.items = items;
        this.updateTime = updateTime;
        this.loading = loading;
        this.stale = stale;
        this.error = error;
    }

    public static HotUiState loading(Platform platform, HotPayload cached) {
        if (cached == null) {
            return new HotUiState(platform, Collections.emptyList(), "", true, false, "");
        }
        return new HotUiState(
                platform,
                cached.getItems(),
                cached.getUpdateTime(),
                true,
                cached.isStale(),
                ""
        );
    }

    public static HotUiState success(Platform platform, HotPayload payload) {
        return new HotUiState(
                platform,
                payload.getItems(),
                payload.getUpdateTime(),
                false,
                payload.isStale(),
                ""
        );
    }

    public static HotUiState error(Platform platform, String message) {
        return new HotUiState(platform, Collections.emptyList(), "", false, false, message);
    }

    public Platform getPlatform() {
        return platform;
    }

    public List<HotItem> getItems() {
        return items;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public boolean isLoading() {
        return loading;
    }

    public boolean isStale() {
        return stale;
    }

    public String getError() {
        return error;
    }

    public boolean hasItems() {
        return !items.isEmpty();
    }
}

