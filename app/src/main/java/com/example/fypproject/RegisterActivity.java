package com.example.fypproject;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etUsername;
    private EditText etPhone;
    private EditText etPassword;
    private EditText etConfirmPassword;

    private Button btnRegister;
    private TextView tvLogin;
    private TextView tvTogglePassword;
    private TextView tvToggleConfirmPassword;

    private ScrollView registerScroll;
    private View registerHeader;
    private View passwordRow;
    private View confirmPasswordRow;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private boolean passwordVisible = false;
    private boolean confirmPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        getWindow().setStatusBarColor(Color.parseColor("#4B00A8"));
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(0);
        getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        );

        registerScroll = findViewById(R.id.registerScroll);
        registerHeader = findViewById(R.id.registerHeader);
        passwordRow = findViewById(R.id.passwordRow);
        confirmPasswordRow = findViewById(R.id.confirmPasswordRow);

        etEmail = findViewById(R.id.etEmail);
        etUsername = findViewById(R.id.etUsername);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
        tvTogglePassword = findViewById(R.id.tvTogglePassword);
        tvToggleConfirmPassword =
                findViewById(R.id.tvToggleConfirmPassword);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        setGradientBackground(registerHeader, "#6900D8", "#A00062");
        setRoundedBackground(passwordRow, "#F1EFF8", 14);
        setRoundedBackground(confirmPasswordRow, "#F1EFF8", 14);
        setBrandButton(btnRegister);

        setScrollOnFocus(etEmail);
        setScrollOnFocus(etUsername);
        setScrollOnFocus(etPhone);
        setScrollOnFocus(etPassword);
        setScrollOnFocus(etConfirmPassword);

        tvTogglePassword.setOnClickListener(view -> {
            passwordVisible = togglePasswordVisibility(
                    etPassword,
                    tvTogglePassword,
                    passwordVisible
            );
        });

        tvToggleConfirmPassword.setOnClickListener(view -> {
            confirmPasswordVisible = togglePasswordVisibility(
                    etConfirmPassword,
                    tvToggleConfirmPassword,
                    confirmPasswordVisible
            );
        });

        btnRegister.setOnClickListener(view -> registerUser());

        tvLogin.setOnClickListener(view -> {
            Intent intent = new Intent(
                    RegisterActivity.this,
                    Login.class
            );
            startActivity(intent);
            finish();
        });
    }

    private void setScrollOnFocus(EditText editText) {
        editText.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                scrollFocusedView(view);
            }
        });
    }

    private void scrollFocusedView(View view) {
        view.postDelayed(() -> {
            Rect rect = new Rect();
            view.getDrawingRect(rect);
            registerScroll.offsetDescendantRectToMyCoords(view, rect);
            rect.bottom += dp(24);
            registerScroll.requestChildRectangleOnScreen(
                    view,
                    rect,
                    true
            );
        }, 300);
    }

    private boolean togglePasswordVisibility(
            EditText editText,
            TextView toggle,
            boolean currentlyVisible
    ) {
        int selection = editText.getSelectionStart();

        if (currentlyVisible) {
            editText.setTransformationMethod(
                    PasswordTransformationMethod.getInstance()
            );
            toggle.setText("Show");
        } else {
            editText.setTransformationMethod(
                    HideReturnsTransformationMethod.getInstance()
            );
            toggle.setText("Hide");
        }

        if (selection >= 0) {
            editText.setSelection(
                    Math.min(selection, editText.length())
            );
        }

        return !currentlyVisible;
    }

    private void registerUser() {
        String email = etEmail.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword =
                etConfirmPassword.getText().toString();

        if (email.isEmpty()) {
            etEmail.setError("Email required");
            etEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()) {
            etEmail.setError("Enter a valid email");
            etEmail.requestFocus();
            return;
        }

        if (username.isEmpty()) {
            etUsername.setError("Username required");
            etUsername.requestFocus();
            return;
        }

        if (phone.isEmpty()) {
            etPhone.setError("Phone number required");
            etPhone.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password required");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError(
                    "Password must be at least 6 characters"
            );
            etPassword.requestFocus();
            return;
        }

        if (confirmPassword.isEmpty()) {
            etConfirmPassword.setError(
                    "Confirm password required"
            );
            etConfirmPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        btnRegister.setEnabled(false);

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    if (auth.getCurrentUser() == null) {
                        btnRegister.setEnabled(true);
                        showMessage("Account creation failed");
                        return;
                    }

                    String userId = auth.getCurrentUser().getUid();

                    Map<String, Object> user = new HashMap<>();
                    user.put("email", email);
                    user.put("username", username);
                    user.put("phone", phone);
                    user.put("role", "user");

                    db.collection("users")
                            .document(userId)
                            .set(user)
                            .addOnSuccessListener(unused -> {
                                btnRegister.setEnabled(true);
                                showMessage(
                                        "Account registered successfully"
                                );

                                Intent intent = new Intent(
                                        RegisterActivity.this,
                                        Login.class
                                );
                                startActivity(intent);
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                btnRegister.setEnabled(true);
                                showMessage(
                                        "Database error: "
                                                + e.getMessage()
                                );
                            });
                })
                .addOnFailureListener(e -> {
                    btnRegister.setEnabled(true);
                    showMessage(
                            "Registration failed: " + e.getMessage()
                    );
                });
    }

    private void setBrandButton(Button button) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.parseColor("#97005B"));
        background.setCornerRadius(dp(16));

        button.setBackground(background);
        button.setBackgroundTintList(null);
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
}