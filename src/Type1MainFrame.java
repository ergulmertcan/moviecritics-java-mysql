package View;

import Controller.AnalyticsController;
import Controller.CommentController;
import Controller.MovieController;
import Controller.UserController;
import Model.Movie;
import Model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.util.List;

public class Type1MainFrame extends JFrame {

    private User loggedInUser;
    private MovieController movieController;
    private UserController userController;
    private CommentController commentController;
    private AnalyticsController analyticsController;

    private JTable movieTable;
    private DefaultTableModel movieTableModel;

    private JTextField movieSearchTitleField;
    private JTextField movieSearchGenreField;
    private JTextField movieSearchDirectorField;
    private JTextField movieSearchYearField;

    private JTable userTable;
    private DefaultTableModel userTableModel;

    private JTable commentTable;
    private DefaultTableModel commentTableModel;

    private JTable averageRatingTable;
    private DefaultTableModel averageRatingTableModel;

    private JTable mostWatchedTable;
    private DefaultTableModel mostWatchedTableModel;

    public Type1MainFrame(User user) {
        this.loggedInUser = user;
        this.movieController = new MovieController();
        this.userController = new UserController();
        this.commentController = new CommentController();
        this.analyticsController = new AnalyticsController();

        setTitle("MovieCritics - Parent/Admin");
        setSize(900, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Movies", createMoviesPanel());
        tabbedPane.addTab("Users", createUsersPanel());
        tabbedPane.addTab("Moderation", createModerationPanel());
        tabbedPane.addTab("Analytics", createAnalyticsPanel());

        add(tabbedPane);

        loadMovies();
        loadUsers();
        loadComments();
        loadAnalytics();
    }

    private JPanel createMoviesPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("   Movie Management");
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(titleLabel, BorderLayout.NORTH);

        movieTableModel = new DefaultTableModel(
                new Object[]{
                        "ID",
                        "Title",
                        "Year",
                        "Language",
                        "Country",
                        "Genre",
                        "Director ID",
                        "Leading Actor ID",
                        "Supporting Actor ID",
                        "Parental Restriction"
                },
                0
        );

        movieTable = new JTable(movieTableModel);
        panel.add(new JScrollPane(movieTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());

        JPanel searchPanel = new JPanel(new GridLayout(2, 5));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search"));

        movieSearchTitleField = new JTextField();
        movieSearchGenreField = new JTextField();
        movieSearchDirectorField = new JTextField();
        movieSearchYearField = new JTextField();

        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");

        searchPanel.add(new JLabel("Title:"));
        searchPanel.add(new JLabel("Genre:"));
        searchPanel.add(new JLabel("Director:"));
        searchPanel.add(new JLabel("Year:"));
        searchPanel.add(new JLabel(""));

        searchPanel.add(movieSearchTitleField);
        searchPanel.add(movieSearchGenreField);
        searchPanel.add(movieSearchDirectorField);
        searchPanel.add(movieSearchYearField);

        JPanel searchButtonPanel = new JPanel(new GridLayout(1, 2));
        searchButtonPanel.add(searchButton);
        searchButtonPanel.add(clearButton);
        searchPanel.add(searchButtonPanel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton refreshButton = new JButton("Refresh");
        JButton addButton = new JButton("Add Movie");
        JButton editButton = new JButton("Edit Selected Movie");
        JButton deleteButton = new JButton("Delete Selected Movie");

        buttonPanel.add(refreshButton);
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        bottomPanel.add(searchPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadMovies());
        addButton.addActionListener(e -> showAddMovieDialog());
        editButton.addActionListener(e -> showEditMovieDialog());
        deleteButton.addActionListener(e -> deleteSelectedMovie());

        searchButton.addActionListener(e -> searchMoviesForAdmin());

        clearButton.addActionListener(e -> {
            movieSearchTitleField.setText("");
            movieSearchGenreField.setText("");
            movieSearchDirectorField.setText("");
            movieSearchYearField.setText("");
            loadMovies();
        });

        return panel;
    }

    private void loadMovies() {
        movieTableModel.setRowCount(0);

        List<Movie> movies = movieController.getAllMovies();

        for (Movie movie : movies) {
            movieTableModel.addRow(new Object[]{
                    movie.getMovieId(),
                    movie.getTitle(),
                    movie.getReleaseYear(),
                    movie.getLanguage(),
                    movie.getCountryOfOrigin(),
                    movie.getGenre(),
                    movie.getDirectorId(),
                    movie.getLeadingActorId(),
                    movie.getSupportingActorId(),
                    movie.isParentalRestriction()
            });
        }
    }

    private void searchMoviesForAdmin() {
        movieTableModel.setRowCount(0);

        String title = movieSearchTitleField.getText().trim();
        String genre = movieSearchGenreField.getText().trim();
        String director = movieSearchDirectorField.getText().trim();
        String year = movieSearchYearField.getText().trim();

        List<Movie> movies = movieController.searchMovies(title, genre, director, year, false);

        for (Movie movie : movies) {
            movieTableModel.addRow(new Object[]{
                    movie.getMovieId(),
                    movie.getTitle(),
                    movie.getReleaseYear(),
                    movie.getLanguage(),
                    movie.getCountryOfOrigin(),
                    movie.getGenre(),
                    movie.getDirectorId(),
                    movie.getLeadingActorId(),
                    movie.getSupportingActorId(),
                    movie.isParentalRestriction()
            });
        }
    }

    private void showAddMovieDialog() {
        JTextField titleField = new JTextField();
        JTextField yearField = new JTextField();
        JTextField languageField = new JTextField();
        JTextField countryField = new JTextField();
        JTextField genreField = new JTextField();
        JTextField directorIdField = new JTextField();
        JTextField leadingActorIdField = new JTextField();
        JTextField supportingActorIdField = new JTextField();
        JTextField aboutField = new JTextField();
        JTextField posterField = new JTextField();
        JCheckBox parentalRestrictionCheckBox = new JCheckBox("Parental Restriction");

        JPanel panel = new JPanel(new GridLayout(0, 2));

        panel.add(new JLabel("Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Release Year:"));
        panel.add(yearField);
        panel.add(new JLabel("Language:"));
        panel.add(languageField);
        panel.add(new JLabel("Country:"));
        panel.add(countryField);
        panel.add(new JLabel("Genre:"));
        panel.add(genreField);
        panel.add(new JLabel("Director ID:"));
        panel.add(directorIdField);
        panel.add(new JLabel("Leading Actor ID:"));
        panel.add(leadingActorIdField);
        panel.add(new JLabel("Supporting Actor ID:"));
        panel.add(supportingActorIdField);
        panel.add(new JLabel("About:"));
        panel.add(aboutField);
        panel.add(new JLabel("Poster:"));
        panel.add(posterField);
        panel.add(new JLabel(""));
        panel.add(parentalRestrictionCheckBox);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Add New Movie",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                Movie movie = new Movie(
                        titleField.getText(),
                        Integer.parseInt(yearField.getText()),
                        languageField.getText(),
                        countryField.getText(),
                        genreField.getText(),
                        parseNullableInt(directorIdField.getText()),
                        parseNullableInt(leadingActorIdField.getText()),
                        parseNullableInt(supportingActorIdField.getText()),
                        aboutField.getText(),
                        posterField.getText(),
                        parentalRestrictionCheckBox.isSelected()
                );

                boolean success = movieController.addMovie(movie);

                if (success) {
                    JOptionPane.showMessageDialog(this, "Movie added successfully.");
                    loadMovies();
                    loadAnalytics();
                } else {
                    JOptionPane.showMessageDialog(this, "Movie could not be added.");
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Invalid input. Please check the movie information.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
                ex.printStackTrace();
            }
        }
    }

