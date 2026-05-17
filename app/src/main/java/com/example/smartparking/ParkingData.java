package com.example.smartparking;

import java.util.ArrayList;

public class ParkingData {

    public static ArrayList<Parking> getParkingsCasablanca() {
        ArrayList<Parking> parkings = new ArrayList<>();

        parkings.add(new Parking(
                "morocco_mall",
                "Parking Morocco Mall",
                33.5759,
                -7.7067,
                22,
                80,
                8.0,
                "SMARTPARKING:morocco_mall",
                "ouvert"
        ));

        parkings.add(new Parking(
                "anfa_place",
                "Parking Anfa Place",
                33.5991,
                -7.6636,
                18,
                60,
                7.0,
                "SMARTPARKING:anfa_place",
                "ouvert"
        ));

        parkings.add(new Parking(
                "maarif",
                "Parking Maarif",
                33.5862,
                -7.6326,
                14,
                45,
                6.0,
                "SMARTPARKING:maarif",
                "ouvert"
        ));

        parkings.add(new Parking(
                "twin_center",
                "Parking Twin Center",
                33.5869,
                -7.6320,
                10,
                50,
                7.5,
                "SMARTPARKING:twin_center",
                "ouvert"
        ));

        parkings.add(new Parking(
                "casa_voyageurs",
                "Parking Casa Voyageurs",
                33.5899,
                -7.5907,
                25,
                100,
                5.0,
                "SMARTPARKING:casa_voyageurs",
                "ouvert"
        ));

        parkings.add(new Parking(
                "hassan_ii",
                "Parking Hassan II",
                33.6084,
                -7.6325,
                16,
                70,
                6.5,
                "SMARTPARKING:hassan_ii",
                "ouvert"
        ));

        return parkings;
    }
}