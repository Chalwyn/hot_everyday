package com.hoteveryday.app.model;

import java.util.Objects;

public final class HotItem {
    private final int index;
    private final String title;
    private final String url;
    private final String hotValue;

    public HotItem(int index, String title, String url, String hotValue) {
        this.index = index;
        this.title = title;
        this.url = url;
        this.hotValue = hotValue;
    }

    public int getIndex() {
        return index;
    }

    public String getTitle() {
        return title;
    }

    public String getUrl() {
        return url;
    }

    public String getHotValue() {
        return hotValue;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof HotItem)) return false;
        HotItem item = (HotItem) object;
        return index == item.index
                && Objects.equals(title, item.title)
                && Objects.equals(url, item.url)
                && Objects.equals(hotValue, item.hotValue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(index, title, url, hotValue);
    }
}