    private void showEditMovieDialog() {
        int selectedRow = movieTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a movie to edit.");
            return;
        }

        int movieId = (int) movieTableModel.getValueAt(selectedRow, 0);

        JTextField titleField = new JTextField(String.valueOf(movieTableModel.getValueAt(selectedRow, 1)));
        JTextField yearField = new JTextField(String.valueOf(movieTableModel.getValueAt(selectedRow, 2)));
        JTextField languageField = new JTextField(String.valueOf(movieTableModel.getValueAt(selectedRow, 3)));
        JTextField countryField = new JTextField(String.valueOf(movieTableModel.getValueAt(selectedRow, 4)));
        JTextField genreField = new JTextField(String.valueOf(movieTableModel.getValueAt(selectedRow, 5)));

        Object directorValue = movieTableModel.getValueAt(selectedRow, 6);
        Object leadingValue = movieTableModel.getValueAt(selectedRow, 7);
        Object supportingValue = movieTableModel.getValueAt(selectedRow, 8);
        Object restrictionValue = movieTableModel.getValueAt(selectedRow, 9);

        JTextField directorIdField = new JTextField(directorValue == null ? "" : String.valueOf(directorValue));
        JTextField leadingActorIdField = new JTextField(leadingValue == null ? "" : String.valueOf(leadingValue));
        JTextField supportingActorIdField = new JTextField(supportingValue == null ? "" : String.valueOf(supportingValue));

        JTextField aboutField = new JTextField();
        JTextField posterField = new JTextField();

        JCheckBox parentalRestrictionCheckBox = new JCheckBox("Parental Restriction");
        parentalRestrictionCheckBox.setSelected(Boolean.parseBoolean(String.valueOf(restrictionValue)));

