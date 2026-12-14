package com.tingche.alert;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * 配置存取：号码前缀、关键词、监控开关、音量、震动、免打扰时段。
 * 全部存在 SharedPreferences，App 内即可调整，无需重新打包。
 */
public class ConfigStore {

    private static final String PREFS = "tingche_prefs";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_PREFIX = "number_prefix";
    private static final String KEY_KEYWORDS = "keywords";
    private static final String KEY_VOLUME = "volume";
    private static final String KEY_VIBRATE = "vibrate";
    private static final String KEY_DND_ENABLED = "dnd_enabled";
    private static final String KEY_DND_START = "dnd_start";
    private static final String KEY_DND_END = "dnd_end";

    public static final String DEFAULT_PREFIX = "12123";
    public static final String DEFAULT_KEYWORDS = "未按规定停放\n立即驶离\n违法停车\n违停";
    public static final int DEFAULT_VOLUME = 100;
    public static final String DEFAULT_DND_START = "22:00";
    public static final String DEFAULT_DND_END = "07:00";

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ---------- 监控总开关 ----------
    public static boolean isEnabled(Context c) {
        return prefs(c).getBoolean(KEY_ENABLED, true);
    }

    public static void setEnabled(Context c, boolean enabled) {
        prefs(c).edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    // ---------- 号码前缀 ----------
    public static String getNumberPrefix(Context c) {
        String p = prefs(c).getString(KEY_PREFIX, DEFAULT_PREFIX);
        return p == null ? "" : p.trim();
    }

    // ---------- 关键词 ----------
    public static String getKeywordsRaw(Context c) {
        String k = prefs(c).getString(KEY_KEYWORDS, DEFAULT_KEYWORDS);
        return k == null ? "" : k;
    }

    public static List<String> getKeywords(Context c) {
        List<String> list = new ArrayList<>();
        String raw = getKeywordsRaw(c);
        if (raw.isEmpty()) return list;
        String[] parts = raw.split("[\\n|,，;；]+");
        for (String p : parts) {
            String t = p.trim();
            if (!t.isEmpty()) list.add(t);
        }
        return list;
    }

    // ---------- 音量（0-100） ----------
    public static int getVolume(Context c) {
        int v = prefs(c).getInt(KEY_VOLUME, DEFAULT_VOLUME);
        if (v < 0) v = 0;
        if (v > 100) v = 100;
        return v;
    }

    public static void setVolume(Context c, int volume) {
        if (volume < 0) volume = 0;
        if (volume > 100) volume = 100;
        prefs(c).edit().putInt(KEY_VOLUME, volume).apply();
    }

    // ---------- 震动 ----------
    public static boolean isVibrateEnabled(Context c) {
        return prefs(c).getBoolean(KEY_VIBRATE, true);
    }

    public static void setVibrateEnabled(Context c, boolean enabled) {
        prefs(c).edit().putBoolean(KEY_VIBRATE, enabled).apply();
    }

    // ---------- 免打扰时段 ----------
    public static boolean isDndEnabled(Context c) {
        return prefs(c).getBoolean(KEY_DND_ENABLED, false);
    }

    public static String getDndStart(Context c) {
        String s = prefs(c).getString(KEY_DND_START, DEFAULT_DND_START);
        return s == null ? DEFAULT_DND_START : s;
    }

    public static String getDndEnd(Context c) {
        String s = prefs(c).getString(KEY_DND_END, DEFAULT_DND_END);
        return s == null ? DEFAULT_DND_END : s;
    }

    public static void setDndConfig(Context c, boolean enabled, String start, String end) {
        prefs(c).edit()
                .putBoolean(KEY_DND_ENABLED, enabled)
                .putString(KEY_DND_START, start == null ? DEFAULT_DND_START : start.trim())
                .putString(KEY_DND_END, end == null ? DEFAULT_DND_END : end.trim())
                .apply();
    }

    /** 当前时间是否处于免打扰时段内（支持跨天，如 22:00 - 07:00） */
    public static boolean isInDnd(Context c) {
        if (!isDndEnabled(c)) return false;
        int start = parseMinutes(getDndStart(c));
        int end = parseMinutes(getDndEnd(c));
        if (start < 0 || end < 0 || start == end) return false;
        Calendar cal = Calendar.getInstance();
        int now = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
        if (start < end) {
            return now >= start && now < end;
        } else {
            return now >= start || now < end;
        }
    }

    private static int parseMinutes(String hhmm) {
        if (hhmm == null) return -1;
        String[] parts = hhmm.trim().split(":");
        if (parts.length != 2) return -1;
        try {
            int h = Integer.parseInt(parts[0].trim());
            int m = Integer.parseInt(parts[1].trim());
            if (h < 0 || h > 23 || m < 0 || m > 59) return -1;
            return h * 60 + m;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // ---------- 保存匹配规则 ----------
    public static void save(Context c, boolean enabled, String prefix, String keywordsRaw) {
        prefs(c).edit()
                .putBoolean(KEY_ENABLED, enabled)
                .putString(KEY_PREFIX, prefix == null ? "" : prefix.trim())
                .putString(KEY_KEYWORDS, keywordsRaw == null ? "" : keywordsRaw.trim())
                .apply();
    }
}
