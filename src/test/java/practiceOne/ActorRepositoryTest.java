package practiceOne;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Runs the queries against an in-memory H2 database in MySQL mode. */
class ActorRepositoryTest {

    private Connection connection;
    private ActorRepository repository;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:h2:mem:sakila;MODE=MySQL", "sa", "");
        try (Statement stmt = connection.createStatement()) {
            // VARCHAR_IGNORECASE mirrors the case-insensitive collation sakila uses in MySQL.
            stmt.execute("CREATE TABLE actor (actor_id INT PRIMARY KEY, "
                    + "first_name VARCHAR_IGNORECASE(45), last_name VARCHAR_IGNORECASE(45))");
            stmt.execute("INSERT INTO actor VALUES "
                    + "(3, 'ED', 'CHASE'), (1, 'PENELOPE', 'GUINESS'), (2, 'NICK', 'WAHLBERG')");
            stmt.execute("CREATE TABLE film (film_id INT PRIMARY KEY, title VARCHAR(128))");
            stmt.execute("INSERT INTO film VALUES "
                    + "(1, 'ACADEMY DINOSAUR'), (23, 'ANACONDA CONFESSIONS'), (2, 'ACE GOLDFINGER')");
            stmt.execute("CREATE TABLE film_actor (actor_id INT, film_id INT, "
                    + "PRIMARY KEY (actor_id, film_id))");
            stmt.execute("INSERT INTO film_actor VALUES (1, 23), (1, 1), (2, 2)");
        }
        repository = new ActorRepository(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DROP TABLE film_actor");
            stmt.execute("DROP TABLE film");
            stmt.execute("DROP TABLE actor");
        }
        connection.close();
    }

    @Test
    void countsActors() throws SQLException {
        assertEquals(3, repository.countActors());
    }

    @Test
    void returnsActorsOrderedByIdUpToLimit() throws SQLException {
        assertEquals(List.of("PENELOPE GUINESS", "NICK WAHLBERG"), repository.firstActors(2));
    }

    @Test
    void limitLargerThanTableReturnsAll() throws SQLException {
        assertEquals(3, repository.firstActors(10).size());
    }

    @Test
    void negativeLimitIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> repository.firstActors(-1));
    }

    @Test
    void findsByLastNamePrefixSortedByLastThenFirstName() throws SQLException {
        addActor(4, "JENNIFER", "DAVIS");
        addActor(5, "SUSAN", "DAVIS");
        addActor(6, "JAMES", "DAVID");
        addActor(7, "ANNA", "MCDAVID");

        assertEquals(List.of("JAMES DAVID", "JENNIFER DAVIS", "SUSAN DAVIS"),
                repository.findByLastNamePrefix(" dav "));
    }

    @Test
    void searchWithoutMatchesReturnsEmptyList() throws SQLException {
        assertEquals(List.of(), repository.findByLastNamePrefix("ZZZ"));
    }

    @Test
    void wildcardsAreMatchedLiterally() throws SQLException {
        addActor(4, "PERCENT", "%SIGN");
        addActor(5, "UNDER", "_SCORE");
        addActor(6, "BANG", "!MARK");

        assertEquals(List.of("PERCENT %SIGN"), repository.findByLastNamePrefix("%"));
        assertEquals(List.of("UNDER _SCORE"), repository.findByLastNamePrefix("_"));
        assertEquals(List.of("BANG !MARK"), repository.findByLastNamePrefix("!"));
    }

    @Test
    void quotesInSearchTextAreTreatedAsData() throws SQLException {
        addActor(4, "PETER", "O'TOOLE");

        assertEquals(List.of("PETER O'TOOLE"), repository.findByLastNamePrefix("O'"));
        assertEquals(List.of(), repository.findByLastNamePrefix("' OR '1'='1"));
    }

    @Test
    void blankSearchIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> repository.findByLastNamePrefix(" "));
        assertThrows(IllegalArgumentException.class, () -> repository.findByLastNamePrefix(null));
    }

    @Test
    void listsFilmTitlesForActorSortedByTitle() throws SQLException {
        assertEquals(List.of("ACADEMY DINOSAUR", "ANACONDA CONFESSIONS"),
                repository.filmTitlesForActor(1));
        assertEquals(List.of("ACE GOLDFINGER"), repository.filmTitlesForActor(2));
    }

    @Test
    void actorWithoutFilmsOrUnknownActorHasNoFilms() throws SQLException {
        assertEquals(List.of(), repository.filmTitlesForActor(3));
        assertEquals(List.of(), repository.filmTitlesForActor(999));
    }

    @Test
    void nonPositiveActorIdIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> repository.filmTitlesForActor(0));
        assertThrows(IllegalArgumentException.class, () -> repository.filmTitlesForActor(-5));
    }

    private void addActor(int id, String firstName, String lastName) throws SQLException {
        try (PreparedStatement stmt =
                     connection.prepareStatement("INSERT INTO actor VALUES (?, ?, ?)")) {
            stmt.setInt(1, id);
            stmt.setString(2, firstName);
            stmt.setString(3, lastName);
            stmt.executeUpdate();
        }
    }
}
