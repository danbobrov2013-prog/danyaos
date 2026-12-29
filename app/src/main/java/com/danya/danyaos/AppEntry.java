package com.danya.danyaos;

import android.content.ComponentName;
import android.graphics.drawable.Drawable;

/** Одна установленная программа: имя, компонент для запуска и иконка. */
public class AppEntry {

    public final String label;
    public final ComponentName component;
    public final Drawable icon;

    public AppEntry(String label, ComponentName component, Drawable icon) {
        this.label = label;
        this.component = component;
        this.icon = icon;
    }

    public String getPackageName() {
        return component.getPackageName();
    }
}
