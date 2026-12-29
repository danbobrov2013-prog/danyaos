package com.danya.danyaos;

import android.content.Context;
import android.content.SharedPreferences;

/** Настройки оболочки. */
final class Prefs {

    static final String COLUMNS = "columns";
    static final String SHOW_DATE = "show_date";
    static final String SHOW_BATTERY = "show_battery";

    private Prefs() {
    }

    static SharedPreferences get(Context context) {
        return context.getSharedPreferences("shell", Context.MODE_PRIVATE);
    }

    static int columns(Context context) {
        return get(context).getInt(COLUMNS, 4);
    }
}
