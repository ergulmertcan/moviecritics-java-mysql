package View;

import Controller.ChildController;
import Controller.MovieController;
import Model.Movie;
import Model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.util.List;

public class Type2MainFrame extends JFrame {

    private User loggedInUser;
    private ChildController childController;
    private MovieController movieController;

    private JTable movieTable;
    private DefaultTableModel movieTableModel;

    private JTextField movieSearchTitleField;
    private JTextField movieSearchGenreField;
    private JTextField movieSearchDirectorField;
    private JTextField movieSearchYearField;

    private JTable watchlistTable;
    private DefaultTableModel watchlistTableModel;

    private JTable progressTable;
    private DefaultTableModel progressTableModel;

    public Type2MainFrame(User user) {
        this.loggedInUser = user;
        this.childController = new ChildController();
        this.movieController = new MovieController();

        setTitle("MovieCritics - Child/Member");
        setSize(900, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Browse Movies", createBrowseMoviesPanel());
        tabbedPane.addTab("My Watchlist", createWatchlistPanel());
        tabbedPane.addTab("Progress", createProgressPanel());

        add(tabbedPane);

        loadMovies();
        loadWatchlist();
        loadProgress();
    }

    private JPanel createBrowseMoviesPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("   Browse Movies");
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(titleLabel, BorderLayout.NORTH);

        movieTableModel = new DefaultTableModel(
                new Object[]{
                        "Movie ID",
                        "Title",
                        "Year",
                        "Language",
                        "Country",
                        "Genre",
                        "About",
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
        JButton watchedButton = new JButton("Mark Watched");
        JButton rateButton = new JButton("Rate Movie");
        JButton commentButton = new JButton("Add Comment");
        JButton viewCommentsButton = new JButton("View Comments");
        JButton watchlistButton = new JButton("Add to Watchlist");
        JButton familyRatingsButton = new JButton("View Family Ratings");

        buttonPanel.add(refreshButton);
        buttonPanel.add(watchedButton);
        buttonPanel.add(rateButton);
        buttonPanel.add(commentButton);
        buttonPanel.add(viewCommentsButton);
        buttonPanel.add(watchlistButton);
        buttonPanel.add(familyRatingsButton);

        bottomPanel.add(searchPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadMovies());
        watchedButton.addActionListener(e -> markSelectedMovieWatched());
        rateButton.addActionListener(e -> rateSelectedMovie());
        commentButton.addActionListener(e -> commentSelectedMovie());
        viewCommentsButton.addActionListener(e -> viewCommentsForSelectedMovie());
        watchlistButton.addActionListener(e -> addSelectedMovieToWatchlist());
        familyRatingsButton.addActionListener(e -> viewFamilyRatingsForSelectedMovie());

        searchButton.addActionListener(e -> searchMoviesForChild());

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

        try {
            ResultSet resultSet = childController.getAvailableMoviesForChild();

            while (resultSet != null && resultSet.next()) {
                movieTableModel.addRow(new Object[]{
                        resultSet.getInt("movie_id"),
                        resultSet.getString("title"),
                        resultSet.getInt("release_year"),
                        resultSet.getString("language"),
                        resultSet.getString("country_of_origin"),
                        resultSet.getString("genre"),
                        resultSet.getString("about"),
                        resultSet.getBoolean("parental_restriction")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void searchMoviesForChild() {
        movieTableModel.setRowCount(0);

        String title = movieSearchTitleField.getText().trim();
        String genre = movieSearchGenreField.getText().trim();
        String director = movieSearchDirectorField.getText().trim();
        String year = movieSearchYearField.getText().trim();

        List<Movie> movies = movieController.searchMovies(title, genre, director, year, true);

        for (Movie movie : movies) {
            movieTableModel.addRow(new Object[]{
                    movie.getMovieId(),
                    movie.getTitle(),
                    movie.getReleaseYear(),
                    movie.getLanguage(),
                    movie.getCountryOfOrigin(),
                    movie.getGenre(),
                    movie.getAbout(),
                    movie.isParentalRestriction()
            });
        }
    }

    private int getSelectedMovieId() {
        int selectedRow = movieTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a movie first.");
            return -1;
        }

        return (int) movieTableModel.getValueAt(selectedRow, 0);
    }

    private String getSelectedMovieTitle() {
        int selectedRow = movieTable.getSelectedRow();

        if (selectedRow == -1) {
            return "";
        }

        return String.valueOf(movieTableModel.getValueAt(selectedRow, 1));
    }

    private void markSelectedMovieWatched() {
        int movieId = getSelectedMovieId();

        if (movieId == -1) {
            return;
        }

        boolean success = childController.markMovieWatched(loggedInUser.getUserId(), movieId);

        if (success) {
            JOptionPane.showMessageDialog(this, "Movie marked as watched.");
            loadProgress();
        } else {
            JOptionPane.showMessageDialog(this, "Movie could not be marked as watched.");
        }
    }

    private void rateSelectedMovie() {
        int movieId = getSelectedMovieId();

        if (movieId == -1) {
            return;
        }

        String input = JOptionPane.showInputDialog(
                this,
                "Enter rating between 1 and 10 for: " + getSelectedMovieTitle()
        );

        if (input == null) {
            return;
        }

        try {
            int rating = Integer.parseInt(input);

            if (rating < 1 || rating > 10) {
                JOptionPane.showMessageDialog(this, "Rating must be between 1 and 10.");
                return;
            }

            boolean success = childController.rateMovie(loggedInUser.getUserId(), movieId, rating);

            if (success) {
                JOptionPane.showMessageDialog(this, "Rating saved successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Rating could not be saved.");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid rating input.");
            e.printStackTrace();
        }
    }

    private void commentSelectedMovie() {
        int movieId = getSelectedMovieId();

        if (movieId == -1) {
            return;
        }

        String comment = JOptionPane.showInputDialog(
                this,
                "Write your comment for: " + getSelectedMovieTitle()
        );

        if (comment == null || comment.trim().isEmpty()) {
            return;
        }

        boolean success = childController.addComment(
                loggedInUser.getUserId(),
                movieId,
                comment
        );

        if (success) {
            JOptionPane.showMessageDialog(this, "Comment added successfully.");
        } else {
            JOptionPane.showMessageDialog(this, "Comment could not be added.");
        }
    }

    private void viewCommentsForSelectedMovie() {
        int movieId = getSelectedMovieId();

        if (movieId == -1) {
            return;
        }

        StringBuilder builder = new StringBuilder();

        try {
            ResultSet resultSet = childController.getCommentsForMovie(movieId);

            while (resultSet != null && resultSet.next()) {
                builder.append("User: ")
                        .append(resultSet.getString("username"))
                        .append("\nComment: ")
                        .append(resultSet.getString("comment_text"))
                        .append("\nDate: ")
                        .append(resultSet.getTimestamp("created_at"))
                        .append("\n\n");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        if (builder.length() == 0) {
            builder.append("No comments found for this movie.");
        }

        JTextArea textArea = new JTextArea(builder.toString());
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 300));

        JOptionPane.showMessageDialog(
                this,
                scrollPane,
                "Comments - " + getSelectedMovieTitle(),
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void addSelectedMovieToWatchlist() {
        int movieId = getSelectedMovieId();

        if (movieId == -1) {
            return;
        }

        boolean success = childController.addToWatchlist(loggedInUser.getUserId(), movieId);

        if (success) {
            JOptionPane.showMessageDialog(this, "Movie added to watchlist.");
            loadWatchlist();
        } else {
            JOptionPane.showMessageDialog(this, "Movie is already in your watchlist or could not be added.");
        }
    }

    private void viewFamilyRatingsForSelectedMovie() {
        int movieId = getSelectedMovieId();

        if (movieId == -1) {
            return;
        }

        StringBuilder builder = new StringBuilder();

        try {
            ResultSet resultSet = childController.getFamilyRatings(movieId);

            while (resultSet != null && resultSet.next()) {
                builder.append("User: ")
                        .append(resultSet.getString("username"))
                        .append(" | Rating: ")
                        .append(resultSet.getInt("rating"))
                        .append("\n");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        if (builder.length() == 0) {
            builder.append("No family ratings found for this movie.");
        }

        JOptionPane.showMessageDialog(
                this,
                builder.toString(),
                "Family Ratings - " + getSelectedMovieTitle(),
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private JPanel createWatchlistPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("   My Watchlist");
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(titleLabel, BorderLayout.NORTH);

        watchlistTableModel = new DefaultTableModel(
                new Object[]{
                        "Movie ID",
                        "Title",
                        "Year",
                        "Genre",
                        "Added Date"
                },
                0
        );

        watchlistTable = new JTable(watchlistTableModel);
        panel.add(new JScrollPane(watchlistTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton refreshButton = new JButton("Refresh Watchlist");
        JButton removeButton = new JButton("Remove Selected Movie");

        buttonPanel.add(refreshButton);
        buttonPanel.add(removeButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadWatchlist());
        removeButton.addActionListener(e -> removeSelectedMovieFromWatchlist());

        return panel;
    }

    private void loadWatchlist() {
        watchlistTableModel.setRowCount(0);

        try {
            ResultSet resultSet = childController.getWatchlist(loggedInUser.getUserId());

            while (resultSet != null && resultSet.next()) {
                watchlistTableModel.addRow(new Object[]{
                        resultSet.getInt("movie_id"),
                        resultSet.getString("title"),
                        resultSet.getInt("release_year"),
                        resultSet.getString("genre"),
                        resultSet.getTimestamp("added_date")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void removeSelectedMovieFromWatchlist() {
        int selectedRow = watchlistTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a movie from your watchlist.");
            return;
        }

        int movieId = (int) watchlistTableModel.getValueAt(selectedRow, 0);
        String title = String.valueOf(watchlistTableModel.getValueAt(selectedRow, 1));

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Remove this movie from your watchlist?\n" + title,
                "Confirm Remove",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = childController.removeFromWatchlist(loggedInUser.getUserId(), movieId);

            if (success) {
                JOptionPane.showMessageDialog(this, "Movie removed from watchlist.");
                loadWatchlist();
            } else {
                JOptionPane.showMessageDialog(this, "Movie could not be removed.");
            }
        }
    }

    private JPanel createProgressPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("   Progress");
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(titleLabel, BorderLayout.NORTH);

        progressTableModel = new DefaultTableModel(
                new Object[]{
                        "Child Username",
                        "Watched Movie Count"
                },
                0
        );

        progressTable = new JTable(progressTableModel);
        panel.add(new JScrollPane(progressTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton refreshButton = new JButton("Refresh Progress");
        buttonPanel.add(refreshButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadProgress());

        return panel;
    }

    private void loadProgress() {
        progressTableModel.setRowCount(0);

        try {
            ResultSet resultSet = childController.getProgress();

            while (resultSet != null && resultSet.next()) {
                progressTableModel.addRow(new Object[]{
                        resultSet.getString("username"),
                        resultSet.getInt("watched_count")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}