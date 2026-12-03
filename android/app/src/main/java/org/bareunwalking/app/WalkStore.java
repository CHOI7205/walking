package org.bareunwalking.app;

import android.content.SharedPreferences;
import android.os.SystemClock;
import org.json.JSONArray;
import org.json.JSONObject;
import java.time.LocalDate;
import java.util.Locale;

final class WalkStore {
    private final SharedPreferences prefs;
    WalkStore(SharedPreferences prefs) { this.prefs = prefs; }
    boolean isRunning() { return prefs.getLong("start", -1) >= 0 && validBoot(); }
    private boolean validBoot() {
        long boot = System.currentTimeMillis() - SystemClock.elapsedRealtime();
        return Math.abs(boot - prefs.getLong("boot", boot)) < 120000;
    }
    long elapsedMs() {
        long saved = prefs.getLong("elapsed", 0);
        if (!isRunning()) return saved;
        return saved + Math.max(0, SystemClock.elapsedRealtime() - prefs.getLong("start", 0));
    }
    void start() {
        if (isRunning()) return;
        prefs.edit().putLong("start", SystemClock.elapsedRealtime())
            .putLong("boot", System.currentTimeMillis() - SystemClock.elapsedRealtime()).apply();
    }
    void pause() { long elapsed = elapsedMs(); prefs.edit().putLong("elapsed", elapsed).remove("start").apply(); }
    JSONArray history() { try { return new JSONArray(prefs.getString("history", "[]")); } catch (Exception e) { return new JSONArray(); } }
    void save() {
        long seconds = elapsedMs() / 1000;
        if (seconds < 1) return;
        JSONArray previous = history(), next = new JSONArray();
        try {
            JSONObject entry = new JSONObject();
            entry.put("date", LocalDate.now().toString()); entry.put("seconds", seconds);
            next.put(entry);
            for (int i=0; i<Math.min(99, previous.length()); i++) next.put(previous.get(i));
        } catch (Exception ignored) { return; }
        prefs.edit().putString("history", next.toString()).putLong("elapsed",0).remove("start").apply();
    }
    void clearHistory() { prefs.edit().remove("history").apply(); }
    static String duration(long millis) {
        long seconds = Math.max(0,millis/1000);
        return String.format(Locale.ROOT,"%02d:%02d:%02d",seconds/3600,(seconds/60)%60,seconds%60);
    }
}
