package com.example.fypproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class Logistics extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_logistics);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        Button btn = findViewById(R.id.btnOpenCategory);

        btn.setOnClickListener(v -> {
            Intent intent = new Intent(Logistics.this,
                    LogisticsCategoryActivity.class);
            startActivity(intent);
        });





    }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}