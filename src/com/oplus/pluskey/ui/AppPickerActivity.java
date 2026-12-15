/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.ui;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;
import com.oplus.pluskey.R;

import java.text.Collator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Lists launchable apps, or camera apps, and returns the chosen package in
 * {@link #EXTRA_PKG}. In camera mode the first entry is the default camera,
 * returned as a null package.
 */
public class AppPickerActivity extends AppCompatActivity {
    public static final String EXTRA_CAMERA = "camera";
    public static final String EXTRA_PKG = "pkg";

    private boolean mCamera;
    private String mCurrent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_app_picker);

        mCamera = getIntent().getBooleanExtra(EXTRA_CAMERA, false);
        mCurrent = getIntent().getStringExtra(EXTRA_PKG);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(mCamera ? R.string.camera_app : R.string.choose_app);
        toolbar.setNavigationOnClickListener(v -> finish());

        RecyclerView list = findViewById(R.id.app_list);
        View root = findViewById(R.id.root);
        int margin = getResources().getDimensionPixelSize(R.dimen.page_margin);
        int maxWidth = Math.round(640 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            // Same padding both sides, so a one-sided cutout doesn't push the
            // list off centre; the list scrolls under the navigation bar.
            int side = Math.max(bars.left, bars.right);
            v.setPadding(side, bars.top, side, 0);
            list.setPadding(list.getPaddingLeft(), 0, list.getPaddingRight(),
                    bars.bottom + margin);
            return WindowInsetsCompat.CONSUMED;
        });
        // On wide screens keep the cards a readable width, centred.
        list.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int pad = Math.max(margin, (r - l - maxWidth) / 2);
            if (v.getPaddingLeft() != pad) {
                v.setPadding(pad, v.getPaddingTop(), pad, v.getPaddingBottom());
            }
        });
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(new Adapter(loadApps()));
    }

    private List<Entry> loadApps() {
        PackageManager pm = getPackageManager();
        List<ResolveInfo> found = new ArrayList<>();
        if (mCamera) {
            for (String action : new String[] {
                    MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA,
                    MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA_SECURE,
                    MediaStore.INTENT_ACTION_VIDEO_CAMERA }) {
                found.addAll(pm.queryIntentActivities(new Intent(action), 0));
            }
        } else {
            found.addAll(pm.queryIntentActivities(
                    new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0));
        }

        List<Entry> apps = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (ResolveInfo ri : found) {
            String pkg = ri.activityInfo.packageName;
            if (getPackageName().equals(pkg) || !seen.add(pkg)) continue;
            apps.add(new Entry(pkg, ri.activityInfo.applicationInfo.loadLabel(pm).toString(),
                    ri.activityInfo.applicationInfo.loadIcon(pm)));
        }
        Collator collator = Collator.getInstance();
        apps.sort((a, b) -> collator.compare(a.label, b.label));
        if (mCamera) {
            apps.add(0, new Entry(null, getString(R.string.default_camera),
                    getDrawable(R.drawable.ic_camera)));
        }
        return apps;
    }

    private void choose(Entry e) {
        setResult(RESULT_OK, new Intent().putExtra(EXTRA_PKG, e.pkg));
        finish();
    }

    private static final class Entry {
        final String pkg;
        final String label;
        final Drawable icon;

        Entry(String pkg, String label, Drawable icon) {
            this.pkg = pkg;
            this.label = label;
            this.icon = icon;
        }
    }

    private final class Adapter extends RecyclerView.Adapter<Adapter.Holder> {
        private final List<Entry> mItems;

        Adapter(List<Entry> items) {
            mItems = items;
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new Holder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_app_picker, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            Entry e = mItems.get(position);
            h.icon.setImageDrawable(e.icon);
            h.icon.setImageTintList(e.pkg == null ? h.label.getTextColors() : null);
            h.label.setText(e.label);
            h.radio.setChecked(Objects.equals(e.pkg, mCurrent));
            CardGroups.apply((MaterialCardView) h.itemView, position == 0,
                    position == mItems.size() - 1);
            h.itemView.setOnClickListener(v -> choose(e));
        }

        @Override
        public int getItemCount() {
            return mItems.size();
        }

        final class Holder extends RecyclerView.ViewHolder {
            final ImageView icon;
            final TextView label;
            final RadioButton radio;

            Holder(View v) {
                super(v);
                icon = v.findViewById(android.R.id.icon);
                label = v.findViewById(android.R.id.text1);
                radio = v.findViewById(android.R.id.checkbox);
            }
        }
    }
}
