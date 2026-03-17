package database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.User;

/**
 * Data Access Object for User operations
 * Handles all database interactions for users table
 */
public class UserDAO {
    
    private Connection connection;
    
    public UserDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    /**
     * Authenticate user login
     * @param username Username
     * @param password Password (plain text - should be hashed in production)
     * @return User object if authenticated, null otherwise
     */
    public User authenticateUser(String username, String password) {
        String query = "SELECT u.user_id, u.username, u.email, u.is_active, r.role_id, r.role_name " +
                       "FROM users u " +
                       "JOIN roles r ON u.role_id = r.role_id " +
                       "WHERE u.username = ? AND u.password = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, username);
            pst.setString(2, password);
            
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setRoleId(rs.getInt("role_id"));
                user.setRoleName(rs.getString("role_name"));
                user.setActive(rs.getBoolean("is_active"));
                return user;
            }
            
        } catch (SQLException e) {
            System.err.println("Error authenticating user: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Add a new user
     * @param user User object to add
     * @return true if successful, false otherwise
     */
    public boolean addUser(User user) {
        String query = "INSERT INTO users (username, password, email, role_id, is_active) " +
                       "VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement pst = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, user.getUsername());
            pst.setString(2, user.getPassword());
            pst.setString(3, user.getEmail());
            pst.setInt(4, user.getRoleId());
            pst.setBoolean(5, user.isActive());
            
            int rowsAffected = pst.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = pst.getGeneratedKeys();
                if (generatedKeys.next()) {
                    user.setUserId(generatedKeys.getInt(1));
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error adding user: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Update existing user
     * @param user User object with updated data
     * @param updatePassword Whether to update password
     * @return true if successful, false otherwise
     */
    public boolean updateUser(User user, boolean updatePassword) {
        String query;
        
        if (updatePassword) {
            query = "UPDATE users SET username = ?, password = ?, email = ?, role_id = ?, is_active = ? " +
                   "WHERE user_id = ?";
        } else {
            query = "UPDATE users SET username = ?, email = ?, role_id = ?, is_active = ? " +
                   "WHERE user_id = ?";
        }
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, user.getUsername());
            
            if (updatePassword) {
                pst.setString(2, user.getPassword());
                pst.setString(3, user.getEmail());
                pst.setInt(4, user.getRoleId());
                pst.setBoolean(5, user.isActive());
                pst.setInt(6, user.getUserId());
            } else {
                pst.setString(2, user.getEmail());
                pst.setInt(3, user.getRoleId());
                pst.setBoolean(4, user.isActive());
                pst.setInt(5, user.getUserId());
            }
            
            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating user: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Delete user by ID
     * @param userId ID of user to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteUser(int userId) {
        String query = "DELETE FROM users WHERE user_id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, userId);
            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting user: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Toggle user active status
     * @param userId User ID
     * @param isActive New active status
     * @return true if successful, false otherwise
     */
    public boolean toggleUserStatus(int userId, boolean isActive) {
        String query = "UPDATE users SET is_active = ? WHERE user_id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setBoolean(1, isActive);
            pst.setInt(2, userId);
            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error toggling user status: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Get user by ID
     * @param userId User ID
     * @return User object or null if not found
     */
    public User getUserById(int userId) {
        String query = "SELECT u.*, r.role_name FROM users u " +
                       "JOIN roles r ON u.role_id = r.role_id " +
                       "WHERE u.user_id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting user by ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get user by username
     * @param username Username
     * @return User object or null if not found
     */
    public User getUserByUsername(String username) {
        String query = "SELECT u.*, r.role_name FROM users u " +
                       "JOIN roles r ON u.role_id = r.role_id " +
                       "WHERE u.username = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting user by username: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get all users
     * @return List of all users
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String query = "SELECT u.*, r.role_name FROM users u " +
                       "JOIN roles r ON u.role_id = r.role_id " +
                       "ORDER BY u.user_id";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all users: " + e.getMessage());
            e.printStackTrace();
        }
        
        return users;
    }
    
    /**
     * Get active users only
     * @return List of active users
     */
    public List<User> getActiveUsers() {
        List<User> users = new ArrayList<>();
        String query = "SELECT u.*, r.role_name FROM users u " +
                       "JOIN roles r ON u.role_id = r.role_id " +
                       "WHERE u.is_active = true " +
                       "ORDER BY u.username";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting active users: " + e.getMessage());
            e.printStackTrace();
        }
        
        return users;
    }
    
    /**
     * Check if username already exists
     * @param username Username to check
     * @param excludeUserId User ID to exclude from check (for updates)
     * @return true if exists, false otherwise
     */
    public boolean usernameExists(String username, int excludeUserId) {
        String query = "SELECT COUNT(*) FROM users WHERE username = ? AND user_id != ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, username);
            pst.setInt(2, excludeUserId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking username: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Change user password
     * @param userId User ID
     * @param newPassword New password
     * @return true if successful, false otherwise
     */
    public boolean changePassword(int userId, String newPassword) {
        String query = "UPDATE users SET password = ? WHERE user_id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, newPassword);
            pst.setInt(2, userId);
            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error changing password: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Get users by role
     * @param roleId Role ID
     * @return List of users with the role
     */
    public List<User> getUsersByRole(int roleId) {
        List<User> users = new ArrayList<>();
        String query = "SELECT u.*, r.role_name FROM users u " +
                       "JOIN roles r ON u.role_id = r.role_id " +
                       "WHERE u.role_id = ? " +
                       "ORDER BY u.username";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, roleId);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting users by role: " + e.getMessage());
            e.printStackTrace();
        }
        
        return users;
    }
    
    /**
     * Extract User object from ResultSet
     * @param rs ResultSet containing user data
     * @return User object
     * @throws SQLException if data extraction fails
     */
    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setRoleId(rs.getInt("role_id"));
        user.setRoleName(rs.getString("role_name"));
        user.setActive(rs.getBoolean("is_active"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setUpdatedAt(rs.getTimestamp("updated_at"));
        return user;
    }
}