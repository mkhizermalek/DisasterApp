package com.example.fypproject;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EmergencyContactsActivity extends AppCompatActivity {

    private LinearLayout headerSection;
    private LinearLayout contentPanel;
    private LinearLayout contactsContainer;

    private TextView btnBack;
    private TextView tvContactCount;
    private TextView tvEmpty;

    private EditText etContactSearch;

    private final List<EmergencyContact> contacts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_contacts);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        getWindow().setStatusBarColor(Color.parseColor("#6900D8"));
        getWindow().getDecorView().setSystemUiVisibility(0);

        headerSection = findViewById(R.id.headerSection);
        contentPanel = findViewById(R.id.contentPanel);
        contactsContainer = findViewById(R.id.contactsContainer);

        btnBack = findViewById(R.id.btnBack);
        tvContactCount = findViewById(R.id.tvContactCount);
        tvEmpty = findViewById(R.id.tvEmpty);
        etContactSearch = findViewById(R.id.etContactSearch);

        setGradientBackground(headerSection, "#6900D8", "#A00062");
        setRoundedBackground(contentPanel, "#F1EFF8", 28);
        setRoundedBackground(btnBack, "#55FFFFFF", 14);
        setRoundedBackground(etContactSearch, "#FFFFFF", 16);
        setRoundedBackground(tvEmpty, "#FFFFFF", 16);

        addContacts();
        showContacts("");

        btnBack.setOnClickListener(v -> finish());

        etContactSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence text,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence text,
                    int start,
                    int before,
                    int count
            ) {
                showContacts(text.toString());
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });
    }

    private void addContacts() {
        contacts.add(new EmergencyContact(
                "Police Emergency",
                "Police assistance and immediate safety concerns",
                "15",
                "🚔"
        ));

        contacts.add(new EmergencyContact(
                "Rescue and Ambulance",
                "Rescue, ambulance and emergency response",
                "1122",
                "🚑"
        ));

        contacts.add(new EmergencyContact(
                "Fire Brigade",
                "Report fires and fire-related emergencies",
                "16",
                "🚒"
        ));

        contacts.add(new EmergencyContact(
                "Edhi Ambulance",
                "Ambulance and emergency medical assistance",
                "115",
                "➕"
        ));

        contacts.add(new EmergencyContact(
                "Motorway Police",
                "Motorway and national highway assistance",
                "130",
                "🛣️"
        ));
    }

    private void showContacts(String query) {
        contactsContainer.removeAllViews();

        String searchText = query.trim().toLowerCase(Locale.ROOT);
        int visibleCount = 0;

        for (EmergencyContact contact : contacts) {
            String searchableText =
                    contact.name + " " + contact.description + " " + contact.number;

            if (searchableText.toLowerCase(Locale.ROOT).contains(searchText)) {
                contactsContainer.addView(createContactCard(contact));
                visibleCount++;
            }
        }

        tvContactCount.setText(
                visibleCount == 1
                        ? "1 emergency contact"
                        : visibleCount + " emergency contacts"
        );

        tvEmpty.setVisibility(visibleCount == 0 ? View.VISIBLE : View.GONE);
    }

    private View createContactCard(EmergencyContact contact) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(16), dp(14), dp(16));
        card.setBackground(createRoundedDrawable("#FFFFFF", 20));
        card.setElevation(dp(3));

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.bottomMargin = dp(12);
        card.setLayoutParams(cardParams);

        TextView icon = new TextView(this);
        icon.setText(contact.icon);
        icon.setTextSize(23);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(createRoundedDrawable("#F5C6E0", 32));

        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                dp(54),
                dp(54)
        );
        icon.setLayoutParams(iconParams);

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        );
        detailsParams.setMargins(dp(12), 0, dp(8), 0);
        details.setLayoutParams(detailsParams);

        TextView name = new TextView(this);
        name.setText(contact.name);
        name.setTextColor(Color.parseColor("#34244A"));
        name.setTextSize(16);
        name.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

        TextView description = new TextView(this);
        description.setText(contact.description);
        description.setTextColor(Color.parseColor("#766B82"));
        description.setTextSize(12);
        description.setPadding(0, dp(4), 0, dp(5));

        TextView number = new TextView(this);
        number.setText(contact.number);
        number.setTextColor(Color.parseColor("#97005B"));
        number.setTextSize(17);
        number.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

        details.addView(name);
        details.addView(description);
        details.addView(number);

        TextView callButton = new TextView(this);
        callButton.setText("Call");
        callButton.setTextColor(Color.WHITE);
        callButton.setTextSize(14);
        callButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        callButton.setGravity(Gravity.CENTER);
        callButton.setPadding(dp(16), 0, dp(16), 0);
        callButton.setBackground(createRoundedDrawable("#97005B", 14));
        callButton.setContentDescription("Call " + contact.name);

        LinearLayout.LayoutParams callParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dp(44)
        );
        callButton.setLayoutParams(callParams);
        callButton.setOnClickListener(v -> openDialer(contact.number));

        card.addView(icon);
        card.addView(details);
        card.addView(callButton);

        return card;
    }

    private void openDialer(String number) {
        String dialNumber = number.replaceAll("[^0-9+]", "");

        Intent intent = new Intent(
                Intent.ACTION_DIAL,
                Uri.parse("tel:" + dialNumber)
        );

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(
                    this,
                    "No phone dialer is available",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private GradientDrawable createRoundedDrawable(
            String color,
            int radiusDp
    ) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.parseColor(color));
        shape.setCornerRadius(dp(radiusDp));
        return shape;
    }

    private void setRoundedBackground(
            View view,
            String color,
            int radiusDp
    ) {
        view.setBackground(createRoundedDrawable(color, radiusDp));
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

    private static class EmergencyContact {
        private final String name;
        private final String description;
        private final String number;
        private final String icon;

        private EmergencyContact(
                String name,
                String description,
                String number,
                String icon
        ) {
            this.name = name;
            this.description = description;
            this.number = number;
            this.icon = icon;
        }
    }
}