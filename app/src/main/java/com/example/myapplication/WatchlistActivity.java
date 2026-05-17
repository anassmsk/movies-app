package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class WatchlistActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MovieAdapter movieAdapter;
    private List<Movie> watchlistMovies;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_watchlist);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("À voir plus tard");
        }

        initViews();
        loadWatchlist();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.watchlistRecyclerView);
        watchlistMovies = new ArrayList<>();
    }

    private void loadWatchlist() {
        // Films à voir plus tard (exemple)
        Movie movie2 = MovieData.getMovieById(2);
        Movie movie4 = MovieData.getMovieById(4);
        Movie movie6 = MovieData.getMovieById(6);
        Movie movie7 = MovieData.getMovieById(7);

        if (movie2 != null) watchlistMovies.add(movie2);
        if (movie4 != null) watchlistMovies.add(movie4);
        if (movie6 != null) watchlistMovies.add(movie6);
        if (movie7 != null) watchlistMovies.add(movie7);

        movieAdapter = new MovieAdapter(watchlistMovies, movie -> {
            Intent intent = new Intent(WatchlistActivity.this, MovieDetailActivity.class);
            intent.putExtra("movie_id", movie.getId());
            startActivity(intent);
            overridePendingTransition(R.anim.entry, R.anim.exit);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(movieAdapter);

        if (watchlistMovies.isEmpty()) {
            Toast.makeText(this, "Aucun film dans votre watchlist", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        overridePendingTransition(R.anim.entry, R.anim.exit);
        return true;
    }
}