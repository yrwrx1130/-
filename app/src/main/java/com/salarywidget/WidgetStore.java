package com.salarywidget;

import android.content.Context;
import android.content.SharedPreferences;

public class WidgetStore {

    private static final String PREF = "salary_widget_prefs";

    public static void save(Context c, String amount, String days, String total) {
        SharedPreferences.Editor e = c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit();
        e.putString("amount", amount);
        e.putString("days", days);
        e.putString("total", total);
        e.putLong("time", System.currentTimeMillis());
        e.apply();
    }

    public static String get(Context c, String key, String def) {
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(key, def);
    }
}
