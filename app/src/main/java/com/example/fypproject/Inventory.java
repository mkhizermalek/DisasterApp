package com.example.fypproject;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.Map;

public class Inventory extends AppCompatActivity {

    private TextView btnBack;
    private TextView tvTotalItems;
    private TextView tvAvailableItems;
    private TextView tvInUseItems;
    private TextView tvLowStockItems;
    private TextView tvInventoryError;

    private EditText etItemName;
    private EditText etTotalQuantity;
    private EditText etAvailableQuantity;
    private EditText etInUseQuantity;
    private EditText etIdleQuantity;
    private EditText etMinimumStock;

    private Spinner spinnerCategory;
    private Button btnAddItem;
    private LinearLayout headerSection;
    private LinearLayout contentPanel;
    private LinearLayout addItemPanel;
    private LinearLayout inventoryContainer;

    private FirebaseFirestore db;

    private final String[] categories = {
            "Medical Supplies",
            "Rescue Equipment",
            "Communication Equipment",
            "Shelter & Relief",
            "Food & Water",
            "Energy Support",
            "Safety Gear"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        getWindow().setStatusBarColor(Color.parseColor("#4B00A8"));
        getWindow().getDecorView().setSystemUiVisibility(0);

        db = FirebaseFirestore.getInstance();

        headerSection = findViewById(R.id.headerSection);
        contentPanel = findViewById(R.id.contentPanel);
        addItemPanel = findViewById(R.id.addItemPanel);

        btnBack = findViewById(R.id.btnBack);
        tvTotalItems = findViewById(R.id.tvTotalItems);
        tvAvailableItems = findViewById(R.id.tvAvailableItems);
        tvInUseItems = findViewById(R.id.tvInUseItems);
        tvLowStockItems = findViewById(R.id.tvLowStockItems);
        tvInventoryError = findViewById(R.id.tvInventoryError);

        etItemName = findViewById(R.id.etItemName);
        etTotalQuantity = findViewById(R.id.etTotalQuantity);
        etAvailableQuantity = findViewById(R.id.etAvailableQuantity);
        etInUseQuantity = findViewById(R.id.etInUseQuantity);
        etIdleQuantity = findViewById(R.id.etIdleQuantity);
        etMinimumStock = findViewById(R.id.etMinimumStock);

        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnAddItem = findViewById(R.id.btnAddItem);
        inventoryContainer = findViewById(R.id.inventoryContainer);

        setGradientBackground(headerSection, "#6900D8", "#A00062");
        setRoundedBackground(contentPanel, "#F1EFF8", 28);
        setRoundedBackground(btnBack, "#55FFFFFF", 14);
        setRoundedBackground(addItemPanel, "#FFFFFF", 20);
        setRoundedBackground(spinnerCategory, "#FFFFFF", 14);
        setBrandButton(btnAddItem);
        setRoundedBackground(tvInventoryError, "#FCE4EC", 14);

        setRoundedBackground(tvTotalItems, "#FFFFFF", 16);
        setRoundedBackground(tvAvailableItems, "#FFFFFF", 16);
        setRoundedBackground(tvInUseItems, "#FFFFFF", 16);
        setRoundedBackground(tvLowStockItems, "#FFFFFF", 16);

        tvTotalItems.setElevation(dp(2));
        tvAvailableItems.setElevation(dp(2));
        tvInUseItems.setElevation(dp(2));
        tvLowStockItems.setElevation(dp(2));

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        categoryAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        spinnerCategory.setAdapter(categoryAdapter);

        btnBack.setOnClickListener(v -> finish());
        btnAddItem.setOnClickListener(v -> addInventoryItem());

        loadInventoryItems();
    }

