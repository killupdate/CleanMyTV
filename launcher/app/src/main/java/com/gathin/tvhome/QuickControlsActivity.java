package com.gathin.tvhome;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Free D-pad accessible editor for quick-control order and visibility.
 * Rebuilds the rows without resetting focus to the first option.
 */
public final class QuickControlsActivity extends Activity {
    private SharedPreferences prefs;
    private LinearLayout rows;

    @Override protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(LauncherLocale.wrap(base));
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_quick_settings);
        prefs = getSharedPreferences(QuickControlOrder.PREFS, MODE_PRIVATE);
        rows = findViewById(R.id.rows);
        findViewById(R.id.scrim).setOnClickListener(v -> finish());
        showRows(null);
    }

    private int titleId(String id) {
        switch (id) {
            case QuickControlOrder.SYSTEM: return R.string.tv_settings;
            case QuickControlOrder.PICTURE: return R.string.quick_picture;
            case QuickControlOrder.NETWORK: return R.string.quick_network;
            case QuickControlOrder.APPS: return R.string.quick_apps;
            default: return R.string.launcher_settings;
        }
    }

    private int iconId(String id) {
        switch (id) {
            case QuickControlOrder.SYSTEM: return R.drawable.ic_settings;
            case QuickControlOrder.PICTURE: return R.drawable.ic_picture;
            case QuickControlOrder.NETWORK: return R.drawable.ic_wifi;
            case QuickControlOrder.APPS: return R.drawable.ic_apps;
            default: return R.drawable.ic_home_settings;
        }
    }

    private void showRows(String previousFocus) {
        rows.removeAllViews();
        View restored = null;
        for (String id : QuickControlOrder.ordered(prefs)) {
            View row = getLayoutInflater().inflate(R.layout.item_input, rows, false);
            ((ImageView) row.findViewById(R.id.icon)).setImageResource(iconId(id));
            ((TextView) row.findViewById(R.id.title)).setText(titleId(id));
            ((TextView) row.findViewById(R.id.status)).setText(
                    QuickControlOrder.visible(prefs, id)
                    ? R.string.quick_controls_visible : R.string.quick_controls_hidden);
            row.findViewById(R.id.dot).setVisibility(View.GONE);
            row.setOnClickListener(v -> edit(id));
            rows.addView(row);
            if (id.equals(previousFocus)) restored = row;
        }
        if (restored != null) restored.requestFocus();
        else if (rows.getChildCount() != 0) rows.getChildAt(0).requestFocus();
    }

    private void edit(String id) {
        boolean shown = QuickControlOrder.visible(prefs, id);
        String[] actions = {
                getString(R.string.quick_controls_up),
                getString(R.string.quick_controls_down),
                getString(shown ? R.string.quick_controls_hide : R.string.quick_controls_show)
        };
        new AlertDialog.Builder(this)
                .setTitle(titleId(id))
                .setItems(actions, (dialog, selected) -> {
                    if (selected == 0) QuickControlOrder.move(prefs, id, -1);
                    if (selected == 1) QuickControlOrder.move(prefs, id, +1);
                    if (selected == 2) QuickControlOrder.setVisible(prefs, id, !shown);
                    showRows(id); // The edited control retains D-pad focus after every change.
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
