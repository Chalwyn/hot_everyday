package com.hoteveryday.app.data;

import com.hoteveryday.app.model.HotPayload;
import com.hoteveryday.app.model.Platform;

import java.util.EnumMap;
import java.util.Map;

/**
 * 统一管理网络与五分钟内存缓存，界面层无需感知数据来源。
 */
public final class HotRepository {
    private static final long CACHE_TTL_MS = 5 * 60 * 1_000L;

    public interface Callback {
        void onSuccess(HotPayload payload);

        void onError(String message);
    }

    private static final class CacheEntry {
        private final HotPayload payload;
        private final long loadedAt;

        private CacheEntry(HotPayload payload, long loadedAt) {
            this.payload = payload;
            this.loadedAt = loadedAt;
        }
    }

    private final HotApiClient apiClient = new HotApiClient();
    private final Map<Platform, CacheEntry> cache = new EnumMap<>(Platform.class);

    public HotPayload peek(Platform platform) {
        CacheEntry entry = cache.get(platform);
        return entry == null ? null : entry.payload;
    }

    public void load(Platform platform, boolean forceRefresh, Callback callback) {
        CacheEntry cached = cache.get(platform);
        boolean fresh = cached != null && System.currentTimeMillis() - cached.loadedAt < CACHE_TTL_MS;
        if (fresh && !forceRefresh) {
            callback.onSuccess(cached.payload);
            return;
        }

        apiClient.fetch(platform, new HotApiClient.Callback() {
            @Override
            public void onSuccess(HotPayload payload) {
                cache.put(platform, new CacheEntry(payload, System.currentTimeMillis()));
                callback.onSuccess(payload);
            }

            @Override
            public void onError(String message) {
                CacheEntry fallback = cache.get(platform);
                if (fallback != null) {
                    callback.onSuccess(fallback.payload.asStale());
                } else {
                    callback.onError(message);
                }
            }
        });
    }

    public void close() {
        apiClient.close();
    }
}

