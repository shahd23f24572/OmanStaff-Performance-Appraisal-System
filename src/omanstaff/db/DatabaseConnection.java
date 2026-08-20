// Done by: Shahd Ibrahim Jan Mohamed Al Balushi (23F24572)
// Advanced Programming (COMP 20014.1) - Task 3 - database connection

package omanstaff.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Opens JDBC connections to the appraisal database.
 *
 * Every part of the program that needs the database calls getConnection()
 * instead of writing its own DriverManager line, so if the URL or the password
 * ever changes this file is the only one that has to be edited.
 *
 * The engine is Apache Derby (Java DB), the one bundled with NetBeans. The URL
 * below expects the Derby server to be running on port 1527, which in NetBeans
 * is Services > Databases > Java DB > Start Server.
 */
public class DatabaseConnection {

    // The database and the user are named after my student ID rather than left
    // on Derby's defaults, so the tables land in a schema called SHAHD_23F24572
    // instead of the generic APP that every Derby database starts with.
    public static final String DATABASE_NAME = "omanstaff_db_23F24572";
    public static final String SCHEMA        = "SHAHD_23F24572";

    private static final String URL      = "jdbc:derby://localhost:1527/" + DATABASE_NAME;
    private static final String USER     = "SHAHD_23F24572";
    private static final String PASSWORD = "Shahd23F24572";

    /**
     * Returns a live Connection to the database.
     *
     * Since JDBC 4.0 the driver is picked up automatically from the jar on the
     * classpath, so Class.forName is not needed. The jar still has to be there:
     * derbyclient.jar for the network URL above, derby.jar if the embedded form
     * jdbc:derby:<database folder> is used instead on a machine with no server.
     *
     * @throws SQLException if the server is down, the database name is wrong,
     *                      or the credentials do not match
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** The address the connection uses, for printing in the startup banner. */
    public static String describe() {
        return URL + "  (user " + USER + ", schema " + SCHEMA + ")";
    }

    /**
     * Closes a connection without forcing the caller to write another
     * try/catch block. Passing null is safe, which keeps the calling code
     * short in a finally block.
     */
    public static void close(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (SQLException e) {
            // A failure while closing does not affect the result that was
            // already calculated, so it is reported and nothing else happens.
            System.out.println("  Could not close the connection: " + e.getMessage());
        }
    }
}
