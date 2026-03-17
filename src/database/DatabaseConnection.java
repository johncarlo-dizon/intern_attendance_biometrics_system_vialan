package database;

import java.sql.*;
import javax.swing.JOptionPane;

/**
 * Centralized Database Connection Manager
 * Handles all PostgreSQL database connections for the Intern Management System
 */
public class DatabaseConnection {
    
    // Database Configuration - UPDATE THESE VALUES
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "5432";
    private static final String DB_NAME = "intern_management_db";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "postgres";
    
    // Connection URL
    private static final String DB_URL = "jdbc:postgresql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME;
    
    // JDBC Driver
    private static final String JDBC_DRIVER = "org.postgresql.Driver";
    
    // Singleton instance
    private static DatabaseConnection instance;
    private Connection connection;
    
    /**
     * Private constructor to prevent direct instantiation
     */
    private DatabaseConnection() {
        try {
            Class.forName(JDBC_DRIVER);
            this.connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("✓ Database connection established successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("✗ PostgreSQL JDBC Driver not found!");
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "PostgreSQL JDBC Driver not found!\nPlease add postgresql-xx.jar to your project.", 
                "Driver Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            System.err.println("✗ Failed to connect to database!");
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Database connection failed!\n" + e.getMessage(), 
                "Connection Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Get singleton instance of DatabaseConnection
     * @return DatabaseConnection instance
     */
    public static DatabaseConnection getInstance() {
        if (instance == null || instance.isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    /**
     * Get the active database connection
     * @return Connection object
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            }
        } catch (SQLException e) {
            System.err.println("Error getting connection: " + e.getMessage());
            e.printStackTrace();
        }
        return connection;
    }
    
    /**
     * Check if connection is closed
     * @return true if closed, false otherwise
     */
    public boolean isClosed() {
        try {
            return connection == null || connection.isClosed();
        } catch (SQLException e) {
            return true;
        }
    }
    
    /**
     * Close the database connection
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Database connection closed");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Test database connection
     * @return true if connection successful, false otherwise
     */
    public static boolean testConnection() {
        try {
            Class.forName(JDBC_DRIVER);
            Connection testConn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            
            if (testConn != null && !testConn.isClosed()) {
                System.out.println("✓ Database connection test successful");
                testConn.close();
                return true;
            }
        } catch (ClassNotFoundException e) {
            System.err.println("✗ JDBC Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("✗ Connection test failed: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Get database metadata information
     */
    public void printDatabaseInfo() {
        try {
            DatabaseMetaData metaData = connection.getMetaData();
            System.out.println("=== Database Information ===");
            System.out.println("Database Product: " + metaData.getDatabaseProductName());
            System.out.println("Database Version: " + metaData.getDatabaseProductVersion());
            System.out.println("Driver Name: " + metaData.getDriverName());
            System.out.println("Driver Version: " + metaData.getDriverVersion());
            System.out.println("URL: " + metaData.getURL());
            System.out.println("Username: " + metaData.getUserName());
            System.out.println("============================");
        } catch (SQLException e) {
            System.err.println("Error getting database info: " + e.getMessage());
        }
    }
}