package com.example.smartparking;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class ParkingDetailActivity extends AppCompatActivity {

    TextView nom, places, prix, placeProche;
    Button btnReserver, btnItineraire;

    String parkingId;
    String nomP;
    int placesP;
    double prixP;
    double latitudeP;
    double longitudeP;
    int numeroPlaceProche;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parking_detail);

        nom = findViewById(R.id.nomParking);
        places = findViewById(R.id.placesParking);
        prix = findViewById(R.id.prixParking);
        placeProche = findViewById(R.id.placeProche);
        btnReserver = findViewById(R.id.btnReserver);
        btnItineraire = findViewById(R.id.btnItineraire);

        parkingId = getIntent().getStringExtra("parkingId");
        nomP = getIntent().getStringExtra("nom");
        placesP = getIntent().getIntExtra("places", 0);
        prixP = getIntent().getDoubleExtra("prix", 0);
        latitudeP = getIntent().getDoubleExtra("latitude", 0);
        longitudeP = getIntent().getDoubleExtra("longitude", 0);

        if (nomP == null) {
            nomP = "Parking inconnu";
        }

        if (parkingId == null || parkingId.isEmpty()) {
            parkingId = genererParkingIdDepuisNom(nomP);
        }

        numeroPlaceProche = calculerPlaceProche();

        nom.setText(nomP);
        places.setText("Places disponibles : " + placesP);
        prix.setText("Prix : " + prixP + " DH/h");

        if (placesP <= 0) {
            placeProche.setText("Aucune place disponible actuellement");
        } else {
            placeProche.setText("Place recommandée proche de la porte : A-" + numeroPlaceProche);
        }

        btnReserver.setOnClickListener(v -> {
            if (placesP <= 0) {
                Toast.makeText(this, "Aucune place disponible", Toast.LENGTH_SHORT).show();
                return;
            }

            if (parkingId == null || parkingId.isEmpty()) {
                Toast.makeText(this, "Erreur : parkingId manquant", Toast.LENGTH_LONG).show();
                return;
            }

            Intent intent = new Intent(ParkingDetailActivity.this, ReservationActivity.class);

            intent.putExtra("parkingId", parkingId);
            intent.putExtra("nom", nomP);
            intent.putExtra("places", placesP);
            intent.putExtra("prix", prixP);
            intent.putExtra("numeroPlace", "A-" + numeroPlaceProche);

            startActivity(intent);
        });

        btnItineraire.setOnClickListener(v -> {
            if (latitudeP == 0 || longitudeP == 0) {
                Toast.makeText(this, "Coordonnées parking indisponibles", Toast.LENGTH_SHORT).show();
                return;
            }

            Uri uri = Uri.parse("google.navigation:q=" + latitudeP + "," + longitudeP + "&mode=d");
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, uri);
            mapIntent.setPackage("com.google.android.apps.maps");

            try {
                startActivity(mapIntent);
            } catch (Exception e) {
                Uri webUri = Uri.parse(
                        "https://www.google.com/maps/dir/?api=1&destination="
                                + latitudeP + "," + longitudeP
                );
                startActivity(new Intent(Intent.ACTION_VIEW, webUri));
            }
        });
    }

    private int calculerPlaceProche() {
        if (placesP <= 0) return 0;

        if (placesP >= 20) return 1;
        if (placesP >= 15) return 2;
        if (placesP >= 10) return 3;
        if (placesP >= 5) return 4;

        return 5;
    }

    private String genererParkingIdDepuisNom(String nomParking) {
        if (nomParking == null) {
            return "";
        }

        if (nomParking.equalsIgnoreCase("Parking Morocco Mall")) {
            return "morocco_mall";
        }

        if (nomParking.equalsIgnoreCase("Parking Anfa Place")) {
            return "anfa_place";
        }

        if (nomParking.equalsIgnoreCase("Parking Maarif")) {
            return "maarif";
        }

        if (nomParking.equalsIgnoreCase("Parking Twin Center")) {
            return "twin_center";
        }

        if (nomParking.equalsIgnoreCase("Parking Casa Voyageurs")) {
            return "casa_voyageurs";
        }

        if (nomParking.equalsIgnoreCase("Parking Hassan II")) {
            return "hassan_ii";
        }

        return "";
    }
}