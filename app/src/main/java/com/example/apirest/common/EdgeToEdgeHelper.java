package com.example.apirest.common;

import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.appbar.MaterialToolbar;

/**
 * Shared UI helpers for edge-to-edge system bar insets and toolbar back navigation.
 */
public final class EdgeToEdgeHelper {

    private EdgeToEdgeHelper() {
    }

    /**
     * Enables edge-to-edge display with dark-theme system bar icon contrast and system bar padding.
     */
    public static void setup(AppCompatActivity activity, int rootViewId) {
        WindowCompat.enableEdgeToEdge(activity.getWindow());
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(activity.getWindow(), activity.getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(false);

        View root = activity.findViewById(rootViewId);
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }
    }

    /**
     * Configures a toolbar's navigation click to close the current activity.
     */
    public static void setupBackToolbar(AppCompatActivity activity, int toolbarId) {
        MaterialToolbar toolbar = activity.findViewById(toolbarId);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> activity.finish());
        }
    }
}
