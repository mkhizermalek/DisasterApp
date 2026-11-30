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
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class Login extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private TextView tvTogglePassword;
    private LinearLayout loginHeader;
    private LinearLayout passwordRow;
    private ScrollView loginScroll;

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private boolean passwordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        getWindow().setStatusBarColor(Color.parseColor("#4B00A8"));
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(0);
        getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        );

        loginScroll = findViewById(R.id.loginScroll);
        loginHeader = findViewById(R.id.loginHeader);
        passwordRow = findViewById(R.id.passwordRow);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        tvTogglePassword = findViewById(R.id.tvTogglePassword);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        setGradientBackground(loginHeader, "#6900D8", "#A00062");
        setRoundedBackground(passwordRow, "#F1EFF8", 14);
        setBrandButton(btnLogin);

        tvRegister.setOnClickListener(view -> {
            Intent intent = new Intent(
                    Login.this,
                    RegisterActivity.class
            );
            startActivity(intent);
        });

        tvTogglePassword.setOnClickListener(
                view -> togglePasswordVisibility()
        );

        etPassword.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                passwordRow.postDelayed(() -> {
                    Rect rect = new Rect();
                    passwordRow.getDrawingRect(rect);
                    loginScroll.offsetDescendantRectToMyCoords(
                            passwordRow,
                            rect
                    );
                    rect.bottom += dp(24);
                    loginScroll.requestChildRectangleOnScreen(
                            passwordRow,
                            rect,
                            true
                    );
                }, 350);
            }
        });

        btnLogin.setOnClickListener(view -> loginUser());
    }

    private void togglePasswordVisibility() {
        int selection = etPassword.getSelectionStart();

        if (passwordVisible) {
            etPassword.setTransformationMethod(
                    PasswordTransformationMethod.getInstance()
            );
            tvTogglePassword.setText("Show");
            passwordVisible = false;
        } else {
            etPassword.setTransformationMethod(
                    HideReturnsTransformationMethod.getInstance()
            );
            tvTogglePassword.setText("Hide");
            passwordVisible = true;
        }

        if (selection >= 0) {
            etPassword.setSelection(
                    Math.min(selection, etPassword.length())
            );
        }
    }

    private void loginUser() {
        String email = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty()) {
            etUsername.setError("Email required");
            etUsername.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()) {
            etUsername.setError("Enter a valid email");
            etUsername.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password required");
            etPassword.requestFocus();
            return;
        }

        btnLogin.setEnabled(false);

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> checkUserRole(email))
                .addOnFailureListener(e -> {
                    btnLogin.setEnabled(true);
                    showMessage("Login failed: " + e.getMessage());
                });
    }

    private void checkUserRole(String email) {
        db.collection("users")
                .whereEqualTo("email", email)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    btnLogin.setEnabled(true);

                    if (queryDocumentSnapshots.isEmpty()) {
                        showMessage("User role not found in database");
                        return;
                    }

                    String role = "user";

                    for (QueryDocumentSnapshot document
                            : queryDocumentSnapshots) {
                        String storedRole = document.getString("role");

                        if (storedRole != null
                                && !storedRole.trim().isEmpty()) {
                            role = storedRole.trim().toLowerCase();
                        }
                    }

                    Intent intent;

                    if ("admin".equals(role)) {
                        intent = new Intent(
                                Login.this,
                                AdminDashboardActivity.class
                        );
                        showMessage("Welcome Admin");
                    } else {
                        intent = new Intent(
                                Login.this,
                                UserDashboardActivity.class
                        );
                        showMessage("Welcome User");
                    }

                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnLogin.setEnabled(true);
                    showMessage("Role check failed: " + e.getMessage());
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