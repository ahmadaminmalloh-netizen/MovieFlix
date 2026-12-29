package movie;

import java.util.*;

enum Genre { THRILLER, HORROR, COMEDY }

class Movie {
    private final String name;
    private final Genre genre;

    Movie(String name, Genre genre) {
        this.name = name;
        this.genre = genre;
    }

    String getName() { return name; }
    Genre getGenre() { return genre; }
}

interface Observer {
    void update(Movie movie);
}

interface Subject {
    void subscribe(Genre genre, Observer observer);
    void unsubscribe(Genre genre, Observer observer);
    void notifyObservers(Movie movie);
}

class MovieFlix implements Subject {
    private final Map<Genre, Set<Observer>> subscribers = new EnumMap<>(Genre.class);

    MovieFlix() {
        for (Genre g : Genre.values()) {
            subscribers.put(g, new LinkedHashSet<>());
        }
    }

    @Override
    public void subscribe(Genre genre, Observer observer) {
        subscribers.get(genre).add(observer);
    }

    @Override
    public void unsubscribe(Genre genre, Observer observer) {
        subscribers.get(genre).remove(observer);
    }

    @Override
    public void notifyObservers(Movie movie) {
        for (Observer o : subscribers.get(movie.getGenre())) {
            o.update(movie);
        }
    }

    void uploadMovie(Movie movie) {
        System.out.println("\nUploaded: " + movie.getName());
        notifyObservers(movie);
    }
}

class User implements Observer {
    private final String name;
    private final Subject platform;

    User(String name, Subject platform) {
        this.name = name;
        this.platform = platform;
    }

    void addFavorite(Genre genre) {
        platform.subscribe(genre, this);
    }

    void removeFavorite(Genre genre) {
        platform.unsubscribe(genre, this);
    }

    @Override
    public void update(Movie movie) {
        System.out.println("To " + name + ": new " + movie.getGenre()
                + " movie \"" + movie.getName() + "\"");
    }
}

public class Main {
    public static void main(String[] args) {
        MovieFlix app = new MovieFlix();
        User ali = new User("Ali", app);
        User sara = new User("Sara", app);

        ali.addFavorite(Genre.HORROR);
        sara.addFavorite(Genre.HORROR);
        sara.addFavorite(Genre.COMEDY);

        app.uploadMovie(new Movie("The Conjuring", Genre.HORROR));
        app.uploadMovie(new Movie("The Mask", Genre.COMEDY));

        ali.removeFavorite(Genre.HORROR);
        ali.addFavorite(Genre.THRILLER);

        app.uploadMovie(new Movie("Insidious", Genre.HORROR));
        app.uploadMovie(new Movie("Se7en", Genre.THRILLER));
    }
}
