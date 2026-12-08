![SmartParking](docs/assets/banner.svg)

# SmartParking — Application Android

Rechercher un parking, consulter ses disponibilités, réserver une place et retrouver son historique depuis une application Android native. Le projet associe cartographie, authentification Firebase, appels REST et assistant Gemini via Firebase AI Logic.

**Java · Android Views/XML · Google Maps · Firebase · Retrofit · ZXing**

[Backend associé](https://github.com/zakariaeshabi/smartparking-backend) · [Configuration](#démarrage) · [Architecture](#architecture)

## Fonctionnalités

| Parcours | Écrans et composants |
|---|---|
| Compte | Inscription, connexion, réinitialisation et profil Firebase |
| Recherche | Carte Google Maps, proximité et fiche parking |
| Réservation | Création et consultation de l'historique |
| QR code | Lecture par caméra avec ZXing |
| Assistance | Conversation Gemini contextualisée avec les parkings de démonstration |

Certaines vues utilisent Firestore ou les données locales de ParkingData ; Retrofit permet aussi l'accès au backend Spring Boot. Les trajets et durées présentés par l'assistant sont des estimations, sans garantie de trafic en temps réel.

## Architecture

~~~mermaid
flowchart LR
  U[Utilisateur] --> A[Application Android Java]
  A --> M[Google Maps et localisation]
  A --> F[Firebase Auth et Firestore]
  A --> AI[Firebase AI Logic / Gemini]
  A --> R[Retrofit]
  R --> B[API SmartParking Spring Boot]
  B --> D[(H2 de démonstration)]
~~~

## Démarrage

1. Cloner le dépôt et l'ouvrir dans Android Studio.
2. Installer Android SDK 35 et choisir un JDK compatible avec le wrapper Gradle du projet.
3. Créer sa propre application Firebase avec le package **com.example.smartparking**, puis télécharger **app/google-services.json** depuis Firebase. Ce fichier est ignoré par Git.
4. Activer les services utilisés : Authentication email/mot de passe, Firestore et Firebase AI Logic. Configurer les règles d'accès et App Check selon l'environnement.
5. Copier **secrets.properties.example** en **secrets.properties**, puis renseigner sa clé Google Maps. Activer Maps SDK for Android et limiter la clé au package et à l'empreinte de signature de son application.
6. Démarrer le [backend](https://github.com/zakariaeshabi/smartparking-backend), puis lancer l'application sur un émulateur ou appareil.

~~~powershell
Copy-Item secrets.properties.example secrets.properties
.gradlew.bat assembleDebug
.gradlew.bat testDebugUnitTest
~~~

Sur l'émulateur Android, **http://10.0.2.2:8080/** désigne le backend de l'ordinateur. Sur un téléphone réel, adapter l'adresse dans [ApiClient.java](app/src/main/java/com/example/smartparking/ApiClient.java). Les permissions caméra et localisation sont nécessaires aux parcours correspondants.

La clé Maps provient de secrets.properties ou de la variable d'environnement MAPS_API_KEY. Une clé embarquée dans une application mobile reste récupérable : les restrictions Google Cloud et les règles Firebase assurent la protection des services. Voir la [documentation Google Maps](https://developers.google.com/maps/documentation/android-sdk/config).

## Structure

~~~text
app/src/main/java/com/example/smartparking/
  ApiClient.java, ParkingApi.java     Client REST
  LoginActivity.java                Authentification
  MapsActivity.java                 Carte
  ReservationActivity.java          Réservation
  ChatBotActivity.java              Assistant Firebase AI
app/src/main/res/                   Interfaces XML et thème
gradle/                            Wrapper et catalogue
secrets.properties.example         Modèle sans clé
~~~

## Vérification et périmètre

Le dépôt contient un test unitaire et un test instrumenté de démarrage. Les parcours Maps, Firebase, QR et IA nécessitent une configuration cloud et un appareil ; ils ne sont pas validés par la simple compilation. Le backend d'exercice doit être renforcé avant une exposition publique, notamment pour vérifier les jetons Firebase côté serveur.

## Sécurité et contribution

Consulter [SECURITY.md](SECURITY.md) pour la configuration locale et les signalements. Pour proposer une modification, ouvrir une branche avec une description du problème, les changements et les vérifications effectuées. Utiliser uniquement des données fictives dans les exemples et captures.

## Autres projets

[SmartRecruit IA](https://github.com/zakariaeshabi/SmartRecruitIA) · [SmartParking Android](https://github.com/zakariaeshabi/SmartParking-project) · [API SmartParking](https://github.com/zakariaeshabi/smartparking-backend) · [Med-RDV](https://github.com/zakariaeshabi/Med-RDV) · [EMSI Connect](https://github.com/zakariaeshabi/EMSI_Connect_Supabase) · [Prototype Flutter](https://github.com/zakariaeshabi/Trying_flutter)
