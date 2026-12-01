package com.wifiguard;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiInfo;
import android.widget.*;
import android.view.Gravity;

public class MainActivity extends Activity {

    TextView result;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(35, 50, 35, 35);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(0xFF080B16);

        TextView title = new TextView(this);
        title.setText("WIFI GUARD");
        title.setTextSize(28);
        title.setTextColor(0xFF00D9FF);
        title.setGravity(Gravity.CENTER);

        Button check = new Button(this);
        check.setText("بررسی اتصال وای‌فای");

        result = new TextView(this);
        result.setTextColor(0xFFFFFFFF);
        result.setTextSize(17);
        result.setGravity(Gravity.CENTER);
        result.setPadding(10, 40, 10, 10);
        result.setText("برای بررسی وضعیت وای‌فای دکمه را بزن.");

        layout.addView(title);
        layout.addView(check);
        layout.addView(result);

        setContentView(layout);

        check.setOnClickListener(v -> checkWifi());
    }

    private void checkWifi() {
        try {
            WifiManager wifi = (WifiManager)
                getApplicationContext().getSystemService(Context.WIFI_SERVICE);

            if (wifi == null || !wifi.isWifiEnabled()) {
                result.setText("وای‌فای خاموش است.");
                return;
            }

            WifiInfo info = wifi.getConnectionInfo();

            String ssid = info.getSSID();
            int signal = info.getRssi();
            int frequency = info.getFrequency();
            int speed = info.getLinkSpeed();

            result.setText(
                "وضعیت: متصل به وای‌فای\n\n" +
                "نام شبکه: " + ssid + "\n" +
                "قدرت سیگنال: " + signal + " dBm\n" +
                "فرکانس: " + frequency + " MHz\n" +
                "سرعت لینک: " + speed + " Mbps"
            );

        } catch (Exception e) {
            result.setText("خطا در بررسی اتصال وای‌فای");
        }
    }
}
