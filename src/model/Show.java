package model;

public class Show {
    private int showId;
    private int movieId;
    private int screenId;
    private String showDate; // YYYY-MM-DD
    private String startTime; // HH:MM
    private String status; // 'ACTIVE', 'CANCELLED', 'COMPLETED'

    // Joined descriptive fields for UI display convenience
    private String movieTitle;
    private String screenName;
    private String cinemaName;
    private int durationMinutes;

    public Show() {}

    public Show(int showId, int movieId, int screenId, String showDate, String startTime, String status) {
        this.showId = showId;
        this.movieId = movieId;
        this.screenId = screenId;
        this.showDate = showDate;
        this.startTime = startTime;
        this.status = status;
    }

    public int getShowId() { return showId; }
    public void setShowId(int showId) { this.showId = showId; }

    public int getMovieId() { return movieId; }
    public void setMovieId(int movieId) { this.movieId = movieId; }

    public int getScreenId() { return screenId; }
    public void setScreenId(int screenId) { this.screenId = screenId; }

    public String getShowDate() { return showDate; }
    public void setShowDate(String showDate) { this.showDate = showDate; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMovieTitle() { return movieTitle; }
    public void setMovieTitle(String movieTitle) { this.movieTitle = movieTitle; }

    public String getScreenName() { return screenName; }
    public void setScreenName(String screenName) { this.screenName = screenName; }

    public String getCinemaName() { return cinemaName; }
    public void setCinemaName(String cinemaName) { this.cinemaName = cinemaName; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    @Override
    public String toString() {
        return (movieTitle != null ? movieTitle : "Movie #" + movieId) +
                " | " + showDate + " " + startTime +
                (screenName != null ? " (" + screenName + ")" : "");
    }
}

