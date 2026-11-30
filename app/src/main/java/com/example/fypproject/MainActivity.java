package com.example.fypproject;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.example.fypproject.Earthquake;
import com.example.fypproject.R;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        open(R.id.Earthquake, Earthquake.class);
        open(R.id.Weather, Weather.class);
        open(R.id.Logistics, Logistics.class);
        open(R.id.ObjectDetect, ObjectDetection.class);
    }

    private void open(int id, Class<?> cls) {
        findViewById(id).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, cls)));
    }
}
