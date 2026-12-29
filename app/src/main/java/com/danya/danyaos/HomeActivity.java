package com.danya.danyaos;

import android.app.Activity;
import android.content.Intent;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Домашний экран оболочки. */
public class HomeActivity extends Activity implements AppAdapter.Listener {

    private TextView clockView;
    private TextView dateView;
    private TextView batteryView;
    private TextView statusView;
    private AppAdapter adapter;
    private GridLayoutManager layoutManager;

    private final Handler ticker = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            updateStatus();
            // Часы не показывают секунды, поэтому обновлять интерфейс каждую секунду незачем.
            ticker.postDelayed(this, 30_000L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        clockView = findViewById(R.id.clock);
        dateView = findViewById(R.id.date);
        batteryView = findViewById(R.id.battery);
        statusView = findViewById(R.id.home_status);

        RecyclerView grid = findViewById(R.id.app_grid);
        layoutManager = new GridLayoutManager(this, Prefs.columns(this));
        grid.setLayoutManager(layoutManager);
        adapter = new AppAdapter(this, this);
        grid.setAdapter(adapter);

        findViewById(R.id.btn_drawer).setOnClickListener(v ->
                startActivity(new Intent(this, AppDrawerActivity.class)));

        findViewById(R.id.btn_settings).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
    }

    @Override
    protected void onStart() {
        super.onStart();
        layoutManager.setSpanCount(Prefs.columns(this));
        dateView.setVisibility(
                Prefs.get(this).getBoolean(Prefs.SHOW_DATE, true) ? View.VISIBLE : View.GONE);
        batteryView.setVisibility(
                Prefs.get(this).getBoolean(Prefs.SHOW_BATTERY, true) ? View.VISIBLE : View.GONE);
        int accent = Prefs.accentColor(this);
        clockView.setTextColor(accent);
        batteryView.setTextColor(accent);
        ticker.removeCallbacks(tick);
        updateStatus();
        ticker.postDelayed(tick, 30_000L);
        statusView.setText(R.string.loading);
        statusView.setVisibility(View.VISIBLE);
        AppsRepository.load(this, this::onAppsReady);
    }

    @Override
    protected void onStop() {
        ticker.removeCallbacks(tick);
        super.onStop();
    }

    private void onAppsReady(List<AppEntry> apps) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        adapter.submit(apps);
        if (apps.isEmpty()) {
            statusView.setText(R.string.no_apps);
            statusView.setVisibility(View.VISIBLE);
        } else {
            statusView.setVisibility(View.GONE);
        }
    }

    private void updateStatus() {
        Date now = new Date();
        clockView.setText(DateFormat.getTimeFormat(this).format(now));

        String date = new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now);
        if (!date.isEmpty()) {
            date = date.substring(0, 1).toUpperCase(Locale.getDefault()) + date.substring(1);
        }
        dateView.setText(date);

        BatteryManager bm = (BatteryManager) getSystemService(BATTERY_SERVICE);
        int capacity = bm == null ? -1 : bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        batteryView.setText(capacity >= 0
                ? getString(R.string.battery_format, capacity)
                : getString(R.string.battery_unknown));
    }

    @Override
    public void onAppClick(AppEntry app) {
        AppActions.launch(this, app);
    }

    @Override
    public void onAppLongClick(AppEntry app) {
        AppActions.openAppInfo(this, app);
    }
}
