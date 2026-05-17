package com.example.smartparking;

public class ReservationResponse {

    private Long id;
    private String parkingId;
    private String nomParking;
    private String emailUtilisateur;
    private String numeroPlace;
    private double prix;
    private String statut;
    private String dateReservation;

    public Long getId() {
        return id;
    }

    public String getParkingId() {
        return parkingId;
    }

    public String getNomParking() {
        return nomParking;
    }

    public String getEmailUtilisateur() {
        return emailUtilisateur;
    }

    public String getNumeroPlace() {
        return numeroPlace;
    }

    public double getPrix() {
        return prix;
    }

    public String getStatut() {
        return statut;
    }

    public String getDateReservation() {
        return dateReservation;
    }
}