package com.liskovsoft.smartyoutubetv2.tv.ui.widgets.progress;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.drawable.AnimatedVectorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.widget.ProgressBar;

import androidx.core.content.ContextCompat;

import com.liskovsoft.smartyoutubetv2.common.prefs.MainUIData;
import com.liskovsoft.smartyoutubetv2.common.prefs.MainUIData.LoadingAnimation;
import com.liskovsoft.smartyoutubetv2.common.prefs.MainUIData.LoadingAnimationColor;
import com.liskovsoft.smartyoutubetv2.tv.R;

public final class LoadingProgressBar extends ProgressBar {
    private final MainUIData mData;
    private LoadingAnimation mStyle;
    private LoadingAnimationColor mColor;

    public LoadingProgressBar(Context context) {
        this(context, true);
    }

    public LoadingProgressBar(Context context, boolean followPreference) {
        super(context, null, android.R.attr.progressBarStyleLarge);
        setIndeterminate(true);
        mData = followPreference ? MainUIData.instance(context) : null;
        if (mData != null) {
            applyPreferences();
        }
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        // Leanback keeps the player indicator and shows it again on buffering.
        if (visibility == VISIBLE && mData != null) {
            applyPreferences();
        }
    }

    private void applyPreferences() {
        setLoadingAnimation(mData.getLoadingAnimation(), mData.getLoadingAnimationColor());
    }

    public void setLoadingAnimation(LoadingAnimation style, LoadingAnimationColor color) {
        if (style == mStyle && color == mColor) {
            return;
        }

        Drawable next;
        if (style == LoadingAnimation.DEFAULT) {
            next = ContextCompat.getDrawable(getContext(), R.drawable.progress_large_holo);
            if (next != null && color != LoadingAnimationColor.DEFAULT) {
                next = next.mutate();
                next.setColorFilter(color.color, PorterDuff.Mode.SRC_IN);
            }
        } else {
            int paintColor = color == LoadingAnimationColor.DEFAULT
                    ? LoadingAnimationColor.GREY.color : color.color;
            next = createAnimationDrawable(style, paintColor);
        }

        // A reused bar may already be laid out and never get another size change.
        Drawable previous = getIndeterminateDrawable();
        if (next != null && previous != null) {
            next.setBounds(previous.getBounds());
        }
        mStyle = style;
        mColor = color;
        replaceIndeterminateDrawable(previous, next);
    }

    private Drawable createAnimationDrawable(LoadingAnimation style, int color) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            int resource;
            switch (style) {
                case MODERN:
                    resource = R.drawable.loading_animation_modern_native;
                    break;
                case ORBIT:
                    resource = R.drawable.loading_animation_orbit_native;
                    break;
                case PULSE:
                    resource = R.drawable.loading_animation_pulse_native;
                    break;
                case WAVE:
                    resource = R.drawable.loading_animation_wave_native;
                    break;
                case PENDULUM:
                    resource = R.drawable.loading_animation_pendulum_native;
                    break;
                case RADAR:
                    resource = R.drawable.loading_animation_radar_native;
                    break;
                default:
                    throw new IllegalArgumentException("Unexpected loading animation: " + style);
            }
            Drawable animation = ContextCompat.getDrawable(getContext(), resource);
            if (animation != null) {
                animation = animation.mutate();
                animation.setColorFilter(color, PorterDuff.Mode.SRC_IN);
                return animation;
            }
        }
        return new LoadingAnimationDrawable(style, color,
                Math.round(64 * getResources().getDisplayMetrics().density));
    }

    private void replaceIndeterminateDrawable(Drawable previous, Drawable next) {
        // ProgressBar chooses how to animate when becoming visible.
        // Re-run that step when changing between level-based and self-animating drawables.
        boolean restart = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1 && isShown()
                && (previous instanceof AnimatedVectorDrawable || next instanceof AnimatedVectorDrawable);
        if (restart) {
            setVisibility(INVISIBLE);
        }
        setIndeterminateDrawable(next);
        if (restart) {
            setVisibility(VISIBLE);
        }
    }
}
