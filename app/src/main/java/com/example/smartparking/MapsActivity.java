package com.example.smartparking;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FirebaseFirestore db;
    private ParkingApi api;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        db = FirebaseFirestore.getInstance();
        api = ApiClient.getRetrofit().create(ParkingApi.class);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        LatLng casa = new LatLng(33.5731, -7.5898);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(casa, 12));

        activerLocalisation();
        chargerParkingsDepuisBackend();

        mMap.setOnMarkerClickListener(marker -> {
            String parkingId = (String) marker.getTag();

            if (parkingId != null) {
                ouvrirDetailParkingDepuisBackend(parkingId);
            }

            return true;
        });
    }

    private void chargerParkingsDepuisBackend() {
        api.getParkings().enqueue(new Callback<List<Parking>>() {
            @Override
            public void onResponse(Call<List<Parking>> call, Response<List<Parking>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    afficherParkingsSurMap(response.body());
                } else {
                    Toast.makeText(
                            MapsActivity.this,
                            "Backend indisponible, chargement depuis Firebase...",
                            Toast.LENGTH_SHORT
                    ).show();

                    chargerParkingsDepuisFirestore();
                }
            }

            @Override
            public void onFailure(Call<List<Parking>> call, Throwable t) {
                Toast.makeText(
                        MapsActivity.this,
                        "Backend non lancé, chargement depuis Firebase...",
                        Toast.LENGTH_SHORT
                ).show();

                chargerParkingsDepuisFirestore();
            }
        });
    }

    private void afficherParkingsSurMap(List<Parking> parkings) {
        if (mMap == null) {
            return;
        }

        mMap.clear();

        for (Parking parking : parkings) {
            if (parking == null) {
                continue;
            }

            String id = parking.getId();
            String nom = parking.getNom();

            if (id == null || nom == null) {
                continue;
            }

            LatLng position = new LatLng(
                    parking.getLatitude(),
                    parking.getLongitude()
            );

            Marker marker = mMap.addMarker(
                    new MarkerOptions()
                            .position(position)
                            .title(nom)
                            .snippet(
                                    "Places : " + parking.getPlacesDisponibles()
                                            + " | Prix : " + parking.getPrixParHeure() + " DH/h"
                                            + " | " + parking.getStatut()
                            )
            );

            if (marker != null) {
                marker.setTag(id);
            }
        }
    }

    private void chargerParkingsDepuisFirestore() {
        db.collection("parkings")
                .addSnapshotListener((snapshots, error) -> {

                    if (error != null) {
                        Toast.makeText(
                                MapsActivity.this,
                                "Erreur Firestore : " + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    if (snapshots == null) {
                        return;
                    }

                    mMap.clear();

                    for (QueryDocumentSnapshot doc : snapshots) {

                        String id = doc.getString("id");
                        String nom = doc.getString("nom");
                        Double lat = doc.getDouble("latitude");
                        Double lng = doc.getDouble("longitude");
                        Double prix = doc.getDouble("prixParHeure");
                        Long places = doc.getLong("placesDisponibles");
                        String statut = doc.getString("statut");

                        if (id == null || nom == null || lat == null || lng == null || prix == null || places == null) {
                            continue;
                        }

                        if (statut == null) {
                            statut = "ouvert";
                        }

                        LatLng position = new LatLng(lat, lng);

                        Marker marker = mMap.addMarker(
                                new MarkerOptions()
                                        .position(position)
                                        .title(nom)
                                        .snippet(
                                                "Places : " + places
                                                        + " | Prix : " + prix + " DH/h"
                                                        + " | " + statut
                                        )
                        );

                        if (marker != null) {
                            marker.setTag(id);
                        }
                    }
                });
    }

    private void ouvrirDetailParkingDepuisBackend(String parkingId) {
        api.getParkingById(parkingId).enqueue(new Callback<Parking>() {
            @Override
            public void onResponse(Call<Parking> call, Response<Parking> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ouvrirDetailParking(response.body());
                } else {
                    ouvrirDetailParkingDepuisFirestore(parkingId);
                }
            }

            @Override
            public void onFailure(Call<Parking> call, Throwable t) {
                ouvrirDetailParkingDepuisFirestore(parkingId);
            }
        });
    }

    private void ouvrirDetailParking(Parking parking) {
        if (parking == null) {
            Toast.makeText(this, "Parking introuvable", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(MapsActivity.this, ParkingDetailActivity.class);

        intent.putExtra("parkingId", parking.getId());
        intent.putExtra("nom", parking.getNom());
        intent.putExtra("latitude", parking.getLatitude());
        intent.putExtra("longitude", parking.getLongitude());
        intent.putExtra("prix", parking.getPrixParHeure());
        intent.putExtra("places", parking.getPlacesDisponibles());

        startActivity(intent);
    }

    private void ouvrirDetailParkingDepuisFirestore(String parkingId) {
        db.collection("parkings")
                .document(parkingId)
                .get()
                .addOnSuccessListener(doc -> {

                    if (!doc.exists()) {
                        Toast.makeText(this, "Parking introuvable", Toast.LENGTH_SHORT).show();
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

                    Intent intent = new Intent(MapsActivity.this, ParkingDetailActivity.class);

                    intent.putExtra("parkingId", id);
                    intent.putExtra("nom", nom);
                    intent.putExtra("latitude", latitude);
                    intent.putExtra("longitude", longitude);
                    intent.putExtra("prix", prix);
                    intent.putExtra("places", places.intValue());

                    startActivity(intent);
                })
                .addOnFailureListener(error -> {
                    Toast.makeText(
                            this,
                            "Erreur : " + error.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void activerLocalisation() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED) {

            mMap.setMyLocationEnabled(true);
            mMap.getUiSettings().setMyLocationButtonEnabled(true);
            mMap.getUiSettings().setZoomControlsEnabled(true);

        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                activerLocalisation();
            } else {
                Toast.makeText(this, "Permission GPS refusée", Toast.LENGTH_SHORT).show();
            }
        }
    }
}