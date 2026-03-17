package database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Intern;

/**
 * Data Access Object for Intern operations
 * Handles all database interactions for intern_info table
 */
public class InternDAO {
    
    private Connection connection;
    
    public InternDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    /**
     * Add a new intern to the database
     * @param intern Intern object to add
     * @return true if successful, false otherwise
     */
    public boolean addIntern(Intern intern) {
        String query = "INSERT INTO intern_info (biometrics_id, first_name, last_name, middle_name, " +
                       "email, phone, address, department, start_date, end_date, university, course, " +
                       "supervisor, status, created_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pst = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, intern.getBiometricsId());
            pst.setString(2, intern.getFirstName());
            pst.setString(3, intern.getLastName());
            pst.setString(4, intern.getMiddleName());
            pst.setString(5, intern.getEmail());
            pst.setString(6, intern.getPhone());
            pst.setString(7, intern.getAddress());
            pst.setString(8, intern.getDepartment());
            pst.setDate(9, intern.getStartDate());
            pst.setDate(10, intern.getEndDate());
            pst.setString(11, intern.getUniversity());
            pst.setString(12, intern.getCourse());
            pst.setString(13, intern.getSupervisor());
            pst.setString(14, intern.getStatus());
            pst.setInt(15, intern.getCreatedBy());
            
            int rowsAffected = pst.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = pst.getGeneratedKeys();
                if (generatedKeys.next()) {
                    intern.setInternId(generatedKeys.getInt(1));
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error adding intern: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Update an existing intern
     * @param intern Intern object with updated data
     * @return true if successful, false otherwise
     */
    public boolean updateIntern(Intern intern) {
        String query = "UPDATE intern_info SET biometrics_id = ?, first_name = ?, last_name = ?, " +
                       "middle_name = ?, email = ?, phone = ?, address = ?, department = ?, " +
                       "start_date = ?, end_date = ?, university = ?, course = ?, supervisor = ?, " +
                       "status = ? WHERE intern_id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, intern.getBiometricsId());
            pst.setString(2, intern.getFirstName());
            pst.setString(3, intern.getLastName());
            pst.setString(4, intern.getMiddleName());
            pst.setString(5, intern.getEmail());
            pst.setString(6, intern.getPhone());
            pst.setString(7, intern.getAddress());
            pst.setString(8, intern.getDepartment());
            pst.setDate(9, intern.getStartDate());
            pst.setDate(10, intern.getEndDate());
            pst.setString(11, intern.getUniversity());
            pst.setString(12, intern.getCourse());
            pst.setString(13, intern.getSupervisor());
            pst.setString(14, intern.getStatus());
            pst.setInt(15, intern.getInternId());
            
            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating intern: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Delete an intern by ID
     * @param internId ID of intern to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteIntern(int internId) {
        String query = "DELETE FROM intern_info WHERE intern_id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, internId);
            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting intern: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Get intern by ID
     * @param internId ID of intern to retrieve
     * @return Intern object or null if not found
     */
    public Intern getInternById(int internId) {
        String query = "SELECT * FROM intern_info WHERE intern_id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, internId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return extractInternFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting intern by ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get intern by biometrics ID
     * @param biometricsId Biometrics ID to search for
     * @return Intern object or null if not found
     */
    public Intern getInternByBiometricsId(String biometricsId) {
        String query = "SELECT * FROM intern_info WHERE biometrics_id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, biometricsId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return extractInternFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting intern by biometrics ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get all interns
     * @return List of all interns
     */
    public List<Intern> getAllInterns() {
        List<Intern> interns = new ArrayList<>();
        String query = "SELECT * FROM intern_info ORDER BY intern_id DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                interns.add(extractInternFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all interns: " + e.getMessage());
            e.printStackTrace();
        }
        
        return interns;
    }
    
    /**
     * Get active interns only
     * @return List of active interns
     */
    public List<Intern> getActiveInterns() {
        List<Intern> interns = new ArrayList<>();
        String query = "SELECT * FROM intern_info WHERE status = 'Active' ORDER BY last_name, first_name";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                interns.add(extractInternFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting active interns: " + e.getMessage());
            e.printStackTrace();
        }
        
        return interns;
    }
    
    /**
     * Search interns by keyword
     * @param keyword Search keyword
     * @return List of matching interns
     */
    public List<Intern> searchInterns(String keyword) {
        List<Intern> interns = new ArrayList<>();
        String query = "SELECT * FROM intern_info WHERE " +
                       "LOWER(first_name) LIKE ? OR LOWER(last_name) LIKE ? OR " +
                       "LOWER(biometrics_id) LIKE ? OR LOWER(department) LIKE ? OR " +
                       "LOWER(university) LIKE ? " +
                       "ORDER BY intern_id DESC";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            String searchPattern = "%" + keyword.toLowerCase() + "%";
            pst.setString(1, searchPattern);
            pst.setString(2, searchPattern);
            pst.setString(3, searchPattern);
            pst.setString(4, searchPattern);
            pst.setString(5, searchPattern);
            
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                interns.add(extractInternFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error searching interns: " + e.getMessage());
            e.printStackTrace();
        }
        
        return interns;
    }
    
    /**
     * Get interns by department
     * @param department Department name
     * @return List of interns in the department
     */
    public List<Intern> getInternsByDepartment(String department) {
        List<Intern> interns = new ArrayList<>();
        String query = "SELECT * FROM intern_info WHERE department = ? ORDER BY last_name, first_name";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, department);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                interns.add(extractInternFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting interns by department: " + e.getMessage());
            e.printStackTrace();
        }
        
        return interns;
    }
    
    /**
     * Get interns by status
     * @param status Status (Active, Completed, Terminated)
     * @return List of interns with the status
     */
    public List<Intern> getInternsByStatus(String status) {
        List<Intern> interns = new ArrayList<>();
        String query = "SELECT * FROM intern_info WHERE status = ? ORDER BY last_name, first_name";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, status);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                interns.add(extractInternFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting interns by status: " + e.getMessage());
            e.printStackTrace();
        }
        
        return interns;
    }
    
    /**
     * Check if biometrics ID already exists
     * @param biometricsId Biometrics ID to check
     * @param excludeInternId Intern ID to exclude from check (for updates)
     * @return true if exists, false otherwise
     */
    public boolean biometricsIdExists(String biometricsId, int excludeInternId) {
        String query = "SELECT COUNT(*) FROM intern_info WHERE biometrics_id = ? AND intern_id != ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, biometricsId);
            pst.setInt(2, excludeInternId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking biometrics ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Get count of interns by status
     * @param status Status to count
     * @return Number of interns with the status
     */
    public int getInternCountByStatus(String status) {
        String query = "SELECT COUNT(*) FROM intern_info WHERE status = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, status);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting intern count: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }
    
    /**
     * Extract Intern object from ResultSet
     * @param rs ResultSet containing intern data
     * @return Intern object
     * @throws SQLException if data extraction fails
     */
    private Intern extractInternFromResultSet(ResultSet rs) throws SQLException {
        Intern intern = new Intern();
        intern.setInternId(rs.getInt("intern_id"));
        intern.setBiometricsId(rs.getString("biometrics_id"));
        intern.setFirstName(rs.getString("first_name"));
        intern.setLastName(rs.getString("last_name"));
        intern.setMiddleName(rs.getString("middle_name"));
        intern.setEmail(rs.getString("email"));
        intern.setPhone(rs.getString("phone"));
        intern.setAddress(rs.getString("address"));
        intern.setDepartment(rs.getString("department"));
        intern.setStartDate(rs.getDate("start_date"));
        intern.setEndDate(rs.getDate("end_date"));
        intern.setUniversity(rs.getString("university"));
        intern.setCourse(rs.getString("course"));
        intern.setSupervisor(rs.getString("supervisor"));
        intern.setStatus(rs.getString("status"));
        intern.setCreatedAt(rs.getTimestamp("created_at"));
        intern.setUpdatedAt(rs.getTimestamp("updated_at"));
        intern.setCreatedBy(rs.getInt("created_by"));
        return intern;
    }
}