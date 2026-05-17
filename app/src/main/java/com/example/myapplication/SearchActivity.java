package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.SearchView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private SearchView searchView;
    private RecyclerView recyclerView;
    private MovieAdapter movieAdapter;
    private List<Movie> allMovies;
    private List<Movie> searchResults;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Rechercher un film");
        }

        initViews();
        setupSearch();
    }

    private void initViews() {
        searchView = findViewById(R.id.searchView);
        recyclerView = findViewById(R.id.searchRecyclerView);
        allMovies = MovieData.getMovies();
        searchResults = new ArrayList<>();

        movieAdapter = new MovieAdapter(searchResults, movie -> {
            Intent intent = new Intent(SearchActivity.this, MovieDetailActivity.class);
            intent.putExtra("movie_id", movie.getId());
            startActivity(intent);
            overridePendingTransition(R.anim.entry, R.anim.exit);
        });

        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView.setAdapter(movieAdapter);
    }

    private void setupSearch() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                performSearch(newText);
                return true;
            }
        });
    }

    private void performSearch(String query) {
        searchResults.clear();

        if (query != null && !query.isEmpty()) {
            for (Movie movie : allMovies) {
                if (movie.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                        movie.getGenre().toLowerCase().contains(query.toLowerCase()) ||
                        movie.getDirector().toLowerCase().contains(query.toLowerCase())) {
                    searchResults.add(movie);
                }
            }
        }

        movieAdapter.updateMovies(searchResults);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        overridePendingTransition(R.anim.entry, R.anim.exit);
        return true;
    }
}