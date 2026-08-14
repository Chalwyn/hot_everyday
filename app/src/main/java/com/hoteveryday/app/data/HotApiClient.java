package com.hoteveryday.app.data;

import android.os.Handler;
import android.os.Looper;

import com.hoteveryday.app.BuildConfig;
import com.hoteveryday.app.model.HotItem;
import com.hoteveryday.app.model.HotPayload;
import com.hoteveryday.app.model.Platform;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * UAPI 的最小网络客户端。请求、解析全部在后台线程执行，结果统一回到主线程。
 */
final class HotApiClient {
    private static final String ENDPOINT = "https://uapis.cn/api/v1/misc/hotboard?type=";
    private static final int CONNECT_TIMEOUT_MS = 8_000;
    private static final int READ_TIMEOUT_MS = 12_000;

    interface Callback {
        void onSuccess(HotPayload payload);

        void onError(String message);
    }

    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    void fetch(Platform platform, Callback callback) {
        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(ENDPOINT + platform.getApiId());
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
                connection.setReadTimeout(READ_TIMEOUT_MS);
                connection.setRequestProperty("Accept", "application/json");
                connection.setRequestProperty(
                        "User-Agent",
                        "hot_everyday-android/" + BuildConfig.VERSION_NAME
                );

                int status = connection.getResponseCode();
                InputStream stream = status >= 200 && status < 300
                        ? connection.getInputStream()
                        : connection.getErrorStream();
                String body = readAll(stream);
                if (status < 200 || status >= 300) {
                    throw new IllegalStateException("UAPI HTTP " + status);
                }

                HotPayload payload = parse(body);
                mainHandler.post(() -> callback.onSuccess(payload));
            } catch (Exception exception) {
                mainHandler.post(() -> callback.onError("免费热榜服务暂时不可用，请稍后重试"));
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private HotPayload parse(String body) throws Exception {
        JSONObject root = new JSONObject(body);
        JSONArray sourceItems = root.optJSONArray("list");
        if (sourceItems == null) throw new IllegalStateException("UAPI 返回格式异常");

        List<HotItem> items = new ArrayList<>();
        int limit = Math.min(sourceItems.length(), 30);
        for (int position = 0; position < limit; position++) {
            JSONObject item = sourceItems.optJSONObject(position);
            if (item == null) continue;

            String title = item.optString("title", "").trim();
            String url = item.optString("url", "").trim();
            if (title.isEmpty() || url.isEmpty()) continue;

            Object rawHeat = item.opt("hot_value");
            String hotValue = rawHeat == null || rawHeat == JSONObject.NULL
                    ? ""
                    : String.valueOf(rawHeat);
            int rank = item.optInt("index", position + 1);
            items.add(new HotItem(rank, title, url, hotValue));
        }

        if (items.isEmpty()) throw new IllegalStateException("UAPI 暂无热榜数据");
        return new HotPayload(root.optString("update_time", ""), items, false);
    }

    private String readAll(InputStream stream) throws Exception {
        if (stream == null) return "";
        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8)
        )) {
            String line;
            while ((line = reader.readLine()) != null) result.append(line);
        }
        return result.toString();
    }

    void close() {
        executor.shutdownNow();
    }
}
