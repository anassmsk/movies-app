package com.example.myapplication;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MovieData {

    public static List<Movie> getMovies() {
        List<Movie> movies = new ArrayList<>();

        movies.add(new Movie(1, "Avatar", "2009", 7.9, "2h 42min",
                "Science-Fiction", "James Cameron",
                Arrays.asList("Sam Worthington", "Zoe Saldana", "Sigourney Weaver"),
                "Un marine paraplégique est envoyé sur Pandora...", R.drawable.avatar));

        movies.add(new Movie(2, "Avengers: Endgame", "2019", 8.4, "3h 1min",
                "Action", "Anthony et Joe Russo",
                Arrays.asList("Robert Downey Jr.", "Chris Evans", "Scarlett Johansson"),
                "Les Avengers restants doivent inverser les dégâts causés par Thanos...", R.drawable.avenger));

        movies.add(new Movie(3, "Batman: The Dark Knight", "2008", 9.0, "2h 32min",
                "Action", "Christopher Nolan",
                Arrays.asList("Christian Bale", "Heath Ledger", "Aaron Eckhart"),
                "Batman affronte le Joker, un criminel nihiliste...", R.drawable.batman));

        movies.add(new Movie(4, "Good Deeds", "2012", 6.5, "1h 50min",
                "Drame", "Tyler Perry",
                Arrays.asList("Tyler Perry", "Thandie Newton", "Brian White"),
                "Un homme d'affaires riche voit sa vie changer...", R.drawable.good_deeds));

        movies.add(new Movie(5, "The Incredible Hulk", "2008", 6.7, "1h 52min",
                "Action", "Louis Leterrier",
                Arrays.asList("Edward Norton", "Liv Tyler", "Tim Roth"),
                "Bruce Banner devient le monstrueux Hulk...", R.drawable.hulk));

        movies.add(new Movie(6, "Jumanji", "2017", 7.0, "1h 59min",
                "Aventure", "Jake Kasdan",
                Arrays.asList("Dwayne Johnson", "Kevin Hart", "Jack Black"),
                "Quatre adolescents sont transportés dans Jumanji...", R.drawable.jumanji));

        movies.add(new Movie(7, "Venom", "2018", 6.7, "1h 52min",
                "Action", "Ruben Fleischer",
                Arrays.asList("Tom Hardy", "Michelle Williams", "Riz Ahmed"),
                "Un journaliste devient l'hôte d'un symbiote extraterrestre...", R.drawable.venom));

        return movies;
    }

    public static Movie getMovieById(int id) {
        for (Movie movie : getMovies()) {
            if (movie.getId() == id) {
                return movie;
            }
        }
        return null;
    }
}