package db;

import java.sql.*;

public class DatabaseManager {

    private static DatabaseManager instance;
    private Connection connection;
    private boolean databaseAvailable = false;

    private DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection("jdbc:sqlite:reservation.db");
            initializeTables();
            databaseAvailable = true;
            System.out.println("Database connected successfully!");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found! Please add sqlite-jdbc.jar to your classpath.");
            System.err.println("Download from: https://github.com/xerial/sqlite-jdbc/releases");
            databaseAvailable = false;
        } catch (SQLException e) {
            System.err.println("Database connection error: " + e.getMessage());
            databaseAvailable = false;
        } catch (Exception e) {
            System.err.println("Database initialization error: " + e.getMessage());
            databaseAvailable = false;
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    public boolean isDatabaseAvailable() {
        return databaseAvailable;
    }

    private void initializeTables() throws SQLException {
        if (connection == null) return;

        try (Statement st = connection.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS users(
                    username TEXT PRIMARY KEY,
                    password TEXT,
                    isAdmin INTEGER
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS tickets(
                    ticketID INTEGER PRIMARY KEY,
                    passenger TEXT,
                    transportType TEXT,
                    destination TEXT,
                    price REAL,
                    travelDate TEXT
                );
            """);
        }
    }
}