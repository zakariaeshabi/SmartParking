package com.example.smartparking;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

public class QrScannerActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_CODE = 200;

    Button btnStartScan;
    TextView txtQrResult;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scanner);

        btnStartScan = findViewById(R.id.btnStartScan);
        txtQrResult = findViewById(R.id.txtQrResult);
        db = FirebaseFirestore.getInstance();

        btnStartScan.setOnClickListener(v -> verifierPermissionEtScanner());
    }

    private void verifierPermissionEtScanner() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_CODE
            );

        } else {
            demarrerScanner();
        }
    }

    private void demarrerScanner() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setPrompt("Scannez le QR Code du parking");
        integrator.setBeepEnabled(true);
        integrator.setOrientationLocked(false);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
        integrator.initiateScan();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                demarrerScanner();
            } else {
                Toast.makeText(this, "Permission caméra refusée", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);

        if (result != null) {
            if (result.getContents() == null) {
                Toast.makeText(this, "Scan annulé", Toast.LENGTH_SHORT).show();
            } else {
                traiterQrCode(result.getContents());
            }
            return;
        }

        super.onActivityResult(requestCode, resultCode, data);
    }

    private void traiterQrCode(String contenuQr) {
        txtQrResult.setText("QR détecté : " + contenuQr);

        if (!contenuQr.startsWith("SMARTPARKING:")) {
            Toast.makeText(this, "QR Code invalide pour SmartParking", Toast.LENGTH_LONG).show();
            return;
        }

        String parkingId = contenuQr.replace("SMARTPARKING:", "").trim();

        db.collection("parkings")
                .document(parkingId)
                .get()
                .addOnSuccessListener(documentSnapshot -> ouvrirParking(documentSnapshot))
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Erreur Firebase : " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    private void ouvrirParking(DocumentSnapshot doc) {
        if (!doc.exists()) {
            Toast.makeText(this, "Parking introuvable dans Firebase", Toast.LENGTH_LONG).show();
            return;
        }

        String id = doc.getString("id");
        String nom = doc.getString("nom");

        Double latitude = doc.getDouble("latitude");
        Double longitude = doc.getDouble("longitude");
        Double prix = doc.getDouble("prixParHeure");

        Long places = doc.getLong("placesDisponibles");

        if (id == null || nom == null || latitude == null || longitude == null || prix == null || places == null) {
            Toast.makeText(this, "Données parking incomplètes", Toast.LENGTH_LONG).show();
            return;
        }

        Intent intent = new Intent(this, ParkingDetailActivity.class);
        intent.putExtra("parkingId", id);
        intent.putExtra("nom", nom);
        intent.putExtra("latitude", latitude);
        intent.putExtra("longitude", longitude);
        intent.putExtra("prix", prix);
        intent.putExtra("places", places.intValue());

        startActivity(intent);
    }
}