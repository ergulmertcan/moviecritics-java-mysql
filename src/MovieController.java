package Controller;

import Config.DBConnection;
import Model.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class MovieController {

    public List<Movie> getAllMovies() {
        List<Movie> movies = new ArrayList<>();

        String sql = "SELECT * FROM movies ORDER BY movie_id";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Movie movie = new Movie(
                        resultSet.getInt("movie_id"),
                        resultSet.getString("title"),
                        resultSet.getInt("release_year"),
                        resultSet.getString("language"),
                        resultSet.getString("country_of_origin"),
                        resultSet.getString("genre"),
                        getNullableInt(resultSet, "director_id"),
                        getNullableInt(resultSet, "leading_actor_id"),
                        getNullableInt(resultSet, "supporting_actor_id"),
                        resultSet.getString("about"),
                        resultSet.getString("poster"),
                        resultSet.getBoolean("parental_restriction")
                );

                movies.add(movie);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return movies;
    }

    public List<Movie> getMoviesForChild() {
        List<Movie> movies = new ArrayList<>();

        String sql = "SELECT * FROM movies WHERE parental_restriction = FALSE ORDER BY movie_id";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Movie movie = new Movie(
                        resultSet.getInt("movie_id"),
                        resultSet.getString("title"),
                        resultSet.getInt("release_year"),
                        resultSet.getString("language"),
                        resultSet.getString("country_of_origin"),
                        resultSet.getString("genre"),
                        getNullableInt(resultSet, "director_id"),
                        getNullableInt(resultSet, "leading_actor_id"),
                        getNullableInt(resultSet, "supporting_actor_id"),
                        resultSet.getString("about"),
                        resultSet.getString("poster"),
                        resultSet.getBoolean("parental_restriction")
                );

                movies.add(movie);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return movies;
    }

    public List<Movie> searchMovies(String titleKeyword, String genreKeyword, String directorKeyword, String yearKeyword, boolean childMode) {
        List<Movie> movies = new ArrayList<>();

        if (titleKeyword == null) {
            titleKeyword = "";
        }

        if (genreKeyword == null) {
            genreKeyword = "";
        }

        if (directorKeyword == null) {
            directorKeyword = "";
        }

        if (yearKeyword == null) {
            yearKeyword = "";
        }

        titleKeyword = titleKeyword.trim();
        genreKeyword = genreKeyword.trim();
        directorKeyword = directorKeyword.trim();
        yearKeyword = yearKeyword.trim();

        String sql = """
                SELECT m.*
                FROM movies m
                LEFT JOIN persons p ON m.director_id = p.person_id
                WHERE (? = '' OR m.title LIKE ?)
                  AND (? = '' OR m.genre LIKE ?)
                  AND (? = '' OR CONCAT(p.first_name, ' ', p.last_name) LIKE ?)
                  AND (? = '' OR m.release_year = ?)
                """;

        if (childMode) {
            sql += " AND m.parental_restriction = FALSE ";
        }

        sql += " ORDER BY m.movie_id";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            String titleSearch = "%" + titleKeyword + "%";
            String genreSearch = "%" + genreKeyword + "%";
            String directorSearch = "%" + directorKeyword + "%";

            statement.setString(1, titleKeyword);
            statement.setString(2, titleSearch);

            statement.setString(3, genreKeyword);
            statement.setString(4, genreSearch);

            statement.setString(5, directorKeyword);
            statement.setString(6, directorSearch);

            statement.setString(7, yearKeyword);

            if (yearKeyword.isEmpty()) {
                statement.setNull(8, java.sql.Types.INTEGER);
            } else {
                statement.setInt(8, Integer.parseInt(yearKeyword));
            }

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Movie movie = new Movie(
                        resultSet.getInt("movie_id"),
                        resultSet.getString("title"),
                        resultSet.getInt("release_year"),
                        resultSet.getString("language"),
                        resultSet.getString("country_of_origin"),
                        resultSet.getString("genre"),
                        getNullableInt(resultSet, "director_id"),
                        getNullableInt(resultSet, "leading_actor_id"),
                        getNullableInt(resultSet, "supporting_actor_id"),
                        resultSet.getString("about"),
                        resultSet.getString("poster"),
                        resultSet.getBoolean("parental_restriction")
                );

                movies.add(movie);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return movies;
    }

    public boolean addMovie(Movie movie) {
        String sql = """
                INSERT INTO movies
                (title, release_year, language, country_of_origin, genre, director_id,
                 leading_actor_id, supporting_actor_id, about, poster, parental_restriction)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setString(1, movie.getTitle());
            statement.setInt(2, movie.getReleaseYear());
            statement.setString(3, movie.getLanguage());
            statement.setString(4, movie.getCountryOfOrigin());
            statement.setString(5, movie.getGenre());
            setNullableInt(statement, 6, movie.getDirectorId());
            setNullableInt(statement, 7, movie.getLeadingActorId());
            setNullableInt(statement, 8, movie.getSupportingActorId());
            statement.setString(9, movie.getAbout());
            statement.setString(10, movie.getPoster());
            statement.setBoolean(11, movie.isParentalRestriction());

            return statement.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteMovie(int movieId) {
        String sql = "DELETE FROM movies WHERE movie_id = ?";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, movieId);

            return statement.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateMovie(Movie movie) {
        String sql = """
                UPDATE movies
                SET title = ?,
                    release_year = ?,
                    language = ?,
                    country_of_origin = ?,
                    genre = ?,
                    director_id = ?,
                    leading_actor_id = ?,
                    supporting_actor_id = ?,
                    about = ?,
                    poster = ?,
                    parental_restriction = ?
                WHERE movie_id = ?
                """;

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setString(1, movie.getTitle());
            statement.setInt(2, movie.getReleaseYear());
            statement.setString(3, movie.getLanguage());
            statement.setString(4, movie.getCountryOfOrigin());
            statement.setString(5, movie.getGenre());
            setNullableInt(statement, 6, movie.getDirectorId());
            setNullableInt(statement, 7, movie.getLeadingActorId());
            setNullableInt(statement, 8, movie.getSupportingActorId());
            statement.setString(9, movie.getAbout());
            statement.setString(10, movie.getPoster());
            statement.setBoolean(11, movie.isParentalRestriction());
            statement.setInt(12, movie.getMovieId());

            return statement.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private Integer getNullableInt(ResultSet resultSet, String columnName) throws Exception {
        int value = resultSet.getInt(columnName);

        if (resultSet.wasNull()) {
            return null;
        }

        return value;
    }

    private void setNullableInt(PreparedStatement statement, int index, Integer value) throws Exception {
        if (value == null) {
            statement.setNull(index, java.sql.Types.INTEGER);
        } else {
            statement.setInt(index, value);
        }
    }
}