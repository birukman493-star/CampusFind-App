package com.example.campusfind;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NotificationsActivity extends AppCompatActivity {
    private ImageView btnBack;
    private LinearLayout container;
    private String currentUserId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        btnBack = findViewById(R.id.btn_back_notifications);
        container = findViewById(R.id.layout_notifications_container);

        btnBack.setOnClickListener(v -> finish());

        SharedPreferences prefs = getSharedPreferences("CampusFindSession", Context.MODE_PRIVATE);
        currentUserId = prefs.getString("currentUserId", "");

        NotificationStorage.markAllAsRead(this, currentUserId);
        loadNotifications();
    }

    private void loadNotifications() {
        container.removeAllViews();
        JSONArray notifs = NotificationStorage.getNotificationsForUser(this, currentUserId);

        if (notifs.length() == 0) {
            TextView empty = new TextView(this);
            empty.setText("No notifications yet.");
            empty.setTextColor(Color.rgb(113, 128, 150));
            empty.setTextSize(15);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, 80, 0, 0);
            container.addView(empty);
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy · hh:mm a", Locale.getDefault());

        for (int i = 0; i < notifs.length(); i++) {
            JSONObject n = notifs.optJSONObject(i);
            if (n == null) continue;

            String title = n.optString("title", "Notification");
            String message = n.optString("message", "");
            long time = n.optLong("timestamp", System.currentTimeMillis());

            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cp.setMargins(0, 0, 0, 12);
            card.setLayoutParams(cp);
            card.setRadius(16);
            card.setCardElevation(2);
            card.setCardBackgroundColor(Color.WHITE);
            card.setStrokeWidth(1);
            card.setStrokeColor(Color.rgb(220, 230, 245));

            LinearLayout content = new LinearLayout(this);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(16, 16, 16, 16);

            TextView tvTitle = new TextView(this);
            tvTitle.setText(title);
            tvTitle.setTextColor(Color.rgb(18, 63, 122));
            tvTitle.setTextSize(16);
            tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            content.addView(tvTitle);

            TextView tvMsg = new TextView(this);
            tvMsg.setText(message);
            tvMsg.setTextSize(14);
            tvMsg.setTextColor(Color.rgb(45, 55, 75));
            tvMsg.setPadding(0, 6, 0, 8);
            content.addView(tvMsg);

            TextView tvTime = new TextView(this);
            tvTime.setText(sdf.format(new Date(time)));
            tvTime.setTextSize(11);
            tvTime.setTextColor(Color.rgb(130, 144, 162));
            content.addView(tvTime);

            card.addView(content);
            container.addView(card);
        }
    }
}
