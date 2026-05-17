package com.example.myapplication;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TmdbResponse {

    @SerializedName("results")
    private List<TmdbMovie> results;

    public List<TmdbMovie> getResults() { return results; }

    public static class TmdbMovie {
        @SerializedName("id")
        private int id;

        @SerializedName("title")
        private String title;

        @SerializedName("overview")
        private String overview;

        @SerializedName("vote_average")
        private double voteAverage;

        @SerializedName("release_date")
        private String releaseDate;

        @SerializedName("poster_path")
        private String posterPath;

        public Movie toMovie() {
            return new Movie(id, title, overview, voteAverage, releaseDate, posterPath);
        }
    }
}