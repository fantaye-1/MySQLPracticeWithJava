package practiceOne;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Read-only queries against the sakila {@code actor} table. */
public class ActorRepository {

    private final Connection connection;

    public ActorRepository(Connection connection) {
        this.connection = connection;
    }

    public int countActors() throws SQLException {
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM actor")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Returns up to {@code limit} actors as "FIRST LAST", ordered by id. */
    public List<String> firstActors(int limit) throws SQLException {
        if (limit < 0) {
            throw new IllegalArgumentException("limit must not be negative");
        }
        String sql = "SELECT first_name, last_name FROM actor ORDER BY actor_id LIMIT ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            return readNames(stmt);
        }
    }

    /**
     * Returns the actors whose last name starts with {@code prefix} as "FIRST LAST",
     * ordered by last name, then first name. Upper/lower case is ignored with sakila's
     * default collation. {@code %} and {@code _} are matched literally, not as wildcards.
     */
    public List<String> findByLastNamePrefix(String prefix) throws SQLException {
        if (prefix == null || prefix.isBlank()) {
            throw new IllegalArgumentException("prefix must not be blank");
        }
        String sql = "SELECT first_name, last_name FROM actor WHERE last_name LIKE ? ESCAPE '!' "
                + "ORDER BY last_name, first_name, actor_id";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, escapeLike(prefix.trim()) + "%");
            return readNames(stmt);
        }
    }

    /**
     * Returns the titles of the films the actor with {@code actorId} appears in, sorted by
     * title. Returns an empty list if the actor has no films or does not exist.
     */
    public List<String> filmTitlesForActor(int actorId) throws SQLException {
        if (actorId <= 0) {
            throw new IllegalArgumentException("actorId must be positive");
        }
        String sql = "SELECT f.title FROM film f "
                + "JOIN film_actor fa ON fa.film_id = f.film_id "
                + "WHERE fa.actor_id = ? ORDER BY f.title, f.film_id";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, actorId);
            try (ResultSet rs = stmt.executeQuery()) {
                List<String> titles = new ArrayList<>();
                while (rs.next()) {
                    titles.add(rs.getString("title"));
                }
                return titles;
            }
        }
    }

    private static String escapeLike(String text) {
        return text.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

    private static List<String> readNames(PreparedStatement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery()) {
            List<String> names = new ArrayList<>();
            while (rs.next()) {
                names.add(rs.getString("first_name") + " " + rs.getString("last_name"));
            }
            return names;
        }
    }
}
