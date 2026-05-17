package com.example.smartparking;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.ai.type.Content;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.GenerativeModel;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.ai.type.GenerativeBackend;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.ArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ChatBotActivity extends AppCompatActivity {

    LinearLayout chatContainer;
    EditText inputMessage;
    Button btnSend;
    ScrollView scrollView;

    GenerativeModelFutures model;
    Executor executor = Executors.newSingleThreadExecutor();

    double userLat = 33.5731;
    double userLon = -7.5898;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        chatContainer = findViewById(R.id.chatContainer);
        inputMessage = findViewById(R.id.inputMessage);
        btnSend = findViewById(R.id.btnSend);
        scrollView = findViewById(R.id.scrollView);

        initialiserGemini();

        ajouterMessageBot(
                "Salam 👋 Je suis un vrai assistant Gemini AI.\n\n" +
                        "Tu peux écrire en français, darija, arabe ou anglais.\n\n" +
                        "Exemples :\n" +
                        "- Fin parking qrib menni ?\n" +
                        "- أقرب موقف سيارات؟\n" +
                        "- Quel parking est le moins cher ?\n" +
                        "- Donne-moi le meilleur parking avec places disponibles.\n" +
                        "- Est-ce que la route est chargée ?"
        );

        btnSend.setOnClickListener(v -> envoyerMessageGemini());
    }

    private void initialiserGemini() {
        GenerativeModel firebaseAI = FirebaseAI.getInstance(
                GenerativeBackend.googleAI()
        ).generativeModel("gemini-2.5-flash");

        model = GenerativeModelFutures.from(firebaseAI);
    }

    private void envoyerMessageGemini() {
        String message = inputMessage.getText().toString().trim();

        if (message.isEmpty()) {
            Toast.makeText(this, "Écris un message", Toast.LENGTH_SHORT).show();
            return;
        }

        ajouterMessageUser(message);
        inputMessage.setText("");

        ajouterMessageBot("Gemini réfléchit...");

        String prompt = construirePromptSmartParking(message);

        Content content = new Content.Builder()
                .addText(prompt)
                .build();

        ListenableFuture<GenerateContentResponse> response = model.generateContent(content);
        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                String text = result.getText();

                runOnUiThread(() -> {
                    supprimerDernierMessage();
                    ajouterMessageBot(text);
                });
            }

            @Override
            public void onFailure(Throwable t) {
                runOnUiThread(() -> {
                    supprimerDernierMessage();
                    ajouterMessageBot("Erreur Gemini : " + t.getMessage());
                });
            }
        }, executor);
    }

    private String construirePromptSmartParking(String questionUtilisateur) {
        ArrayList<Parking> parkings = ParkingData.getParkingsCasablanca();

        StringBuilder data = new StringBuilder();

        for (Parking p : parkings) {
            double distance = DistanceUtils.calculerDistanceKm(
                    userLat,
                    userLon,
                    p.getLatitude(),
                    p.getLongitude()
            );

            int duree = DistanceUtils.estimerDureeMinutes(distance);

            data.append("- ")
                    .append(p.getNom())
                    .append(" | distance approx: ")
                    .append(String.format("%.2f", distance))
                    .append(" km")
                    .append(" | durée approx: ")
                    .append(duree)
                    .append(" min")
                    .append(" | places: ")
                    .append(p.getPlacesDisponibles())
                    .append(" | prix: ")
                    .append(p.getPrixParHeure())
                    .append(" DH/h")
                    .append("\n");
        }

        return
                "Tu es SmartParking AI, un assistant LLM intégré dans une application Android de parking intelligent à Casablanca.\n" +
                        "Réponds dans la même langue que l'utilisateur : français, darija marocaine, arabe ou anglais.\n" +
                        "Sois court, utile, professionnel et naturel.\n\n" +

                        "Données disponibles des parkings :\n" +
                        data + "\n" +

                        "Règles :\n" +
                        "1. Si l'utilisateur demande le parking le plus proche, choisis celui avec la plus petite distance.\n" +
                        "2. Si l'utilisateur demande le moins cher, choisis le prix le plus bas.\n" +
                        "3. Si l'utilisateur demande les places disponibles, choisis le plus disponible.\n" +
                        "4. Si l'utilisateur parle d'embouteillage, donne un conseil prudent : éviter heures de pointe, choisir parking proche, privilégier route principale si distance courte.\n" +
                        "5. Ne prétends pas avoir du trafic temps réel exact. Dis que la durée est approximative si nécessaire.\n" +
                        "6. Propose une action claire : réserver, ouvrir itinéraire, ou choisir autre parking.\n\n" +

                        "Question utilisateur : " + questionUtilisateur;
    }

    private void ajouterMessageUser(String text) {
        TextView view = new TextView(this);
        view.setText("Vous : " + text);
        view.setTextColor(0xFFFFFFFF);
        view.setTextSize(15);
        view.setPadding(22, 18, 22, 18);
        view.setBackgroundResource(R.drawable.bg_user_message);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(40, 8, 0, 8);

        chatContainer.addView(view, params);
        scrollDown();
    }

    private void ajouterMessageBot(String text) {
        TextView view = new TextView(this);
        view.setText("AI : " + text);
        view.setTextColor(0xFFFFFFFF);
        view.setTextSize(15);
        view.setPadding(22, 18, 22, 18);
        view.setBackgroundResource(R.drawable.bg_bot_message);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 8, 40, 8);

        chatContainer.addView(view, params);
        scrollDown();
    }

    private void supprimerDernierMessage() {
        int count = chatContainer.getChildCount();
        if (count > 0) {
            chatContainer.removeViewAt(count - 1);
        }
    }

    private void scrollDown() {
        scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
}