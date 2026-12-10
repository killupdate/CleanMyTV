package com.gathin.tvhome;

import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

/** Local-only order/visibility of launcher quick actions; no remote account or entitlements. */
final class QuickControlOrder {
    static final String PREFS = "quick_controls_free";
    static final String SYSTEM = "system";
    static final String PICTURE = "picture";
    static final String NETWORK = "network";
    static final String APPS = "apps";
    static final String LAUNCHER = "launcher";
    private static final List<String> DEFAULT = Arrays.asList(SYSTEM, PICTURE, NETWORK, APPS, LAUNCHER);

    private QuickControlOrder() {}

    static List<String> ordered(SharedPreferences prefs) {
        return orderedFrom(prefs.getString("order", ""));
    }

    /** Pure function for fast JVM tests without a device. */
    static List<String> orderedFrom(String saved) {
        LinkedHashSet<String> ids = new LinkedHashSet<>();
        if (saved == null) saved = "";
        for (String id : saved.split(",")) {
            if (DEFAULT.contains(id)) ids.add(id);
        }
        ids.addAll(DEFAULT); // An upgrade never silently drops newly added controls.
        return new ArrayList<>(ids);
    }

    static boolean visible(SharedPreferences prefs, String id) {
        return DEFAULT.contains(id) && prefs.getBoolean("show_" + id, true);
    }

    static void setVisible(SharedPreferences prefs, String id, boolean show) {
        if (DEFAULT.contains(id)) prefs.edit().putBoolean("show_" + id, show).apply();
    }

    static void move(SharedPreferences prefs, String id, int direction) {
        String old = prefs.getString("order", "");
        String next = moved(old, id, direction);
        if (!old.equals(next)) prefs.edit().putString("order", next).apply();
    }

    /** Pure function: preserves known actions exactly once, swaps only adjacent entries. */
    static String moved(String saved, String id, int direction) {
        List<String> order = orderedFrom(saved);
        int from = order.indexOf(id);
        int to = from + (direction < 0 ? -1 : 1);
        if (direction == 0 || from < 0 || to < 0 || to >= order.size()) return join(order);
        order.set(from, order.get(to));
        order.set(to, id);
        return join(order);
    }

    private static String join(List<String> order) {
        StringBuilder out = new StringBuilder();
        for (String id : order) {
            if (out.length() != 0) out.append(',');
            out.append(id);
        }
        return out.toString();
    }
}
