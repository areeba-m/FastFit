package com.example.fitnessapp;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class NutritionActivity extends AppCompatActivity {

    // Nutrition item data
    private final String[] itemNames   = {"Protein Shake", "Energy Bar", "Salad", "Juice"};
    private final double[] itemPrices  = {8.99, 3.49, 6.99, 4.00};
    private final int[]    quantities  = {0, 0, 0, 0};

    // Root IDs for include tags
    private final int[] includeIds = {
            R.id.itemProteinShake,
            R.id.itemEnergyBar,
            R.id.itemSalad,
            R.id.itemJuice
    };
    private final int[] includeImages = {
            R.drawable.protein_shake,
            R.drawable.energy_bar,
            R.drawable.salad,
            R.drawable.juice
    };

    private TextView tvTotal;
    private String workoutName;
    private ArrayList<String> selectedSlots;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_nutrition);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        workoutName   = getIntent().getStringExtra("workout_name");
        selectedSlots = getIntent().getStringArrayListExtra("selected_slots");

        tvTotal = findViewById(R.id.tvTotal);

        // Set up each nutrition item
        for (int i = 0; i < 4; i++) {
            final int index = i;
            android.view.View itemView = findViewById(includeIds[i]);

            ImageView ivNutritionImage = itemView.findViewById(R.id.ivNutritionImage);
            TextView tvName  = itemView.findViewById(R.id.tvNutritionName);
            TextView tvPrice = itemView.findViewById(R.id.tvNutritionPrice);
            TextView tvQty   = itemView.findViewById(R.id.tvQuantity);
            Button btnPlus = itemView.findViewById(R.id.btnPlus);
            Button btnMinus= itemView.findViewById(R.id.btnMinus);

            ivNutritionImage.setBackground(ContextCompat.getDrawable(this, includeImages[i]));
            tvName.setText(itemNames[i]);
            tvPrice.setText(String.format("$%.2f", itemPrices[i]));
            tvQty.setText("0");

            btnPlus.setOnClickListener(v -> {
                btnMinus.setEnabled(true);
                quantities[index]++;
                tvQty.setText(String.valueOf(quantities[index]));
                updateTotal();
            });

            btnMinus.setOnClickListener(v -> {
                if (quantities[index] > 0) {
                    quantities[index]--;
                    tvQty.setText(String.valueOf(quantities[index]));
                    updateTotal();
                }
                else
                    btnMinus.setEnabled(false);
            });
        }

        updateTotal();

        Button btnConfirm = findViewById(R.id.btnConfirm);
        btnConfirm.setOnClickListener(v -> {
            double total = calculateTotal();
            Intent intent = new Intent(NutritionActivity.this, WorkoutSummaryActivity.class);
            intent.putExtra("workout_name", workoutName);
            intent.putExtra("selected_slots", selectedSlots);
            intent.putExtra("nutrition_total", total);
            startActivity(intent);
        });
    }

    private double calculateTotal() {
        double total = 0;
        for (int i = 0; i < 4; i++) {
            total += quantities[i] * itemPrices[i];
        }
        return total;
    }

    private void updateTotal() {
        double total = calculateTotal();
        tvTotal.setText(String.format("Total: $%.2f", total));
    }
}