        JPanel panel = new JPanel(new GridLayout(0, 2));

        panel.add(new JLabel("Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Release Year:"));
        panel.add(yearField);
        panel.add(new JLabel("Language:"));
        panel.add(languageField);
        panel.add(new JLabel("Country:"));
        panel.add(countryField);
        panel.add(new JLabel("Genre:"));
        panel.add(genreField);
        panel.add(new JLabel("Director ID:"));
        panel.add(directorIdField);
        panel.add(new JLabel("Leading Actor ID:"));
        panel.add(leadingActorIdField);
        panel.add(new JLabel("Supporting Actor ID:"));
        panel.add(supportingActorIdField);
        panel.add(new JLabel("About:"));
        panel.add(aboutField);
        panel.add(new JLabel("Poster:"));
        panel.add(posterField);
        panel.add(new JLabel(""));
        panel.add(parentalRestrictionCheckBox);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Edit Movie",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                Movie movie = new Movie(
                        movieId,
                        titleField.getText(),
                        Integer.parseInt(yearField.getText()),
                        languageField.getText(),
                        countryField.getText(),
                        genreField.getText(),
                        parseNullableInt(directorIdField.getText()),
                        parseNullableInt(leadingActorIdField.getText()),
                        parseNullableInt(supportingActorIdField.getText()),
                        aboutField.getText(),
                        posterField.getText(),
                        parentalRestrictionCheckBox.isSelected()
                );

                boolean success = movieController.updateMovie(movie);

                if (success) {
                    JOptionPane.showMessageDialog(this, "Movie updated successfully.");
                    loadMovies();
                    loadAnalytics();
                } else {
                    JOptionPane.showMessageDialog(this, "Movie could not be updated.");
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Invalid input. Please check the movie information.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
                ex.printStackTrace();
            }
        }
    }

    private void deleteSelectedMovie() {
        int selectedRow = movieTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a movie to delete.");
            return;
        }

        int movieId = (int) movieTableModel.getValueAt(selectedRow, 0);
        String title = (String) movieTableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this movie?\n" + title,
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = movieController.deleteMovie(movieId);

            if (success) {
                JOptionPane.showMessageDialog(this, "Movie deleted successfully.");
                loadMovies();
                loadAnalytics();
            } else {
                JOptionPane.showMessageDialog(this, "Movie could not be deleted.");
            }
        }
    }

    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("   User Account Management");
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(titleLabel, BorderLayout.NORTH);

        userTableModel = new DefaultTableModel(
                new Object[]{"User ID", "Username", "Password", "Role", "Email"},
                0
        );

        userTable = new JTable(userTableModel);
        panel.add(new JScrollPane(userTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton refreshButton = new JButton("Refresh");
        JButton addButton = new JButton("Add User");
        JButton deleteButton = new JButton("Delete Selected User");

        buttonPanel.add(refreshButton);
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadUsers());
        addButton.addActionListener(e -> showAddUserDialog());
        deleteButton.addActionListener(e -> deleteSelectedUser());

        return panel;
    }

    private void loadUsers() {
        userTableModel.setRowCount(0);

        List<User> users = userController.getAllUsers();

        for (User user : users) {
            userTableModel.addRow(new Object[]{
                    user.getUserId(),
                    user.getUsername(),
                    user.getPassword(),
                    user.getRole(),
                    user.getEmail()
            });
        }
    }

    private void showAddUserDialog() {
        JTextField usernameField = new JTextField();
        JTextField passwordField = new JTextField();
        JTextField roleField = new JTextField();
        JTextField emailField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 2));

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Role (1=Parent, 2=Child):"));
        panel.add(roleField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Add New User",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                int role = Integer.parseInt(roleField.getText());

                if (role != 1 && role != 2) {
                    JOptionPane.showMessageDialog(this, "Role must be 1 or 2.");
                    return;
                }

                User user = new User(
                        0,
                        usernameField.getText(),
                        passwordField.getText(),
                        role,
                        emailField.getText()
                );

                boolean success = userController.addUser(user);

                if (success) {
                    JOptionPane.showMessageDialog(this, "User added successfully.");
                    loadUsers();
                } else {
                    JOptionPane.showMessageDialog(this, "User could not be added.");
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Invalid input. Please check the user information.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
                ex.printStackTrace();
            }
        }
    }

    private void deleteSelectedUser() {
        int selectedRow = userTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.");
            return;
        }

        int userId = (int) userTableModel.getValueAt(selectedRow, 0);
        String username = (String) userTableModel.getValueAt(selectedRow, 1);

        if (userId == loggedInUser.getUserId()) {
            JOptionPane.showMessageDialog(this, "You cannot delete your own logged-in account.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this user?\n" + username,
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = userController.deleteUser(userId);

            if (success) {
                JOptionPane.showMessageDialog(this, "User deleted successfully.");
                loadUsers();
                loadAnalytics();
            } else {
                JOptionPane.showMessageDialog(this, "User could not be deleted.");
            }
        }
    }

    private JPanel createModerationPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("   Moderate Comments");
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(titleLabel, BorderLayout.NORTH);

        commentTableModel = new DefaultTableModel(
                new Object[]{"Comment ID", "Username", "Movie", "Comment", "Approved", "Created At"},
                0
        );

        commentTable = new JTable(commentTableModel);
        panel.add(new JScrollPane(commentTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton refreshButton = new JButton("Refresh");
        JButton approveButton = new JButton("Approve Selected Comment");
        JButton deleteButton = new JButton("Delete Selected Comment");

        buttonPanel.add(refreshButton);
        buttonPanel.add(approveButton);
        buttonPanel.add(deleteButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadComments());
        approveButton.addActionListener(e -> approveSelectedComment());
        deleteButton.addActionListener(e -> deleteSelectedComment());

        return panel;
    }

    private void loadComments() {
        commentTableModel.setRowCount(0);

        try {
            ResultSet resultSet = commentController.getAllComments();

            while (resultSet != null && resultSet.next()) {
                commentTableModel.addRow(new Object[]{
                        resultSet.getInt("comment_id"),
                        resultSet.getString("username"),
                        resultSet.getString("title"),
                        resultSet.getString("comment_text"),
                        resultSet.getBoolean("is_approved"),
                        resultSet.getTimestamp("created_at")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void approveSelectedComment() {
        int selectedRow = commentTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a comment to approve.");
            return;
        }

        int commentId = (int) commentTableModel.getValueAt(selectedRow, 0);

        boolean success = commentController.approveComment(commentId);

        if (success) {
            JOptionPane.showMessageDialog(this, "Comment approved successfully.");
            loadComments();
        } else {
            JOptionPane.showMessageDialog(this, "Comment could not be approved.");
        }
    }

    private void deleteSelectedComment() {
        int selectedRow = commentTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a comment to delete.");
            return;
        }

        int commentId = (int) commentTableModel.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this comment?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = commentController.deleteComment(commentId);

            if (success) {
                JOptionPane.showMessageDialog(this, "Comment deleted successfully.");
                loadComments();
            } else {
                JOptionPane.showMessageDialog(this, "Comment could not be deleted.");
            }
        }
    }

    private JPanel createAnalyticsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1));

        JPanel ratingPanel = new JPanel(new BorderLayout());

        JLabel ratingLabel = new JLabel("Average Ratings");
        ratingLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        ratingPanel.add(ratingLabel, BorderLayout.NORTH);

        averageRatingTableModel = new DefaultTableModel(
                new Object[]{"Movie", "Average Rating", "Rating Count"},
                0
        );

        averageRatingTable = new JTable(averageRatingTableModel);
        ratingPanel.add(new JScrollPane(averageRatingTable), BorderLayout.CENTER);

        JPanel watchedPanel = new JPanel(new BorderLayout());

        JLabel watchedLabel = new JLabel("Most Watched Movies");
        watchedLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        watchedPanel.add(watchedLabel, BorderLayout.NORTH);

        mostWatchedTableModel = new DefaultTableModel(
                new Object[]{"Movie", "Watched Count"},
                0
        );

        mostWatchedTable = new JTable(mostWatchedTableModel);
        watchedPanel.add(new JScrollPane(mostWatchedTable), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh Analytics");
        refreshButton.addActionListener(e -> loadAnalytics());

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(watchedPanel, BorderLayout.CENTER);
        bottomPanel.add(refreshButton, BorderLayout.SOUTH);

        panel.add(ratingPanel);
        panel.add(bottomPanel);

        return panel;
    }

    private void loadAnalytics() {
        averageRatingTableModel.setRowCount(0);
        mostWatchedTableModel.setRowCount(0);

        try {
            ResultSet ratingResultSet = analyticsController.getAverageRatings();

            while (ratingResultSet != null && ratingResultSet.next()) {
                averageRatingTableModel.addRow(new Object[]{
                        ratingResultSet.getString("title"),
                        ratingResultSet.getObject("average_rating"),
                        ratingResultSet.getInt("rating_count")
                });
            }

            ResultSet watchedResultSet = analyticsController.getMostWatchedMovies();

            while (watchedResultSet != null && watchedResultSet.next()) {
                mostWatchedTableModel.addRow(new Object[]{
                        watchedResultSet.getString("title"),
                        watchedResultSet.getInt("watched_count")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Integer parseNullableInt(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }

        return Integer.parseInt(text.trim());
    }
}