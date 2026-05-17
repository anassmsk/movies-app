package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MovieAdapter movieAdapter;
    private List<Movie> favoriteMovies;
    private ProgressBar progressBar;
    private TextView emptyText;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // ✅ Setup Toolbar avec bouton retour
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mes Favoris");
        }

        initViews();
        loadFavorites();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.favoritesRecyclerView);
        progressBar = findViewById(R.id.progressBar);
        emptyText = findViewById(R.id.emptyText);
        favoriteMovies = new ArrayList<>();

        movieAdapter = new MovieAdapter(favoriteMovies, movie -> {
            Intent intent = new Intent(FavoritesActivity.this, MovieDetailActivity.class);
            intent.putExtra("movie_id", movie.getId());
            intent.putExtra("movie_title", movie.getTitle());
            intent.putExtra("movie_description", movie.getDescription());
            intent.putExtra("movie_rating", movie.getRating());
            intent.putExtra("movie_year", movie.getYear());
            intent.putExtra("movie_poster", movie.getPosterPath());
            startActivity(intent);
            overridePendingTransition(R.anim.entry, R.anim.exit);
        });

        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView.setAdapter(movieAdapter);
    }

    private void loadFavorites() {
        String uid = mAuth.getCurrentUser() != null
                ? mAuth.getCurrentUser().getUid() : null;

        if (uid == null) {
            Toast.makeText(this, "Connectez-vous pour voir vos favoris",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        db.collection("users").document(uid)
                .collection("favorites")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    progressBar.setVisibility(View.GONE);
                    favoriteMovies.clear();

                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        int id = doc.getLong("id") != null
                                ? doc.getLong("id").intValue() : 0;
                        String title = doc.getString("title");
                        String overview = doc.getString("overview");
                        double rating = doc.getDouble("rating") != null
                                ? doc.getDouble("rating") : 0.0;
                        String releaseDate = doc.getString("releaseDate");
                        String posterPath = doc.getString("posterPath");

                        Movie movie = new Movie(id, title, overview,
                                rating, releaseDate, posterPath);
                        favoriteMovies.add(movie);
                    }

                    movieAdapter.updateMovies(favoriteMovies);

                    if (favoriteMovies.isEmpty()) {
                        emptyText.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        emptyText.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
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