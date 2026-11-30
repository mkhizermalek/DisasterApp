package com.example.fypproject;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class UserDashboardActivity extends AppCompatActivity {

    private TextView alertTitle;
    private TextView alertMessage;
    private TextView tvUserName;
    private TextView tvDrawerName;
    private TextView btnMenu;

    private ImageView ivDashboardProfile;

    private LinearLayout headerSection;
    private LinearLayout contentPanel;
    private LinearLayout alertBox;
    private LinearLayout navigationDrawer;
    private LinearLayout drawerHeader;
    private LinearLayout drawerInfo;
    private LinearLayout drawerContact;
    private LinearLayout drawerLogout;

    private View drawerScrim;

    private LinearLayout cardReport;
    private LinearLayout cardSurveillance;
    private LinearLayout cardCommunication;
    private LinearLayout cardContacts;
    private LinearLayout cardSettings;

    private TextView iconReport;
    private TextView iconSurveillance;
    private TextView iconCommunication;
    private TextView iconContacts;
    private TextView iconSettings;

    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        getWindow().setStatusBarColor(Color.parseColor("#6900D8"));
        getWindow().getDecorView().setSystemUiVisibility(0);

        headerSection = findViewById(R.id.headerSection);
        contentPanel = findViewById(R.id.contentPanel);
        alertBox = findViewById(R.id.alertBox);
        navigationDrawer = findViewById(R.id.navigationDrawer);
        drawerHeader = findViewById(R.id.drawerHeader);

        drawerScrim = findViewById(R.id.drawerScrim);
        drawerInfo = findViewById(R.id.drawerInfo);
        drawerContact = findViewById(R.id.drawerContact);
        drawerLogout = findViewById(R.id.drawerLogout);

        btnMenu = findViewById(R.id.btnMenu);
        tvUserName = findViewById(R.id.tvUserName);
        tvDrawerName = findViewById(R.id.tvDrawerName);
        ivDashboardProfile = findViewById(R.id.ivDashboardProfile);
        alertTitle = findViewById(R.id.alertTitle);
        alertMessage = findViewById(R.id.alertMessage);
        etSearch = findViewById(R.id.etSearch);

        cardReport = findViewById(R.id.cardReport);
        cardSurveillance = findViewById(R.id.cardSurveillance);
        cardCommunication = findViewById(R.id.cardCommunication);
        cardContacts = findViewById(R.id.cardContacts);
        cardSettings = findViewById(R.id.cardSettings);

        iconReport = findViewById(R.id.iconReport);
        iconSurveillance = findViewById(R.id.iconSurveillance);
        iconCommunication = findViewById(R.id.iconCommunication);
        iconContacts = findViewById(R.id.iconContacts);
        iconSettings = findViewById(R.id.iconSettings);

        String userName = getIntent().getStringExtra("userName");

        if (userName == null || userName.trim().isEmpty()) {
            userName = "User";
        }

        tvUserName.setText(userName);
        tvDrawerName.setText(userName);

        alertTitle.setText("Stay Prepared");
        alertMessage.setText(
                "Check official local alerts and follow instructions from emergency services."
        );

        setGradientBackground(headerSection, "#6900D8", "#A00062");
        setGradientBackground(drawerHeader, "#6900D8", "#A00062");
        setRoundedBackground(contentPanel, "#F1EFF8", 30);
        setRoundedBackground(alertBox, "#97005B", 24);
        setRoundedBackground(findViewById(R.id.alertIcon), "#FFFFFF", 16);
        setRoundedBackground(btnMenu, "#55FFFFFF", 14);

        setRoundedBackground(iconReport, "#F5C6E0", 40);
        setRoundedBackground(iconSurveillance, "#F5C6E0", 40);
        setRoundedBackground(iconCommunication, "#F5C6E0", 40);
        setRoundedBackground(iconContacts, "#F5C6E0", 40);
        setRoundedBackground(iconSettings, "#F5C6E0", 40);

        setRoundedBackground(cardReport, "#FFFFFF", 20);
        setRoundedBackground(cardSurveillance, "#FFFFFF", 20);
        setRoundedBackground(cardCommunication, "#FFFFFF", 20);
        setRoundedBackground(cardContacts, "#FFFFFF", 20);
        setRoundedBackground(cardSettings, "#FFFFFF", 20);

        setRoundedBackground(drawerInfo, "#FFFFFF", 16);
        setRoundedBackground(drawerContact, "#FFFFFF", 16);
        setRoundedBackground(drawerLogout, "#FFFFFF", 16);

        GradientDrawable profileShape = new GradientDrawable();
        profileShape.setColor(Color.parseColor("#F5C6E0"));
        profileShape.setShape(GradientDrawable.OVAL);
        ivDashboardProfile.setBackground(profileShape);
        ivDashboardProfile.setClipToOutline(true);

        cardReport.setElevation(dp(3));
        cardSurveillance.setElevation(dp(3));
        cardCommunication.setElevation(dp(3));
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
            showContactDialog();
        });

        drawerLogout.setOnClickListener(v -> {
            closeDrawer();
            showLogoutDialog();
        });

        cardReport.setOnClickListener(v ->
                showMessage("Report Emergency")
        );

        cardSurveillance.setOnClickListener(v -> {
            Intent intent = new Intent(
                    UserDashboardActivity.this,
                    Surveillance.class
            );
            startActivity(intent);
        });

        cardCommunication.setOnClickListener(v -> openCommunication());

        cardContacts.setOnClickListener(v -> {
            Intent intent = new Intent(
                    UserDashboardActivity.this,
                    EmergencyContactsActivity.class
            );
            startActivity(intent);
        });

        cardSettings.setOnClickListener(v -> {
            Intent intent = new Intent(
                    UserDashboardActivity.this,
                    activity_settings.class
            );
            startActivity(intent);
        });

        setupModuleSearch();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardProfile();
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
                .setTitle("About Disaster Management")
                .setMessage(
                        "This app brings disaster preparedness guidance, " +
                                "survival information and communication options together."
                )
                .setPositiveButton("Close", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showContactDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Contact and Emergency Help")
                .setMessage(
                        "For immediate danger, contact your local emergency services. " +
                                "You can open the Communication module for app communication options."
                )
                .setNegativeButton("Close", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Open Communication", (dialog, which) ->
                        openCommunication()
                )
                .show();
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
                UserDashboardActivity.this,
                Login.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void openCommunication() {
        Intent intent = new Intent(
                UserDashboardActivity.this,
                Communication.class
        );
        startActivity(intent);
    }

    private void loadDashboardProfile() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            return;
        }

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(document -> {
                    if (!document.exists()) {
                        return;
                    }

                    String name = document.getString("username");
                    String imageUrl = document.getString("profileImage");

                    if (name != null && !name.trim().isEmpty()) {
                        tvUserName.setText(name);
                        tvDrawerName.setText(name);
                    }

                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        loadDashboardPicture(imageUrl);
                    }
                });
    }

    private void loadDashboardPicture(String imageUrl) {
        try {
            StorageReference imageRef =
                    FirebaseStorage.getInstance().getReferenceFromUrl(imageUrl);

            imageRef.getBytes(2 * 1024 * 1024)
                    .addOnSuccessListener(bytes -> {
                        Bitmap bitmap = BitmapFactory.decodeByteArray(
                                bytes,
                                0,
                                bytes.length
                        );

                        if (bitmap != null) {
                            ivDashboardProfile.setImageBitmap(bitmap);
                        }
                    });
        } catch (Exception e) {
            ivDashboardProfile.setImageResource(
                    android.R.drawable.ic_menu_myplaces
            );
        }
    }

    private void setupModuleSearch() {
        LinearLayout[] cards = {
                cardReport,
                cardSurveillance,
                cardCommunication,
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