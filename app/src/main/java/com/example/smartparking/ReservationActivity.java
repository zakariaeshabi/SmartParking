package com.example.smartparking;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;

import com.google.firebase.auth.FirebaseAuth;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReservationActivity extends AppCompatActivity {

    TextView txtNomParking, txtPrix, txtPlaces, txtNumeroPlace;
    Button btnConfirmer;

    String parkingId;
    String nomParking;
    String numeroPlace;
    int places;
    double prix;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        txtNomParking = findViewById(R.id.txtNomParking);
        txtPrix = findViewById(R.id.txtPrix);
        txtPlaces = findViewById(R.id.txtPlaces);
        txtNumeroPlace = findViewById(R.id.txtNumeroPlace);
        btnConfirmer = findViewById(R.id.btnConfirmer);

        parkingId = getIntent().getStringExtra("parkingId");
        nomParking = getIntent().getStringExtra("nom");
        places = getIntent().getIntExtra("places", 0);
        prix = getIntent().getDoubleExtra("prix", 0);
        numeroPlace = getIntent().getStringExtra("numeroPlace");

        if (nomParking == null) {
            nomParking = "Parking inconnu";
        }

        if (numeroPlace == null) {
            numeroPlace = "A-1";
        }

        txtNomParking.setText("Parking : " + nomParking);
        txtPrix.setText("Prix : " + prix + " DH/h");
        txtPlaces.setText("Places disponibles : " + places);
        txtNumeroPlace.setText("Place réservée : " + numeroPlace + " proche de la porte");

        btnConfirmer.setOnClickListener(v -> confirmerReservationAvecBackend());
    }

    private void confirmerReservationAvecBackend() {
        if (parkingId == null || parkingId.isEmpty()) {
            Toast.makeText(this, "Erreur : parkingId manquant", Toast.LENGTH_LONG).show();
            return;
        }

        btnConfirmer.setEnabled(false);
        btnConfirmer.setText("Réservation en cours...");

        String email = "utilisateur@smartparking.com";

        if (FirebaseAuth.getInstance().getCurrentUser() != null
                && FirebaseAuth.getInstance().getCurrentUser().getEmail() != null) {
            email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        }

        ParkingApi api = ApiClient.getRetrofit().create(ParkingApi.class);
        ReservationRequest request = new ReservationRequest(parkingId, email);

        api.reserver(request).enqueue(new Callback<ReservationResponse>() {
            @Override
            public void onResponse(Call<ReservationResponse> call, Response<ReservationResponse> response) {

                btnConfirmer.setEnabled(true);
                btnConfirmer.setText("Confirmer la réservation");

                if (response.isSuccessful() && response.body() != null) {

                    ReservationResponse reservation = response.body();

                    if (reservation.getNumeroPlace() != null) {
                        numeroPlace = reservation.getNumeroPlace();
                    }

                    afficherNotification();

                    Toast.makeText(
                            ReservationActivity.this,
                            "Réservation confirmée : " + numeroPlace,
                            Toast.LENGTH_LONG
                    ).show();

                    finish();

                } else {
                    Toast.makeText(
                            ReservationActivity.this,
                            "Réservation refusée par le backend",
                            Toast.LENGTH_LONG
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<ReservationResponse> call, Throwable t) {

                btnConfirmer.setEnabled(true);
                btnConfirmer.setText("Confirmer la réservation");

                Toast.makeText(
                        ReservationActivity.this,
                        "Erreur backend : " + t.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void afficherNotification() {
        String channelId = "reservation_channel";

        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (manager == null) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Réservations",
                    NotificationManager.IMPORTANCE_HIGH
            );
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Réservation confirmée")
                .setContentText("Votre place " + numeroPlace + " est réservée avec succès.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        manager.notify(1001, builder.build());
    }
}