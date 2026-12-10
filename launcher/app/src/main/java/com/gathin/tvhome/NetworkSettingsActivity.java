package com.gathin.tvhome;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

/**
 * Free, permissionless network entry screen shared by API 24+ TV firmwares.
 * Does not read protected connectivity information or modify any connection.
 * All network configuration remains in the operating system.
 */
public final class NetworkSettingsActivity extends Activity {
    @Override protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(LauncherLocale.wrap(base));
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_quick_settings);
        findViewById(R.id.scrim).setOnClickListener(v -> finish());
        LinearLayout rows = findViewById(R.id.rows);
        row(rows, R.drawable.ic_wifi, "Wi-Fi",
                "Беспроводные сети и пароль", this::openWifi);
        row(rows, R.drawable.ic_ethernet, "Ethernet",
                "Проводная сеть, DHCP и DNS", this::openEthernet);
        row(rows, R.drawable.ic_settings, "Информация о подключении",
                "Адреса доступных интерфейсов", this::showInterfaceAddresses);
        if (rows.getChildCount() != 0) rows.getChildAt(0).requestFocus();
    }

    private void row(LinearLayout rows, int icon, String title, String subtitle, Runnable click) {
        View view = getLayoutInflater().inflate(R.layout.item_input, rows, false);
        ((ImageView) view.findViewById(R.id.icon)).setImageResource(icon);
        ((TextView) view.findViewById(R.id.title)).setText(title);
        ((TextView) view.findViewById(R.id.status)).setText(subtitle);
        view.findViewById(R.id.dot).setVisibility(View.GONE);
        view.setOnClickListener(v -> click.run());
        rows.addView(view);
    }

    private void openWifi() {
        // Prefer TV-specific Wi-Fi page, if exported by the installed TV Settings package.
        if (tryLaunch(new Intent().setComponent(new ComponentName(
                "com.android.tv.settings",
                "com.android.tv.settings.connectivity.WifiActivity")))) return;
        // AOSP and OEM implementations are not guaranteed to handle every action.
        if (tryLaunch(new Intent(Settings.ACTION_WIFI_SETTINGS))) return;
        if (tryLaunch(new Intent(Settings.ACTION_WIRELESS_SETTINGS))) return;
        if (tryLaunch(new Intent(Settings.ACTION_SETTINGS))) return;
        unavailable();
    }

    private void openEthernet() {
        if (tryLaunch(new Intent().setComponent(new ComponentName(
                "com.android.tv.settings",
                "com.android.tv.settings.connectivity.EthernetActivity")))) return;
        if (tryLaunch(new Intent().setComponent(new ComponentName(
                "com.android.tv.settings",
                "com.android.tv.settings.connectivity.NetworkActivity")))) return;
        // There is no portable Android API 24+ public Ethernet settings intent.
        if (tryLaunch(new Intent(Settings.ACTION_WIRELESS_SETTINGS))) return;
        if (tryLaunch(new Intent(Settings.ACTION_SETTINGS))) return;
        unavailable();
    }

    private boolean tryLaunch(Intent target) {
        try {
            // A vendor Activity may exist yet be private; startActivity reports that safely.
            if (getPackageManager().resolveActivity(target, 0) == null) return false;
            startActivity(target);
            return true;
        } catch (ActivityNotFoundException | SecurityException | IllegalArgumentException ignored) {
            return false;
        }
    }

    private void showInterfaceAddresses() {
        List<String> interfaces = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> all = NetworkInterface.getNetworkInterfaces();
            if (all != null) {
                for (NetworkInterface nic : Collections.list(all)) {
                    if (!nic.isUp() || nic.isLoopback()) continue;
                    for (InetAddress address : Collections.list(nic.getInetAddresses())) {
                        if (address instanceof Inet4Address && !address.isLoopbackAddress()
                                && !address.isLinkLocalAddress()) {
                            interfaces.add(nic.getName() + ": " + address.getHostAddress());
                        }
                    }
                }
            }
        } catch (Exception | SecurityException ignored) {
            // The UI can still open the OS network settings when reading interfaces is restricted.
        }
        Collections.sort(interfaces);
        String message = interfaces.isEmpty()
                ? "IP-адреса недоступны. Проверьте подключение в настройках телевизора."
                : android.text.TextUtils.join("\n", interfaces)
                        + "\n\nНаличие IP не подтверждает доступ к Интернету.";
        new AlertDialog.Builder(this).setTitle("Сетевые интерфейсы")
                .setMessage(message)
                .setPositiveButton("Открыть настройки", (d, w) -> {
                    if (!tryLaunch(new Intent(Settings.ACTION_WIRELESS_SETTINGS)))
                        if (!tryLaunch(new Intent(Settings.ACTION_SETTINGS))) unavailable();
                })
                .setNegativeButton(android.R.string.ok, null).show();
    }

    private void unavailable() {
        Toast.makeText(this, R.string.not_available, Toast.LENGTH_SHORT).show();
    }
}
