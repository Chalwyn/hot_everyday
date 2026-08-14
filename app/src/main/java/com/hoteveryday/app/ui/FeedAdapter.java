package com.hoteveryday.app.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.AsyncListDiffer;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.hoteveryday.app.R;
import com.hoteveryday.app.databinding.ItemFeedHeaderBinding;
import com.hoteveryday.app.databinding.ItemListHeaderBinding;
import com.hoteveryday.app.databinding.ItemStoryRowBinding;
import com.hoteveryday.app.databinding.ItemTopStoryBinding;
import com.hoteveryday.app.model.HotItem;
import com.hoteveryday.app.model.HotUiState;
import com.hoteveryday.app.model.Platform;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class FeedAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    public static final int TYPE_FEED_HEADER = 0;
    public static final int TYPE_TOP_STORY = 1;
    public static final int TYPE_LIST_HEADER = 2;
    public static final int TYPE_STORY_ROW = 3;

    public interface Listener {
        void onRefresh();

        void onStorySelected(HotItem item);
    }

    private static final class FeedRow {
        private final int type;
        private final String key;
        private final String signature;
        private final Platform platform;
        private final HotItem item;
        private final boolean loading;
        private final boolean stale;
        private final String updateTime;
        private final int topIndex;

        private FeedRow(
                int type,
                String key,
                String signature,
                Platform platform,
                HotItem item,
                boolean loading,
                boolean stale,
                String updateTime,
                int topIndex
        ) {
            this.type = type;
            this.key = key;
            this.signature = signature;
            this.platform = platform;
            this.item = item;
            this.loading = loading;
            this.stale = stale;
            this.updateTime = updateTime;
            this.topIndex = topIndex;
        }
    }

    private static final DiffUtil.ItemCallback<FeedRow> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<FeedRow>() {
                @Override
                public boolean areItemsTheSame(@NonNull FeedRow oldItem, @NonNull FeedRow newItem) {
                    return oldItem.key.equals(newItem.key);
                }

                @Override
                public boolean areContentsTheSame(@NonNull FeedRow oldItem, @NonNull FeedRow newItem) {
                    return oldItem.signature.equals(newItem.signature);
                }
            };

    private final Listener listener;
    private final boolean tablet;
    private final AsyncListDiffer<FeedRow> differ = new AsyncListDiffer<>(this, DIFF_CALLBACK);

    public FeedAdapter(boolean tablet, Listener listener) {
        this.tablet = tablet;
        this.listener = listener;
        setHasStableIds(true);
    }

    public void submitState(HotUiState state) {
        List<FeedRow> rows = new ArrayList<>();
        Platform platform = state.getPlatform();
        rows.add(new FeedRow(
                TYPE_FEED_HEADER,
                "feed-header",
                platform.getApiId() + state.isLoading() + state.isStale() + state.getUpdateTime(),
                platform,
                null,
                state.isLoading(),
                state.isStale(),
                state.getUpdateTime(),
                -1
        ));

        List<HotItem> items = state.getItems();
        int topCount = Math.min(3, items.size());
        for (int index = 0; index < topCount; index++) {
            HotItem item = items.get(index);
            rows.add(storyRow(TYPE_TOP_STORY, platform, item, index));
        }
        if (items.size() > 3) {
            rows.add(new FeedRow(
                    TYPE_LIST_HEADER,
                    "list-header",
                    "list-header-" + platform.getApiId(),
                    platform,
                    null,
                    false,
                    false,
                    "",
                    -1
            ));
            for (int index = 3; index < items.size(); index++) {
                rows.add(storyRow(TYPE_STORY_ROW, platform, items.get(index), -1));
            }
        }
        differ.submitList(rows);
    }

    private FeedRow storyRow(int type, Platform platform, HotItem item, int topIndex) {
        String key = type + "-" + item.getIndex();
        String signature = platform.getApiId()
                + item.getIndex()
                + item.getTitle()
                + item.getUrl()
                + item.getHotValue();
        return new FeedRow(type, key, signature, platform, item, false, false, "", topIndex);
    }

    public int getSpanSize(int position) {
        if (!tablet) return 1;
        return getItemViewType(position) == TYPE_TOP_STORY ? 4 : 12;
    }

    @Override
    public long getItemId(int position) {
        return differ.getCurrentList().get(position).key.hashCode();
    }

    @Override
    public int getItemViewType(int position) {
        return differ.getCurrentList().get(position).type;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case TYPE_FEED_HEADER:
                return new FeedHeaderHolder(ItemFeedHeaderBinding.inflate(inflater, parent, false));
            case TYPE_TOP_STORY:
                ItemTopStoryBinding topBinding = ItemTopStoryBinding.inflate(inflater, parent, false);
                ViewGroup.MarginLayoutParams topParams =
                        (ViewGroup.MarginLayoutParams) topBinding.getRoot().getLayoutParams();
                int gap = parent.getResources().getDimensionPixelSize(R.dimen.story_gap);
                topParams.leftMargin = tablet ? gap : 0;
                topParams.rightMargin = tablet ? gap : 0;
                topParams.bottomMargin = gap * 2;
                topBinding.getRoot().setLayoutParams(topParams);
                return new TopStoryHolder(topBinding);
            case TYPE_LIST_HEADER:
                return new ListHeaderHolder(ItemListHeaderBinding.inflate(inflater, parent, false));
            case TYPE_STORY_ROW:
            default:
                return new StoryRowHolder(ItemStoryRowBinding.inflate(inflater, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        FeedRow row = differ.getCurrentList().get(position);
        if (holder instanceof FeedHeaderHolder) {
            ((FeedHeaderHolder) holder).bind(row);
        } else if (holder instanceof TopStoryHolder) {
            ((TopStoryHolder) holder).bind(row);
        } else if (holder instanceof StoryRowHolder) {
            ((StoryRowHolder) holder).bind(row);
        }
    }

    @Override
    public int getItemCount() {
        return differ.getCurrentList().size();
    }

    private static GradientDrawable circle(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(color);
        return drawable;
    }

    private final class FeedHeaderHolder extends RecyclerView.ViewHolder {
        private final ItemFeedHeaderBinding binding;

        private FeedHeaderHolder(ItemFeedHeaderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        private void bind(FeedRow row) {
            Context context = binding.getRoot().getContext();
            binding.feedKicker.setTextColor(row.platform.getAccentColor());
            binding.feedTitle.setText(row.platform.getDisplayName());
            int statusColor;
            int statusText;
            if (row.stale) {
                statusColor = ContextCompat.getColor(context, R.color.warning);
                statusText = R.string.cached_available;
            } else if (row.loading) {
                statusColor = row.platform.getAccentColor();
                statusText = R.string.syncing;
            } else {
                statusColor = ContextCompat.getColor(context, R.color.success);
                statusText = R.string.synced;
            }
            binding.statusDot.setBackground(circle(statusColor));
            binding.statusText.setText(statusText);
            binding.updatedAt.setText(HotTextFormatter.formatUpdateTime(context, row.updateTime));
            binding.refreshButton.setEnabled(!row.loading);
            binding.refreshButton.setAlpha(row.loading ? 0.5f : 1f);
            binding.refreshButton.setText(row.loading ? R.string.refreshing : R.string.refresh);
            binding.refreshButton.setOnClickListener(view -> listener.onRefresh());
        }
    }

    private final class TopStoryHolder extends RecyclerView.ViewHolder {
        private final ItemTopStoryBinding binding;

        private TopStoryHolder(ItemTopStoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        private void bind(FeedRow row) {
            Context context = binding.getRoot().getContext();
            HotItem item = Objects.requireNonNull(row.item);
            boolean first = row.topIndex == 0;
            int ink = ContextCompat.getColor(context, R.color.ink);
            int paper = ContextCompat.getColor(context, R.color.paper);
            int card = ContextCompat.getColor(context, R.color.card);
            int muted = ContextCompat.getColor(context, R.color.muted);

            binding.storyCard.setCardBackgroundColor(first ? ink : card);
            binding.storyCard.setStrokeColor(first ? row.platform.getAccentColor()
                    : ContextCompat.getColor(context, R.color.line));
            binding.storyRank.setTextColor(row.platform.getAccentColor());
            binding.storyRank.setText(HotTextFormatter.formatRank(row.topIndex + 1));
            binding.storyTitle.setText(item.getTitle());
            binding.storyTitle.setTextColor(first ? paper : ink);
            binding.storyHeat.setText(HotTextFormatter.formatHeat(context, item.getHotValue()));
            binding.storyHeat.setTextColor(first ? 0x99F3F0E8 : muted);
            binding.topStoryLabel.setTextColor(first ? 0x99F3F0E8 : muted);
            binding.storyArrow.setTextColor(first ? paper : ink);
            binding.getRoot().setContentDescription(
                    context.getString(R.string.open_story, item.getTitle())
            );
            binding.getRoot().setOnClickListener(view -> listener.onStorySelected(item));
        }
    }

    private static final class ListHeaderHolder extends RecyclerView.ViewHolder {
        private ListHeaderHolder(ItemListHeaderBinding binding) {
            super(binding.getRoot());
        }
    }

    private final class StoryRowHolder extends RecyclerView.ViewHolder {
        private final ItemStoryRowBinding binding;

        private StoryRowHolder(ItemStoryRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        private void bind(FeedRow row) {
            Context context = binding.getRoot().getContext();
            HotItem item = Objects.requireNonNull(row.item);
            binding.rowRank.setTextColor(row.platform.getAccentColor());
            binding.rowRank.setText(HotTextFormatter.formatRank(item.getIndex()));
            binding.rowTitle.setText(item.getTitle());
            binding.rowHeat.setText(HotTextFormatter.formatHeat(context, item.getHotValue()));
            binding.getRoot().setContentDescription(
                    context.getString(R.string.open_story, item.getTitle())
            );
            binding.getRoot().setOnClickListener(view -> listener.onStorySelected(item));
        }
    }
}
