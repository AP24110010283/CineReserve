package database;

import model.Show;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ShowDAO {

    public List<Show> getShowsByMovieAndDate(int movieId, String showDate) throws SQLException {
        List<Show> shows = new ArrayList<>();
        String sql = "SELECT s.show_id, s.movie_id, s.screen_id, s.show_date, s.start_time, s.status, " +
                     "m.title as movie_title, sc.screen_name, c.cinema_name, m.duration " +
                     "FROM shows s " +
                     "JOIN movies m ON s.movie_id = m.movie_id " +
                     "JOIN screens sc ON s.screen_id = sc.screen_id " +
                     "JOIN cinemas c ON sc.cinema_id = c.cinema_id " +
                     "WHERE s.movie_id = ? AND s.show_date = ? AND s.status = 'ACTIVE' " +
                     "ORDER BY s.start_time ASC;";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, movieId);
            pstmt.setString(2, showDate);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    shows.add(mapResultSetToShow(rs));
                }
            }
        }
        return shows;
    }

    public List<String> getAvailableDatesForMovie(int movieId) throws SQLException {
        List<String> dates = new ArrayList<>();
        String sql = "SELECT DISTINCT show_date FROM shows WHERE movie_id = ? AND status = 'ACTIVE' ORDER BY show_date ASC;";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, movieId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    dates.add(rs.getString("show_date"));
                }
            }
        }
        return dates;
    }

    public Show getShowById(int showId) throws SQLException {
        String sql = "SELECT s.show_id, s.movie_id, s.screen_id, s.show_date, s.start_time, s.status, " +
                     "m.title as movie_title, sc.screen_name, c.cinema_name, m.duration " +
                     "FROM shows s " +
                     "JOIN movies m ON s.movie_id = m.movie_id " +
                     "JOIN screens sc ON s.screen_id = sc.screen_id " +
                     "JOIN cinemas c ON sc.cinema_id = c.cinema_id " +
                     "WHERE s.show_id = ?;";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, showId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToShow(rs);
                }
            }
        }
        return null;
    }

    private Show mapResultSetToShow(ResultSet rs) throws SQLException {
        Show show = new Show(
                rs.getInt("show_id"),
                rs.getInt("movie_id"),
                rs.getInt("screen_id"),
                rs.getString("show_date"),
                rs.getString("start_time"),
                rs.getString("status")
        );
        show.setMovieTitle(rs.getString("movie_title"));
        show.setScreenName(rs.getString("screen_name"));
        show.setCinemaName(rs.getString("cinema_name"));
        show.setDurationMinutes(rs.getInt("duration"));
        return show;
    }
}

