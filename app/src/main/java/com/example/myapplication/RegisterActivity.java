package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName, etEmail, etPassword, etConfirmPassword;
    private Button bRegister;
    private TextView tvLogin;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        setupRegisterButton();
        setupLoginLink();
    }

    private void initViews() {
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        bRegister = findViewById(R.id.bRegister);
        tvLogin = findViewById(R.id.tvLogin);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupRegisterButton() {
        bRegister.setOnClickListener(v -> {
            String fullName = etFullName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();
            String confirmPassword = etConfirmPassword.getText().toString();

            if (fullName.isEmpty()) {
                etFullName.setError("Entrez votre nom complet");
            } else if (email.isEmpty()) {
                etEmail.setError("Entrez votre email");
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Email invalide");
            } else if (password.isEmpty()) {
                etPassword.setError("Entrez un mot de passe");
            } else if (password.length() < 6) {
                etPassword.setError("Au moins 6 caractères");
            } else if (!password.equals(confirmPassword)) {
                etConfirmPassword.setError("Les mots de passe ne correspondent pas");
            } else {
                registerUser(fullName, email, password);
            }
        });
    }

    private void registerUser(String fullName, String email, String password) {
        progressBar.setVisibility(View.VISIBLE);
        bRegister.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String uid = mAuth.getCurrentUser().getUid();
                        saveUserToFirestore(uid, fullName, email);
                    } else {
                        progressBar.setVisibility(View.GONE);
                        bRegister.setEnabled(true);
                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Erreur inconnue";
                        Toast.makeText(this, "Erreur: " + error,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveUserToFirestore(String uid, String fullName, String email) {
        Map<String, Object> user = new HashMap<>();
        user.put("fullName", fullName);
        user.put("email", email);
        user.put("createdAt", System.currentTimeMillis());

        db.collection("users").document(uid)
                .set(user)
                .addOnSuccessListener(unused -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Bienvenue " + fullName + " !",
                            Toast.LENGTH_SHORT).show();

                    // ✅ Aller à FaceRegisterActivity pour enregistrer le visage
                    Intent intent = new Intent(RegisterActivity.this,
                            FaceRegisterActivity.class);
                    intent.putExtra("fullName", fullName);
                    startActivity(intent);
                    finish();
                    overridePendingTransition(R.anim.entry, R.anim.exit);
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    bRegister.setEnabled(true);
                    Toast.makeText(this, "Erreur: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void setupLoginLink() {
        tvLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
            overridePendingTransition(R.anim.entry, R.anim.exit);
        });
    }
}