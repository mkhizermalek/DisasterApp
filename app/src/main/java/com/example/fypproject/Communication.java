package com.example.fypproject;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class Communication extends AppCompatActivity {

    static class EncryptedPackage {
        public byte[] encryptedMessage;
        public byte[] encryptedKey;
        public byte[] signature;
        public byte[] iv;
        public long timestamp;
        public String senderId;
        public boolean isImage;

        public EncryptedPackage(byte[] encryptedMessage, byte[] encryptedKey,
                                byte[] signature, byte[] iv,
                                long timestamp, String senderId, boolean isImage) {
            this.encryptedMessage = encryptedMessage;
            this.encryptedKey = encryptedKey;
            this.signature = signature;
            this.iv = iv;
            this.timestamp = timestamp;
            this.senderId = senderId;
            this.isImage = isImage;
        }
    }

    PublicKey publicKey;
    PrivateKey privateKey;
    EncryptedPackage pkg;

    ImageView imageView;
    Button btnPickImage, btnsend, btnreceive;
    EditText edttxt;

    private ActivityResultLauncher<String> pickImageLauncher;
    Uri imageUri;
    boolean isImageSelected = false;

    private boolean containsMarker(byte[] data) {
        String marker = "\n---IMAGE---\n";
        byte[] markerBytes = marker.getBytes();

        for (int i = 0; i < data.length - markerBytes.length; i++) {
            boolean match = true;

            for (int j = 0; j < markerBytes.length; j++) {
                if (data[i + j] != markerBytes[j]) {
                    match = false;
                    break;
                }
            }

            if (match) return true;
        }

        return false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_communication);

        imageView = findViewById(R.id.imgView);
        btnPickImage = findViewById(R.id.btnPickImage);
        edttxt = findViewById(R.id.txtsend);
        btnsend = findViewById(R.id.btnsend);
        btnreceive = findViewById(R.id.btnreceive);

        Gson gson = new Gson();

        try {
            KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
            keyPairGen.initialize(2048);
            KeyPair pair = keyPairGen.generateKeyPair();
            publicKey = pair.getPublic();
            privateKey = pair.getPrivate();
        } catch (Exception e) {
            e.printStackTrace();
        }

        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        imageUri = uri;
                        isImageSelected = true;
                        imageView.setImageURI(uri);
                    }
                }
        );

        btnPickImage.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        btnsend.setOnClickListener(v -> {
            try {
                ByteArrayOutputStream finalData = new ByteArrayOutputStream();

                String message = edttxt.getText().toString().trim();
                boolean hasText = false;
                boolean hasImage = false;

                if (!message.isEmpty()) {
                    hasText = true;
                    finalData.write(message.getBytes("UTF-8"));
                }

                if (isImageSelected && imageUri != null) {
                    hasImage = true;
                    finalData.write("\n---IMAGE---\n".getBytes("UTF-8"));

                    InputStream is = getContentResolver().openInputStream(imageUri);
                    byte[] temp = new byte[1024];
                    int read;

                    while (is != null && (read = is.read(temp)) != -1) {
                        finalData.write(temp, 0, read);
                    }

                    if (is != null) {
                        is.close();
                    }
                }

                if (!hasText && !hasImage) {
                    Toast.makeText(this, "Nothing to encrypt!", Toast.LENGTH_SHORT).show();
                    return;
                }

                byte[] originalData = finalData.toByteArray();

                KeyGenerator keyGen = KeyGenerator.getInstance("AES");
                keyGen.init(256);
                SecretKey aesKey = keyGen.generateKey();

                byte[] iv = new byte[12];
                new SecureRandom().nextBytes(iv);

                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(Cipher.ENCRYPT_MODE, aesKey, new GCMParameterSpec(128, iv));
                byte[] encrypted = cipher.doFinal(originalData);

                Cipher rsa = Cipher.getInstance("RSA/ECB/PKCS1Padding");
                rsa.init(Cipher.ENCRYPT_MODE, publicKey);
                byte[] encKey = rsa.doFinal(aesKey.getEncoded());

                Signature sig = Signature.getInstance("SHA256withRSA");
                sig.initSign(privateKey);
                sig.update(encrypted);
                byte[] signature = sig.sign();

                pkg = new EncryptedPackage(
                        encrypted,
                        encKey,
                        signature,
                        iv,
                        System.currentTimeMillis(),
                        "UserA",
                        hasImage
                );

                Signature verifySig = Signature.getInstance("SHA256withRSA");
                verifySig.initVerify(publicKey);
                verifySig.update(pkg.encryptedMessage);

                boolean isValid = verifySig.verify(pkg.signature);

                if (isValid) {
                    Toast.makeText(this, "Data is secure: Signature Verified", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Data Tampered!", Toast.LENGTH_SHORT).show();
                }

                String jsonPackage = gson.toJson(pkg);
                String encodedPackage = Base64.encodeToString(jsonPackage.getBytes(), Base64.DEFAULT);
                Log.d("CRYPTO", "Encrypted Package: " + encodedPackage);

                if (hasText && hasImage) {
                    Toast.makeText(this, "Encrypting text and image", Toast.LENGTH_SHORT).show();
                } else if (hasImage) {
                    Toast.makeText(this, "Encrypting image", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Encrypting text", Toast.LENGTH_SHORT).show();
                }

                isImageSelected = false;
                imageUri = null;
                edttxt.setText("");
                imageView.setImageDrawable(null);

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Encryption failed", Toast.LENGTH_SHORT).show();
            }
        });

        btnreceive.setOnClickListener(v -> {
            try {
                if (pkg == null) {
                    Toast.makeText(this, "No message to receive!", Toast.LENGTH_SHORT).show();
                    return;
                }

                Cipher rsaDecrypt = Cipher.getInstance("RSA/ECB/PKCS1Padding");
                rsaDecrypt.init(Cipher.DECRYPT_MODE, privateKey);
                byte[] decodedKey = rsaDecrypt.doFinal(pkg.encryptedKey);

                SecretKey originalKey = new SecretKeySpec(decodedKey, "AES");

                Signature verifySig = Signature.getInstance("SHA256withRSA");
                verifySig.initVerify(publicKey);
                verifySig.update(pkg.encryptedMessage);

                if (!verifySig.verify(pkg.signature)) {
                    Toast.makeText(this, "Data Tampered!", Toast.LENGTH_LONG).show();
                    return;
                }

                Cipher aesDecrypt = Cipher.getInstance("AES/GCM/NoPadding");
                aesDecrypt.init(
                        Cipher.DECRYPT_MODE,
                        originalKey,
                        new GCMParameterSpec(128, pkg.iv)
                );

                byte[] decryptedData = aesDecrypt.doFinal(pkg.encryptedMessage);

                if (pkg.isImage && containsMarker(decryptedData)) {
                    Toast.makeText(this, "Decrypting text and image", Toast.LENGTH_SHORT).show();

                    String marker = "\n---IMAGE---\n";
                    byte[] markerBytes = marker.getBytes("UTF-8");

                    int index = -1;

                    for (int i = 0; i < decryptedData.length - markerBytes.length; i++) {
                        boolean match = true;

                        for (int j = 0; j < markerBytes.length; j++) {
                            if (decryptedData[i + j] != markerBytes[j]) {
                                match = false;
                                break;
                            }
                        }

                        if (match) {
                            index = i;
                            break;
                        }
                    }

                    if (index != -1) {
                        String textPart = new String(decryptedData, 0, index, "UTF-8");

                        Toast.makeText(this, "Message: " + textPart, Toast.LENGTH_LONG).show();

                        int imageStart = index + markerBytes.length;
                        int imageLength = decryptedData.length - imageStart;

                        byte[] imageBytes = new byte[imageLength];
                        System.arraycopy(decryptedData, imageStart, imageBytes, 0, imageLength);

                        Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                        imageView.setImageBitmap(bitmap);

                        Toast.makeText(this, "Image decrypted", Toast.LENGTH_SHORT).show();
                    }

                } else if (pkg.isImage) {
                    Toast.makeText(this, "Decrypting image", Toast.LENGTH_SHORT).show();

                    Bitmap bitmap = BitmapFactory.decodeByteArray(
                            decryptedData,
                            0,
                            decryptedData.length
                    );

                    imageView.setImageBitmap(bitmap);
                    Toast.makeText(this, "Image decrypted", Toast.LENGTH_SHORT).show();

                } else {
                    Toast.makeText(this, "Decrypting text", Toast.LENGTH_SHORT).show();

                    String msg = new String(decryptedData, "UTF-8");
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                }

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Decryption failed", Toast.LENGTH_SHORT).show();
            }
        });
    }
}