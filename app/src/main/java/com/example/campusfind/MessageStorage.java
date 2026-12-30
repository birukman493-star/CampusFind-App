package com.example.campusfind;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.UUID;

public class MessageStorage {
    private static final String PREF_NAME = "CampusFindMessages";
    private static final String KEY_MESSAGES = "messages";

    public static void sendMessage(Context context, String senderId, String senderName, String receiverId, String receiverName, String text) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY_MESSAGES, "[]"));

            JSONObject msg = new JSONObject();
            msg.put("messageId", UUID.randomUUID().toString());
            msg.put("senderId", senderId);
            msg.put("senderName", senderName);
            msg.put("receiverId", receiverId);
            msg.put("receiverName", receiverName);
            msg.put("text", text);
            msg.put("timestamp", System.currentTimeMillis());
            msg.put("isRead", false);

            array.put(msg);
            prefs.edit().putString(KEY_MESSAGES, array.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static JSONArray getMessagesBetween(Context context, String userId1, String userId2) {
        JSONArray result = new JSONArray();
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY_MESSAGES, "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject m = array.optJSONObject(i);
                if (m != null) {
                    String sId = m.optString("senderId");
                    String rId = m.optString("receiverId");
                    if ((userId1.equals(sId) && userId2.equals(rId)) || (userId1.equals(rId) && userId2.equals(sId))) {
                        result.put(m);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    public static JSONArray getConversationsForUser(Context context, String userId) {
        // Returns unique partner contacts/conversations
        JSONArray list = new JSONArray();
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY_MESSAGES, "[]"));
            // Find unique partner IDs
            org.json.JSONObject partners = new org.json.JSONObject();
            for (int i = array.length() - 1; i >= 0; i--) {
                JSONObject m = array.optJSONObject(i);
                if (m != null) {
                    String sId = m.optString("senderId");
                    String rId = m.optString("receiverId");
                    String partnerId = userId.equals(sId) ? rId : (userId.equals(rId) ? sId : null);
                    String partnerName = userId.equals(sId) ? m.optString("receiverName") : m.optString("senderName");
                    if (partnerId != null && !partners.has(partnerId)) {
                        partners.put(partnerId, true);
                        JSONObject conv = new JSONObject();
                        conv.put("partnerId", partnerId);
                        conv.put("partnerName", partnerName);
                        conv.put("lastMessage", m.optString("text"));
                        conv.put("timestamp", m.optLong("timestamp"));
                        list.put(conv);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static int getUnreadMessageCount(Context context, String userId) {
        int count = 0;
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY_MESSAGES, "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject m = array.optJSONObject(i);
                if (m != null && userId.equals(m.optString("receiverId")) && !m.optBoolean("isRead", false)) {
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return count;
    }
}
