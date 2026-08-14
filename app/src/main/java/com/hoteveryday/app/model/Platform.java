package com.hoteveryday.app.model;

import androidx.annotation.ColorInt;

public enum Platform {
    WEIBO("weibo", "微博热搜", "微", 0xFFE5483F),
    ZHIHU("zhihu", "知乎热榜", "知", 0xFF2878F0),
    BAIDU("baidu", "百度热搜", "百", 0xFF5B57E8),
    BILIBILI("bilibili", "B站热门", "B", 0xFFEC6F9F),
    DOUYIN("douyin", "抖音热点", "抖", 0xFF171717);

    private final String apiId;
    private final String displayName;
    private final String shortName;
    private final int accentColor;

    Platform(String apiId, String displayName, String shortName, @ColorInt int accentColor) {
        this.apiId = apiId;
        this.displayName = displayName;
        this.shortName = shortName;
        this.accentColor = accentColor;
    }

    public String getApiId() {
        return apiId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getShortName() {
        return shortName;
    }

    @ColorInt
    public int getAccentColor() {
        return accentColor;
    }
}

