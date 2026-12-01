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
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import java.util.List;

public class MainActivity extends Activity {

    WifiManager wifi;
    LinearLayout layout;
    TextView result;
    EditText passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        wifi = (WifiManager) getApplicationContext()
                .getSystemService(Context.WIFI_SERVICE);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 30, 25, 25);
        layout.setBackgroundColor(Color.rgb(8, 11, 22));

        TextView title = new TextView(this);
        title.setText("WIFI GUARD 2.1");
        title.setTextSize(27);
        title.setTextColor(Color.CYAN);
        title.setGravity(Gravity.CENTER);

        Button scan = new Button(this);
        scan.setText("اسکن شبکه‌های اطراف");
        scan.setOnClickListener(v -> startScan());

        TextView passwordTitle = new TextView(this);
        passwordTitle.setText("بررسی قدرت رمز عبور");
        passwordTitle.setTextColor(Color.CYAN);
        passwordTitle.setTextSize(20);
        passwordTitle.setPadding(0, 25, 0, 10);

        passwordInput = new EditText(this);
        passwordInput.setHint("رمز وای‌فای خودت را وارد کن");
        passwordInput.setSingleLine(true);
        passwordInput.setInputType(129);

        Button checkPassword = new Button(this);
        checkPassword.setText("بررسی رمز");
        checkPassword.setOnClickListener(v -> checkPassword());

        result = new TextView(this);
        result.setTextColor(Color.WHITE);
        result.setTextSize(16);
        result.setPadding(5, 20, 5, 10);
        result.setText("آماده بررسی امنیت شبکه‌ها");

        ScrollView scroll = new ScrollView(this);
        scroll.addView(result);

        layout.addView(title);
        layout.addView(scan);
        layout.addView(passwordTitle);
        layout.addView(passwordInput);
        layout.addView(checkPassword);
        layout.addView(scroll);

        setContentView(layout);
    }

    private void checkPassword() {
        String password = passwordInput.getText().toString();

        if (password.isEmpty()) {
            result.setText("ابتدا رمز را وارد کن.");
            return;
        }

        int score = 0;

        if (password.length() >= 12) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[a-z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[^a-zA-Z0-9].*")) score++;

        String message;

        if (password.length() < 8) {
            message = "بسیار ضعیف: طول رمز کمتر از ۸ کاراکتر است.";
        } else if (score <= 2) {
            message = "ضعیف: رمز را طولانی‌تر و پیچیده‌تر کن.";
        } else if (score <= 3) {
            message = "متوسط: بهتر است رمز قوی‌تری انتخاب کنی.";
        } else {
            message = "قوی: ترکیب مناسبی از حروف، اعداد و نمادها دارد.";
        }

        result.setText(message + "\nامتیاز تقریبی: " + score + " از ۵");
    }

    private void startScan() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }

        if (wifi == null || !wifi.isWifiEnabled()) {
            result.setText("ابتدا وای‌فای را روشن کن.");
            return;
        }

        result.setText("در حال اسکن...");
        wifi.startScan();
    }

    private void showNetworks() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;

        try {
            List<ScanResult> networks = wifi.getScanResults();
            StringBuilder output = new StringBuilder();

            output.append("تعداد شبکه‌ها: ")
                    .append(networks.size()).append("\n\n");

            for (ScanResult n : networks) {
                String caps = n.capabilities;
                String security;

                if (caps.contains("WPA3")) {
                    security = "WPA3 - قوی";
                } else if (caps.contains("WPA2")) {
                    security = "WPA2";
                } else if (caps.contains("WPA")) {
                    security = "WPA - قدیمی‌تر";
                } else if (caps.contains("WEP")) {
                    security = "WEP - ضعیف و قدیمی";
                } else {
                    security = "بدون رمز - ناامن";
                }

                output.append("شبکه: ")
                        .append(n.SSID.isEmpty() ? "مخفی" : n.SSID)
                        .append("\nامنیت: ").append(security)
                        .append("\nقدرت: ").append(n.level).append(" dBm")
                        .append("\n--------------------\n");
            }

            result.setText(output.toString());

        } catch (Exception e) {
            result.setText("خطا در اسکن شبکه‌ها.");
        }
    }

    BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            showNetworks();
        }
    };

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
        } catch (Exception ignored) {}
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 100 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startScan();
        }
    }
}
