package com.example.fypproject;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;

public class activity_settings extends AppCompatActivity {

    private LinearLayout settingsHeader;
    private LinearLayout homePanel;
    private LinearLayout profilePanel;
    private LinearLayout passwordPanel;
    private LinearLayout feedbackPanel;
    private LinearLayout optionProfile;
    private LinearLayout optionPassword;
    private LinearLayout optionFeedback;

    private TextView btnBack;
    private TextView tvPageTitle;
    private TextView tvPageSubtitle;
    private TextView tvProfileSummary;

    private ImageView ivProfile;

    private EditText etUsername;
    private EditText etEmail;
    private EditText etPhone;
    private EditText etOldPassword;
    private EditText etNewPassword;
    private EditText etConfirmPassword;
    private EditText etFeedback;

    private Button btnChoosePicture;
    private Button btnSaveProfile;
    private Button btnUpdatePassword;
    private Button btnSendFeedback;
    private Button btnLogout;

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private FirebaseStorage storage;

    private Uri selectedImageUri;
    private String profileImageUrl = "";
    private String currentPage = "home";

    private ActivityResultLauncher<String> imagePicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        getWindow().setStatusBarColor(Color.parseColor("#4B00A8"));
        getWindow().getDecorView().setSystemUiVisibility(0);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        settingsHeader = findViewById(R.id.settingsHeader);
        homePanel = findViewById(R.id.homePanel);
        profilePanel = findViewById(R.id.profilePanel);
        passwordPanel = findViewById(R.id.passwordPanel);
        feedbackPanel = findViewById(R.id.feedbackPanel);

        optionProfile = findViewById(R.id.optionProfile);
        optionPassword = findViewById(R.id.optionPassword);
        optionFeedback = findViewById(R.id.optionFeedback);

        btnBack = findViewById(R.id.btnBack);
        tvPageTitle = findViewById(R.id.tvPageTitle);
        tvPageSubtitle = findViewById(R.id.tvPageSubtitle);
        tvProfileSummary = findViewById(R.id.tvProfileSummary);

