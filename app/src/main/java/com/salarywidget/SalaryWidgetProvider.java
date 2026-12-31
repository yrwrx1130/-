package com.salarywidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class SalaryWidgetProvider extends AppWidgetProvider {

    public static void refresh(Context c) {
        AppWidgetManager manager = AppWidgetManager.getInstance(c);
        int[] ids = manager.getAppWidgetIds(new ComponentName(c, SalaryWidgetProvider.class));
        draw(c, manager, ids);
    }

    private static void draw(Context c, AppWidgetManager manager, int[] ids) {
        String amount = WidgetStore.get(c, "amount", "0");
        String days = WidgetStore.get(c, "days", "0");
        String total = WidgetStore.get(c, "total", "0");

        for (int id : ids) {
            RemoteViews views = new RemoteViews(c.getPackageName(), R.layout.widget_salary);
            views.setTextViewText(R.id.widget_amount, "¥" + amount);
            views.setTextViewText(R.id.widget_days, "出勤 " + days + " 天");
            views.setTextViewText(R.id.widget_total, "累计 ¥" + total);

            Intent intent = new Intent(c, MainActivity.class);
            PendingIntent pi = PendingIntent.getActivity(c, 0, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            views.setOnClickPendingIntent(R.id.widget_root, pi);

            manager.updateAppWidget(id, views);
        }
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        draw(context, appWidgetManager, appWidgetIds);
    }
}
