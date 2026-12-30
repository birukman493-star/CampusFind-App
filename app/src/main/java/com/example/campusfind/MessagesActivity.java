package com.example.campusfind;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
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

public class MessagesActivity extends AppCompatActivity {
    private LinearLayout container;
    private String currentUserId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        ImageView btnBack = findViewById(R.id.btn_back_messages);
        container = findViewById(R.id.layout_conversations_container);

        btnBack.setOnClickListener(v -> finish());

        SharedPreferences prefs = getSharedPreferences("CampusFindSession", Context.MODE_PRIVATE);
        currentUserId = prefs.getString("currentUserId", "");
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadConversations();
    }

    private void loadConversations() {
        container.removeAllViews();
        JSONArray convs = MessageStorage.getConversationsForUser(this, currentUserId);

        if (convs.length() == 0) {
            TextView empty = new TextView(this);
            empty.setText("No messages yet. Start a conversation from item details or reports.");
            empty.setTextColor(Color.rgb(113, 128, 150));
            empty.setTextSize(14);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, 80, 0, 0);
            container.addView(empty);
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault());

        for (int i = 0; i < convs.length(); i++) {
            JSONObject c = convs.optJSONObject(i);
            if (c == null) continue;

            String partnerId = c.optString("partnerId");
            String partnerName = c.optString("partnerName", "User");
            String lastMsg = c.optString("lastMessage", "");
            long time = c.optLong("timestamp", System.currentTimeMillis());

            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cp.setMargins(0, 0, 0, 10);
            card.setLayoutParams(cp);
            card.setRadius(16);
            card.setCardElevation(2);
            card.setCardBackgroundColor(Color.WHITE);
            card.setStrokeWidth(1);
            card.setStrokeColor(Color.rgb(220, 230, 245));
            card.setClickable(true);
            card.setFocusable(true);

            LinearLayout content = new LinearLayout(this);
            content.setOrientation(LinearLayout.HORIZONTAL);
            content.setGravity(Gravity.CENTER_VERTICAL);
            content.setPadding(16, 16, 16, 16);

            // Avatar initial
            TextView avatar = new TextView(this);
            avatar.setText(partnerName.isEmpty() ? "U" : partnerName.substring(0, 1).toUpperCase(Locale.ROOT));
            avatar.setTextColor(Color.WHITE);
            avatar.setTextSize(16);
            avatar.setTypeface(null, android.graphics.Typeface.BOLD);
            avatar.setGravity(Gravity.CENTER);
            
            GradientDrawable avatarBg = new GradientDrawable();
            avatarBg.setColor(Color.rgb(18, 63, 122));
            avatarBg.setCornerRadius(40);
            avatar.setBackground(avatarBg);

            LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(44, 44);
            ap.setMarginEnd(14);
            content.addView(avatar, ap);

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            info.setLayoutParams(ip);

            TextView tvName = new TextView(this);
            tvName.setText(partnerName);
            tvName.setTextColor(Color.rgb(18, 63, 122));
            tvName.setTextSize(16);
            tvName.setTypeface(null, android.graphics.Typeface.BOLD);
            info.addView(tvName);

            TextView tvPreview = new TextView(this);
            tvPreview.setText(lastMsg);
            tvPreview.setTextSize(13);
            tvPreview.setTextColor(Color.rgb(82, 101, 126));
            tvPreview.setMaxLines(1);
            tvPreview.setPadding(0, 3, 0, 0);
            info.addView(tvPreview);

            content.addView(info);

            TextView tvTime = new TextView(this);
            tvTime.setText(sdf.format(new Date(time)));
            tvTime.setTextSize(11);
            tvTime.setTextColor(Color.rgb(130, 144, 162));
            content.addView(tvTime);

            card.addView(content);

            card.setOnClickListener(v -> {
                Intent intent = new Intent(MessagesActivity.this, ChatActivity.class);
                intent.putExtra("partnerId", partnerId);
                intent.putExtra("partnerName", partnerName);
                startActivity(intent);
                overridePendingTransition(0, 0);
            });

            container.addView(card);
        }
    }
}
