package database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Attendance;

/**
 * Data Access Object for Attendance operations
 * Handles all database interactions for intern_attendance table
 */
public class AttendanceDAO {
    
    private Connection connection;
    
    public AttendanceDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    /**
     * Add attendance record
     * @param attendance Attendance object to add
     * @return true if successful, false otherwise
     */
    public boolean addAttendance(Attendance attendance) {
        String query = "INSERT INTO intern_attendance (biometrics_id, intern_id, log_date, log_time, " +
                       "log_datetime, verify_mode, inout_mode, work_code, uploaded_by) " +
                       "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pst = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, attendance.getBiometricsId());
            pst.setInt(2, attendance.getInternId());
            pst.setDate(3, attendance.getLogDate());
            pst.setTime(4, attendance.getLogTime());
            pst.setTimestamp(5, attendance.getLogDatetime());
            pst.setInt(6, attendance.getVerifyMode());
            pst.setInt(7, attendance.getInoutMode());
            pst.setInt(8, attendance.getWorkCode());
            pst.setInt(9, attendance.getUploadedBy());
            
            int rowsAffected = pst.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = pst.getGeneratedKeys();
                if (generatedKeys.next()) {
                    attendance.setAttendanceId(generatedKeys.getInt(1));
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error adding attendance: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Add multiple attendance records in batch
     * @param attendanceList List of attendance records
     * @return Number of records successfully added
     */
    public int addAttendanceBatch(List<Attendance> attendanceList) {
        String query = "INSERT INTO intern_attendance (biometrics_id, intern_id, log_date, log_time, " +
                       "log_datetime, verify_mode, inout_mode, work_code, uploaded_by) " +
                       "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        int successCount = 0;
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            connection.setAutoCommit(false);
            
            for (Attendance attendance : attendanceList) {
                pst.setString(1, attendance.getBiometricsId());
                pst.setInt(2, attendance.getInternId());
                pst.setDate(3, attendance.getLogDate());
                pst.setTime(4, attendance.getLogTime());
                pst.setTimestamp(5, attendance.getLogDatetime());
                pst.setInt(6, attendance.getVerifyMode());
                pst.setInt(7, attendance.getInoutMode());
                pst.setInt(8, attendance.getWorkCode());
                pst.setInt(9, attendance.getUploadedBy());
                
                pst.addBatch();
            }
            
            int[] results = pst.executeBatch();
            connection.commit();
            connection.setAutoCommit(true);
            
            for (int result : results) {
                if (result > 0) {
                    successCount++;
                }
            }
            
        } catch (SQLException e) {
            try {
                connection.rollback();
                connection.setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error adding attendance batch: " + e.getMessage());
            e.printStackTrace();
        }
        
        return successCount;
    }
    
    /**
     * Check if attendance record already exists
     * @param biometricsId Biometrics ID
     * @param logDatetime Log datetime
     * @return true if exists, false otherwise
     */
    public boolean attendanceExists(String biometricsId, Timestamp logDatetime) {
        String query = "SELECT COUNT(*) FROM intern_attendance WHERE biometrics_id = ? AND log_datetime = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, biometricsId);
            pst.setTimestamp(2, logDatetime);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking attendance: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Get attendance by ID
     * @param attendanceId Attendance ID
     * @return Attendance object or null if not found
     */
    public Attendance getAttendanceById(int attendanceId) {
        String query = "SELECT a.*, i.first_name, i.last_name FROM intern_attendance a " +
                       "LEFT JOIN intern_info i ON a.intern_id = i.intern_id " +
                       "WHERE a.attendance_id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, attendanceId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return extractAttendanceFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting attendance by ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get attendance by intern ID
     * @param internId Intern ID
     * @return List of attendance records
     */
    public List<Attendance> getAttendanceByInternId(int internId) {
        List<Attendance> attendanceList = new ArrayList<>();
        String query = "SELECT a.*, i.first_name, i.last_name FROM intern_attendance a " +
                       "LEFT JOIN intern_info i ON a.intern_id = i.intern_id " +
                       "WHERE a.intern_id = ? ORDER BY a.log_datetime DESC";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, internId);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                attendanceList.add(extractAttendanceFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting attendance by intern ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return attendanceList;
    }
    
    /**
     * Get attendance by date range
     * @param startDate Start date
     * @param endDate End date
     * @return List of attendance records
     */
    public List<Attendance> getAttendanceByDateRange(Date startDate, Date endDate) {
        List<Attendance> attendanceList = new ArrayList<>();
        String query = "SELECT a.*, i.first_name, i.last_name FROM intern_attendance a " +
                       "LEFT JOIN intern_info i ON a.intern_id = i.intern_id " +
                       "WHERE a.log_date BETWEEN ? AND ? ORDER BY a.log_datetime DESC";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setDate(1, startDate);
            pst.setDate(2, endDate);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                attendanceList.add(extractAttendanceFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting attendance by date range: " + e.getMessage());
            e.printStackTrace();
        }
        
        return attendanceList;
    }
    
    /**
     * Get attendance by intern and date range
     * @param internId Intern ID
     * @param startDate Start date
     * @param endDate End date
     * @return List of attendance records
     */
    public List<Attendance> getAttendanceByInternAndDateRange(int internId, Date startDate, Date endDate) {
        List<Attendance> attendanceList = new ArrayList<>();
        String query = "SELECT a.*, i.first_name, i.last_name FROM intern_attendance a " +
                       "LEFT JOIN intern_info i ON a.intern_id = i.intern_id " +
                       "WHERE a.intern_id = ? AND a.log_date BETWEEN ? AND ? " +
                       "ORDER BY a.log_datetime DESC";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, internId);
            pst.setDate(2, startDate);
            pst.setDate(3, endDate);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                attendanceList.add(extractAttendanceFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting attendance by intern and date range: " + e.getMessage());
            e.printStackTrace();
        }
        
        return attendanceList;
    }
    
    /**
     * Get attendance count by intern
     * @param internId Intern ID
     * @return Number of attendance records
     */
    public int getAttendanceCountByIntern(int internId) {
        String query = "SELECT COUNT(*) FROM intern_attendance WHERE intern_id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, internId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting attendance count: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }
    
    /**
     * Get attendance count by date
     * @param date Date
     * @return Number of attendance records
     */
    public int getAttendanceCountByDate(Date date) {
        String query = "SELECT COUNT(*) FROM intern_attendance WHERE log_date = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setDate(1, date);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting attendance count by date: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }
    
    /**
     * Delete attendance by ID
     * @param attendanceId Attendance ID
     * @return true if successful, false otherwise
     */
    public boolean deleteAttendance(int attendanceId) {
        String query = "DELETE FROM intern_attendance WHERE attendance_id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, attendanceId);
            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting attendance: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Delete attendance by intern ID
     * @param internId Intern ID
     * @return Number of records deleted
     */
    public int deleteAttendanceByIntern(int internId) {
        String query = "DELETE FROM intern_attendance WHERE intern_id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, internId);
            return pst.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error deleting attendance by intern: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }
    
    /**
     * Get latest attendance for each intern
     * @return List of latest attendance records
     */
    public List<Attendance> getLatestAttendanceForAllInterns() {
        List<Attendance> attendanceList = new ArrayList<>();
        String query = "SELECT a.*, i.first_name, i.last_name FROM intern_attendance a " +
                       "INNER JOIN ( " +
                       "    SELECT intern_id, MAX(log_datetime) as max_datetime " +
                       "    FROM intern_attendance " +
                       "    GROUP BY intern_id " +
                       ") latest ON a.intern_id = latest.intern_id AND a.log_datetime = latest.max_datetime " +
                       "LEFT JOIN intern_info i ON a.intern_id = i.intern_id " +
                       "ORDER BY a.log_datetime DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                attendanceList.add(extractAttendanceFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting latest attendance: " + e.getMessage());
            e.printStackTrace();
        }
        
        return attendanceList;
    }
    
    /**
     * Extract Attendance object from ResultSet
     * @param rs ResultSet containing attendance data
     * @return Attendance object
     * @throws SQLException if data extraction fails
     */
    private Attendance extractAttendanceFromResultSet(ResultSet rs) throws SQLException {
        Attendance attendance = new Attendance();
        attendance.setAttendanceId(rs.getInt("attendance_id"));
        attendance.setBiometricsId(rs.getString("biometrics_id"));
        attendance.setInternId(rs.getInt("intern_id"));
        attendance.setLogDate(rs.getDate("log_date"));
        attendance.setLogTime(rs.getTime("log_time"));
        attendance.setLogDatetime(rs.getTimestamp("log_datetime"));
        attendance.setVerifyMode(rs.getInt("verify_mode"));
        attendance.setInoutMode(rs.getInt("inout_mode"));
        attendance.setWorkCode(rs.getInt("work_code"));
        attendance.setUploadedAt(rs.getTimestamp("uploaded_at"));
        attendance.setUploadedBy(rs.getInt("uploaded_by"));
        
        // Set intern name if available
        try {
            String firstName = rs.getString("first_name");
            String lastName = rs.getString("last_name");
            if (firstName != null && lastName != null) {
                attendance.setInternName(lastName + ", " + firstName);
            }
        } catch (SQLException e) {
            // Ignore if columns not present
        }
        
        return attendance;
    }
}