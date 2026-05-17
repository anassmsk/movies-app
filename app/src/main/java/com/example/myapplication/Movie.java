package com.example.myapplication;

import java.util.List;

public class Movie {
    private int id;
    private String title;
    private String year;
    private double rating;
    private String duration;
    private String genre;
    private String director;
    private String description;
    private String posterPath;

    // Constructeur local
    public Movie(int id, String title, String year, double rating, String duration,
                 String genre, String director, List<String> cast,
                 String description, int imageResId) {
        this.id = id;
        this.title = title;
        this.year = year;
        this.rating = rating;
        this.duration = duration;
        this.genre = genre;
        this.director = director;
        this.description = description;
    }

    // Constructeur TMDB
    public Movie(int id, String title, String overview, double voteAverage,
                 String releaseDate, String posterPath) {
        this.id = id;
        this.title = title;
        this.description = overview;
        this.rating = voteAverage;
        this.year = releaseDate != null && releaseDate.length() >= 4
                ? releaseDate.substring(0, 4) : "";
        this.posterPath = posterPath;
        this.genre = "";
        this.director = "";
        this.duration = "";
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getYear() { return year; }
    public double getRating() { return rating; }
    public String getDuration() { return duration; }
    public String getGenre() { return genre; }
    public String getDirector() { return director; }
    public String getDescription() { return description; }
    public String getPosterPath() { return posterPath; }

    public String getFullPosterUrl() {
        if (posterPath != null && !posterPath.isEmpty()) {
            return "https://image.tmdb.org/t/p/w500" + posterPath;
        }
        return null;
    }
}