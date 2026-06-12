package Model;

public class Movie {
    private int movieId;
    private String title;
    private int releaseYear;
    private String language;
    private String countryOfOrigin;
    private String genre;
    private Integer directorId;
    private Integer leadingActorId;
    private Integer supportingActorId;
    private String about;
    private String poster;
    private boolean parentalRestriction;

    public Movie(
            int movieId,
            String title,
            int releaseYear,
            String language,
            String countryOfOrigin,
            String genre,
            Integer directorId,
            Integer leadingActorId,
            Integer supportingActorId,
            String about,
            String poster,
            boolean parentalRestriction
    ) {
        this.movieId = movieId;
        this.title = title;
        this.releaseYear = releaseYear;
        this.language = language;
        this.countryOfOrigin = countryOfOrigin;
        this.genre = genre;
        this.directorId = directorId;
        this.leadingActorId = leadingActorId;
        this.supportingActorId = supportingActorId;
        this.about = about;
        this.poster = poster;
        this.parentalRestriction = parentalRestriction;
    }

    public Movie(
            String title,
            int releaseYear,
            String language,
            String countryOfOrigin,
            String genre,
            Integer directorId,
            Integer leadingActorId,
            Integer supportingActorId,
            String about,
            String poster,
            boolean parentalRestriction
    ) {
        this.title = title;
        this.releaseYear = releaseYear;
        this.language = language;
        this.countryOfOrigin = countryOfOrigin;
        this.genre = genre;
        this.directorId = directorId;
        this.leadingActorId = leadingActorId;
        this.supportingActorId = supportingActorId;
        this.about = about;
        this.poster = poster;
        this.parentalRestriction = parentalRestriction;
    }

    public int getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public String getLanguage() {
        return language;
    }

    public String getCountryOfOrigin() {
        return countryOfOrigin;
    }

    public String getGenre() {
        return genre;
    }

    public Integer getDirectorId() {
        return directorId;
    }

    public Integer getLeadingActorId() {
        return leadingActorId;
    }

    public Integer getSupportingActorId() {
        return supportingActorId;
    }

    public String getAbout() {
        return about;
    }

    public String getPoster() {
        return poster;
    }

    public boolean isParentalRestriction() {
        return parentalRestriction;
    }
}
