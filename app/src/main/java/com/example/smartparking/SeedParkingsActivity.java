package com.example.smartparking;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class SeedParkingsActivity extends AppCompatActivity {

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = FirebaseFirestore.getInstance();

        ajouterParking("morocco_mall", "Parking Morocco Mall", 33.5759, -7.7067, 22, 80, 8.0);
        ajouterParking("anfa_place", "Parking Anfa Place", 33.5991, -7.6636, 18, 60, 7.0);
        ajouterParking("maarif", "Parking Maarif", 33.5862, -7.6326, 14, 45, 6.0);
        ajouterParking("twin_center", "Parking Twin Center", 33.5869, -7.6320, 10, 50, 7.5);
        ajouterParking("casa_voyageurs", "Parking Casa Voyageurs", 33.5899, -7.5907, 25, 100, 5.0);
        ajouterParking("hassan_ii", "Parking Hassan II", 33.6084, -7.6325, 16, 70, 6.5);

        Toast.makeText(this, "Parkings ajoutés dans Firestore ✅", Toast.LENGTH_LONG).show();
        finish();
    }

    private void ajouterParking(String id, String nom, double lat, double lng,
                                int placesDisponibles, int placesTotales, double prix) {

        Map<String, Object> parking = new HashMap<>();

        parking.put("id", id);
        parking.put("nom", nom);
        parking.put("latitude", lat);
        parking.put("longitude", lng);
        parking.put("placesDisponibles", placesDisponibles);
        parking.put("placesTotales", placesTotales);
        parking.put("prixParHeure", prix);
        parking.put("qrCode", "SMARTPARKING:" + id);
        parking.put("statut", "ouvert");

        db.collection("parkings").document(id).set(parking);
    }
}