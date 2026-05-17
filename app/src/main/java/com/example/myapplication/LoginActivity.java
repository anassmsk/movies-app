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
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button bLogin, bFaceId;
    private TextView tvRegister;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        initViews();
        checkAlreadyLoggedIn();
        setupLoginButton();
        setupFaceIdButton();
        setupRegisterLink();
    }

    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        bLogin = findViewById(R.id.bLogin);
        bFaceId = findViewById(R.id.bFaceId);
        tvRegister = findViewById(R.id.tvRegister);
        progressBar = findViewById(R.id.progressBar);
    }

    private void checkAlreadyLoggedIn() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            goToHome();
        }
    }

    private void setupLoginButton() {
        bLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();

            if (email.isEmpty()) {
                etEmail.setError("Entrez votre email");
            } else if (password.isEmpty()) {
                etPassword.setError("Entrez votre mot de passe");
            } else {
                loginWithFirebase(email, password);
            }
        });
    }

    private void loginWithFirebase(String email, String password) {
        progressBar.setVisibility(View.VISIBLE);
        bLogin.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    bLogin.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Connexion réussie !",
                                Toast.LENGTH_SHORT).show();
                        goToHome();
                    } else {
                        Toast.makeText(this,
                                "Erreur: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void setupFaceIdButton() {
        // ✅ Ouvre FaceLoginActivity avec la caméra
        bFaceId.setVisibility(View.VISIBLE);
        bFaceId.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, FaceLoginActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.entry, R.anim.exit);
        });
    }

    private void goToHome() {
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        startActivity(intent);
        finish();
        overridePendingTransition(R.anim.entry, R.anim.exit);
    }

    private void setupRegisterLink() {
        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.entry, R.anim.exit);
        });
    }
}