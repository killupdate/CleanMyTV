package com.gathin.tvhome;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * The panel the remote's Settings button opens when {@code settings_key_panel} is on (HomeKeyService):
 * a few glass rows under the Settings pill, over Home or whatever app is playing. Translucent and in a
 * task of its own, so the app behind keeps running and Back returns to it. Pressing Settings again
 * closes the panel.
 */
public final class QuickSettingsActivity extends Activity {
    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(LauncherLocale.wrap(base));   // locale
    }


    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_quick_settings);
        if (getResources().getBoolean(R.bool.rtl_menu_bar)) {
            View panel = findViewById(R.id.panel);
            android.widget.FrameLayout.LayoutParams position =
                    (android.widget.FrameLayout.LayoutParams) panel.getLayoutParams();
            position.gravity = android.view.Gravity.TOP | android.view.Gravity.LEFT;
            int inset = position.getMarginEnd();
            position.setMarginEnd(0);
            position.setMargins(inset, position.topMargin, 0, position.bottomMargin);
            panel.setLayoutParams(position);
        }
        findViewById(R.id.scrim).setOnClickListener(v -> finish());
        LinearLayout rows = findViewById(R.id.rows);
        android.content.SharedPreferences prefs = getSharedPreferences(QuickControlOrder.PREFS, MODE_PRIVATE);
        String oldFocus = prefs.getString("last_focus", "");
        View toFocus = null;
        for (String id : QuickControlOrder.ordered(prefs)) {
            if (!QuickControlOrder.visible(prefs, id)) continue;
            switch (id) {
                case QuickControlOrder.SYSTEM:
                    addRow(rows, R.drawable.ic_settings, R.string.tv_settings, 0,
                            SystemSettings.intent(this, Settings.ACTION_SETTINGS));
                    break;
                case QuickControlOrder.PICTURE:
                    addRow(rows, R.drawable.ic_picture, R.string.quick_picture, 0,
                            SystemSettings.displayIntent(this));
                    break;
                case QuickControlOrder.NETWORK:
                    addRow(rows, R.drawable.ic_wifi, R.string.quick_network, 0,
                            new Intent(this, NetworkSettingsActivity.class));
                    break;
                case QuickControlOrder.APPS:
                    addRow(rows, R.drawable.ic_apps, R.string.quick_apps, R.string.quick_apps_hint,
                            SystemSettings.intent(this, Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS));
                    break;
                case QuickControlOrder.LAUNCHER:
                    addRow(rows, R.drawable.ic_home_settings, R.string.launcher_settings, 0,
                            new Intent(this, MainActivity.class).setAction(MainActivity.ACTION_LAUNCHER_SETTINGS));
                    break;
                default: continue;
            }
            View item = rows.getChildAt(rows.getChildCount() - 1);
            item.setTag(id);
            item.setOnFocusChangeListener((view, focused) -> {
                if (focused) prefs.edit().putString("last_focus", id).apply();
            });
            if (id.equals(oldFocus)) toFocus = item;
        }
        // The editor is always available, even if the user hides all five actions.
        addRow(rows, R.drawable.ic_settings, R.string.quick_controls_manage, 0,
                new Intent(this, QuickControlsActivity.class));
        View edit = rows.getChildAt(rows.getChildCount() - 1);
        edit.setOnFocusChangeListener((view, focused) -> {
            if (focused) prefs.edit().putString("last_focus", "edit").apply();
        });
        if ("edit".equals(oldFocus)) toFocus = edit;
        if (toFocus == null && rows.getChildCount() > 0) toFocus = rows.getChildAt(0);
        if (toFocus != null) toFocus.requestFocus();
    }

    /** Settings pressed again while the panel is up. */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        finish();
    }

    /** Anything else taking the screen (Home, an app, a screensaver) closes the panel. */
    @Override
    @SuppressWarnings("deprecation")
    protected void onPause() {
        super.onPause();
        finish();
        overridePendingTransition(0, 0);
    }

    private void addRow(LinearLayout rows, int icon, int title, int status, Intent target) {
        View row = getLayoutInflater().inflate(R.layout.item_input, rows, false);
        ((ImageView) row.findViewById(R.id.icon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.title)).setText(title);
        row.findViewById(R.id.dot).setVisibility(View.GONE);
        TextView hint = row.findViewById(R.id.status);
        if (status != 0) hint.setText(status);
        else hint.setVisibility(View.GONE);
        row.setOnClickListener(v -> {
            try {
                startActivity(target.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (ActivityNotFoundException | SecurityException e) {
                Toast.makeText(this, R.string.not_available, Toast.LENGTH_SHORT).show();
            }
            finish();
        });
        rows.addView(row);
    }
}
