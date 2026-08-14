package com.hoteveryday.app.ui;

import android.content.Context;

import com.hoteveryday.app.R;

import java.text.NumberFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class HotTextFormatter {
    public enum HeatKind {
        RISING,
        TEN_THOUSAND,
        EXACT,
        TEXT
    }

    public static final class HeatAmount {
        private final HeatKind kind;
        private final double compactValue;
        private final long exactValue;
        private final String text;

        private HeatAmount(HeatKind kind, double compactValue, long exactValue, String text) {
            this.kind = kind;
            this.compactValue = compactValue;
            this.exactValue = exactValue;
            this.text = text;
        }

        public HeatKind getKind() {
            return kind;
        }

        public double getCompactValue() {
            return compactValue;
        }

        public long getExactValue() {
            return exactValue;
        }

        public String getText() {
            return text;
        }
    }

    private HotTextFormatter() {
    }

    public static HeatAmount analyzeHeat(String rawValue) {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            return new HeatAmount(HeatKind.RISING, 0, 0, "");
        }

        String normalized = rawValue.trim();
        try {
            double numeric = Double.parseDouble(normalized);
            if (numeric >= 10_000) {
                return new HeatAmount(HeatKind.TEN_THOUSAND, numeric / 10_000d, 0, "");
            }
            return new HeatAmount(HeatKind.EXACT, 0, Math.round(numeric), "");
        } catch (NumberFormatException ignored) {
            return new HeatAmount(HeatKind.TEXT, 0, 0, normalized);
        }
    }

    public static String formatHeat(Context context, String rawValue) {
        HeatAmount amount = analyzeHeat(rawValue);
        switch (amount.getKind()) {
            case TEN_THOUSAND:
                return context.getString(R.string.heat_ten_thousand, amount.getCompactValue());
            case EXACT:
                String exact = NumberFormat.getIntegerInstance(Locale.CHINA)
                        .format(amount.getExactValue());
                return context.getString(R.string.heat_value, exact);
            case TEXT:
                return amount.getText();
            case RISING:
            default:
                return context.getString(R.string.heat_rising);
        }
    }

    public static String formatUpdateTime(Context context, String rawValue) {
        if (rawValue == null || rawValue.isEmpty()) return context.getString(R.string.first_load_hint);
        try {
            String time = DateTimeFormatter.ofPattern("HH:mm", Locale.CHINA)
                    .withZone(ZoneId.systemDefault())
                    .format(Instant.parse(rawValue));
            return context.getString(R.string.update_time, time);
        } catch (Exception ignored) {
            return context.getString(R.string.first_load_hint);
        }
    }

    public static String formatRank(int rank) {
        return String.format(Locale.CHINA, "%02d", rank);
    }
}

