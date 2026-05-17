package com.example.myapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class MovieDetailActivity extends AppCompatActivity {

    private ImageView posterImage;
    private TextView titleText, yearText, ratingText, durationText, genreText;
    private TextView directorText, castText, descriptionText;
    private FloatingActionButton favoriteButton;
    private Button trailerButton;

    private Movie currentMovie;
    private boolean isFavorite = false;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        loadMovieData();
        setupButtons();
    }

    private void initViews() {
        posterImage = findViewById(R.id.posterImage);
        titleText = findViewById(R.id.titleText);
        yearText = findViewById(R.id.yearText);
        ratingText = findViewById(R.id.ratingText);
        durationText = findViewById(R.id.durationText);
        genreText = findViewById(R.id.genreText);
        directorText = findViewById(R.id.directorText);
        castText = findViewById(R.id.castText);
        descriptionText = findViewById(R.id.descriptionText);
        favoriteButton = findViewById(R.id.favoriteButton);
        trailerButton = findViewById(R.id.trailerButton);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
    }

    private void loadMovieData() {
        int movieId = getIntent().getIntExtra("movie_id", 0);
        String title = getIntent().getStringExtra("movie_title");
        String description = getIntent().getStringExtra("movie_description");
        double rating = getIntent().getDoubleExtra("movie_rating", 0.0);
        String year = getIntent().getStringExtra("movie_year");
        String posterPath = getIntent().getStringExtra("movie_poster");

        currentMovie = new Movie(movieId, title, description, rating, year, posterPath);

        titleText.setText(currentMovie.getTitle());
        yearText.setText("📅 " + currentMovie.getYear());
        ratingText.setText(String.format("★ %.1f/10", currentMovie.getRating()));
        durationText.setText("");
        genreText.setText("");
        directorText.setText("");
        castText.setText("");
        descriptionText.setText(currentMovie.getDescription());

        String imageUrl = currentMovie.getFullPosterUrl();
        if (imageUrl != null) {
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(posterImage);
        } else {
            posterImage.setImageResource(R.mipmap.ic_launcher);
        }

        checkIfFavorite();
    }

    private void checkIfFavorite() {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();

        db.collection("users").document(uid)
                .collection("favorites")
                .document(String.valueOf(currentMovie.getId()))
                .get()
                .addOnSuccessListener(doc -> {
                    isFavorite = doc.exists();
                    updateFavoriteButton();
                });
    }

    private void updateFavoriteButton() {
        if (isFavorite) {
            favoriteButton.setBackgroundTintList(
                    ContextCompat.getColorStateList(this, android.R.color.holo_red_light));
        } else {
            favoriteButton.setBackgroundTintList(
                    ContextCompat.getColorStateList(this, android.R.color.holo_blue_light));
        }
    }

    private void setupButtons() {
        favoriteButton.setOnClickListener(v -> {
            if (mAuth.getCurrentUser() == null) {
                Toast.makeText(this, "Connectez-vous d'abord",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            if (isFavorite) {
                removeFromFavorites();
            } else {
                addToFavorites();
            }
        });

        trailerButton.setOnClickListener(v -> {
            Toast.makeText(this,
                    "Bande-annonce de " + currentMovie.getTitle(),
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void addToFavorites() {
        String uid = mAuth.getCurrentUser().getUid();

        Map<String, Object> favorite = new HashMap<>();
        favorite.put("id", currentMovie.getId());
        favorite.put("title", currentMovie.getTitle());
        favorite.put("overview", currentMovie.getDescription());
        favorite.put("rating", currentMovie.getRating());
        favorite.put("releaseDate", currentMovie.getYear());
        favorite.put("posterPath", currentMovie.getPosterPath());

        db.collection("users").document(uid)
                .collection("favorites")
                .document(String.valueOf(currentMovie.getId()))
                .set(favorite)
                .addOnSuccessListener(unused -> {
                    isFavorite = true;
                    updateFavoriteButton();
                    Toast.makeText(this, "❤️ Ajouté aux favoris !",
                            Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erreur: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void removeFromFavorites() {
        String uid = mAuth.getCurrentUser().getUid();

        db.collection("users").document(uid)
                .collection("favorites")
                .document(String.valueOf(currentMovie.getId()))
                .delete()
                .addOnSuccessListener(unused -> {
                    isFavorite = false;
                    updateFavoriteButton();
                    Toast.makeText(this, "💔 Retiré des favoris",
                            Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erreur: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        overridePendingTransition(R.anim.entry, R.anim.exit);
        return true;
    }
}