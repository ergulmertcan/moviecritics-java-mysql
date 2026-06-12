package Controller;

import Config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ChildController {

    public ResultSet getAvailableMoviesForChild() {
        String sql = """
                SELECT movie_id,
                       title,
                       release_year,
                       language,
                       country_of_origin,
                       genre,
                       about,
                       parental_restriction
                FROM movies
                WHERE parental_restriction = FALSE
                ORDER BY movie_id
                """;

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            return statement.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean markMovieWatched(int userId, int movieId) {
        String sql = """
                INSERT INTO watched_movies (user_id, movie_id, watched, watched_date)
                VALUES (?, ?, TRUE, CURDATE())
                ON DUPLICATE KEY UPDATE watched = TRUE, watched_date = CURDATE()
                """;

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, userId);
            statement.setInt(2, movieId);

            return statement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean rateMovie(int userId, int movieId, int rating) {
        String sql = """
                INSERT INTO ratings (user_id, movie_id, rating)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE rating = ?
                """;

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, userId);
            statement.setInt(2, movieId);
            statement.setInt(3, rating);
            statement.setInt(4, rating);

            return statement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean addComment(int userId, int movieId, String commentText) {
        String sql = """
                INSERT INTO comments (user_id, movie_id, comment_text, is_approved)
                VALUES (?, ?, ?, TRUE)
                """;

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, userId);
            statement.setInt(2, movieId);
            statement.setString(3, commentText);

            return statement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean addToWatchlist(int userId, int movieId) {
        String sql = """
                INSERT IGNORE INTO watchlist (user_id, movie_id)
                VALUES (?, ?)
                """;

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, userId);
            statement.setInt(2, movieId);

            return statement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean removeFromWatchlist(int userId, int movieId) {
        String sql = "DELETE FROM watchlist WHERE user_id = ? AND movie_id = ?";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, userId);
            statement.setInt(2, movieId);

            return statement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public ResultSet getWatchlist(int userId) {
        String sql = """
                SELECT m.movie_id,
                       m.title,
                       m.release_year,
                       m.genre,
                       w.added_date
                FROM watchlist w
                JOIN movies m ON w.movie_id = m.movie_id
                WHERE w.user_id = ?
                ORDER BY w.added_date DESC
                """;

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, userId);

            return statement.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ResultSet getFamilyRatings(int movieId) {
        String sql = """
                SELECT u.username,
                       m.title,
                       r.rating
                FROM ratings r
                JOIN users u ON r.user_id = u.user_id
                JOIN movies m ON r.movie_id = m.movie_id
                WHERE r.movie_id = ?
                ORDER BY r.rating DESC
                """;

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, movieId);

            return statement.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ResultSet getCommentsForMovie(int movieId) {
        String sql = """
                SELECT u.username,
                       c.comment_text,
                       c.created_at
                FROM comments c
                JOIN users u ON c.user_id = u.user_id
                WHERE c.movie_id = ? AND c.is_approved = TRUE
                ORDER BY c.created_at DESC
                """;

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, movieId);

            return statement.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ResultSet getProgress() {
        String sql = """
                SELECT u.username,
                       COUNT(w.watched_id) AS watched_count
                FROM users u
                LEFT JOIN watched_movies w
                    ON u.user_id = w.user_id AND w.watched = TRUE
                WHERE u.role = 2
                GROUP BY u.user_id, u.username
                ORDER BY watched_count DESC
                """;

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            return statement.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
