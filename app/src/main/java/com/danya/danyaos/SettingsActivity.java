package com.danya.danyaos;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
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

/** Настройки ZENX OS. */
public class SettingsActivity extends Activity {
    private static final String BUILDS_URL =
            "https://github.com/danbobrov2013-prog/danyaos/releases/latest";
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = Prefs.get(this);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(16, 16, 24));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        root.setPadding(pad, dp(28), pad, dp(28));

        TextView title = text(getString(R.string.settings_title), 27, Color.WHITE);
        title.setTypeface(android.graphics.Typeface.create("sans-serif-medium", 0));
        root.addView(title);

        TextView subtitle = text(getString(R.string.settings_subtitle), 14,
                Color.rgb(179, 179, 195));
        LinearLayout.LayoutParams subtitleParams = params(-1, -2);
        subtitleParams.topMargin = dp(6);
        subtitleParams.bottomMargin = dp(22);
        root.addView(subtitle, subtitleParams);

        LinearLayout displayCard = card();
        displayCard.addView(sectionTitle(R.string.settings_display));
        displayCard.addView(sectionTitle(R.string.settings_columns));
        RadioGroup columns = new RadioGroup(this);
        columns.setOrientation(RadioGroup.HORIZONTAL);
        for (int count = 3; count <= 5; count++) {
            RadioButton choice = radio(String.valueOf(count));
            choice.setId(View.generateViewId());
            choice.setTag(count);
            columns.addView(choice);
            if (Prefs.columns(this) == count) columns.check(choice.getId());
        }
        columns.setOnCheckedChangeListener((group, checkedId) -> {
            View selected = group.findViewById(checkedId);
            if (selected != null && selected.getTag() instanceof Integer) {
                prefs.edit().putInt(Prefs.COLUMNS, (Integer) selected.getTag()).apply();
            }
        });
        displayCard.addView(columns);

        displayCard.addView(sectionTitle(R.string.settings_icon_size));
        RadioGroup iconSizes = new RadioGroup(this);
        iconSizes.setOrientation(RadioGroup.HORIZONTAL);
        addChoice(iconSizes, R.string.icon_small, Prefs.ICON_SMALL);
        addChoice(iconSizes, R.string.icon_medium, Prefs.ICON_MEDIUM);
        addChoice(iconSizes, R.string.icon_large, Prefs.ICON_LARGE);
        checkTag(iconSizes, prefs.getInt(Prefs.ICON_SIZE, Prefs.ICON_MEDIUM));
        iconSizes.setOnCheckedChangeListener((group, checkedId) -> {
            View selected = group.findViewById(checkedId);
            if (selected != null && selected.getTag() instanceof Integer) {
                prefs.edit().putInt(Prefs.ICON_SIZE, (Integer) selected.getTag()).apply();
            }
        });
        displayCard.addView(iconSizes);
        displayCard.addView(toggle(R.string.settings_date, Prefs.SHOW_DATE, true));
        displayCard.addView(toggle(R.string.settings_battery, Prefs.SHOW_BATTERY, true));
        root.addView(displayCard, params(-1, -2));

        LinearLayout appearanceCard = card();
        appearanceCard.addView(sectionTitle(R.string.settings_accent));
        RadioGroup accents = new RadioGroup(this);
        accents.setOrientation(RadioGroup.VERTICAL);
        addChoice(accents, R.string.accent_cyan, Prefs.ACCENT_CYAN);
        addChoice(accents, R.string.accent_violet, Prefs.ACCENT_VIOLET);
        addChoice(accents, R.string.accent_green, Prefs.ACCENT_GREEN);
        checkTag(accents, prefs.getInt(Prefs.ACCENT, Prefs.ACCENT_CYAN));
        accents.setOnCheckedChangeListener((group, checkedId) -> {
            View selected = group.findViewById(checkedId);
            if (selected != null && selected.getTag() instanceof Integer) {
                prefs.edit().putInt(Prefs.ACCENT, (Integer) selected.getTag()).apply();
                tintChoices(group);
            }
        });
        appearanceCard.addView(accents);
        root.addView(appearanceCard, params(-1, -2));

        LinearLayout updatesCard = card();
        updatesCard.addView(sectionTitle(R.string.settings_updates));
        updatesCard.addView(text(getString(R.string.settings_updates_note), 13,
                Color.rgb(179, 179, 195)));
        Button download = actionButton(R.string.settings_download_update);
        download.setOnClickListener(v -> openBuilds());
        updatesCard.addView(download);
        root.addView(updatesCard, params(-1, -2));

        LinearLayout systemCard = card();
        systemCard.addView(sectionTitle(R.string.settings_system_section));
        systemCard.addView(text(getString(R.string.settings_optimization_note), 13,
                Color.rgb(179, 179, 195)));
        Button system = actionButton(R.string.settings_system);
        system.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_SETTINGS)));
        systemCard.addView(system);
        Button reset = actionButton(R.string.settings_reset);
        reset.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            recreate();
        });
        systemCard.addView(reset);
        root.addView(systemCard, params(-1, -2));

        scroll.addView(root);
        setContentView(scroll);
    }

    private void openBuilds() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(BUILDS_URL)));
        } catch (Exception ignored) {
            // Ничего не делаем, если на устройстве нет приложения для открытия ссылок.
        }
    }

    private void addChoice(RadioGroup group, int label, int value) {
        RadioButton choice = radio(getString(label));
        choice.setId(View.generateViewId());
        choice.setTag(value);
        group.addView(choice);
    }

    private void checkTag(RadioGroup group, int value) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getTag() instanceof Integer && (Integer) child.getTag() == value) {
                group.check(child.getId());
                break;
            }
        }
    }

    private void tintChoices(RadioGroup group) {
        int tint = Prefs.accentColor(this);
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof RadioButton) {
                ((RadioButton) child).setButtonTintList(
                        android.content.res.ColorStateList.valueOf(tint));
            }
        }
    }

    private CheckBox toggle(int label, String key, boolean defaultValue) {
        CheckBox box = new CheckBox(this);
        box.setText(label);
        box.setTextColor(Color.WHITE);
        box.setTextSize(15);
        box.setButtonTintList(android.content.res.ColorStateList.valueOf(Prefs.accentColor(this)));
        box.setPadding(0, dp(5), 0, dp(5));
        box.setChecked(prefs.getBoolean(key, defaultValue));
        box.setOnCheckedChangeListener((button, checked) ->
                prefs.edit().putBoolean(key, checked).apply());
        return box;
    }

    private RadioButton radio(String label) {
        RadioButton button = new RadioButton(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setTextSize(14);
        button.setButtonTintList(android.content.res.ColorStateList.valueOf(Prefs.accentColor(this)));
        button.setPadding(0, dp(4), dp(10), dp(4));
        return button;
    }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(29, 29, 42));
        bg.setCornerRadius(dp(20));
        box.setBackground(bg);
        LinearLayout.LayoutParams lp = params(-1, -2);
        lp.bottomMargin = dp(14);
        box.setLayoutParams(lp);
        return box;
    }

    private TextView sectionTitle(int textId) {
        TextView view = text(getString(textId), 16, Prefs.accentColor(this));
        view.setTypeface(android.graphics.Typeface.create("sans-serif-medium", 0));
        LinearLayout.LayoutParams lp = params(-1, -2);
        lp.bottomMargin = dp(9);
        view.setLayoutParams(lp);
        return view;
    }

    private TextView text(String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    private Button actionButton(int label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Prefs.accentColor(this));
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                Color.rgb(42, 42, 58)));
        return button;
    }

    private LinearLayout.LayoutParams params(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
