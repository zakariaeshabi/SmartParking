# SmartParking - Application Android

SmartParking est une application mobile Android intelligente pour la recherche, la réservation et la navigation vers les parkings.

## Backend associé

Ce projet Android communique avec un backend Spring Boot via des API REST.

Lien du backend :
https://github.com/zakariaeshabi/smartparking-backend

## Rôle de l'application Android

- Authentification avec Firebase
- Affichage des parkings sur Google Maps
- Recherche du parking le plus proche
- Scan QR Code
- Réservation d'une place
- Historique des réservations
- Assistant Gemini AI
- Communication avec le backend via Retrofit

## Communication avec le backend

Sur émulateur Android, l'application utilise :

```text
http://10.0.2.2:8080/
