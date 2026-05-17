package com.example.myapplication;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.SearchView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class HomeActivity extends AppCompatActivity {

    private static final String API_KEY = "011c3daeb617b9b57e4136ec46d6f891";
    private static final String BASE_URL = "https://api.themoviedb.org/3/";

    private RecyclerView recyclerView;
    private MovieAdapter movieAdapter;
    private SearchView searchView;
    private BottomNavigationView bottomNavigationView;
    private ProgressBar progressBar;
    private List<Movie> movieList = new ArrayList<>();
    private TmdbApi tmdbApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        initRetrofit();
        initViews();
        setupRecyclerView();
        setupSearchView();
        setupBottomNavigation();
        loadPopularMovies();
    }

    private void initRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        tmdbApi = retrofit.create(TmdbApi.class);
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        searchView = findViewById(R.id.searchView);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        progressBar = findViewById(R.id.progressBar);
        FloatingActionButton fabChat = findViewById(R.id.fabChat);
        fabChat.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ChatActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.entry, R.anim.exit);
        });
    }

    private void setupRecyclerView() {
        movieAdapter = new MovieAdapter(movieList, movie -> {
            Intent intent = new Intent(HomeActivity.this, MovieDetailActivity.class);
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

    private void loadPopularMovies() {
        progressBar.setVisibility(View.VISIBLE);
        tmdbApi.getPopularMovies(API_KEY, "fr-FR", 1)
                .enqueue(new Callback<TmdbResponse>() {
                    @Override
                    public void onResponse(Call<TmdbResponse> call,
                                           Response<TmdbResponse> response) {
                        progressBar.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null) {
                            movieList.clear();
                            for (TmdbResponse.TmdbMovie m : response.body().getResults()) {
                                movieList.add(m.toMovie());
                            }
                            movieAdapter.updateMovies(movieList);
                        }
                    }

                    @Override
                    public void onFailure(Call<TmdbResponse> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(HomeActivity.this,
                                "Erreur réseau: " + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchMovies(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.isEmpty()) loadPopularMovies();
                return true;
            }
        });
    }

    private void searchMovies(String query) {
        progressBar.setVisibility(View.VISIBLE);
        tmdbApi.searchMovies(API_KEY, query, "fr-FR")
                .enqueue(new Callback<TmdbResponse>() {
                    @Override
                    public void onResponse(Call<TmdbResponse> call,
                                           Response<TmdbResponse> response) {
                        progressBar.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null) {
                            movieList.clear();
                            for (TmdbResponse.TmdbMovie m : response.body().getResults()) {
                                movieList.add(m.toMovie());
                            }
                            movieAdapter.updateMovies(movieList);
                        }
                    }

                    @Override
                    public void onFailure(Call<TmdbResponse> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(HomeActivity.this,
                                "Erreur: " + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                loadPopularMovies();
                return true;
            } else if (itemId == R.id.nav_favorites) {
                startActivity(new Intent(this, FavoritesActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            } else if (itemId == R.id.nav_search) {
                startActivity(new Intent(this, SearchActivity.class));
                return true;
            }
            return false;
        });
    }
}