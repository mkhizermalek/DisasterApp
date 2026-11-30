package com.example.fypproject;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

public class Surveillance extends AppCompatActivity {

    private TextView btnBack;
    private TextView screenTitle;

    private LinearLayout btnFirstAid;
    private LinearLayout btnFire;
    private LinearLayout btnWater;
    private LinearLayout btnWeather;
    private LinearLayout btnCamp;
    private LinearLayout btnTools;

    private LinearLayout moduleLayout;
    private LinearLayout detailLayout;
    private LinearLayout categoryTabs;
    private LinearLayout weatherPanel;

    private HorizontalScrollView tabsScroll;

    private ImageView detailImage;
    private TextView detailTitle;
    private TextView detailText;

    private TextView currentWeatherTitle;
    private TextView currentWeatherDetails;
    private TextView weatherUpdatedAt;
    private TextView btnRefreshWeather;

    private String currentMode = "modules";
    private String[] currentTabs = new String[0];

    private static final String WEATHER_URL =
            "https://api.open-meteo.com/v1/forecast"
                    + "?latitude=32.4945"
                    + "&longitude=74.5229"
                    + "&current=temperature_2m,relative_humidity_2m,"
                    + "apparent_temperature,precipitation,weather_code,"
                    + "wind_speed_10m"
                    + "&timezone=Asia%2FKarachi";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_surveillance);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        getWindow().setStatusBarColor(Color.parseColor("#6900D8"));
        getWindow().getDecorView().setSystemUiVisibility(0);

        btnBack = findViewById(R.id.btnBack);
        screenTitle = findViewById(R.id.screenTitle);

        btnFirstAid = findViewById(R.id.btnFirstAid);
        btnFire = findViewById(R.id.btnFire);
        btnWater = findViewById(R.id.btnWater);
        btnWeather = findViewById(R.id.btnWeather);
        btnCamp = findViewById(R.id.btnCamp);
        btnTools = findViewById(R.id.btnTools);

        moduleLayout = findViewById(R.id.moduleLayout);
        detailLayout = findViewById(R.id.detailLayout);
        categoryTabs = findViewById(R.id.categoryTabs);
        tabsScroll = findViewById(R.id.tabsScroll);
        weatherPanel = findViewById(R.id.weatherPanel);

        detailImage = findViewById(R.id.detailImage);
        detailTitle = findViewById(R.id.detailTitle);
        detailText = findViewById(R.id.detailText);

        currentWeatherTitle = findViewById(R.id.currentWeatherTitle);
        currentWeatherDetails = findViewById(R.id.currentWeatherDetails);
        weatherUpdatedAt = findViewById(R.id.weatherUpdatedAt);
        btnRefreshWeather = findViewById(R.id.btnRefreshWeather);

        setGradientBackground(
                findViewById(R.id.headerSection),
                "#6900D8",
                "#A00062"
        );
        setRoundedBackground(findViewById(R.id.contentPanel), "#F1EFF8", 28);
        setRoundedBackground(btnBack, "#55FFFFFF", 14);

        setModuleCardStyle(btnFirstAid, R.id.iconFirstAid);
        setModuleCardStyle(btnFire, R.id.iconFire);
        setModuleCardStyle(btnWater, R.id.iconWater);
        setModuleCardStyle(btnWeather, R.id.iconWeather);
        setModuleCardStyle(btnCamp, R.id.iconCamp);
        setModuleCardStyle(btnTools, R.id.iconTools);

        setRoundedBackground(weatherPanel, "#97005B", 22);
        setRoundedBackground(btnRefreshWeather, "#FFFFFF", 14);
        setRoundedBackground(detailImage, "#FFFFFF", 18);

        btnBack.setOnClickListener(v -> {
            if ("detail".equals(currentMode)) {
                showModules();
            } else {
                finish();
            }
        });

        btnFirstAid.setOnClickListener(v -> openFirstAid());
        btnFire.setOnClickListener(v -> openFire());
        btnWater.setOnClickListener(v -> openWater());
        btnWeather.setOnClickListener(v -> openWeather());
        btnCamp.setOnClickListener(v -> openCamp());
        btnTools.setOnClickListener(v -> openTools());

        btnRefreshWeather.setOnClickListener(v -> fetchCurrentWeather());
    }

    private void setModuleCardStyle(
            LinearLayout card,
            int iconId
    ) {
        setRoundedBackground(card, "#FFFFFF", 20);
        card.setElevation(dp(3));

        TextView icon = findViewById(iconId);
        setRoundedBackground(icon, "#F5C6E0", 40);
    }

    private void showModules() {
        currentMode = "modules";
        screenTitle.setText("Survival");

        moduleLayout.setVisibility(View.VISIBLE);
        tabsScroll.setVisibility(View.GONE);
        detailLayout.setVisibility(View.GONE);
        weatherPanel.setVisibility(View.GONE);
    }

    private void showDetail(
            String title,
            String[] tabs,
            String[] details,
            int[] images
    ) {
        currentMode = "detail";
        screenTitle.setText(title);

        moduleLayout.setVisibility(View.GONE);
        tabsScroll.setVisibility(View.VISIBLE);
        detailLayout.setVisibility(View.VISIBLE);
        weatherPanel.setVisibility(View.GONE);

        currentTabs = tabs;
        categoryTabs.removeAllViews();

        for (int i = 0; i < tabs.length; i++) {
            final int index = i;

            TextView tab = new TextView(this);
            tab.setText(tabs[i]);
            tab.setTextSize(14);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(dp(16), dp(11), dp(16), dp(11));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    dp(44)
            );
            params.setMargins(0, 0, dp(8), 0);
            tab.setLayoutParams(params);

            tab.setOnClickListener(v -> {
                detailTitle.setText(tabs[index]);
                detailText.setText(details[index]);
                detailImage.setImageResource(images[index]);
                updateTabStyles(index);
            });

            categoryTabs.addView(tab);
        }

        detailTitle.setText(tabs[0]);
        detailText.setText(details[0]);
        detailImage.setImageResource(images[0]);
        updateTabStyles(0);
    }

    private void updateTabStyles(int selectedIndex) {
        for (int i = 0; i < categoryTabs.getChildCount(); i++) {
            TextView tab = (TextView) categoryTabs.getChildAt(i);

            if (i == selectedIndex) {
                setRoundedBackground(tab, "#97005B", 16);
                tab.setTextColor(Color.WHITE);
            } else {
                setRoundedBackground(tab, "#FFFFFF", 16);
                tab.setTextColor(Color.parseColor("#97005B"));
            }
        }
    }

    private void openFirstAid() {
        String[] tabs = {
                "Recovery Position",
                "CPR",
                "Choking",
                "Diseases",
                "Equipment"
        };

        String[] details = {
                "Recovery Position:\n\n"
                        + "Use this when a person is unconscious but breathing.\n\n"
                        + "Step 1: Check if the area is safe.\n"
                        + "Step 2: Check breathing.\n"
                        + "Step 3: Turn the person gently onto their side.\n"
                        + "Step 4: Keep the airway open and call emergency help.",

                "CPR:\n\n"
                        + "Use CPR when a person is unconscious and not breathing normally.\n\n"
                        + "Step 1: Call emergency help.\n"
                        + "Step 2: Place hands in the center of the chest.\n"
                        + "Step 3: Push hard and fast.\n"
                        + "Step 4: Continue until help arrives.",

                "Choking:\n\n"
                        + "If a person cannot breathe, cough, or speak, act quickly.\n\n"
                        + "Call emergency help and follow age-appropriate first-aid guidance. "
                        + "Use abdominal thrusts only when appropriate and according to training.",

                "Diseases:\n\n"
                        + "During disasters, infections can spread quickly.\n\n"
                        + "Keep hands clean, drink safe water, avoid contaminated food, "
                        + "and seek medical help for concerning symptoms.",

                "First Aid Equipment:\n\n"
                        + "Useful items include bandages, antiseptic wipes, gloves, scissors, "
                        + "a CPR mask, thermometer, and emergency blanket."
        };

        int[] images = {
                R.drawable.first_aid_recovery,
                R.drawable.first_aid_cpr,
                R.drawable.first_aid_choking,
                R.drawable.first_aid_diseases,
                R.drawable.first_aid_equipment
        };

        showDetail("First Aid Kit", tabs, details, images);
    }

    private void openFire() {
        String[] tabs = {"Fire Safety"};

        String[] details = {
                "Fire Safety:\n\n"
                        + "Use fire only where it is permitted and safe.\n\n"
                        + "Keep flammable materials away, have a safe way to extinguish "
                        + "the fire, never leave it unattended, and fully extinguish it."
        };

        int[] images = {
                R.drawable.fire_making
        };

        showDetail("Fire Safety", tabs, details, images);
    }

    private void openWater() {
        String[] tabs = {
                "Sourcing",
                "Purification",
                "Practical Tips"
        };

        String[] details = {
                "Water Sourcing:\n\n"
                        + "Prefer sealed drinking water or verified relief supplies. "
                        + "Avoid floodwater and unknown water sources.",

                "Water Purification:\n\n"
                        + "Follow local public-health guidance for boiling, filtration, "
                        + "or approved disinfection methods. Some contaminants require "
                        + "special treatment.",

                "Practical Tips:\n\n"
                        + "Store drinking water in clean, covered containers. "
                        + "Keep treated water separate from untreated water."
        };

        int[] images = {
                R.drawable.water_sourcing,
                R.drawable.water_purification,
                R.drawable.water_tips
        };

        showDetail("Water Survival", tabs, details, images);
    }

    private void openWeather() {
        String[] tabs = {
                "Clouds",
                "Temperature",
                "Wind"
        };

        String[] details = {
                "Clouds:\n\n"
                        + "Dark, fast-moving clouds can accompany storms or heavy rain. "
                        + "Check official weather warnings.",

                "Temperature:\n\n"
                        + "Very high temperatures can cause heat-related illness. "
                        + "Cold conditions can also be dangerous. Follow local alerts "
                        + "and protect yourself from extreme weather.",

                "Wind:\n\n"
                        + "Strong winds can damage trees and weak structures. "
                        + "Stay away from damaged buildings and follow official instructions."
        };

        int[] images = {
                R.drawable.weather_clouds,
                R.drawable.weather_temperature,
                R.drawable.windy
        };

        showDetail("Weather Monitor", tabs, details, images);
        weatherPanel.setVisibility(View.VISIBLE);

        currentWeatherTitle.setText("Loading current weather...");
        currentWeatherDetails.setText("Connecting to weather service...");
        weatherUpdatedAt.setText("Data provided by Open-Meteo");

        fetchCurrentWeather();
    }

    private void fetchCurrentWeather() {
        currentWeatherTitle.setText("Loading current weather...");
        currentWeatherDetails.setText("Connecting to weather service...");

        new Thread(() -> {
            HttpURLConnection connection = null;

            try {
                URL url = new URL(WEATHER_URL);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int responseCode = connection.getResponseCode();

                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw new Exception("Weather service error: " + responseCode);
                }

                StringBuilder response = new StringBuilder();

                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream())
                )) {
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                }

                JSONObject json = new JSONObject(response.toString());
                JSONObject current = json.getJSONObject("current");

                double temperature = current.getDouble("temperature_2m");
                double feelsLike = current.getDouble("apparent_temperature");
                int humidity = current.getInt("relative_humidity_2m");
                double windSpeed = current.getDouble("wind_speed_10m");
                double rainfall = current.getDouble("precipitation");
                int weatherCode = current.getInt("weather_code");

                String title = String.format(
                        Locale.getDefault(),
                        "%.1f°C | %s",
                        temperature,
                        getWeatherCondition(weatherCode)
                );

                String details = String.format(
                        Locale.getDefault(),
                        "Feels like: %.1f°C\nHumidity: %d%%\n"
                                + "Wind speed: %.1f km/h\nPrecipitation: %.1f mm",
                        feelsLike,
                        humidity,
                        windSpeed,
                        rainfall
                );

                String updatedAt = "Weather observation: "
                        + current.optString("time", "Latest available data");

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    currentWeatherTitle.setText(title);
                    currentWeatherDetails.setText(details);
                    weatherUpdatedAt.setText(
                            updatedAt + "\nProvided by Open-Meteo"
                    );
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    currentWeatherTitle.setText("Weather unavailable");
                    currentWeatherDetails.setText(
                            "Could not load weather data.\n"
                                    + "Check your internet connection and tap Refresh Weather."
                    );
                    weatherUpdatedAt.setText("Weather service connection failed.");
                });
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }).start();
    }

    private String getWeatherCondition(int code) {
        if (code == 0) {
            return "Clear sky";
        }
        if (code == 1) {
            return "Mainly clear";
        }
        if (code == 2) {
            return "Partly cloudy";
        }
        if (code == 3) {
            return "Overcast";
        }
        if (code == 45 || code == 48) {
            return "Fog";
        }
        if (code >= 51 && code <= 57) {
            return "Drizzle";
        }
        if (code >= 61 && code <= 67) {
            return "Rain";
        }
        if (code >= 71 && code <= 77) {
            return "Snow";
        }
        if (code >= 80 && code <= 82) {
            return "Rain showers";
        }
        if (code == 85 || code == 86) {
            return "Snow showers";
        }
        if (code >= 95 && code <= 99) {
            return "Thunderstorm";
        }
        return "Unknown conditions";
    }

    private void openCamp() {
        String[] tabs = {
                "Natural Shelters",
                "Artificial Shelters",
                "Knots"
        };

        String[] details = {
                "Natural Shelters:\n\n"
                        + "Choose safe cover away from riverbanks, damaged buildings, "
                        + "unstable slopes, and other hazards.",

                "Artificial Shelters:\n\n"
                        + "Use suitable tents, blankets, and approved shelter materials. "
                        + "Keep the shelter dry, ventilated, and away from dangerous structures.",

                "Knots:\n\n"
                        + "Basic knots can help with shelter setup. Learn and practise "
                        + "appropriate knots under safe conditions."
        };

        int[] images = {
                R.drawable.camp_natural_shelter,
                R.drawable.camp_artificial_shelter,
                R.drawable.camp_knots
        };

        showDetail("Camp Safety", tabs, details, images);
    }

    private void openTools() {
        String[] tabs = {
                "Cold Weather",
                "Basic Tools",
                "Knife"
        };

        String[] details = {
                "Cold Weather:\n\n"
                        + "Wear layers, keep clothes dry, cover your head and hands, "
                        + "and use suitable insulation when resting.",

                "Basic Tools:\n\n"
                        + "Useful emergency items include a flashlight, whistle, power bank, "
                        + "compass, gloves, and first-aid kit.",

                "Knife:\n\n"
                        + "Handle cutting tools carefully, use them only for appropriate tasks, "
                        + "and store them securely when not in use."
        };

        int[] images = {
                R.drawable.tools_cold,
                R.drawable.tools_basic,
                R.drawable.tools_knife
        };

        showDetail("Survival Tools", tabs, details, images);
    }

    private void setRoundedBackground(
            View view,
            String color,
            int radiusDp
    ) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.parseColor(color));
        shape.setCornerRadius(dp(radiusDp));
        view.setBackground(shape);
    }

    private void setGradientBackground(
            View view,
            String startColor,
            String endColor
    ) {
        GradientDrawable shape = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{
                        Color.parseColor(startColor),
                        Color.parseColor(endColor)
                }
        );
        view.setBackground(shape);
    }

    private int dp(int value) {
        return (int) (
                value * getResources().getDisplayMetrics().density + 0.5f
        );
    }
}