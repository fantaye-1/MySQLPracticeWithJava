package practiceOne;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

/**
 * Connects to the MySQL sakila sample database and prints a few actors, or, when
 * arguments are given, the actors whose last name starts with that text.
 * Connection settings come from environment variables, see {@link DbConfig}.
 */
public class MySQLPracticeOne {

    public static void main(String[] args) {
        DbConfig config;
        try {
            config = DbConfig.fromEnvironment(System.getenv());
        } catch (IllegalStateException e) {
            System.err.println(e.getMessage());
            System.exit(2);
            return;
        }

        // try-with-resources closes the connection even if a query fails.
        try (Connection connection =
                     DriverManager.getConnection(config.url(), config.user(), config.password())) {
            System.out.println("Connected to " + config.url());

            ActorRepository actors = new ActorRepository(connection);
            String search = String.join(" ", args).trim();
            if (search.isEmpty()) {
                System.out.println("Actors in database: " + actors.countActors());
                System.out.println("First 5 actors:");
                printNames(actors.firstActors(5));
            } else {
                List<String> matches = actors.findByLastNamePrefix(search);
                System.out.println("Actors with a last name starting with \"" + search + "\": "
                        + matches.size());
                printNames(matches);
            }
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void printNames(List<String> names) {
        for (String name : names) {
            System.out.println("  " + name);
        }
    }
}
