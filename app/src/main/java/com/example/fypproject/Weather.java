package com.example.fypproject;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.example.fypproject.R;
import com.example.fypproject.cloudFragment;
import com.example.fypproject.tempFragment;
import com.example.fypproject.windFragment;

public class Weather extends AppCompatActivity {

    Button btnClouds, btnTemp, btnWind;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        btnClouds = findViewById(R.id.btnClouds);
        btnTemp = findViewById(R.id.btnTemp);
        btnWind = findViewById(R.id.btnWind);

        loadFragment(new cloudFragment());

        btnClouds.setOnClickListener(v ->
                loadFragment(new cloudFragment()));

        btnTemp.setOnClickListener(v ->
                loadFragment(new tempFragment()));

        btnWind.setOnClickListener(v ->
                loadFragment(new windFragment()));
    }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}