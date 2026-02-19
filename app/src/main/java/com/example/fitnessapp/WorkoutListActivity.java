package com.example.fitnessapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class WorkoutListActivity extends AppCompatActivity {

    private static final String URL_LEG_PRESS    = "https://www.youtube.com/watch?v=GvRgijoJ2xY";
    private static final String URL_LAT_PRESS = "https://www.youtube.com/watch?v=CAwf7n6Luuc";
    private static final String URL_CHEST_PRESS  = "https://www.youtube.com/watch?v=xUm0BiZCX0Y";

    Button btnBookLegPress, btnBookLatPress, btnBookChestPress,
    btnWatchLegPress, btnWatchLatPress, btnWatchChestPress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_workout_list);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        init();
        setBtnCLickListeners();
    }

    private void init(){
        btnBookLegPress = findViewById(R.id.btnBookLegPress);
        btnBookLatPress = findViewById(R.id.btnBookLatPress);
        btnBookChestPress = findViewById(R.id.btnBookChestPress);
        btnWatchLegPress = findViewById(R.id.btnWatchLegPress);
        btnWatchLatPress = findViewById(R.id.btnWatchLatPress);
        btnWatchChestPress = findViewById(R.id.btnWatchChestPress);
    }

    private void setBtnCLickListeners(){
        btnBookLegPress.setOnClickListener((v)->bookSlot("Leg Press"));
        btnBookLatPress.setOnClickListener((v)->bookSlot("Lat Pulldown"));
        btnBookChestPress.setOnClickListener((v)->bookSlot("Chest Press"));

        btnWatchLegPress.setOnClickListener((v)->watchTutorial(URL_LEG_PRESS));
        btnWatchLatPress.setOnClickListener((v)->watchTutorial(URL_LAT_PRESS));
        btnWatchChestPress.setOnClickListener((v)->watchTutorial(URL_CHEST_PRESS));
    }

    private void bookSlot(String workoutName){
        Intent intent = new Intent(WorkoutListActivity.this, SlotBookingActivity.class);
        intent.putExtra("workout_name", workoutName);
        startActivity(intent);
    }

    private void watchTutorial(String url){
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse(url));
        startActivity(intent);
    }
}