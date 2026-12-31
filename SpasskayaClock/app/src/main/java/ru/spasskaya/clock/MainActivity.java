package ru.spasskaya.clock;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 48, 28, 28);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.rgb(12, 24, 43));
        TextView title = new TextView(this);
        title.setText("Спасская башня");
        title.setTextColor(Color.WHITE);
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        TextView desc = new TextView(this);
        desc.setText("\nКремлёвские куранты показывают московское время.\n\n• Дневное и ночное небо меняются автоматически\n• Звезда загорается тёплым светом ночью\n• Только часовая и минутная стрелки\n• Часовой пояс: Москва (UTC+3)\n\nЧтобы добавить часы: удерживайте пустое место на главном экране Samsung → Виджеты → Спасская башня.");
        desc.setTextColor(Color.rgb(235, 230, 215));
        desc.setTextSize(16);
        root.addView(desc);
        Button refresh = new Button(this);
        refresh.setText("Обновить часы");
        refresh.setOnClickListener(v -> {
            AppWidgetManager manager = AppWidgetManager.getInstance(this);
            int[] ids = manager.getAppWidgetIds(new ComponentName(this, TowerWidgetProvider.class));
            TowerWidgetProvider.updateAll(this, manager, ids);
        });
        root.addView(refresh);
        setContentView(root);
    }
}
