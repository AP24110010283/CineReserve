package service;

import database.MovieDAO;
import database.ShowDAO;
import model.Movie;
import model.Show;

import java.sql.SQLException;
import java.util.List;

/**
 * Service managing movie catalogue retrieval, search filtering, and showtime queries.
 */
public class MovieService {

    private final MovieDAO movieDAO;
    private final ShowDAO showDAO;

    public MovieService() {
        this.movieDAO = new MovieDAO();
        this.showDAO = new ShowDAO();
    }

    public List<Movie> getAllMovies() throws SQLException {
        return movieDAO.getAllMovies();
    }

    public List<Movie> getNowShowingMovies() throws SQLException {
        return movieDAO.getMoviesByStatus("NOW_SHOWING");
    }

    public List<Movie> getUpcomingMovies() throws SQLException {
        return movieDAO.getMoviesByStatus("UPCOMING");
    }

    public Movie getMovieById(int movieId) throws SQLException {
        return movieDAO.getMovieById(movieId);
    }

    public List<Movie> searchMovies(String query, String genre, String language) throws SQLException {
        return movieDAO.searchMovies(query, genre, language);
    }

    public List<String> getDistinctGenres() throws SQLException {
        return movieDAO.getDistinctGenres();
    }

    public List<String> getDistinctLanguages() throws SQLException {
        return movieDAO.getDistinctLanguages();
    }

    public List<Show> getShowsForMovie(int movieId, String showDate) throws SQLException {
        return showDAO.getShowsByMovieAndDate(movieId, showDate);
    }

    public List<String> getAvailableDatesForMovie(int movieId) throws SQLException {
        return showDAO.getAvailableDatesForMovie(movieId);
    }

    public Show getShowById(int showId) throws SQLException {
        return showDAO.getShowById(showId);
    }
}

