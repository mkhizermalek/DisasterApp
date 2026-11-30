package com.example.fypproject;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.GridView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LogisticsCategoryActivity extends AppCompatActivity {

    GridView gridCategories;

    String[] categories = {
            "Emergency Equipment",
            "Medical Supplies",
            "Rescue Equipment",
            "Communication & Coordination",
            "Transportation",
            "Energy Support",
            "Shelter & Relief Items",
            "Food & Water Supplies",
            "Safety & Protection Gear",
            "Vehicle Breakdown Support"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_logistics_category);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        gridCategories = findViewById(R.id.gridCategories);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_list_item_1,
                        categories);

        gridCategories.setAdapter(adapter);

        gridCategories.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                String selectedCategory = categories[position];

                Toast.makeText(LogisticsCategoryActivity.this,
                        selectedCategory,
                        Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(
                        LogisticsCategoryActivity.this,
                        LogisticsItemsActivity.class
                );
                intent.putExtra("category", selectedCategory);
                startActivity(intent);
            }
        });


    }
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // go back
        return true;
    }
}