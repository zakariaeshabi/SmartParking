package com.example.smartparking;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class MesReservationsActivity extends AppCompatActivity {

    LinearLayout reservationsContainer;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mes_reservations);

        reservationsContainer = findViewById(R.id.reservationsContainer);
        db = FirebaseFirestore.getInstance();

        chargerReservations();
    }

    private void chargerReservations() {
        db.collection("reservations")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    reservationsContainer.removeAllViews();

                    if (queryDocumentSnapshots.isEmpty()) {
                        TextView emptyText = new TextView(this);
                        emptyText.setText("Aucune réservation trouvée.");
                        emptyText.setTextColor(0xFFFFFFFF);
                        emptyText.setTextSize(18);
                        emptyText.setPadding(24, 24, 24, 24);

                        reservationsContainer.addView(emptyText);
                        return;
                    }

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {

                        String nomParking = doc.getString("nomParking");
                        String dateReservation = doc.getString("dateReservation");
                        String statut = doc.getString("statut");

                        Double prix = doc.getDouble("prix");
                        Long places = doc.getLong("places");

                        if (nomParking == null) nomParking = "Parking inconnu";
                        if (dateReservation == null) dateReservation = "Date inconnue";
                        if (statut == null) statut = "Statut inconnu";

                        String prixText = prix != null ? prix + " DH/h" : "Non défini";
                        String placesText = places != null ? String.valueOf(places) : "Non défini";

                        TextView reservationCard = new TextView(this);

                        reservationCard.setText(
                                "Parking : " + nomParking +
                                        "\nDate : " + dateReservation +
                                        "\nStatut : " + statut +
                                        "\nPrix : " + prixText +
                                        "\nPlaces : " + placesText
                        );

                        reservationCard.setTextColor(0xFFFFFFFF);
                        reservationCard.setTextSize(16);
                        reservationCard.setPadding(28, 28, 28, 28);
                        reservationCard.setBackgroundResource(R.drawable.bg_detail_card);

                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );

                        params.setMargins(0, 0, 0, 20);

                        reservationsContainer.addView(reservationCard, params);
                    }
                })
                .addOnFailureListener(error -> {
                    Toast.makeText(
                            this,
                            "Erreur : " + error.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}