/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.ui;

import android.content.res.ColorStateList;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSmoothScroller;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.color.MaterialColors;
import com.oplus.pluskey.R;
import com.oplus.pluskey.actions.Actions;
import com.oplus.pluskey.actions.Feedback;

import java.util.List;
import java.util.function.IntConsumer;

/**
 * The row of action icons under the ring. Whichever icon sits in the middle
 * is the focused action; it ticks like a dial while scrolling and reports the
 * action once the row settles.
 */
final class ActionCarousel extends RecyclerView.Adapter<ActionCarousel.Holder> {
    private final RecyclerView mList;
    private final LinearLayoutManager mLayout;
    private final LinearSnapHelper mSnap = new LinearSnapHelper();
    private final IntConsumer mOnSettled;
    private List<Actions.Item> mItems;
    private int mCentered = -1;
    /** True from a drag until the row settles, so only the user's own scrolling ticks. */
    private boolean mUserScroll;

    ActionCarousel(RecyclerView list, List<Actions.Item> items, IntConsumer onSettled) {
        mList = list;
        mItems = items;
        mOnSettled = onSettled;
        mLayout = new LinearLayoutManager(list.getContext(), RecyclerView.HORIZONTAL, false);
        list.setLayoutManager(mLayout);
        list.setAdapter(this);
        list.setItemAnimator(null);
        mSnap.attachToRecyclerView(list);

        // Pad both ends so the first and last icons can reach the middle.
        list.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int item = v.getResources().getDimensionPixelSize(R.dimen.carousel_item);
            int pad = (r - l - item) / 2;
            if (v.getPaddingLeft() != pad) v.setPadding(pad, 0, pad, 0);
        });
        list.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                int pos = snapPosition();
                if (pos != RecyclerView.NO_POSITION && pos != mCentered) {
                    setCentered(pos);
                    // Not for the scrolls the page makes itself (opening,
                    // switching Press / Press and hold, swiping the ring).
                    if (mUserScroll) Feedback.touchTick(rv.getContext());
                }
            }

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView rv, int state) {
                if (state == RecyclerView.SCROLL_STATE_DRAGGING) mUserScroll = true;
                if (state != RecyclerView.SCROLL_STATE_IDLE) return;
                mUserScroll = false;
                int pos = snapPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    mOnSettled.accept(mItems.get(pos).id);
                }
            }
        });
    }

    /** Replaces the actions shown, as when an app they need comes or goes. */
    void setItems(List<Actions.Item> items) {
        mItems = items;
        notifyDataSetChanged();
    }

    /** Position of the action in the row, or -1 if it isn't shown. */
    int indexOf(int actionId) {
        for (int i = 0; i < mItems.size(); i++) {
            if (mItems.get(i).id == actionId) return i;
        }
        return -1;
    }

    /** The action at this position. */
    int idAt(int position) {
        return mItems.get(position).id;
    }

    int size() {
        return mItems.size();
    }

    /** Puts the action in the middle, animated or at once. */
    void centerOn(int actionId, boolean animate) {
        int pos = indexOf(actionId);
        if (pos < 0) return;
        setCentered(pos);
        if (!animate) {
            mList.post(() -> mLayout.scrollToPositionWithOffset(pos, 0));
            return;
        }
        LinearSmoothScroller scroller = new LinearSmoothScroller(mList.getContext()) {
            @Override
            public int calculateDtToFit(int viewStart, int viewEnd, int boxStart, int boxEnd,
                    int snapPreference) {
                return (boxStart + boxEnd) / 2 - (viewStart + viewEnd) / 2;
            }

            @Override
            protected float calculateSpeedPerPixel(DisplayMetrics dm) {
                return 60f / dm.densityDpi;
            }
        };
        scroller.setTargetPosition(pos);
        mLayout.startSmoothScroll(scroller);
    }

    private int snapPosition() {
        View v = mSnap.findSnapView(mLayout);
        return v == null ? RecyclerView.NO_POSITION : mLayout.getPosition(v);
    }

    /**
     * Restyles the icons already on screen rather than rebinding them: this is
     * called from onScrolled, which can run in the middle of a layout pass,
     * where RecyclerView forbids adapter notifications.
     */
    private void setCentered(int pos) {
        mCentered = pos;
        for (int i = 0; i < mList.getChildCount(); i++) {
            View child = mList.getChildAt(i);
            Holder h = (Holder) mList.getChildViewHolder(child);
            style(h, h.getBindingAdapterPosition() == pos);
        }
    }

    private static void style(Holder h, boolean centered) {
        h.icon.setImageTintList(ColorStateList.valueOf(MaterialColors.getColor(h.icon,
                centered ? R.attr.colorOnSurface : R.attr.colorOnSurfaceVariant)));
        h.icon.setAlpha(centered ? 1f : 0.55f);
        h.icon.setScaleX(centered ? 1.15f : 1f);
        h.icon.setScaleY(centered ? 1.15f : 1f);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_carousel, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Actions.Item item = mItems.get(position);
        h.icon.setImageResource(item.icon);
        style(h, position == mCentered);
        h.itemView.setContentDescription(h.itemView.getContext().getString(item.label));
        h.itemView.setOnClickListener(v -> {
            // centerOn() marks it centred at once, so the scroll won't tick: tick here.
            if (indexOf(item.id) != mCentered) Feedback.touchTick(v.getContext());
            centerOn(item.id, true);
        });
    }

    @Override
    public int getItemCount() {
        return mItems.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ImageView icon;

        Holder(View v) {
            super(v);
            icon = v.findViewById(R.id.carousel_icon);
        }
    }
}