        ivProfile = findViewById(R.id.ivProfile);

        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etOldPassword = findViewById(R.id.etOldPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etFeedback = findViewById(R.id.etFeedback);

        btnChoosePicture = findViewById(R.id.btnChoosePicture);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnUpdatePassword = findViewById(R.id.btnUpdatePassword);
        btnSendFeedback = findViewById(R.id.btnSendFeedback);
        btnLogout = findViewById(R.id.btnLogout);

        setGradientBackground(settingsHeader, "#6900D8", "#A00062");

        setRoundedBackground(homePanel, "#F1EFF8", 28);
        setRoundedBackground(profilePanel, "#F1EFF8", 28);
        setRoundedBackground(passwordPanel, "#F1EFF8", 28);
        setRoundedBackground(feedbackPanel, "#F1EFF8", 28);

        setRoundedBackground(optionProfile, "#FFFFFF", 20);
        setRoundedBackground(optionPassword, "#FFFFFF", 20);
        setRoundedBackground(optionFeedback, "#FFFFFF", 20);

        setBrandButton(btnChoosePicture);
        setBrandButton(btnSaveProfile);
        setBrandButton(btnUpdatePassword);
        setBrandButton(btnSendFeedback);
        setBrandButton(btnLogout);

        GradientDrawable avatarShape = new GradientDrawable();
        avatarShape.setColor(Color.parseColor("#F5C6E0"));
        avatarShape.setShape(GradientDrawable.OVAL);
        ivProfile.setBackground(avatarShape);
        ivProfile.setClipToOutline(true);

        imagePicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        ivProfile.setImageURI(uri);
                    }
                }
        );

        optionProfile.setOnClickListener(v -> openPage("profile"));
        optionPassword.setOnClickListener(v -> openPage("password"));
        optionFeedback.setOnClickListener(v -> openPage("feedback"));

        btnBack.setOnClickListener(v -> {
            if (!"home".equals(currentPage)) {
                openPage("home");
            } else {
                finish();
            }
        });

        btnChoosePicture.setOnClickListener(
                v -> imagePicker.launch("image/*")
        );

        btnSaveProfile.setOnClickListener(v -> saveProfile());
        btnUpdatePassword.setOnClickListener(v -> updatePassword());
        btnSendFeedback.setOnClickListener(v -> sendFeedback());
        btnLogout.setOnClickListener(v -> logout());

        loadProfile();
    }

    private void openPage(String page) {
        currentPage = page;

        homePanel.setVisibility(View.GONE);
        profilePanel.setVisibility(View.GONE);
        passwordPanel.setVisibility(View.GONE);
        feedbackPanel.setVisibility(View.GONE);

        if ("profile".equals(page)) {
            profilePanel.setVisibility(View.VISIBLE);
            tvPageTitle.setText("Profile");
            tvPageSubtitle.setText("Update your account information");
        } else if ("password".equals(page)) {
            passwordPanel.setVisibility(View.VISIBLE);
            tvPageTitle.setText("Security");
            tvPageSubtitle.setText("Choose a strong password");
        } else if ("feedback".equals(page)) {
            feedbackPanel.setVisibility(View.VISIBLE);
            tvPageTitle.setText("Help & Feedback");
            tvPageSubtitle.setText("We would like to hear from you");
        } else {
            homePanel.setVisibility(View.VISIBLE);
            tvPageTitle.setText("Settings");
            tvPageSubtitle.setText("Manage your account and preferences");
        }
    }

    private void loadProfile() {
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null) {
            logout();
            return;
        }

        if (currentUser.getEmail() != null) {
            etEmail.setText(currentUser.getEmail());
        }

        db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(document -> {
                    if (!document.exists()) {
                        return;
                    }

                    String username = document.getString("username");
                    String phone = document.getString("phone");
                    String email = document.getString("email");
                    String imageUrl = document.getString("profileImage");

                    if (username != null) {
                        etUsername.setText(username);
                        tvProfileSummary.setText(username);
                    }

                    if (phone != null) {
                        etPhone.setText(phone);
                    }

                    if (email != null) {
                        etEmail.setText(email);
                    }

                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        profileImageUrl = imageUrl;
                        loadProfilePicture(imageUrl);
                    }
                })
                .addOnFailureListener(e ->
                        showMessage("Profile loading failed: " + e.getMessage())
                );
    }

    private void loadProfilePicture(String imageUrl) {
        try {
            StorageReference imageRef =
                    storage.getReferenceFromUrl(imageUrl);

            imageRef.getBytes(2 * 1024 * 1024)
                    .addOnSuccessListener(bytes -> {
                        Bitmap bitmap = BitmapFactory.decodeByteArray(
                                bytes,
                                0,
                                bytes.length
                        );

                        if (bitmap != null) {
                            ivProfile.setImageBitmap(bitmap);
                        }
                    })
                    .addOnFailureListener(e ->
                            showMessage("Unable to load profile picture")
                    );
        } catch (Exception e) {
            showMessage("Unable to load profile picture");
        }
    }

    private void saveProfile() {
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null) {
            logout();
            return;
        }

        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (username.isEmpty()) {
            etUsername.setError("Username required");
            etUsername.requestFocus();
            return;
        }

        if (email.isEmpty()
                || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            etEmail.requestFocus();
            return;
        }

        if (phone.isEmpty()) {
            etPhone.setError("Phone number required");
            etPhone.requestFocus();
            return;
        }

        btnSaveProfile.setEnabled(false);

        if (selectedImageUri != null) {
            uploadProfilePicture(username, email, phone);
        } else {
            saveProfileData(username, email, phone);
        }
    }

    private void uploadProfilePicture(
            String username,
            String email,
            String phone
    ) {
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null || selectedImageUri == null) {
            btnSaveProfile.setEnabled(true);
            showMessage("Please select a picture again");
            return;
        }

        StorageReference imageRef = storage.getReference()
                .child("profile_images")
                .child(currentUser.getUid() + ".jpg");

        imageRef.putFile(selectedImageUri)
                .addOnSuccessListener(taskSnapshot ->
                        imageRef.getDownloadUrl()
                                .addOnSuccessListener(uri -> {
                                    profileImageUrl = uri.toString();
                                    saveProfileData(
                                            username,
                                            email,
                                            phone
                                    );
                                })
                                .addOnFailureListener(e -> {
                                    btnSaveProfile.setEnabled(true);
                                    showMessage(
                                            "Upload complete, URL failed: "
                                                    + e.getMessage()
                                    );
                                })
                )
                .addOnFailureListener(e -> {
                    btnSaveProfile.setEnabled(true);

                    if (e instanceof
                            com.google.firebase.storage.StorageException) {
                        int errorCode =
                                ((com.google.firebase.storage.StorageException) e)
                                        .getErrorCode();

                        showMessage(
                                "Storage upload error "
                                        + errorCode
                                        + ": "
                                        + e.getMessage()
                        );
                    } else {
                        showMessage("Upload failed: " + e.getMessage());
                    }
                });
    }

    private void saveProfileData(
            String username,
            String email,
            String phone
    ) {
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null) {
            btnSaveProfile.setEnabled(true);
            logout();
            return;
        }

        String currentEmail = currentUser.getEmail();
        boolean emailChanged = currentEmail != null
                && !currentEmail.equalsIgnoreCase(email);

        if (emailChanged) {
            EditText passwordInput = new EditText(this);
            passwordInput.setSingleLine(true);
            passwordInput.setInputType(
                    android.text.InputType.TYPE_CLASS_TEXT
                            | android.text.InputType
                            .TYPE_TEXT_VARIATION_PASSWORD
            );
            passwordInput.setHint("Current password");
            passwordInput.setPadding(dp(16), dp(12), dp(16), dp(12));

            new AlertDialog.Builder(this)
                    .setTitle("Verify your password")
                    .setView(passwordInput)
                    .setNegativeButton("Cancel", (dialog, which) ->
                            btnSaveProfile.setEnabled(true)
                    )
                    .setPositiveButton("Continue", (dialog, which) -> {
                        String password =
                                passwordInput.getText().toString();

                        if (password.trim().isEmpty()) {
                            btnSaveProfile.setEnabled(true);
                            showMessage("Current password required");
                            return;
                        }

                        reauthenticate(password, success -> {
                            if (!success) {
                                btnSaveProfile.setEnabled(true);
                                return;
                            }

                            FirebaseUser user = auth.getCurrentUser();

                            if (user == null) {
                                btnSaveProfile.setEnabled(true);
                                logout();
                                return;
                            }

                            user.updateEmail(email)
                                    .addOnSuccessListener(unused ->
                                            writeProfileDocument(
                                                    username,
                                                    email,
                                                    phone
                                            )
                                    )
                                    .addOnFailureListener(e -> {
                                        btnSaveProfile.setEnabled(true);
                                        showMessage(
                                                "Email update failed: "
                                                        + e.getMessage()
                                        );
                                    });
                        });
                    })
                    .show();
        } else {
            writeProfileDocument(username, email, phone);
        }
    }

    private void writeProfileDocument(
            String username,
            String email,
            String phone
    ) {
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null) {
            btnSaveProfile.setEnabled(true);
            logout();
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("username", username);
        updates.put("email", email);
        updates.put("phone", phone);
        updates.put("profileImage", profileImageUrl);

        db.collection("users")
                .document(currentUser.getUid())
                .set(updates, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    btnSaveProfile.setEnabled(true);
                    selectedImageUri = null;
                    tvProfileSummary.setText(username);
                    showMessage("Profile updated successfully");
                    openPage("home");
                })
                .addOnFailureListener(e -> {
                    btnSaveProfile.setEnabled(true);
                    showMessage(
                            "Profile update failed: " + e.getMessage()
                    );
                });
    }

    private void updatePassword() {
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null || currentUser.getEmail() == null) {
            logout();
            return;
        }

        String oldPassword = etOldPassword.getText().toString();
        String newPassword = etNewPassword.getText().toString();
        String confirmPassword =
                etConfirmPassword.getText().toString();

        if (oldPassword.trim().isEmpty()) {
            etOldPassword.setError("Current password required");
            etOldPassword.requestFocus();
            return;
        }

        if (newPassword.length() < 6) {
            etNewPassword.setError("Use at least 6 characters");
            etNewPassword.requestFocus();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        btnUpdatePassword.setEnabled(false);

        reauthenticate(oldPassword, success -> {
            if (!success) {
                btnUpdatePassword.setEnabled(true);
                return;
            }

            FirebaseUser user = auth.getCurrentUser();

            if (user == null) {
                btnUpdatePassword.setEnabled(true);
                logout();
                return;
            }

            user.updatePassword(newPassword)
                    .addOnSuccessListener(unused -> {
                        btnUpdatePassword.setEnabled(true);
                        etOldPassword.setText("");
                        etNewPassword.setText("");
                        etConfirmPassword.setText("");
                        showMessage("Password updated successfully");
                        openPage("home");
                    })
                    .addOnFailureListener(e -> {
                        btnUpdatePassword.setEnabled(true);
                        showMessage(
                                "Password update failed: " + e.getMessage()
                        );
                    });
        });
    }

    private void reauthenticate(
            String password,
            ReauthCallback callback
    ) {
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null || currentUser.getEmail() == null) {
            callback.onResult(false);
            return;
        }

        currentUser.reauthenticate(
                EmailAuthProvider.getCredential(
                        currentUser.getEmail(),
                        password
                )
        ).addOnSuccessListener(unused ->
                callback.onResult(true)
        ).addOnFailureListener(e -> {
            showMessage("Password verification failed");
            callback.onResult(false);
        });
    }

    private void sendFeedback() {
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null) {
            logout();
            return;
        }

        String feedback = etFeedback.getText().toString().trim();

        if (feedback.isEmpty()) {
            etFeedback.setError("Please write your feedback");
            etFeedback.requestFocus();
            return;
        }

        Map<String, Object> feedbackData = new HashMap<>();
        feedbackData.put("userId", currentUser.getUid());
        feedbackData.put("email", currentUser.getEmail());
        feedbackData.put("message", feedback);
        feedbackData.put("createdAt", FieldValue.serverTimestamp());

        btnSendFeedback.setEnabled(false);

        db.collection("feedback")
                .add(feedbackData)
                .addOnSuccessListener(documentReference -> {
                    btnSendFeedback.setEnabled(true);
                    etFeedback.setText("");
                    showMessage("Feedback submitted successfully");
                    openPage("home");
                })
                .addOnFailureListener(e -> {
                    btnSendFeedback.setEnabled(true);
                    showMessage(
                            "Feedback failed: " + e.getMessage()
                    );
                });
    }

    private void logout() {
        auth.signOut();

        Intent intent = new Intent(
                activity_settings.this,
                Login.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void setBrandButton(Button button) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.parseColor("#97005B"));
        background.setCornerRadius(dp(16));

        button.setBackground(background);
        button.setBackgroundTintList(null);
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
        shape.setCornerRadius(0);
        view.setBackground(shape);
    }

    private int dp(int value) {
        return (int) (
                value * getResources().getDisplayMetrics().density + 0.5f
        );
    }

    private void showMessage(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }

    private interface ReauthCallback {
        void onResult(boolean success);
    }
}