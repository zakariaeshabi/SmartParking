package com.example.smartparking;

public class Parking {

    private String id;
    private String nom;
    private double latitude;
    private double longitude;
    private int placesDisponibles;
    private int placesTotales;
    private double prixParHeure;
    private String qrCode;
    private String statut;

    public Parking() {
        // Obligatoire pour Firebase
    }

    public Parking(String id, String nom, double latitude, double longitude,
                   int placesDisponibles, int placesTotales,
                   double prixParHeure, String qrCode, String statut) {
        this.id = id;
        this.nom = nom;
        this.latitude = latitude;
        this.longitude = longitude;
        this.placesDisponibles = placesDisponibles;
        this.placesTotales = placesTotales;
        this.prixParHeure = prixParHeure;
        this.qrCode = qrCode;
        this.statut = statut;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public int getPlacesDisponibles() {
        return placesDisponibles;
    }

    public int getPlacesTotales() {
        return placesTotales;
    }

    public double getPrixParHeure() {
        return prixParHeure;
    }

    public String getQrCode() {
        return qrCode;
    }

    public String getStatut() {
        return statut;
    }
}