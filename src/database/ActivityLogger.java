package database;

import java.sql.*;
import frame.SessionManager;

/**
 * Utility class for logging user activities in the system
 */
public class ActivityLogger {
    
    private Connection connection;
    
    public ActivityLogger() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    /**
     * Log an activity
     * @param action Action performed (e.g., "LOGIN", "CREATE", "UPDATE", "DELETE")
     * @param module Module where action occurred (e.g., "Authentication", "Intern Management")
     * @param description Detailed description of the action
     * @return true if logged successfully, false otherwise
     */
    public boolean logActivity(String action, String module, String description) {
        int userId = SessionManager.getUserId();
        return logActivity(userId, action, module, description, null);
    }
    
    /**
     * Log an activity with IP address
     * @param action Action performed
     * @param module Module where action occurred
     * @param description Detailed description
     * @param ipAddress IP address of the user
     * @return true if logged successfully, false otherwise
     */
    public boolean logActivity(String action, String module, String description, String ipAddress) {
        int userId = SessionManager.getUserId();
        return logActivity(userId, action, module, description, ipAddress);
    }
    
    /**
     * Log an activity with specific user ID
     * @param userId User ID performing the action
     * @param action Action performed
     * @param module Module where action occurred
     * @param description Detailed description
     * @param ipAddress IP address (can be null)
     * @return true if logged successfully, false otherwise
     */
    public boolean logActivity(int userId, String action, String module, String description, String ipAddress) {
        String query = "INSERT INTO activity_logs (user_id, action, module, description, ip_address) " +
                       "VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, userId);
            pst.setString(2, action);
            pst.setString(3, module);
            pst.setString(4, description);
            pst.setString(5, ipAddress);
            
            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error logging activity: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Get activity logs by user
     * @param userId User ID
     * @param limit Number of records to return
     * @return ResultSet of activity logs
     */
    public ResultSet getActivityLogsByUser(int userId, int limit) {
        String query = "SELECT * FROM activity_logs WHERE user_id = ? " +
                       "ORDER BY created_at DESC LIMIT ?";
        
        try {
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setInt(1, userId);
            pst.setInt(2, limit);
            return pst.executeQuery();
            
        } catch (SQLException e) {
            System.err.println("Error getting activity logs: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get recent activity logs
     * @param limit Number of records to return
     * @return ResultSet of activity logs
     */
    public ResultSet getRecentActivityLogs(int limit) {
        String query = "SELECT al.*, u.username FROM activity_logs al " +
                       "LEFT JOIN users u ON al.user_id = u.user_id " +
                       "ORDER BY al.created_at DESC LIMIT ?";
        
        try {
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setInt(1, limit);
            return pst.executeQuery();
            
        } catch (SQLException e) {
            System.err.println("Error getting recent activity logs: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get activity logs by module
     * @param module Module name
     * @param limit Number of records to return
     * @return ResultSet of activity logs
     */
    public ResultSet getActivityLogsByModule(String module, int limit) {
        String query = "SELECT al.*, u.username FROM activity_logs al " +
                       "LEFT JOIN users u ON al.user_id = u.user_id " +
                       "WHERE al.module = ? " +
                       "ORDER BY al.created_at DESC LIMIT ?";
        
        try {
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, module);
            pst.setInt(2, limit);
            return pst.executeQuery();
            
        } catch (SQLException e) {
            System.err.println("Error getting activity logs by module: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get activity logs by date range
     * @param startDate Start date
     * @param endDate End date
     * @return ResultSet of activity logs
     */
    public ResultSet getActivityLogsByDateRange(Date startDate, Date endDate) {
        String query = "SELECT al.*, u.username FROM activity_logs al " +
                       "LEFT JOIN users u ON al.user_id = u.user_id " +
                       "WHERE DATE(al.created_at) BETWEEN ? AND ? " +
                       "ORDER BY al.created_at DESC";
        
        try {
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setDate(1, startDate);
            pst.setDate(2, endDate);
            return pst.executeQuery();
            
        } catch (SQLException e) {
            System.err.println("Error getting activity logs by date range: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Delete old activity logs
     * @param daysOld Number of days old to delete
     * @return Number of records deleted
     */
    public int deleteOldActivityLogs(int daysOld) {
        String query = "DELETE FROM activity_logs WHERE created_at < NOW() - INTERVAL '" + daysOld + " days'";
        
        try (Statement stmt = connection.createStatement()) {
            return stmt.executeUpdate(query);
            
        } catch (SQLException e) {
            System.err.println("Error deleting old activity logs: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }
    
    // Convenience methods for common activities
    
    public boolean logLogin(int userId, String ipAddress) {
        return logActivity(userId, "LOGIN", "Authentication", 
                         "User logged in successfully", ipAddress);
    }
    
    public boolean logLogout(int userId) {
        return logActivity(userId, "LOGOUT", "Authentication", 
                         "User logged out", null);
    }
    
    public boolean logInternCreated(String internName) {
        return logActivity("CREATE", "Intern Management", 
                         "Created new intern: " + internName);
    }
    
    public boolean logInternUpdated(String internName) {
        return logActivity("UPDATE", "Intern Management", 
                         "Updated intern: " + internName);
    }
    
    public boolean logInternDeleted(String internName) {
        return logActivity("DELETE", "Intern Management", 
                         "Deleted intern: " + internName);
    }
    
    public boolean logAttendanceDownload(int recordCount) {
        return logActivity("DOWNLOAD", "Attendance Management", 
                         "Downloaded " + recordCount + " attendance records");
    }
    
    public boolean logAttendanceUpload(int recordCount) {
        return logActivity("UPLOAD", "Attendance Management", 
                         "Uploaded " + recordCount + " attendance records to database");
    }
    
    public boolean logUserCreated(String username) {
        return logActivity("CREATE", "User Management", 
                         "Created new user: " + username);
    }
    
    public boolean logUserUpdated(String username) {
        return logActivity("UPDATE", "User Management", 
                         "Updated user: " + username);
    }
    
    public boolean logUserDeleted(String username) {
        return logActivity("DELETE", "User Management", 
                         "Deleted user: " + username);
    }
    
    public boolean logUserStatusChanged(String username, boolean newStatus) {
        return logActivity("UPDATE", "User Management", 
                         "Changed user " + username + " status to: " + (newStatus ? "Active" : "Inactive"));
    }
}