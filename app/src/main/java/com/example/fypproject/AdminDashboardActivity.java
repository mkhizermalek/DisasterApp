package com.example.fypproject;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvAdminName;
    private TextView tvDrawerName;
    private TextView alertTitle;
    private TextView alertMessage;
    private TextView btnMenu;

    private LinearLayout headerSection;
    private LinearLayout contentPanel;
    private LinearLayout alertBox;
    private LinearLayout drawerHeader;
    private LinearLayout navigationDrawer;
    private LinearLayout drawerInfo;
    private LinearLayout drawerContact;
    private LinearLayout drawerLogout;

    private View drawerScrim;

    private LinearLayout cardReports;
    private LinearLayout cardUsers;
    private LinearLayout cardInventory;
    private LinearLayout cardApproveAlerts;
    private LinearLayout cardContacts;
    private LinearLayout cardSettings;

    private TextView iconReports;
    private TextView iconUsers;
    private TextView iconInventory;
    private TextView iconApproveAlerts;
    private TextView iconContacts;
    private TextView iconSettings;

    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        getWindow().setStatusBarColor(Color.parseColor("#6900D8"));
        getWindow().getDecorView().setSystemUiVisibility(0);

        headerSection = findViewById(R.id.headerSection);
        contentPanel = findViewById(R.id.contentPanel);
        alertBox = findViewById(R.id.alertBox);
        drawerHeader = findViewById(R.id.drawerHeader);
        navigationDrawer = findViewById(R.id.navigationDrawer);

        drawerScrim = findViewById(R.id.drawerScrim);
        drawerInfo = findViewById(R.id.drawerInfo);
        drawerContact = findViewById(R.id.drawerContact);
        drawerLogout = findViewById(R.id.drawerLogout);

        btnMenu = findViewById(R.id.btnMenu);
        tvAdminName = findViewById(R.id.tvAdminName);
        tvDrawerName = findViewById(R.id.tvDrawerName);
        alertTitle = findViewById(R.id.alertTitle);
        alertMessage = findViewById(R.id.alertMessage);
        etSearch = findViewById(R.id.etSearch);

        cardReports = findViewById(R.id.cardReports);
        cardUsers = findViewById(R.id.cardUsers);
        cardInventory = findViewById(R.id.cardInventory);
        cardApproveAlerts = findViewById(R.id.cardApproveAlerts);
        cardContacts = findViewById(R.id.cardContacts);
        cardSettings = findViewById(R.id.cardSettings);

        iconReports = findViewById(R.id.iconReports);
        iconUsers = findViewById(R.id.iconUsers);
        iconInventory = findViewById(R.id.iconInventory);
        iconApproveAlerts = findViewById(R.id.iconApproveAlerts);
        iconContacts = findViewById(R.id.iconContacts);
        iconSettings = findViewById(R.id.iconSettings);

        String adminName = getIntent().getStringExtra("adminName");
        if (adminName == null || adminName.trim().isEmpty()) {
            adminName = "Admin";
        }

        tvAdminName.setText(adminName);
        tvDrawerName.setText(adminName);

        alertTitle.setText("Admin Alert Center");
        alertMessage.setText(
                "Review submitted reports and verify alerts before sharing them."
        );

        setGradientBackground(headerSection, "#6900D8", "#A00062");
        setGradientBackground(drawerHeader, "#6900D8", "#A00062");
        setRoundedBackground(contentPanel, "#F1EFF8", 30);
        setRoundedBackground(alertBox, "#97005B", 24);
        setRoundedBackground(findViewById(R.id.alertIcon), "#FFFFFF", 16);
        setRoundedBackground(btnMenu, "#55FFFFFF", 14);

        setRoundedBackground(iconReports, "#F5C6E0", 40);
        setRoundedBackground(iconUsers, "#F5C6E0", 40);
        setRoundedBackground(iconInventory, "#F5C6E0", 40);
        setRoundedBackground(iconApproveAlerts, "#F5C6E0", 40);
        setRoundedBackground(iconContacts, "#F5C6E0", 40);
        setRoundedBackground(iconSettings, "#F5C6E0", 40);

        setRoundedBackground(cardReports, "#FFFFFF", 20);
        setRoundedBackground(cardUsers, "#FFFFFF", 20);
        setRoundedBackground(cardInventory, "#FFFFFF", 20);
        setRoundedBackground(cardApproveAlerts, "#FFFFFF", 20);
        setRoundedBackground(cardContacts, "#FFFFFF", 20);
        setRoundedBackground(cardSettings, "#FFFFFF", 20);

        setRoundedBackground(drawerInfo, "#FFFFFF", 16);
        setRoundedBackground(drawerContact, "#FFFFFF", 16);
        setRoundedBackground(drawerLogout, "#FFFFFF", 16);

        cardReports.setElevation(dp(3));
        cardUsers.setElevation(dp(3));
        cardInventory.setElevation(dp(3));
        cardApproveAlerts.setElevation(dp(3));
        cardContacts.setElevation(dp(3));
        cardSettings.setElevation(dp(3));

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        if (navigationDrawer.getVisibility() == View.VISIBLE) {
                            closeDrawer();
                        } else {
                            setEnabled(false);
                            getOnBackPressedDispatcher().onBackPressed();
                        }
                    }
                }
        );

        btnMenu.setOnClickListener(v -> openDrawer());
        drawerScrim.setOnClickListener(v -> closeDrawer());

        drawerInfo.setOnClickListener(v -> {
            closeDrawer();
            showInfoDialog();
        });

        drawerContact.setOnClickListener(v -> {
            closeDrawer();
            openEmergencyContacts();
        });

        drawerLogout.setOnClickListener(v -> {
            closeDrawer();
            showLogoutDialog();
        });

        cardReports.setOnClickListener(v ->
                showMessage("View Reports")
        );

        cardUsers.setOnClickListener(v ->
                showMessage("Manage Users")
        );

        cardInventory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    Inventory.class
            );
            startActivity(intent);
        });

        cardApproveAlerts.setOnClickListener(v ->
                showMessage("Approve Alerts")
        );

        cardContacts.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    EmergencyContactsActivity.class
            );
            startActivity(intent);
        });

        cardSettings.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    activity_settings.class
            );
            startActivity(intent);
        });

        setupAdminSearch();
    }

    private void openDrawer() {
        drawerScrim.setVisibility(View.VISIBLE);
        navigationDrawer.setVisibility(View.VISIBLE);
    }

    private void closeDrawer() {
        navigationDrawer.setVisibility(View.GONE);
        drawerScrim.setVisibility(View.GONE);
    }

    private void showInfoDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Admin Dashboard")
                .setMessage(
                        "Use the admin controls to review reports, manage users, " +
                                "update inventory, and review emergency alerts."
                )
                .setPositiveButton("Close", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void openEmergencyContacts() {
        Intent intent = new Intent(
                AdminDashboardActivity.this,
                EmergencyContactsActivity.class
        );
        startActivity(intent);
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Logout", (dialog, which) -> logout())
                .show();
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();

        Intent intent = new Intent(
                AdminDashboardActivity.this,
                Login.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void setupAdminSearch() {
        LinearLayout[] cards = {
                cardReports,
                cardUsers,
                cardInventory,
                cardApproveAlerts,
                cardContacts,
                cardSettings
        };

        etSearch.addTextChangedListener(new TextWatcher() {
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
                String query = text.toString().trim().toLowerCase();

                for (LinearLayout card : cards) {
                    Object tag = card.getTag();
                    String label = tag == null ? "" : tag.toString();
                    boolean matches = label.toLowerCase().contains(query);

                    card.setVisibility(matches ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });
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

    private void showMessage(String moduleName) {
        Toast.makeText(
                this,
                moduleName + " selected",
                Toast.LENGTH_SHORT
        ).show();
    }
}