package com.danya.danyaos;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

/** Свой экран настроек. */
public class SettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final SharedPreferences prefs = Prefs.get(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        root.addView(title(R.string.settings_title, 22));
        root.addView(title(R.string.settings_columns, 16));

        RadioGroup group = new RadioGroup(this);
        for (int n = 3; n <= 5; n++) {
            final int columns = n;
            RadioButton button = new RadioButton(this);
            button.setId(View.generateViewId());
            button.setText(String.valueOf(columns));
            group.addView(button);
            if (Prefs.columns(this) == columns) {
                group.check(button.getId());
            }
            button.setOnClickListener(v -> prefs.edit().putInt(Prefs.COLUMNS, columns).apply());
        }
        root.addView(group);

        root.addView(toggle(prefs, Prefs.SHOW_DATE, R.string.settings_date));
        root.addView(toggle(prefs, Prefs.SHOW_BATTERY, R.string.settings_battery));

        Button system = new Button(this);
        system.setText(R.string.settings_system);
        system.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_SETTINGS)));
        root.addView(system);

        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.addView(root);
        setContentView(scroll);
    }

    private TextView title(int text, int size) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setPadding(0, 0, 0, 24);
        return view;
    }

    private CheckBox toggle(SharedPreferences prefs, String key, int text) {
        CheckBox box = new CheckBox(this);
        box.setText(text);
        box.setChecked(prefs.getBoolean(key, true));
        box.setOnCheckedChangeListener((v, checked) -> prefs.edit().putBoolean(key, checked).apply());
        return box;
    }
}
