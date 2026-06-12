package Controller;

import Config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CommentController {

    public ResultSet getAllComments() {
        String sql = """
                SELECT c.comment_id,
                       u.username,
                       m.title,
                       c.comment_text,
                       c.is_approved,
                       c.created_at
                FROM comments c
                JOIN users u ON c.user_id = u.user_id
                JOIN movies m ON c.movie_id = m.movie_id
                ORDER BY c.comment_id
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

    public boolean deleteComment(int commentId) {
        String sql = "DELETE FROM comments WHERE comment_id = ?";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, commentId);

            return statement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean approveComment(int commentId) {
        String sql = "UPDATE comments SET is_approved = TRUE WHERE comment_id = ?";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, commentId);

            return statement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}