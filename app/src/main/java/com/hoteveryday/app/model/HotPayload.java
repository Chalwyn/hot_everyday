package com.hoteveryday.app.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class HotPayload {
    private final String updateTime;
    private final List<HotItem> items;
    private final boolean stale;

    public HotPayload(String updateTime, List<HotItem> items, boolean stale) {
        this.updateTime = updateTime;
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.stale = stale;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public List<HotItem> getItems() {
        return items;
    }

    public boolean isStale() {
        return stale;
    }

    public HotPayload asStale() {
        return new HotPayload(updateTime, items, true);
    }
}

