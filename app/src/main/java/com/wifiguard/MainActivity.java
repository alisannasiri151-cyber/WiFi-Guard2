package com.wifiguard;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.BroadcastReceiver;
import android.content.pm.PackageManager;
import android.net.wifi.WifiManager;
import android.net.wifi.ScanResult;
import android.widget.*;
import android.view.Gravity;

import java.util.List;

public class MainActivity extends Activity {

    WifiManager wifi;
    TextView result;
    Button scanButton;

    BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            showNetworks();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        wifi = (WifiManager) getApplicationContext()
                .getSystemService(Context.WIFI_SERVICE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 35, 25, 25);
        layout.setBackgroundColor(0xFF080B16);

        TextView title = new TextView(this);
        title.setText("WIFI GUARD 2.0");
        title.setTextSize(27);
        title.setTextColor(0xFF00D9FF);
        title.setGravity(Gravity.CENTER);

        scanButton = new Button(this);
        scanButton.setText("اسکن شبکه‌های اطراف");

        result = new TextView(this);
        result.setTextColor(0xFFFFFFFF);
        result.setTextSize(16);
        result.setPadding(5, 25, 5, 10);
        result.setText("برای شروع، دکمه اسکن را بزن.");

        ScrollView scroll = new ScrollView(this);
        scroll.addView(result);

        layout.addView(title);
        layout.addView(scanButton);
        layout.addView(scroll);

        setContentView(layout);

        scanButton.setOnClickListener(v -> startScan());
    }

    private void startScan() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                100
            );
            return;
        }

        if (wifi == null || !wifi.isWifiEnabled()) {
            result.setText("ابتدا وای‌فای گوشی را روشن کن.");
            return;
        }

        result.setText("در حال اسکن شبکه‌ها...");

        try {
            boolean started = wifi.startScan();

            if (!started) {
                result.setText("اسکن شروع نشد. چند لحظه بعد دوباره امتحان کن.");
            }
        } catch (Exception e) {
            result.setText("خطا در شروع اسکن.");
        }
    }

    private void showNetworks() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        try {
            List<ScanResult> networks = wifi.getScanResults();
            StringBuilder output = new StringBuilder();

            output.append("تعداد شبکه‌ها: ")
                  .append(networks.size()).append("\n\n");

            for (ScanResult network : networks) {
                String security = getSecurity(network.capabilities);

                output.append("نام: ")
                      .append(network.SSID.isEmpty() ? "شبکه مخفی" : network.SSID)
                      .append("\nقدرت سیگنال: ")
                      .append(network.level).append(" dBm")
                      .append("\nفرکانس: ")
                      .append(network.frequency).append(" MHz")
                      .append("\nامنیت: ")
                      .append(security)
                      .append("\n----------------------\n");
            }

            if (networks.isEmpty()) {
                output.append("شبکه‌ای پیدا نشد. مکان‌یابی گوشی را روشن کن و دوباره امتحان کن.");
            }

            result.setText(output.toString());

        } catch (Exception e) {
            result.setText("خطا در دریافت اطلاعات شبکه‌ها.");
        }
    }

    private String getSecurity(String capabilities) {
        if (capabilities.contains("WPA3")) return "WPA3";
        if (capabilities.contains("WPA2")) return "WPA2";
        if (capabilities.contains("WPA")) return "WPA";
        if (capabilities.contains("WEP")) return "WEP - قدیمی و ضعیف";
        if (capabilities.isEmpty() || capabilities.equals("[ESS]"))
            return "بدون رمز - ناامن";

        return "نوع امنیت: " + capabilities;
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 100 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startScan();
        } else {
            result.setText("برای اسکن شبکه‌ها باید مجوز مکان‌یابی را بدهی.");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        IntentFilter filter = new IntentFilter(
                WifiManager.SCAN_RESULTS_AVAILABLE_ACTION);

        if (android.os.Build.VERSION.SDK_INT >= 33) {
            registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
        } else {
            registerReceiver(receiver, filter);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        try {
            unregisterReceiver(receiver);
        } catch (Exception ignored) {
        }
    }
}
