package com.danya.danyaos;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

/** Настройки оболочки. */
final class Prefs {

    static final String COLUMNS = "columns";
    static final String SHOW_DATE = "show_date";
    static final String SHOW_BATTERY = "show_battery";
    static final String ACCENT = "accent";

    static final int ACCENT_CYAN = 0;
    static final int ACCENT_VIOLET = 1;
    static final int ACCENT_GREEN = 2;

    private static final int DEFAULT_ACCENT = ACCENT_CYAN;

    private Prefs() {
    }

    static SharedPreferences get(Context context) {
        return context.getSharedPreferences("shell", Context.MODE_PRIVATE);
    }

    static int columns(Context context) {
        int value = get(context).getInt(COLUMNS, 4);
        return Math.max(3, Math.min(5, value));
    }

    static int accentColor(Context context) {
        switch (get(context).getInt(ACCENT, DEFAULT_ACCENT)) {
            case ACCENT_VIOLET:
                return Color.rgb(177, 140, 255);
            case ACCENT_GREEN:
                return Color.rgb(105, 220, 165);
            case ACCENT_CYAN:
            default:
                return Color.rgb(127, 209, 255);
        }
    }
}
