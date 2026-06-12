package Controller;

import Config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AnalyticsController {

    public ResultSet getAverageRatings() {
        String sql = """
                SELECT m.title,
                       ROUND(AVG(r.rating), 2) AS average_rating,
                       COUNT(r.rating_id) AS rating_count
                FROM movies m
                LEFT JOIN ratings r ON m.movie_id = r.movie_id
                GROUP BY m.movie_id, m.title
                ORDER BY average_rating DESC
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

    public ResultSet getMostWatchedMovies() {
        String sql = """
                SELECT m.title,
                       COUNT(w.watched_id) AS watched_count
                FROM movies m
                LEFT JOIN watched_movies w 
                    ON m.movie_id = w.movie_id AND w.watched = TRUE
                GROUP BY m.movie_id, m.title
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
