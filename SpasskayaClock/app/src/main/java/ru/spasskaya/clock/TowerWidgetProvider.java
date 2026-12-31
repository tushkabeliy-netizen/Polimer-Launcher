package ru.spasskaya.clock;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.*;
import android.widget.RemoteViews;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class TowerWidgetProvider extends AppWidgetProvider {
    private static final String TICK = "ru.spasskaya.clock.TICK";
    private static final ZoneId MOSCOW = ZoneId.of("Europe/Moscow");

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        updateAll(c, m, ids);
        schedule(c);
    }
    @Override public void onEnabled(Context c) {
        super.onEnabled(c);
        schedule(c);
    }
    @Override public void onDisabled(Context c) {
        cancelSchedule(c);
        super.onDisabled(c);
    }
    private static void cancelSchedule(Context c) {
        AlarmManager am = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(c, TowerWidgetProvider.class).setAction(TICK);
        PendingIntent p = PendingIntent.getBroadcast(c, 71, i,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(p);
        p.cancel();
    }
    @Override public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        String a = i.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(a)) {
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            updateAll(c, m, m.getAppWidgetIds(new ComponentName(c, TowerWidgetProvider.class)));
            schedule(c);
        } else if (TICK.equals(a) || Intent.ACTION_TIME_CHANGED.equals(a) ||
            Intent.ACTION_TIMEZONE_CHANGED.equals(a) || Intent.ACTION_DATE_CHANGED.equals(a)) {
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            updateAll(c, m, m.getAppWidgetIds(new ComponentName(c, TowerWidgetProvider.class)));
            schedule(c);
        }
    }
    static void updateAll(Context c, AppWidgetManager m, int[] ids) {
        ZonedDateTime now = ZonedDateTime.now(MOSCOW);
        Bitmap b = render(now);
        for (int id : ids) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_tower);
            v.setImageViewBitmap(R.id.tower_image, b);
            Intent open = new Intent(c, MainActivity.class);
            PendingIntent tap = PendingIntent.getActivity(c, id, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            v.setOnClickPendingIntent(R.id.tower_image, tap);
            m.updateAppWidget(id, v);
        }
    }
    private static void schedule(Context c) {
        AlarmManager am = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(c, TowerWidgetProvider.class).setAction(TICK);
        PendingIntent p = PendingIntent.getBroadcast(c, 71, i,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        long now = System.currentTimeMillis();
        am.setAndAllowWhileIdle(AlarmManager.RTC, now - now % 60000L + 60000L, p);
    }
    private static Bitmap render(ZonedDateTime t) {
        final int w=600, h=900;
        Bitmap b = Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        boolean day = t.getHour() >= 7 && t.getHour() < 19;
        Paint p = new Paint(3);
        p.setShader(new LinearGradient(0,0,0,h,
            day ? Color.rgb(40,145,232) : Color.rgb(5,14,39),
            day ? Color.rgb(190,220,245) : Color.rgb(37,42,72), Shader.TileMode.CLAMP));
        c.drawRect(0,0,w,h,p); p.setShader(null);

        // Stars in the night sky and warm star glow.
        if (!day) {
            p.setColor(Color.argb(190,255,255,230));
            for(int k=0;k<34;k++) c.drawCircle((k*83+31)%w, (k*47+29)%430, 1.5f+(k%3), p);
        }
        // Kremlin wall and ground.
        p.setColor(day?Color.rgb(176,63,45):Color.rgb(94,35,34));
        c.drawRect(0,690,w,900,p);
        p.setColor(day?Color.rgb(133,44,34):Color.rgb(70,26,28));
        c.drawRect(0,740,w,900,p);
        // Tower body.
        p.setColor(day?Color.rgb(177,62,43):Color.rgb(111,39,35));
        Path body=new Path(); body.moveTo(155,760); body.lineTo(175,340); body.lineTo(225,270);
        body.lineTo(375,270); body.lineTo(425,340); body.lineTo(445,760); body.close(); c.drawPath(body,p);
        // White architectural ledges.
        p.setColor(day?Color.rgb(235,222,193):Color.rgb(193,176,150));
        c.drawRect(160,750,440,766,p); c.drawRect(170,340,430,354,p);
        c.drawRect(195,275,405,291,p);
        // Upper belfry and spire.
        p.setColor(day?Color.rgb(190,67,45):Color.rgb(120,43,38));
        c.drawRoundRect(205,170,395,300,18,18,p);
        p.setColor(day?Color.rgb(230,220,195):Color.rgb(164,150,135));
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(9);
        c.drawLine(220,190,380,190,p); c.drawLine(225,255,375,255,p); p.setStyle(Paint.Style.FILL);
        p.setColor(day?Color.rgb(49,113,102):Color.rgb(30,75,72));
        Path roof=new Path(); roof.moveTo(220,170); roof.lineTo(300,45); roof.lineTo(380,170); roof.close(); c.drawPath(roof,p);
        // Star with a soft golden halo at night.
        if (!day) {
            p.setColor(Color.argb(90,255,190,50)); c.drawCircle(300,30,38,p);
        }
        p.setColor(day?Color.rgb(160,25,30):Color.rgb(210,30,35));
        Path star=new Path();
        for(int k=0;k<10;k++){ double a=Math.PI*(-0.5+k/5.0); float r=(k%2==0?31:13);
            float x=300+(float)Math.cos(a)*r, y=28+(float)Math.sin(a)*r;
            if(k==0) star.moveTo(x,y); else star.lineTo(x,y);
        } star.close(); c.drawPath(star,p);
        p.setColor(Color.rgb(255,211,105)); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3); c.drawPath(star,p); p.setStyle(Paint.Style.FILL);
        // Clock face, gold bezel, Roman numerals.
        float cx=300, cy=420, r=105;
        p.setColor(Color.rgb(22,22,25)); c.drawCircle(cx,cy,r,p);
        p.setColor(Color.rgb(218,177,91)); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(8); c.drawCircle(cx,cy,r,p); p.setStyle(Paint.Style.FILL);
        p.setTypeface(Typeface.create("serif",Typeface.BOLD)); p.setTextAlign(Paint.Align.CENTER); p.setTextSize(22); p.setColor(Color.rgb(237,207,139));
        String[] nums={"XII","I","II","III","IV","V","VI","VII","VIII","IX","X","XI"};
        for(int k=0;k<12;k++){ double a=Math.toRadians(k*30-90); c.drawText(nums[k],cx+(float)Math.cos(a)*78,cy+(float)Math.sin(a)*78+8,p); }
        // Hands: no second hand. Hour and minute hands are tied to Moscow time.
        double ha=Math.toRadians(((t.getHour()%12)+t.getMinute()/60.0)*30-90);
        double ma=Math.toRadians(t.getMinute()*6-90);
        p.setStrokeCap(Paint.Cap.ROUND); p.setColor(Color.rgb(245,218,156));
        p.setStrokeWidth(9); c.drawLine(cx,cy,cx+(float)Math.cos(ha)*52,cy+(float)Math.sin(ha)*52,p);
        p.setStrokeWidth(5); c.drawLine(cx,cy,cx+(float)Math.cos(ma)*78,cy+(float)Math.sin(ma)*78,p);
        p.setColor(Color.rgb(228,184,91)); c.drawCircle(cx,cy,8,p);
        // Entrance arch and masonry accents.
        p.setColor(day?Color.rgb(55,31,29):Color.rgb(36,25,28));
        c.drawRoundRect(250,610,350,770,48,48,p);
        p.setColor(day?Color.rgb(222,198,160):Color.rgb(148,119,95)); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5);
        c.drawRect(185,365,415,570,p); p.setStyle(Paint.Style.FILL);
        // Subtle brick joints.
        p.setColor(Color.argb(day?65:45,35,15,12)); p.setStrokeWidth(2);
        for(int y=580;y<730;y+=28) c.drawLine(175,y,425,y,p);
        return b;
    }
}
