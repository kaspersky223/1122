package kz.raspisanie;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;
import java.util.Calendar;

public class W extends AppWidgetProvider {
    static final String TOGGLE = "kz.raspisanie.TOGGLE", TICK = "kz.raspisanie.TICK";
    static final String ROOM = "306";
    static final String[] DN = {"Пн", "Вт", "Ср", "Чт", "Пт"};
    static final String[][] LES = {
        {"Классный час","Труд","Физкультура","История Казахстана","Алгебра","Русская литература","Информатика","Закон и порядок"},
        {"Геометрия","Английский язык","Қазақ тілі","Всемирная история","Биология","Русский язык","Химия"},
        {"Физика","География","Английский язык","Русская литература","Алгебра","Қазақ тілі","Основы права","Личная безопасность"},
        {"Геометрия","История Казахстана","Химия","Қазақ тілі","Русский язык","Физкультура","Биология"},
        {"География","Физика","Физкультура","Русская литература","Английский язык","Қазақ тілі","Алгебра"}};
    static final String[] M1 = {"08:00-08:20","08:25-09:05","09:15-09:55","10:00-10:40","10:50-11:30","11:35-12:15","12:20-13:00","13:05-13:45"};
    static final String[] M2 = {"13:30-13:50","13:55-14:35","14:45-15:25","15:30-16:10","16:20-17:00","17:05-17:45","17:50-18:30","18:35-19:15"};
    static final String[] T1 = {"08:00-08:40","08:45-09:25","09:35-10:15","10:20-11:00","11:10-11:50","11:55-12:35","12:40-13:20","13:25-14:05"};
    static final String[] T2 = {"13:30-14:10","14:15-14:55","15:05-15:45","15:50-16:30","16:40-17:20","17:25-18:05","18:10-18:50","18:55-19:35"};

    static String[] tm(int d, int sh) { return d == 0 ? (sh == 1 ? M1 : M2) : (sh == 1 ? T1 : T2); }
    static int a(String s) { return Integer.parseInt(s.substring(0, 2)) * 60 + Integer.parseInt(s.substring(3, 5)); }
    static int b(String s) { return Integer.parseInt(s.substring(6, 8)) * 60 + Integer.parseInt(s.substring(9, 11)); }

    static String em(String n) {
        String[][] e = {{"Классный","👥"},{"Труд","🔨"},{"Физкульт","⚽"},{"Казахстан","🏛️"},{"Всемирная","🏛️"},
            {"Алгебра","➗"},{"Геометр","📐"},{"литература","📚"},{"Русский","📖"},{"Информат","💻"},{"Закон","⚖️"},
            {"права","⚖️"},{"Английский","🇬🇧"},{"Қазақ","📝"},{"Биолог","🧬"},{"Хими","🧪"},{"Физика","⚛️"},
            {"Географ","🌍"},{"безопасн","🛡️"}};
        for (String[] x : e) if (n.contains(x[0])) return x[1];
        return "📘";
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { upd(c); }

    @Override public void onReceive(Context c, Intent i) {
        String act = i.getAction();
        if (TOGGLE.equals(act)) {
            SharedPreferences p = c.getSharedPreferences("p", 0);
            p.edit().putInt("sh", p.getInt("sh", 1) == 1 ? 2 : 1).apply();
            upd(c);
        } else if (TICK.equals(act)) {
            upd(c);
        } else super.onReceive(c, i);
    }

    static PendingIntent pi(Context c, String act) {
        Intent i = new Intent(c, W.class).setAction(act);
        return PendingIntent.getBroadcast(c, 0, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    static void upd(Context c) {
        AppWidgetManager am = AppWidgetManager.getInstance(c);
        int[] ids = am.getAppWidgetIds(new ComponentName(c, W.class));
        if (ids.length == 0) return;
        int sh = c.getSharedPreferences("p", 0).getInt("sh", 1);
        Calendar n = Calendar.getInstance();
        int wd = n.get(Calendar.DAY_OF_WEEK);
        int mn = n.get(Calendar.HOUR_OF_DAY) * 60 + n.get(Calendar.MINUTE);
        int d = (wd >= Calendar.MONDAY && wd <= Calendar.FRIDAY) ? wd - 2 : -1;
        String[] L, T; int f = -1; String head, left;
        if (d < 0) { d = 0; L = LES[0]; T = tm(0, sh); f = 0; head = "СЛЕДУЮЩИЙ УРОК"; left = "В понедельник"; }
        else {
            L = LES[d]; T = tm(d, sh); boolean cur = false; head = ""; left = "";
            for (int i = 0; i < L.length; i++) {
                if (mn >= a(T[i]) && mn < b(T[i])) { f = i; cur = true; break; }
                if (mn < a(T[i])) { f = i; break; }
            }
            if (f < 0) { d = (d + 1) % 5; L = LES[d]; T = tm(d, sh); f = 0; head = "УРОКИ ЗАКОНЧИЛИСЬ"; left = "Далее: " + DN[d]; }
            else if (cur) { head = "СЕЙЧАС"; left = (b(T[f]) - mn) + " мин до звонка"; }
            else { head = "СЛЕДУЮЩИЙ УРОК"; left = "через " + (a(T[f]) - mn) + " мин"; }
        }
        StringBuilder sb = new StringBuilder();
        for (int i = f + 1; i < L.length && i <= f + 3; i++)
            sb.append(em(L[i])).append(" ").append(L[i]).append("\n").append(T[i].substring(0, 5)).append(" · каб. ").append(ROOM).append("\n\n");
        if (sb.length() == 0) sb.append("Это последний урок");
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.w);
        v.setTextViewText(R.id.lbl, head);
        v.setTextViewText(R.id.ic, em(L[f]));
        v.setTextViewText(R.id.nm, L[f]);
        v.setTextViewText(R.id.tl, T[f].replace("-", "–") + " · каб. " + ROOM);
        v.setTextViewText(R.id.left, left);
        v.setTextViewText(R.id.nx, sb.toString().trim());
        v.setTextViewText(R.id.sh, sh + " смена (нажми)");
        v.setOnClickPendingIntent(R.id.sh, pi(c, TOGGLE));
        am.updateAppWidget(ids, v);
        AlarmManager al = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        al.setAndAllowWhileIdle(AlarmManager.RTC, System.currentTimeMillis() + 5 * 60 * 1000, pi(c, TICK));
    }
}
