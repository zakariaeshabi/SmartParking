package com.example.smartparking;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class ParkingQrCodesActivity extends AppCompatActivity {

    LinearLayout container;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);

        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(24, 24, 24, 24);
        container.setBackgroundColor(0xFF0B1020);

        scrollView.addView(container);
        setContentView(scrollView);

        db = FirebaseFirestore.getInstance();

        chargerQrCodes();
    }

    private void chargerQrCodes() {
        db.collection("parkings")
                .get()
                .addOnSuccessListener(query -> {
                    container.removeAllViews();

                    if (query.isEmpty()) {
                        TextView empty = new TextView(this);
                        empty.setText("Aucun QR Code trouvé.\nClique d'abord sur : Initialiser parkings Firestore");
                        empty.setTextColor(0xFFFFFFFF);
                        empty.setTextSize(18);
                        empty.setGravity(Gravity.CENTER);
                        empty.setPadding(24, 40, 24, 40);
                        container.addView(empty);
                        return;
                    }

                    for (QueryDocumentSnapshot doc : query) {
                        String nom = doc.getString("nom");
                        String qrCode = doc.getString("qrCode");

                        if (nom == null || qrCode == null) {
                            continue;
                        }

                        ajouterQrCard(nom, qrCode);
                    }
                })
                .addOnFailureListener(error -> {
                    Toast.makeText(
                            this,
                            "Erreur Firestore : " + error.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void ajouterQrCard(String nom, String qrCode) {
        try {
            TextView title = new TextView(this);
            title.setText(nom + "\n" + qrCode);
            title.setTextColor(0xFFFFFFFF);
            title.setTextSize(18);
            title.setGravity(Gravity.CENTER);
            title.setPadding(0, 24, 0, 12);

            ImageView imageView = new ImageView(this);

            BarcodeEncoder encoder = new BarcodeEncoder();
            Bitmap bitmap = encoder.encodeBitmap(
                    qrCode,
                    BarcodeFormat.QR_CODE,
                    500,
                    500
            );

            imageView.setImageBitmap(bitmap);
            imageView.setAdjustViewBounds(true);

            LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            imageParams.setMargins(0, 0, 0, 30);

            container.addView(title);
            container.addView(imageView, imageParams);

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Erreur génération QR : " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}