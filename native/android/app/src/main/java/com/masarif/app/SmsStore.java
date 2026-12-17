package com.masarif.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

/** Persists incoming bank SMS until the web app imports them. */
public class SmsStore {
    private static final String PREFS = "masarif_sms";
    private static final String KEY_PENDING = "pending";
    private static final String KEY_SENDERS = "senders";
    private static final Object LOCK = new Object();

    public static String getSenders(Context c) {
        return prefs(c).getString(KEY_SENDERS, "barq,\u0628\u0631\u0642");
    }

    public static void setSenders(Context c, String s) {
        prefs(c).edit().putString(KEY_SENDERS, s == null ? "" : s).apply();
    }

    public static boolean senderMatches(Context c, String sender) {
        String filter = getSenders(c).trim();
        if (filter.isEmpty()) return true;
        String s = sender == null ? "" : sender.toLowerCase();
        for (String part : filter.split("[,\u060c;]")) {
            String p = part.trim().toLowerCase();
            if (!p.isEmpty() && s.contains(p)) return true;
        }
        return false;
    }

    public static void add(Context c, String sender, String body, long ts) {
        synchronized (LOCK) {
            try {
                JSONArray arr = new JSONArray(prefs(c).getString(KEY_PENDING, "[]"));
                JSONObject o = new JSONObject();
                o.put("id", ts + "-" + Math.abs((sender + body).hashCode()));
                o.put("sender", sender);
                o.put("body", body);
                o.put("ts", ts);
                arr.put(o);
                prefs(c).edit().putString(KEY_PENDING, arr.toString()).apply();
            } catch (Exception ignored) {
            }
        }
    }

    public static JSONArray getPending(Context c) {
        synchronized (LOCK) {
            try {
                return new JSONArray(prefs(c).getString(KEY_PENDING, "[]"));
            } catch (Exception e) {
                return new JSONArray();
            }
        }
    }

    public static void clear(Context c, JSONArray ids) {
        synchronized (LOCK) {
            try {
                java.util.HashSet<String> drop = new java.util.HashSet<>();
                for (int i = 0; i < ids.length(); i++) drop.add(ids.getString(i));
                JSONArray arr = new JSONArray(prefs(c).getString(KEY_PENDING, "[]"));
                JSONArray keep = new JSONArray();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    if (!drop.contains(o.getString("id"))) keep.put(o);
                }
                prefs(c).edit().putString(KEY_PENDING, keep.toString()).apply();
            } catch (Exception ignored) {
            }
        }
    }

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
