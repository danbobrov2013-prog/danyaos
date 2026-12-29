package com.danya.danyaos;

import android.app.Activity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Экран всех приложений с поиском по названию. */
public class AppDrawerActivity extends Activity implements AppAdapter.Listener {

    private final List<AppEntry> allApps = new ArrayList<>();
    private AppAdapter adapter;
    private TextView statusView;
    private String query = "";
    private boolean appsLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drawer);

        statusView = findViewById(R.id.drawer_status);

        RecyclerView grid = findViewById(R.id.drawer_grid);
        grid.setLayoutManager(new GridLayoutManager(this, Prefs.columns(this)));
        adapter = new AppAdapter(this, this);
        grid.setAdapter(adapter);

        EditText search = findViewById(R.id.search);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                query = s.toString().trim().toLowerCase(Locale.getDefault());
                applyFilter();
            }
        });

        statusView.setText(R.string.loading);
        statusView.setVisibility(View.VISIBLE);

        AppsRepository.load(this, apps -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            allApps.clear();
            allApps.addAll(apps);
            appsLoaded = true;
            applyFilter();
        });
    }

    private void applyFilter() {
        List<AppEntry> filtered = new ArrayList<>();
        for (AppEntry app : allApps) {
            if (query.isEmpty() || app.label.toLowerCase(Locale.getDefault()).contains(query)) {
                filtered.add(app);
            }
        }
        adapter.submit(filtered);

        if (filtered.isEmpty()) {
            if (!appsLoaded) {
                statusView.setText(R.string.loading);
            } else if (query.isEmpty()) {
                statusView.setText(R.string.no_apps);
            } else {
                statusView.setText(R.string.nothing_found);
            }
            statusView.setVisibility(View.VISIBLE);
        } else {
            statusView.setVisibility(View.GONE);
        }
    }

    @Override
    public void onAppClick(AppEntry app) {
        AppActions.launch(this, app);
        finish();
    }

    @Override
    public void onAppLongClick(AppEntry app) {
        AppActions.openAppInfo(this, app);
    }
}
