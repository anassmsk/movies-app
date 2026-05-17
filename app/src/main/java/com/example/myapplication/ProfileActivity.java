package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private TextView userNameText, userEmailText, moviesWatchedText, memberSinceText;
    private Button editProfileButton, logoutButton, watchlistButton;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mon Profil");
        }

        initViews();
        loadUserData();
        setupButtons();
    }

    private void initViews() {
        userNameText = findViewById(R.id.userNameText);
        userEmailText = findViewById(R.id.userEmailText);
        moviesWatchedText = findViewById(R.id.moviesWatchedText);
        memberSinceText = findViewById(R.id.memberSinceText);
        editProfileButton = findViewById(R.id.editProfileButton);
        logoutButton = findViewById(R.id.logoutButton);
        watchlistButton = findViewById(R.id.watchlistButton);
    }

    private void loadUserData() {
        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null) {
            // Email depuis Firebase Auth
            userEmailText.setText(user.getEmail());

            // Date d'inscription
            long creationTimestamp = user.getMetadata().getCreationTimestamp();
            String date = new SimpleDateFormat("MMMM yyyy", Locale.FRENCH)
                    .format(new Date(creationTimestamp));
            memberSinceText.setText("📅 Membre depuis: " + date);

            // Nom depuis Firestore
            db.collection("users").document(user.getUid())
                    .get()
                    .addOnSuccessListener(document -> {
                        if (document.exists()) {
                            String fullName = document.getString("fullName");
                            if (fullName != null) {
                                userNameText.setText(fullName);
                            }
                        }
                    });

            // Nombre de favoris depuis Firestore
            db.collection("users").document(user.getUid())
                    .collection("favorites")
                    .get()
                    .addOnSuccessListener(snapshot -> {
                        int count = snapshot.size();
                        moviesWatchedText.setText("❤️ Favoris: " + count);
                    });
        }
    }

    private void setupButtons() {
        editProfileButton.setOnClickListener(v -> {
            Toast.makeText(this, "Fonctionnalité bientôt disponible", Toast.LENGTH_SHORT).show();
        });

        watchlistButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, WatchlistActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.entry, R.anim.exit);
        });

        logoutButton.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        overridePendingTransition(R.anim.entry, R.anim.exit);
        return true;
    }
}