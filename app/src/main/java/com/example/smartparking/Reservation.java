package com.example.smartparking;

public class Reservation {

    private String id;
    private String nomParking;
    private int places;
    private double prix;
    private String dateReservation;
    private String statut;

    public Reservation() {
    }

    public Reservation(String id, String nomParking, int places, double prix, String dateReservation, String statut) {
        this.id = id;
        this.nomParking = nomParking;
        this.places = places;
        this.prix = prix;
        this.dateReservation = dateReservation;
        this.statut = statut;
    }

    public String getId() {
        return id;
    }

    public String getNomParking() {
        return nomParking;
    }

    public int getPlaces() {
        return places;
    }

    public double getPrix() {
        return prix;
    }

    public String getDateReservation() {
        return dateReservation;
    }

    public String getStatut() {
        return statut;
    }
}