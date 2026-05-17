package com.example.smartparking;

public class ReservationRequest {

    private String parkingId;
    private String emailUtilisateur;

    public ReservationRequest(String parkingId, String emailUtilisateur) {
        this.parkingId = parkingId;
        this.emailUtilisateur = emailUtilisateur;
    }

    public String getParkingId() {
        return parkingId;
    }

    public String getEmailUtilisateur() {
        return emailUtilisateur;
    }
}