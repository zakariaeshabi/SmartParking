package com.example.smartparking;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    EditText emailForgot;
    Button btnResetPassword;
    TextView backLogin;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        auth = FirebaseAuth.getInstance();

        emailForgot = findViewById(R.id.emailForgot);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        backLogin = findViewById(R.id.backLogin);

        btnResetPassword.setOnClickListener(v -> {

            String email = emailForgot.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(this, "Entrez votre email", Toast.LENGTH_SHORT).show();
                return;
            }

            auth.sendPasswordResetEmail(email)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(
                                this,
                                "Email de réinitialisation envoyé",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();
                    })
                    .addOnFailureListener(error -> {
                        Toast.makeText(
                                this,
                                "Erreur : " + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    });
        });

        backLogin.setOnClickListener(v -> finish());
    }
}