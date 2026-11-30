package com.example.fypproject;

import android.content.Intent;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class Earthquake extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private TextView txtStatus;

    private static final float SHAKE_THRESHOLD = 15f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_earthquake);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        txtStatus = findViewById(R.id.txtStatus);

        //  Sensor setup
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        //  See Demo
        TextView txtdemo = findViewById(R.id.seeDemo);
        txtdemo.setOnClickListener(v -> {
            Intent i = new Intent(Earthquake.this, EarthquakeDemo.class);
            startActivity(i);
        });


    }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
    @Override
    protected void onResume() {
        super.onResume();

        if (sensorManager != null && accelerometer != null) {
            sensorManager.registerListener(this, accelerometer,
                    SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            txtStatus.setText("Accelerometer not supported on this device");
            txtStatus.setTextColor(Color.RED);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (sensorManager != null && accelerometer != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        float acceleration = (float) Math.sqrt(x * x + y * y + z * z);

        if (acceleration > SHAKE_THRESHOLD) {
            txtStatus.setText("⚠ Possible Earthquake Detected!");
            txtStatus.setTextColor(Color.RED);
        } else {
            txtStatus.setText("Monitoring ground movement...");
            txtStatus.setTextColor(Color.BLACK);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}