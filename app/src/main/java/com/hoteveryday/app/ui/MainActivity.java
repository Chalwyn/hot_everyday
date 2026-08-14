package com.hoteveryday.app.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.hoteveryday.app.R;
import com.hoteveryday.app.databinding.ActivityMainBinding;
import com.hoteveryday.app.model.HotItem;
import com.hoteveryday.app.model.HotUiState;
import com.hoteveryday.app.model.Platform;
import com.hoteveryday.app.viewmodel.HotViewModel;

import java.util.EnumMap;
import java.util.Map;

public final class MainActivity extends AppCompatActivity implements FeedAdapter.Listener {
    private ActivityMainBinding binding;
    private HotViewModel viewModel;
    private FeedAdapter feedAdapter;
    private final Map<Platform, View> platformViews = new EnumMap<>(Platform.class);
    private boolean hasShownFirstContent;
    private Platform lastContentPlatform;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        configureSystemBars();

        boolean tablet = getResources().getConfiguration().smallestScreenWidthDp >= 600;
        feedAdapter = new FeedAdapter(tablet, this);
        GridLayoutManager layoutManager = new GridLayoutManager(this, tablet ? 12 : 1);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return feedAdapter.getSpanSize(position);
            }
        });
        binding.feedList.setLayoutManager(layoutManager);
        binding.feedList.setAdapter(feedAdapter);
        binding.feedList.setItemAnimator(null);
        binding.feedList.setHasFixedSize(false);

        setupPlatformTabs();
        binding.retryButton.setOnClickListener(view -> viewModel.refresh());

        viewModel = new ViewModelProvider(this).get(HotViewModel.class);
        viewModel.getUiState().observe(this, this::render);
    }

    /**
     * Android 15 起强制边到边显示；统一消费系统栏 Insets，避免内容压到状态栏或手势区。
     */
    private void configureSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(
                getWindow(),
                getWindow().getDecorView()
        );
        controller.setAppearanceLightStatusBars(true);
        controller.setAppearanceLightNavigationBars(true);
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(binding.getRoot());
    }

    private void setupPlatformTabs() {
        LayoutInflater inflater = LayoutInflater.from(this);
        int margin = dp(5);
        for (Platform platform : Platform.values()) {
            View tab = inflater.inflate(R.layout.view_platform_tab, binding.platformTabs, false);
            TextView icon = tab.findViewById(R.id.platformIcon);
            TextView name = tab.findViewById(R.id.platformName);
            icon.setText(platform.getShortName());
            icon.setBackground(circle(platform.getAccentColor()));
            name.setText(platform.getDisplayName());
            tab.setContentDescription(platform.getDisplayName());
            tab.setOnClickListener(view -> viewModel.selectPlatform(platform));

            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) tab.getLayoutParams();
            params.setMarginEnd(margin);
            tab.setLayoutParams(params);
            binding.platformTabs.addView(tab);
            platformViews.put(platform, tab);
        }
    }

    private void render(HotUiState state) {
        updateTabs(state.getPlatform());
        feedAdapter.submitState(state);

        binding.syncProgress.setIndeterminateTintList(
                android.content.res.ColorStateList.valueOf(state.getPlatform().getAccentColor())
        );
        binding.syncProgress.setVisibility(state.isLoading() && state.hasItems()
                ? View.VISIBLE
                : View.GONE);

        if (state.hasItems()) {
            binding.statePanel.setVisibility(View.GONE);
            binding.feedList.setVisibility(View.VISIBLE);
            if (!hasShownFirstContent) {
                hasShownFirstContent = true;
                lastContentPlatform = state.getPlatform();
            } else if (lastContentPlatform != state.getPlatform()) {
                lastContentPlatform = state.getPlatform();
                // 宣传区已移除，平台切换后从热榜标题开始展示。
                binding.feedList.scrollToPosition(0);
            }
            return;
        }

        binding.feedList.setVisibility(View.INVISIBLE);
        binding.statePanel.setVisibility(View.VISIBLE);
        boolean hasError = state.getError() != null && !state.getError().isEmpty();
        binding.stateProgress.setVisibility(hasError ? View.GONE : View.VISIBLE);
        binding.stateProgress.setIndeterminateTintList(
                android.content.res.ColorStateList.valueOf(state.getPlatform().getAccentColor())
        );
        binding.stateTitle.setText(hasError ? R.string.error_title : R.string.loading_hot);
        binding.stateMessage.setText(hasError ? state.getError() : getString(R.string.loading_hint));
        binding.retryButton.setVisibility(hasError ? View.VISIBLE : View.GONE);
    }

    private void updateTabs(Platform selected) {
        int ink = ContextCompat.getColor(this, R.color.ink);
        int muted = ContextCompat.getColor(this, R.color.muted);
        int paper = ContextCompat.getColor(this, R.color.paper);
        for (Map.Entry<Platform, View> entry : platformViews.entrySet()) {
            Platform platform = entry.getKey();
            View tab = entry.getValue();
            boolean active = platform == selected;
            tab.setSelected(active);
            tab.setBackground(pill(active ? ink : Color.TRANSPARENT, active ? ink : Color.TRANSPARENT));
            TextView name = tab.findViewById(R.id.platformName);
            TextView icon = tab.findViewById(R.id.platformIcon);
            name.setTextColor(active ? paper : muted);
            if (active && platform == Platform.DOUYIN) {
                icon.setBackground(circle(paper));
                icon.setTextColor(ink);
            } else {
                icon.setBackground(circle(platform.getAccentColor()));
                icon.setTextColor(Color.WHITE);
            }
        }
    }

    private GradientDrawable circle(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(color);
        return drawable;
    }

    private GradientDrawable pill(int fillColor, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(fillColor);
        drawable.setCornerRadius(dp(99));
        drawable.setStroke(dp(1), strokeColor);
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onRefresh() {
        viewModel.refresh();
    }

    @Override
    public void onStorySelected(HotItem item) {
        Uri uri = Uri.parse(item.getUrl());
        String scheme = uri.getScheme();
        if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) {
            Toast.makeText(this, R.string.no_browser, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, R.string.no_browser, Toast.LENGTH_SHORT).show();
        }
    }
}
