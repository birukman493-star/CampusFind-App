package com.example.campusfind;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ChatActivity extends AppCompatActivity {
    private LinearLayout messageContainer;
    private EditText etMessage;
    private ScrollView scrollView;
    private String currentUserId = "";
    private String currentUserName = "";
    private String partnerId = "";
    private String partnerName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        partnerId = getIntent().getStringExtra("partnerId");
        partnerName = getIntent().getStringExtra("partnerName");
        if (partnerName == null) partnerName = "Chat";

        TextView tvTitle = findViewById(R.id.tv_chat_title);
        tvTitle.setText(partnerName);

        ImageView btnBack = findViewById(R.id.btn_back_chat);
        btnBack.setOnClickListener(v -> finish());

        messageContainer = findViewById(R.id.layout_chat_messages);
        etMessage = findViewById(R.id.et_chat_message);
        MaterialButton btnSend = findViewById(R.id.btn_send_message);
        scrollView = findViewById(R.id.sv_chat);

        SharedPreferences prefs = getSharedPreferences("CampusFindSession", Context.MODE_PRIVATE);
        currentUserId = prefs.getString("currentUserId", "");
        currentUserName = prefs.getString("currentUserName", "User");

        btnSend.setOnClickListener(v -> {
            String text = etMessage.getText().toString().trim();
            if (text.isEmpty()) return;

            MessageStorage.sendMessage(this, currentUserId, currentUserName, partnerId, partnerName, text);
            etMessage.setText("");
            loadMessages();
        });

        loadMessages();
    }

    private void loadMessages() {
        messageContainer.removeAllViews();
        JSONArray messages = MessageStorage.getMessagesBetween(this, currentUserId, partnerId);
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());

        for (int i = 0; i < messages.length(); i++) {
            JSONObject m = messages.optJSONObject(i);
            if (m == null) continue;

            String senderId = m.optString("senderId");
            String text = m.optString("text");
            long time = m.optLong("timestamp");

            boolean isMe = currentUserId.equals(senderId);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            rp.setMargins(0, 4, 0, 8);
            row.setLayoutParams(rp);
            row.setGravity(isMe ? Gravity.END : Gravity.START);

            TextView bubble = new TextView(this);
            bubble.setText(text);
            bubble.setTextSize(14);
            bubble.setTextColor(isMe ? Color.WHITE : Color.rgb(23, 43, 77));
            bubble.setPadding(16, 12, 16, 12);
            bubble.setMaxWidth(700);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(isMe ? Color.rgb(18, 63, 122) : Color.rgb(230, 238, 250));
            bg.setCornerRadius(16);
            bubble.setBackground(bg);

            row.addView(bubble);

            TextView tvTime = new TextView(this);
            tvTime.setText(sdf.format(new Date(time)));
            tvTime.setTextSize(10);
            tvTime.setTextColor(Color.rgb(130, 144, 162));
            tvTime.setPadding(4, 2, 4, 0);
            row.addView(tvTime);

            messageContainer.addView(row);
        }

        scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
}