    private void addInventoryItem() {
        String itemName = etItemName.getText().toString().trim();
        String totalText = etTotalQuantity.getText().toString().trim();
        String availableText =
                etAvailableQuantity.getText().toString().trim();
        String inUseText = etInUseQuantity.getText().toString().trim();
        String idleText = etIdleQuantity.getText().toString().trim();
        String minimumText = etMinimumStock.getText().toString().trim();

        if (itemName.isEmpty()) {
            etItemName.setError("Item name required");
            etItemName.requestFocus();
            return;
        }

        if (totalText.isEmpty()
                || availableText.isEmpty()
                || inUseText.isEmpty()
                || idleText.isEmpty()
                || minimumText.isEmpty()) {
            showMessage("Please fill all quantity fields");
            return;
        }

        int totalQuantity;
        int availableQuantity;
        int inUseQuantity;
        int idleQuantity;
        int minimumStock;

        try {
            totalQuantity = Integer.parseInt(totalText);
            availableQuantity = Integer.parseInt(availableText);
            inUseQuantity = Integer.parseInt(inUseText);
            idleQuantity = Integer.parseInt(idleText);
            minimumStock = Integer.parseInt(minimumText);
        } catch (NumberFormatException e) {
            showMessage("Enter valid whole numbers for quantities");
            return;
        }

        if (totalQuantity <= 0) {
            etTotalQuantity.setError(
                    "Total quantity must be greater than 0"
            );
            etTotalQuantity.requestFocus();
            return;
        }

        if (availableQuantity < 0
                || inUseQuantity < 0
                || idleQuantity < 0
                || minimumStock < 0) {
            showMessage("Quantities cannot be negative");
            return;
        }

        if (availableQuantity + inUseQuantity + idleQuantity
                > totalQuantity) {
            showMessage(
                    "Available, in-use and idle quantities cannot exceed total"
            );
            return;
        }

        String category =
                String.valueOf(spinnerCategory.getSelectedItem());

        Map<String, Object> item = new HashMap<>();
        item.put("name", itemName);
        item.put("category", category);
        item.put("totalQuantity", totalQuantity);
        item.put("availableQuantity", availableQuantity);
        item.put("inUseQuantity", inUseQuantity);
        item.put("idleQuantity", idleQuantity);
        item.put("minimumStock", minimumStock);
        item.put("createdAt", Timestamp.now());

        btnAddItem.setEnabled(false);
        hideInventoryError();

        db.collection("inventory")
                .add(item)
                .addOnSuccessListener(documentReference -> {
                    btnAddItem.setEnabled(true);
                    clearFields();
                    showMessage("Inventory item added");
                    loadInventoryItems();
                })
                .addOnFailureListener(e -> {
                    btnAddItem.setEnabled(true);
                    showFirestoreError("add", e);
                });
    }

