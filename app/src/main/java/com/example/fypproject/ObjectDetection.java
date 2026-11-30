package com.example.fypproject;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.util.HashMap;

public class ObjectDetection extends AppCompatActivity {

    private TextView txtResult;
    private HashMap<String, String> itemMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_object_detection);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        txtResult = findViewById(R.id.txtResult);
        Button btnScan = findViewById(R.id.btnScan);

        // 🔹 Store items in HashMap
        itemMap = new HashMap<>();
        itemMap.put("1000", "Harmful Item");
        itemMap.put("2000", "Explosive Material");
        itemMap.put("3000", "Safe Item");
        itemMap.put("4000", "Restricted Object");

        btnScan.setOnClickListener(v -> {
            // 🔹 Start QR Scanner
            IntentIntegrator integrator = new IntentIntegrator(ObjectDetection.this);
            integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
            integrator.setPrompt("Scan QR Code");
            integrator.setBeepEnabled(true);
            integrator.setOrientationLocked(false);
            integrator.initiateScan();  // direct scan, no ActivityResultLauncher
        });
    }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
    // 🔹 Handle scanner result
    @Override
    protected void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);

        if (result != null) {
            String scannedText = result.getContents();
            if (scannedText != null) {

                // 🔹 Normalize scanned text
                scannedText = scannedText.trim().replaceAll("[\\s\\r\\n]", "");

                // 🔹 Debug: show exact scanned value (optional)
                // Toast.makeText(this, "Scanned: [" + scannedText + "]", Toast.LENGTH_LONG).show();

                // 🔹 Check HashMap
                if (itemMap.containsKey(scannedText)) {
                    txtResult.setText("Item Code: " + scannedText +
                            "\nCategory: " + itemMap.get(scannedText));
                } else {
                    txtResult.setText("Unknown Item Code\nScanned: " + scannedText);
                }
            } else {
                txtResult.setText("Scan Cancelled");
            }
        }
    }
}