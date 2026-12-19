package database;

import model.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MovieDAO {

    public List<Movie> getAllMovies() throws SQLException {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT movie_id, title, description, genre, language, duration, release_date, poster_path, backdrop_path, rating, release_year, cast_members, status FROM movies ORDER BY movie_id ASC;";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                movies.add(mapResultSetToMovie(rs));
            }
        }
        return movies;
    }

    public List<Movie> getMoviesByStatus(String status) throws SQLException {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT movie_id, title, description, genre, language, duration, release_date, poster_path, backdrop_path, rating, release_year, cast_members, status FROM movies WHERE status = ? ORDER BY movie_id ASC;";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    movies.add(mapResultSetToMovie(rs));
                }
            }
        }
        return movies;
    }

    public Movie getMovieById(int movieId) throws SQLException {
        String sql = "SELECT movie_id, title, description, genre, language, duration, release_date, poster_path, backdrop_path, rating, release_year, cast_members, status FROM movies WHERE movie_id = ?;";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, movieId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMovie(rs);
                }
            }
        }
        return null;
    }

    public List<Movie> searchMovies(String query, String genre, String language) throws SQLException {
        List<Movie> movies = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT movie_id, title, description, genre, language, duration, release_date, poster_path, backdrop_path, rating, release_year, cast_members, status FROM movies WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            sql.append("AND (title LIKE ? OR description LIKE ?) ");
            String wild = "%" + query.trim() + "%";
            params.add(wild);
            params.add(wild);
        }
        if (genre != null && !genre.equalsIgnoreCase("All Genres") && !genre.trim().isEmpty()) {
            sql.append("AND genre = ? ");
            params.add(genre.trim());
        }
        if (language != null && !language.equalsIgnoreCase("All Languages") && !language.trim().isEmpty()) {
            sql.append("AND language = ? ");
            params.add(language.trim());
        }

        sql.append("ORDER BY movie_id ASC;");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    movies.add(mapResultSetToMovie(rs));
                }
            }
        }
        return movies;
    }

    public List<String> getDistinctGenres() throws SQLException {
        List<String> genres = new ArrayList<>();
        String sql = "SELECT DISTINCT genre FROM movies ORDER BY genre ASC;";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                genres.add(rs.getString("genre"));
            }
        }
        return genres;
    }

    public List<String> getDistinctLanguages() throws SQLException {
        List<String> languages = new ArrayList<>();
        String sql = "SELECT DISTINCT language FROM movies ORDER BY language ASC;";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                languages.add(rs.getString("language"));
            }
        }
        return languages;
    }

    private Movie mapResultSetToMovie(ResultSet rs) throws SQLException {
        String backdrop = null;
        double rating = 8.0;
        int releaseYear = 2024;
        String castMembers = "";
        try {
            backdrop = rs.getString("backdrop_path");
        } catch (SQLException ignored) {}
        try {
            rating = rs.getDouble("rating");
            if (rs.wasNull()) rating = 8.0;
        } catch (SQLException ignored) {}
        try {
            releaseYear = rs.getInt("release_year");
            if (rs.wasNull() || releaseYear == 0) releaseYear = 2024;
        } catch (SQLException ignored) {}
        try {
            castMembers = rs.getString("cast_members");
            if (castMembers == null) castMembers = "";
        } catch (SQLException ignored) {}

        return new Movie(
                rs.getInt("movie_id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("genre"),
                rs.getString("language"),
                rs.getInt("duration"),
                rs.getString("release_date"),
                rs.getString("poster_path"),
                backdrop,
                rating,
                releaseYear,
                castMembers,
                rs.getString("status")
        );
    }
}

