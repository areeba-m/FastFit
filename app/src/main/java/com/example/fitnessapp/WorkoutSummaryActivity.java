package com.example.fitnessapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class WorkoutSummaryActivity extends AppCompatActivity {

    private static final int SMS_PERMISSION_REQUEST = 101;
    private static final String HARDCODED_PHONE = "+923214859895";

    private String workoutName;
    private ArrayList<String> selectedSlots;
    private double nutritionTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_workout_summary);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        workoutName    = getIntent().getStringExtra("workout_name");
        selectedSlots  = getIntent().getStringArrayListExtra("selected_slots");
        nutritionTotal = getIntent().getDoubleExtra("nutrition_total", 0.0);

        // Validate data
        if (workoutName == null || workoutName.isEmpty()) {
            Toast.makeText(this, "Error: Missing workout data.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Populate summary fields
        TextView tvWorkout = findViewById(R.id.tvSummaryWorkout);
        TextView tvSlots = findViewById(R.id.tvSummarySlots);
        TextView tvNutrition = findViewById(R.id.tvSummaryNutrition);
        TextView tvTotal = findViewById(R.id.tvSummaryTotal);

        tvWorkout.setText(workoutName);
        tvSlots.setText(selectedSlots != null && !selectedSlots.isEmpty()
                ? String.join(", ", selectedSlots) : "None");
        tvNutrition.setText(String.format("$%.2f", nutritionTotal));
        tvTotal.setText(String.format("$%.2f", nutritionTotal));

        // Send Plan (implicit intent - share)
        Button btnSendPlan = findViewById(R.id.btnSendPlan);
        btnSendPlan.setOnClickListener(v -> sharePlan());

        // Send SMS
        Button btnSendSMS = findViewById(R.id.btnSendSMS);
        btnSendSMS.setOnClickListener(v -> checkAndSendSms());
    }

    private String buildSummaryText() {
        String slots = (selectedSlots != null && !selectedSlots.isEmpty())
                ? String.join(", ", selectedSlots) : "None";
        return "FASTFit Workout Plan\n" +
                "Workout: " + workoutName + "\n" +
                "Slots: " + slots + "\n" +
                "Nutrition Total: $" + String.format("%.2f", nutritionTotal);
    }

    private void sharePlan() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "My FASTFit Workout Plan");
        shareIntent.putExtra(Intent.EXTRA_TEXT, buildSummaryText());
        startActivity(Intent.createChooser(shareIntent, "Share via"));
    }

    private void checkAndSendSms() {
        if (workoutName == null || selectedSlots == null) {
            Toast.makeText(this, "Cannot send SMS: missing data.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_REQUEST);
        } else {
            sendSms();
        }
    }

    private void sendSms() {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(HARDCODED_PHONE, null, buildSummaryText(), null, null);
            Toast.makeText(this, "SMS sent successfully!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to send SMS: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendSms();
            } else {
                Toast.makeText(this, "SMS permission denied.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}