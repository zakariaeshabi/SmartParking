package com.example.smartparking;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.ArrayList;

public class NearestParkingActivity extends AppCompatActivity {

    TextView txtTitle, txtParkingName, txtDistance, txtDuration, txtPlaces, txtPrice, txtAdvice;
    Button btnDetails, btnRoute;

    FusedLocationProviderClient fusedLocationClient;

    Parking parkingProche;
    double distanceKm = 0;
    int dureeMinutes = 0;

    double userLat = 33.5731;
    double userLon = -7.5898;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nearest_parking);

        txtTitle = findViewById(R.id.txtTitle);
        txtParkingName = findViewById(R.id.txtParkingName);
        txtDistance = findViewById(R.id.txtDistance);
        txtDuration = findViewById(R.id.txtDuration);
        txtPlaces = findViewById(R.id.txtPlaces);
        txtPrice = findViewById(R.id.txtPrice);
        txtAdvice = findViewById(R.id.txtAdvice);

        btnDetails = findViewById(R.id.btnDetails);
        btnRoute = findViewById(R.id.btnRoute);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        chargerPositionUtilisateur();

        btnDetails.setOnClickListener(v -> ouvrirDetails());

        btnRoute.setOnClickListener(v -> ouvrirItineraire());
    }

    private void chargerPositionUtilisateur() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED) {

            calculerParkingProche(userLat, userLon);
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        userLat = location.getLatitude();
                        userLon = location.getLongitude();
                    }

                    calculerParkingProche(userLat, userLon);
                })
                .addOnFailureListener(e -> {
                    calculerParkingProche(userLat, userLon);
                });
    }

    private void calculerParkingProche(double lat, double lon) {
        ArrayList<Parking> parkings = ParkingData.getParkingsCasablanca();

        Parking meilleurParking = null;
        double minDistance = Double.MAX_VALUE;

        for (Parking parking : parkings) {
            double distance = DistanceUtils.calculerDistanceKm(
                    lat,
                    lon,
                    parking.getLatitude(),
                    parking.getLongitude()
            );

            if (distance < minDistance && parking.getPlacesDisponibles() > 0) {
                minDistance = distance;
                meilleurParking = parking;
            }
        }

        if (meilleurParking == null) {
            Toast.makeText(this, "Aucun parking disponible", Toast.LENGTH_LONG).show();
            return;
        }

        parkingProche = meilleurParking;
        distanceKm = minDistance;
        dureeMinutes = DistanceUtils.estimerDureeMinutes(distanceKm);

        afficherResultat();
    }

    private void afficherResultat() {
        txtParkingName.setText(parkingProche.getNom());
        txtDistance.setText("Distance : " + String.format("%.2f", distanceKm) + " km");
        txtDuration.setText("Durée estimée : " + dureeMinutes + " min");
        txtPlaces.setText("Places disponibles : " + parkingProche.getPlacesDisponibles());
        txtPrice.setText("Prix : " + parkingProche.getPrixParHeure() + " DH/h");

        String conseil;

        if (dureeMinutes >= 20) {
            conseil = "Conseil : route probablement longue. Cherchez un parking plus proche ou évitez les heures de pointe.";
        } else if (parkingProche.getPlacesDisponibles() < 5) {
            conseil = "Conseil : peu de places disponibles. Réservez rapidement.";
        } else {
            conseil = "Conseil : ce parking est un bon choix actuellement.";
        }

        txtAdvice.setText(conseil);
    }

    private void ouvrirDetails() {
        if (parkingProche == null) return;

        Intent intent = new Intent(this, ParkingDetailActivity.class);
        intent.putExtra("nom", parkingProche.getNom());
        intent.putExtra("places", parkingProche.getPlacesDisponibles());
        intent.putExtra("prix", parkingProche.getPrixParHeure());
        intent.putExtra("latitude", parkingProche.getLatitude());
        intent.putExtra("longitude", parkingProche.getLongitude());

        startActivity(intent);
    }

    private void ouvrirItineraire() {
        if (parkingProche == null) return;

        Uri uri = Uri.parse(
                "google.navigation:q="
                        + parkingProche.getLatitude()
                        + ","
                        + parkingProche.getLongitude()
                        + "&mode=d"
        );

        Intent mapIntent = new Intent(Intent.ACTION_VIEW, uri);
        mapIntent.setPackage("com.google.android.apps.maps");

        try {
            startActivity(mapIntent);
        } catch (Exception e) {
            Uri webUri = Uri.parse(
                    "https://www.google.com/maps/dir/?api=1&destination="
                            + parkingProche.getLatitude()
                            + ","
                            + parkingProche.getLongitude()
            );

            startActivity(new Intent(Intent.ACTION_VIEW, webUri));
        }
    }
}