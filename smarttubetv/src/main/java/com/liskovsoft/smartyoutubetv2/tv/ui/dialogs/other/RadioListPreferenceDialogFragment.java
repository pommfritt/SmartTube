package com.liskovsoft.smartyoutubetv2.tv.ui.dialogs.other;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.leanback.widget.VerticalGridView;
import androidx.preference.ListPreference;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.Adapter;
import com.liskovsoft.smartyoutubetv2.common.prefs.MainUIData;
import com.liskovsoft.smartyoutubetv2.common.prefs.MainUIData.LoadingAnimation;
import com.liskovsoft.smartyoutubetv2.common.prefs.MainUIData.LoadingAnimationColor;
import com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.preference.LeanbackListPreferenceDialogFragment;
import com.liskovsoft.smartyoutubetv2.tv.ui.widgets.progress.LoadingProgressBar;
import com.liskovsoft.smartyoutubetv2.tv.util.ViewUtil;

public class RadioListPreferenceDialogFragment extends LeanbackListPreferenceDialogFragment {
    public static final String LOADING_ANIMATION_KEY = "loading_animation_options";
    public static final String LOADING_ANIMATION_COLOR_KEY = "loading_animation_color_options";
    private boolean mIsTransparent;

    @Override
    public Adapter<ViewHolder> onCreateAdapter() {
        Bundle args = getArguments();
        String key = args != null ? args.getString(ARG_KEY) : null;
        boolean previewColors = LOADING_ANIMATION_COLOR_KEY.equals(key);
        if (previewColors || LOADING_ANIMATION_KEY.equals(key)) {
            return new LoadingAnimationAdapter(mEntries, mEntryValues, mInitialSelection, previewColors);
        }
        return new AdapterRadio(mEntries, mEntryValues, mInitialSelection);
    }

    public static RadioListPreferenceDialogFragment newInstanceSingle(String key) {
        final Bundle args = new Bundle(1);
        args.putString(ARG_KEY, key);

        final RadioListPreferenceDialogFragment
                fragment = new RadioListPreferenceDialogFragment();
        fragment.setArguments(args);

        return fragment;
    }

    /**
     * MOD: Set focus on selected radio item
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = super.onCreateView(inflater, container, savedInstanceState);

        if (view != null) {
            if (mIsTransparent) {
                ViewUtil.enableTransparentDialog(getActivity(), view);
            }

            VerticalGridView verticalGridView = view.findViewById(android.R.id.list);
            if (verticalGridView != null) {
                verticalGridView.scrollToPosition(findSelectedPosition());
            }
        }

        return view;
    }

    public void enableTransparent(boolean enable) {
        mIsTransparent = enable;
    }

    private int findSelectedPosition() {
        if (mEntryValues == null) {
            return 0;
        }

        for (int i = 0; i < mEntryValues.length; i++) {
            if (mEntryValues[i].equals(mInitialSelection)) {
                return i;
            }
        }

        return 0;
    }

    private class LoadingAnimationAdapter extends AdapterRadio {
        // The settings presenter builds this list by iterating the same enum.
        private final LoadingAnimation[] mStyles = LoadingAnimation.values();
        private final LoadingAnimationColor[] mColors = LoadingAnimationColor.values();
        private final boolean mPreviewColors;

        LoadingAnimationAdapter(CharSequence[] entries, CharSequence[] entryValues, CharSequence selection, boolean previewColors) {
            super(entries, entryValues, selection);
            mPreviewColors = previewColors;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View row = LayoutInflater.from(parent.getContext()).inflate(
                    androidx.leanback.preference.R.layout.leanback_list_preference_item_single, parent, false);
            return new LoadingAnimationViewHolder(row, this);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            super.onBindViewHolder(holder, position);
            MainUIData data = MainUIData.instance(holder.itemView.getContext());
            LoadingAnimation style = mPreviewColors ? data.getLoadingAnimation() : mStyles[position];
            LoadingAnimationColor color = mPreviewColors ? mColors[position] : data.getLoadingAnimationColor();
            ((LoadingAnimationViewHolder) holder).bindPreview(style, color);
        }
    }

    private static class LoadingAnimationViewHolder extends ViewHolder {
        private final LoadingProgressBar mPreview;

        LoadingAnimationViewHolder(View row, OnItemClickListener listener) {
            super(row, listener);
            LinearLayout container = (LinearLayout) getContainer();
            mPreview = new LoadingProgressBar(container.getContext(), false);
            mPreview.setFocusable(false);
            mPreview.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            mPreview.setVisibility(View.INVISIBLE);

            float density = container.getResources().getDisplayMetrics().density;
            int size = Math.round(32 * density);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.gravity = Gravity.CENTER_VERTICAL;
            params.setMarginStart(Math.round(12 * density));
            container.addView(mPreview, params);
            container.setOnFocusChangeListener((view, hasFocus) -> updatePreviewVisibility(hasFocus));
        }

        void bindPreview(LoadingAnimation style, LoadingAnimationColor color) {
            mPreview.setLoadingAnimation(style, color);
            updatePreviewVisibility(getContainer().hasFocus());
        }

        private void updatePreviewVisibility(boolean hasFocus) {
            mPreview.setVisibility(hasFocus ? View.VISIBLE : View.INVISIBLE);
        }
    }

    /**
     * MOD: Don't exit from dialog after selection has been set
     */
    public class AdapterRadio extends AdapterSingle {
        public AdapterRadio(CharSequence[] entries, CharSequence[] entryValues, CharSequence selectedValue) {
            super(entries, entryValues, selectedValue);
        }

        @Override
        public void onItemClick(ViewHolder viewHolder) {
            final int index = viewHolder.getAdapterPosition();
            if (index == RecyclerView.NO_POSITION) {
                return;
            }
            final CharSequence entry = mEntryValues[index];
            final ListPreference preference = (ListPreference) getPreference();
            if (index >= 0 && preference != null) {
                String value = mEntryValues[index].toString();
                if (preference.callChangeListener(value)) {
                    preference.setValue(value);
                    mSelectedValue = entry;
                }
            }

            notifyDataSetChanged();
        }
    }
}
