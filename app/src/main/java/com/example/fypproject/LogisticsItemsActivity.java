package com.example.fypproject;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.TextView;

public class LogisticsItemsActivity extends AppCompatActivity {

    ListView listItems;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logistics_items);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        listItems = findViewById(R.id.listItems);

        String category = getIntent().getStringExtra("category");

        String[] items = getItemsByCategory(category);

        TextView txtTitle = findViewById(R.id.txtTitle);
        txtTitle.setText(category);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_list_item_1,
                        items);

        listItems.setAdapter(adapter);

        listItems.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem =
                    parent.getItemAtPosition(position).toString();

            Toast.makeText(this,
                    selectedItem,
                    Toast.LENGTH_SHORT).show();
        });
    }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
    private String[] getItemsByCategory(String category) {

        if (category == null) {
            return new String[]{};
        }

        if (category.equals("Emergency Equipment")) {

            return new String[]{
                    "Drones",
                    "Thermal Cameras",
                    "Surveillance Cameras",
                    "Night Vision Devices",
                    "Weather Sensors",
                    "Seismic Sensors",
                    "Torches"
            };

        } else if (category.equals("Medical Supplies")) {

            return new String[]{
                    "First Aid Kit",
                    "Bandages",
                    "Pain Killers",
                    "Emergency Injection",
                    "Drips",
                    "Oxygen Cylinders",
                    "Stretchers",
                    "Ambulance Kits"
            };

        } else if (category.equals("Rescue Equipment")) {

            return new String[]{
                    "Fire Extinguishers",
                    "Hydraulic Cutters",
                    "Rescue Ropes & Harnesses",
                    "Lifting Jacks",
                    "Ladders",
                    "Axes & Rescue Tools"
            };

        } else if (category.equals("Communication & Coordination")) {

            return new String[]{
                    "Military Radio",
                    "Satellite Phone",
                    "Headset",
                    "Signal Booster"
            };

        } else if (category.equals("Transportation")) {

            return new String[]{
                    "Ambulances",
                    "Rescue Vehicles",
                    "Fire Trucks",
                    "Boats",
                    "Fuel Vehicles"
            };

        } else if (category.equals("Energy Support")) {

            return new String[]{
                    "Petrol & Diesel Fuel",
                    "Fuel Cans",
                    "Generator",
                    "Battery Pack"
            };
        } else if (category.equals("Shelter & Relief Items")) {

            return new String[]{
                    "Tents",
                    "Blankets",
                    "Sleeping Bags",
                    "Temporary Beds",
                    "Clothes"
            };
        } else if (category.equals("Food & Water Supplies")) {

            return new String[]{
                    "Drinking Water Bottles",
                    "Food Packs",
                    "Dry Food",
                    "Ready-to-Eat Meals"
            };
        } else if (category.equals("Safety & Protection Gear")) {

            return new String[]{
                    "Helmets",
                    "Gloves",
                    "Safety Jackets",
                    "Masks"
            };
        } else if (category.equals("Vehicle Breakdown Support")) {

            return new String[]{
                    "Tool Kits",
                    "Spare Tires",
                    "Jump Starter Kits",
                    "Repair Equipment"
            };
        }
        else {

            return new String[]{};
        }
    }
}