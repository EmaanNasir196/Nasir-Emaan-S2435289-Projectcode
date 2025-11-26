package com.example.emaan.utils;

import android.graphics.Outline;
import android.view.View;
import android.view.ViewOutlineProvider;

/**
 * Helper class to clip views to circular shape
 * Ensures flags stay within circular boundaries
 */
public class CircleClipHelper {
    
    /**
     * Apply circular clipping to a view
     * @param view The view to clip to circle shape
     */
    public static void applyCircleClip(View view) {
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
        view.setClipToOutline(true);
    }
}

