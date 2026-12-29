package practiceOne;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

/**
 * Connects to the MySQL sakila sample database and prints a few actors, or, when
 * arguments are given, the actors whose last name starts with that text.
 * {@code --films <actorId>} prints the films that actor appears in.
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
            if (args.length > 0 && args[0].equals("--films")) {
                Integer actorId = parseActorId(args);
                if (actorId == null) {
                    System.err.println("Usage: --films <actorId>  (a positive whole number)");
                    System.exit(2);
                    return;
                }
                List<String> titles = actors.filmTitlesForActor(actorId);
                System.out.println("Films for actor " + actorId + ": " + titles.size());
                printNames(titles);
            } else if (search.isEmpty()) {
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

    /** Returns the actor id after {@code --films}, or null if it is missing or not a positive number. */
    static Integer parseActorId(String[] args) {
        if (args.length != 2) {
            return null;
        }
        try {
            int id = Integer.parseInt(args[1].trim());
            return id > 0 ? id : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void printNames(List<String> names) {
        for (String name : names) {
            System.out.println("  " + name);
        }
    }
}
