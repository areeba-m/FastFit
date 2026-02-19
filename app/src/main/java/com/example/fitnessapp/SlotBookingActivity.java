package com.example.fitnessapp;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class SlotBookingActivity extends AppCompatActivity {

    private String workoutName;
    private boolean morningSelected = false;
    private boolean afternoonSelected = false;
    private boolean eveningSelected = false;

    private TextView tvWorkoutName, tvMorning, tvAfternoon, tvEvening, tvSelectedCount;
    private Button btnProceedNutrition, btnConfirmWorkout;
    private Drawable red_bg, gray_bg;
    private int white, gray;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_slot_booking);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        init();
        workoutName = getIntent().getStringExtra("workout_name");
        tvWorkoutName.setText(workoutName);
        setClickListeners();
        updateUI();

    }

    void init(){
        tvMorning = findViewById(R.id.tvMorning);
        tvAfternoon = findViewById(R.id.tvAfternoon);
        tvEvening = findViewById(R.id.tvEvening);
        tvSelectedCount = findViewById(R.id.tvSelectedCount);
        btnProceedNutrition = findViewById(R.id.btnProceedNutrition);
        btnConfirmWorkout = findViewById(R.id.btnConfirmWorkout);
        tvWorkoutName = findViewById(R.id.tvWorkoutName);
        red_bg = ContextCompat.getDrawable(this, R.drawable.red_button_bg);
        gray_bg = ContextCompat.getDrawable(this, R.drawable.disabled_gray_button_bg);
        white = ContextCompat.getColor(this, R.color.white);
        gray = ContextCompat.getColor(this, R.color.gray_text_disabled);
    }

    private void setClickListeners(){
        tvMorning.setOnClickListener(v -> toggleSlot("Morning"));
        tvAfternoon.setOnClickListener(v -> toggleSlot("Afternoon"));
        tvEvening.setOnClickListener(v -> toggleSlot("Evening"));

        btnProceedNutrition.setOnClickListener(v -> {
            if (!anySlotSelected()) {
                Toast.makeText(this, "Please select at least one slot.", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(SlotBookingActivity.this, NutritionActivity.class);
            intent.putExtra("workout_name", workoutName);
            intent.putExtra("selected_slots", getSelectedSlots());
            startActivity(intent);
        });

        btnConfirmWorkout.setOnClickListener(v -> {
            if (!anySlotSelected()) {
                Toast.makeText(this, "Please select at least one slot.", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(SlotBookingActivity.this, WorkoutSummaryActivity.class);
            intent.putExtra("workout_name", workoutName);
            intent.putExtra("selected_slots", getSelectedSlots());
            intent.putExtra("nutrition_total", 0.0);
            startActivity(intent);
        });

    }
    private void toggleSlot(String slot) {
        switch (slot) {
            case "Morning":
                morningSelected = !morningSelected;
                break;
            case "Afternoon":
                afternoonSelected = !afternoonSelected;
                break;
            case "Evening":
                eveningSelected = !eveningSelected;
                break;
        }
        updateUI();
    }

    private void updateUI() {
        updateSlotView(tvMorning, morningSelected);
        updateSlotView(tvAfternoon, afternoonSelected);
        updateSlotView(tvEvening, eveningSelected);

        int count = (morningSelected ? 1 : 0) + (afternoonSelected ? 1 : 0) + (eveningSelected ? 1 : 0);
        tvSelectedCount.setText("Selected Slots: " + count);

        boolean hasSelection = anySlotSelected();
        btnProceedNutrition.setEnabled(hasSelection);
        btnProceedNutrition.setAlpha(hasSelection ? 1.0f : 0.5f);
        btnProceedNutrition.setBackground(hasSelection? red_bg : gray_bg);
        btnProceedNutrition.setTextColor(hasSelection? white : gray);
    }

    private void updateSlotView(TextView tv, boolean selected) {
        tv.setSelected(selected);
        tv.setTextColor(selected
                ? getResources().getColor(R.color.white, null)
                : getResources().getColor(R.color.black, null));
    }

    private boolean anySlotSelected() {
        return morningSelected || afternoonSelected || eveningSelected;
    }

    private ArrayList<String> getSelectedSlots() {
        ArrayList<String> slots = new ArrayList<>();
        if (morningSelected) slots.add("Morning");
        if (afternoonSelected) slots.add("Afternoon");
        if (eveningSelected) slots.add("Evening");
        return slots;
    }

}