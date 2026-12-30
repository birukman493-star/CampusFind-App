package com.example.campusfind;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.UUID;

public class NotificationStorage {
    private static final String PREF_NAME = "CampusFindNotifications";
    private static final String KEY_NOTIFICATIONS = "notifications";

    public static void addNotification(Context context, String userId, String title, String message, String type) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY_NOTIFICATIONS, "[]"));

            JSONObject notif = new JSONObject();
            notif.put("notificationId", UUID.randomUUID().toString());
            notif.put("userId", userId);
            notif.put("title", title);
            notif.put("message", message);
            notif.put("type", type);
            notif.put("timestamp", System.currentTimeMillis());
            notif.put("isRead", false);

            array.put(notif);
            prefs.edit().putString(KEY_NOTIFICATIONS, array.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static JSONArray getNotificationsForUser(Context context, String userId) {
        JSONArray result = new JSONArray();
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY_NOTIFICATIONS, "[]"));
            for (int i = array.length() - 1; i >= 0; i--) {
                JSONObject n = array.optJSONObject(i);
                if (n != null && (userId.equals(n.optString("userId")) || "all".equals(n.optString("userId")))) {
                    result.put(n);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    public static int getUnreadCount(Context context, String userId) {
        int count = 0;
        try {
            JSONArray array = getNotificationsForUser(context, userId);
            for (int i = 0; i < array.length(); i++) {
                JSONObject n = array.optJSONObject(i);
                if (n != null && !n.optBoolean("isRead", false)) {
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return count;
    }

    public static void markAllAsRead(Context context, String userId) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY_NOTIFICATIONS, "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject n = array.optJSONObject(i);
                if (n != null && (userId.equals(n.optString("userId")) || "all".equals(n.optString("userId")))) {
                    n.put("isRead", true);
                }
            }
            prefs.edit().putString(KEY_NOTIFICATIONS, array.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
