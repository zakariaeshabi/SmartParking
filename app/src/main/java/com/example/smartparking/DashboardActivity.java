package com.example.smartparking;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class DashboardActivity extends AppCompatActivity {

    Button btnMap;
    Button btnFindParking;
    Button btnReservations;
    Button btnProfile;
    Button btnQr;
    Button btnChatBot;
    Button btnShowQrCodes;
    Button btnSeedParkings;
    Button btnLogout;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        auth = FirebaseAuth.getInstance();

        btnMap = findViewById(R.id.btnMap);
        btnFindParking = findViewById(R.id.btnFindParking);
        btnReservations = findViewById(R.id.btnReservations);
        btnProfile = findViewById(R.id.btnProfile);
        btnQr = findViewById(R.id.btnQr);
        btnChatBot = findViewById(R.id.btnChatBot);
        btnShowQrCodes = findViewById(R.id.btnShowQrCodes);
        btnSeedParkings = findViewById(R.id.btnSeedParkings);
        btnLogout = findViewById(R.id.btnLogout);

        btnMap.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, MapsActivity.class));
        });

        btnFindParking.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, NearestParkingActivity.class));
        });

        btnReservations.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, ReservationsHistoryActivity.class));
        });

        btnProfile.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, ProfileActivity.class));
        });

        btnChatBot.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, ChatBotActivity.class));
        });

        btnQr.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, QrScannerActivity.class));
        });

        btnShowQrCodes.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, ParkingQrCodesActivity.class));
        });

        btnSeedParkings.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, SeedParkingsActivity.class));
        });

        btnLogout.setOnClickListener(v -> {
            auth.signOut();

            Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            finish();
        });
    }
}