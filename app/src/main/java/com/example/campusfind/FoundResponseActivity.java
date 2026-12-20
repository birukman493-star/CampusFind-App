package com.example.campusfind;

import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.UUID;

public class FoundResponseActivity extends AppCompatActivity {

    private EditText etLocation, etDate, etDescription;

    private String itemName;
    private String reportId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_found_response);

        TextView tvItemName = findViewById(R.id.tv_found_item_name);

        etLocation = findViewById(R.id.et_found_location);
        etDate = findViewById(R.id.et_found_date);
        etDescription = findViewById(R.id.et_found_description);

        Button btnSubmit = findViewById(R.id.btn_submit_found_response);

        // Receive item information
        itemName = getIntent().getStringExtra("item_name");
        reportId = getIntent().getStringExtra("report_id");

        if (itemName == null) {
            itemName = "Unknown item";
        }

        tvItemName.setText("Item: " + itemName);

        btnSubmit.setOnClickListener(v -> submitResponse());
    }

    private void submitResponse() {

        String location = etLocation.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        // Check whether this is a real saved report
        if (reportId == null || reportId.isEmpty()) {

            Toast.makeText(this,
                    "This sample item cannot receive responses.",
                    Toast.LENGTH_LONG).show();

            return;
        }

        // Validate required fields
        if (location.isEmpty() || date.isEmpty()) {

            Toast.makeText(this,
                    "Please enter the location and date.",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        try {

            SharedPreferences preferences =
                    getSharedPreferences("CampusFindResponses", MODE_PRIVATE);

            String saved = preferences.getString("responses", "[]");

            JSONArray responses = new JSONArray(saved);

            JSONObject response = new JSONObject();

            // Generate unique response ID
            response.put("responseId", UUID.randomUUID().toString());

            // Connect response to the original Lost report
            response.put("reportId", reportId);

            response.put("itemName", itemName);
            response.put("foundLocation", location);
            response.put("foundDate", date);
            response.put("description", description);

            // Initial response status
            response.put("status", "PENDING");

            response.put("submittedAt", System.currentTimeMillis());

            responses.put(response);

            // Save response
            boolean success = preferences.edit()
                    .putString("responses", responses.toString())
                    .commit();

            if (success) {

                Toast.makeText(this,
                        "Your response was submitted successfully.",
                        Toast.LENGTH_LONG).show();

                finish();

            } else {

                Toast.makeText(this,
                        "Unable to save your response.",
                        Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {

            e.printStackTrace();

            Toast.makeText(this,
                    "Unable to submit response.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
