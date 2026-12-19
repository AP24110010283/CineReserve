package model;

/**
 * Model representing a movie with rich metadata, poster, cinematic backdrop, and cast info.
 */
public class Movie {
    private int movieId;
    private String title;
    private String description;
    private String genre;
    private String language;
    private int duration; // in minutes
    private String releaseDate;
    private String posterPath;
    private String backdropPath;
    private double rating;
    private int releaseYear;
    private String castMembers;
    private String status; // 'NOW_SHOWING', 'UPCOMING'

    public Movie() {}

    public Movie(int movieId, String title, String description, String genre, String language,
                 int duration, String releaseDate, String posterPath, String status) {
        this(movieId, title, description, genre, language, duration, releaseDate, posterPath,
             null, 8.5, 2024, "", status);
    }

    public Movie(int movieId, String title, String description, String genre, String language,
                 int duration, String releaseDate, String posterPath, String backdropPath,
                 double rating, int releaseYear, String castMembers, String status) {
        this.movieId = movieId;
        this.title = title;
        this.description = description;
        this.genre = genre;
        this.language = language;
        this.duration = duration;
        this.releaseDate = releaseDate;
        this.posterPath = posterPath;
        this.backdropPath = backdropPath;
        this.rating = rating;
        this.releaseYear = releaseYear;
        this.castMembers = castMembers;
        this.status = status;
    }

    public int getMovieId() { return movieId; }
    public void setMovieId(int movieId) { this.movieId = movieId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public String getReleaseDate() { return releaseDate; }
    public void setReleaseDate(String releaseDate) { this.releaseDate = releaseDate; }

    public String getPosterPath() { return posterPath; }
    public void setPosterPath(String posterPath) { this.posterPath = posterPath; }

    public String getBackdropPath() { return backdropPath; }
    public void setBackdropPath(String backdropPath) { this.backdropPath = backdropPath; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getReleaseYear() { return releaseYear; }
    public void setReleaseYear(int releaseYear) { this.releaseYear = releaseYear; }

    public String getCastMembers() { return castMembers; }
    public void setCastMembers(String castMembers) { this.castMembers = castMembers; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isNowShowing() {
        return "NOW_SHOWING".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return title + " (" + releaseYear + " | " + language + " | " + genre + " | " + duration + "m)";
    }
}