    private void loadInventoryItems() {
        hideInventoryError();

        db.collection("inventory")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    inventoryContainer.removeAllViews();

                    int itemTypes = 0;
                    int totalAvailable = 0;
                    int totalInUse = 0;
                    int lowStockTypes = 0;

                    for (QueryDocumentSnapshot document
                            : queryDocumentSnapshots) {
                        String itemId = document.getId();
                        String name = document.getString("name");
                        String category = document.getString("category");

                        int total = getInt(document, "totalQuantity");
                        int available =
                                getInt(document, "availableQuantity");
                        int inUse = getInt(document, "inUseQuantity");
                        int idle = getInt(document, "idleQuantity");
                        int minimum = getInt(document, "minimumStock");

                        itemTypes++;
                        totalAvailable += available;
                        totalInUse += inUse;

                        if (available <= minimum) {
                            lowStockTypes++;
                        }

                        addItemCard(
                                itemId,
                                name == null ? "Unnamed item" : name,
                                category == null
                                        ? "Uncategorized"
                                        : category,
                                total,
                                available,
                                inUse,
                                idle,
                                minimum
                        );
                    }

                    tvTotalItems.setText(String.valueOf(itemTypes));
                    tvAvailableItems.setText(
                            String.valueOf(totalAvailable)
                    );
                    tvInUseItems.setText(String.valueOf(totalInUse));
                    tvLowStockItems.setText(
                            String.valueOf(lowStockTypes)
                    );

                    if (itemTypes == 0) {
                        showEmptyInventory();
                    }
                })
                .addOnFailureListener(e -> {
                    tvTotalItems.setText("—");
                    tvAvailableItems.setText("—");
                    tvInUseItems.setText("—");
                    tvLowStockItems.setText("—");
                    inventoryContainer.removeAllViews();
                    showFirestoreError("load", e);
                });
    }

    private int getInt(
            QueryDocumentSnapshot document,
            String fieldName
    ) {
        Long value = document.getLong(fieldName);
        return value == null ? 0 : value.intValue();
    }

    private void addItemCard(
            String itemId,
            String name,
            String category,
            int total,
            int available,
            int inUse,
            int idle,
            int minimum
    ) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        card.setBackground(createRoundedDrawable("#FFFFFF", 20));
        card.setElevation(dp(3));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        cardParams.bottomMargin = dp(14);
        card.setLayoutParams(cardParams);

        TextView tvName = new TextView(this);
        tvName.setText(name);
        tvName.setTextColor(Color.parseColor("#34244A"));
        tvName.setTextSize(18);
        tvName.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

        TextView tvCategory = new TextView(this);
        tvCategory.setText(category);
        tvCategory.setTextColor(Color.parseColor("#766B82"));
        tvCategory.setTextSize(13);
        tvCategory.setPadding(0, dp(4), 0, dp(12));

        TextView tvQuantities = new TextView(this);
        tvQuantities.setText(
                "Total: " + total
                        + "\nAvailable: " + available
                        + "\nIn use: " + inUse
                        + "\nIdle: " + idle
                        + "\nLow-stock alert level: " + minimum
        );
        tvQuantities.setTextColor(Color.parseColor("#463C50"));
        tvQuantities.setTextSize(14);
        tvQuantities.setLineSpacing(dp(3), 1f);
        tvQuantities.setPadding(0, 0, 0, dp(12));

        TextView tvStockStatus = new TextView(this);

        if (available <= minimum) {
            tvStockStatus.setText("Low stock");
            tvStockStatus.setTextColor(Color.parseColor("#97005B"));
            setRoundedBackground(tvStockStatus, "#F5C6E0", 12);
        } else {
            tvStockStatus.setText("Stock available");
            tvStockStatus.setTextColor(Color.parseColor("#34244A"));
            setRoundedBackground(tvStockStatus, "#F1EFF8", 12);
        }

        tvStockStatus.setTextSize(13);
        tvStockStatus.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        tvStockStatus.setPadding(dp(12), dp(7), dp(12), dp(7));

        LinearLayout firstRow = new LinearLayout(this);
        firstRow.setOrientation(LinearLayout.HORIZONTAL);
        firstRow.setPadding(0, dp(12), 0, 0);

        LinearLayout secondRow = new LinearLayout(this);
        secondRow.setOrientation(LinearLayout.HORIZONTAL);
        secondRow.setPadding(0, dp(8), 0, 0);

        Button btnUseOne = makeActionButton("Use 1");
        Button btnReturnOne = makeActionButton("Return 1");
        Button btnIdleOne = makeActionButton("Set Idle 1");
        Button btnRemove = makeActionButton("Remove");

        btnUseOne.setOnClickListener(v -> {
            if (available <= 0) {
                showMessage("No available quantity");
                return;
            }

            updateQuantities(
                    itemId,
                    available - 1,
                    inUse + 1,
                    idle
            );
        });

        btnReturnOne.setOnClickListener(v -> {
            if (inUse <= 0) {
                showMessage("No item in use");
                return;
            }

            updateQuantities(
                    itemId,
                    available + 1,
                    inUse - 1,
                    idle
            );
        });

        btnIdleOne.setOnClickListener(v -> {
            if (available <= 0) {
                showMessage("No available quantity");
                return;
            }

            updateQuantities(
                    itemId,
                    available - 1,
                    inUse,
                    idle + 1
            );
        });

        btnRemove.setOnClickListener(
                v -> confirmRemoveItem(itemId, name)
        );

        firstRow.addView(btnUseOne);
        firstRow.addView(btnReturnOne);
        secondRow.addView(btnIdleOne);
        secondRow.addView(btnRemove);

        card.addView(tvName);
        card.addView(tvCategory);
        card.addView(tvQuantities);
        card.addView(tvStockStatus);
        card.addView(firstRow);
        card.addView(secondRow);

        inventoryContainer.addView(card);
    }

    private Button makeActionButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setTextSize(12);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(4), 0, dp(4), 0);
        setBrandButton(button);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        0,
                        dp(46),
                        1
                );
        params.setMargins(dp(4), 0, dp(4), 0);
        button.setLayoutParams(params);

        return button;
    }

    private void updateQuantities(
            String itemId,
            int available,
            int inUse,
            int idle
    ) {
        Map<String, Object> update = new HashMap<>();
        update.put("availableQuantity", available);
        update.put("inUseQuantity", inUse);
        update.put("idleQuantity", idle);

        db.collection("inventory")
                .document(itemId)
                .update(update)
                .addOnSuccessListener(unused -> {
                    showMessage("Inventory updated");
                    loadInventoryItems();
                })
                .addOnFailureListener(e ->
                        showFirestoreError("update", e)
                );
    }

    private void confirmRemoveItem(String itemId, String name) {
        new AlertDialog.Builder(this)
                .setTitle("Remove inventory item")
                .setMessage("Remove \"" + name + "\" from inventory?")
                .setNegativeButton(
                        "Cancel",
                        (dialog, which) -> dialog.dismiss()
                )
                .setPositiveButton(
                        "Remove",
                        (dialog, which) -> removeItem(itemId)
                )
                .show();
    }

    private void removeItem(String itemId) {
        db.collection("inventory")
                .document(itemId)
                .delete()
                .addOnSuccessListener(unused -> {
                    showMessage("Item removed");
                    loadInventoryItems();
                })
                .addOnFailureListener(e ->
                        showFirestoreError("remove", e)
                );
    }

    private void showEmptyInventory() {
        TextView emptyText = new TextView(this);
        emptyText.setText("No inventory items added yet.");
        emptyText.setTextColor(Color.parseColor("#766B82"));
        emptyText.setTextSize(15);
        emptyText.setGravity(Gravity.CENTER);
        emptyText.setPadding(dp(10), dp(30), dp(10), dp(30));
        inventoryContainer.addView(emptyText);
    }

    private void showFirestoreError(
            String action,
            Exception exception
    ) {
        String message = exception.getMessage() == null
                ? ""
                : exception.getMessage();

        if (message.contains("PERMISSION_DENIED")) {
            tvInventoryError.setText(
                    "Firestore denied this admin account permission to "
                            + action
                            + " inventory. Please check the Firestore "
                            + "rules and confirm that this account has "
                            + "the admin role."
            );
        } else {
            tvInventoryError.setText(
                    "Inventory " + action + " failed: " + message
            );
        }

        tvInventoryError.setVisibility(View.VISIBLE);
    }

    private void hideInventoryError() {
        tvInventoryError.setVisibility(View.GONE);
    }

    private void clearFields() {
        etItemName.setText("");
        etTotalQuantity.setText("");
        etAvailableQuantity.setText("");
        etInUseQuantity.setText("");
        etIdleQuantity.setText("");
        etMinimumStock.setText("");
        spinnerCategory.setSelection(0);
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

    private void setBrandButton(Button button) {
        button.setBackground(
                createRoundedDrawable("#97005B", 16)
        );
        button.setBackgroundTintList(null);
    }

    private void setRoundedBackground(
            View view,
            String color,
            int radiusDp
    ) {
        view.setBackground(
                createRoundedDrawable(color, radiusDp)
        );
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

    private void showMessage(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}