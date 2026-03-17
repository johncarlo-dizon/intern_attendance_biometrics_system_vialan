package form;

import com.raven.swing.scrollbar.ScrollBarCustom;
import config.AppConfig;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import frame.SessionManager;
import java.io.FileOutputStream;
import java.io.PrintWriter;

public class Form_ComputeAttendance extends javax.swing.JPanel {
    
    // PostgreSQL Database Configuration
   
    
    private Connection connection;
    
 
    private static final LocalTime HALFDAY_TIME_OUT = LocalTime.of(12, 30); // 12:30 PM (half-day cutoff)
    private static final int GRACE_PERIOD_MINUTES = 15;
    private static final int STANDARD_WORK_HOURS = 8;
    private static final int HALFDAY_WORK_HOURS = 4;
    private LocalTime STANDARD_TIME_IN;
    private LocalTime STANDARD_TIME_OUT;
    private DefaultTableModel attendanceTableModel;
    
    public Form_ComputeAttendance() {
        initComponents();
        initDatabaseConnection();
        initializeTable();
        loadInternsToComboBox();
        loadWorkScheduleFromDatabase(); 
        setOpaque(false);
        // Set default date range (current month)
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        dateFrom.setSelectedDate(cal.getTime());
        dateTo.setSelectedDate(new java.util.Date());
        
        jScrollPane1.setVerticalScrollBar(new ScrollBarCustom());
        jScrollPane1.getViewport().setOpaque(false);
        jScrollPane1.setBorder(null);
        jScrollPane1.setViewportBorder(null);
        
        jScrollPane2.setVerticalScrollBar(new ScrollBarCustom());
        jScrollPane2.getViewport().setOpaque(false);
    }
    
    
    
    
    
    
    
    
    
    
    // NEW START
     private void exportToCSV() {
        if (attendanceTableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "No data to export. Please compute attendance first.", 
                "No Data", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            // Create csvexport directory in project root
            String projectRoot = System.getProperty("user.dir");
            java.io.File exportDir = new java.io.File(projectRoot, "csvexport");
            if (!exportDir.exists()) {
                exportDir.mkdirs();
            }
            
            // Generate filename based on date range and intern name
            java.util.Date fromDate = dateFrom.getSelectedDate();
            java.util.Date toDate = dateTo.getSelectedDate();
            SimpleDateFormat monthDayFormat = new SimpleDateFormat("MMMd");
            
            String dateRangePart = monthDayFormat.format(fromDate).toUpperCase() + "-" + 
                                   monthDayFormat.format(toDate).toUpperCase();
            
            // Get intern name
            InternItem selectedIntern = (InternItem) cmbIntern.getSelectedItem();
            String internPart = "";
            if (selectedIntern != null && !selectedIntern.getId().isEmpty()) {
                // Single intern selected
                internPart = selectedIntern.getDisplayName().split(",")[0].trim().toUpperCase();
                internPart = internPart.replaceAll("[^A-Z0-9]", ""); // Remove special characters
            } else {
                // All interns
                internPart = "ALLINTERNS";
            }
            
            String fileName = dateRangePart + internPart + ".csv";
            java.io.File fileToSave = new java.io.File(exportDir, fileName);
            
            try (PrintWriter writer = new PrintWriter(fileToSave, "UTF-8")) {
                // Write header
                writer.println("Intern Name,Date,Time In,Time Out,Work Hours,Late Minutes,Undertime Minutes,Status");
                
                // Write data rows (excluding action columns)
                for (int row = 0; row < attendanceTableModel.getRowCount(); row++) {
                    StringBuilder line = new StringBuilder();
                    
                    // Get all columns except View and Edit buttons (columns 7 and 8)
                    for (int col = 0; col < 7; col++) {
                        Object value = attendanceTableModel.getValueAt(row, col);
                        String cellValue = value != null ? value.toString() : "";
                        
                        // Escape commas and quotes for CSV
                        if (cellValue.contains(",") || cellValue.contains("\"")) {
                            cellValue = "\"" + cellValue.replace("\"", "\"\"") + "\"";
                        }
                        
                        line.append(cellValue);
                        if (col < 6) {
                            line.append(",");
                        }
                    }
                    
                    // Add status (fetch from database for non-TOTAL rows)
                    String internName = attendanceTableModel.getValueAt(row, 0).toString();
                    if (!internName.equals("TOTAL")) {
                        String date = attendanceTableModel.getValueAt(row, 1).toString();
                        String status = getStatusFromDatabase(internName, date);
                        line.append(",").append(status);
                    }
                    
                    writer.println(line.toString());
                }
                
                log("CSV exported successfully: " + fileToSave.getAbsolutePath());
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                    "CSV file exported successfully!\nLocation: " + fileToSave.getAbsolutePath(), 
                    "Export Complete", 
                    JOptionPane.INFORMATION_MESSAGE);
                
            } catch (Exception e) {
                e.printStackTrace();
                log("Error exporting CSV: " + e.getMessage());
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                    "Error exporting CSV: " + e.getMessage(), 
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            log("Error creating export directory: " + ex.getMessage());
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "Error creating export directory: " + ex.getMessage(), 
                "Export Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void exportToPDF() {
        if (attendanceTableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "No data to export. Please compute attendance first.", 
                "No Data", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            // Create pdfexport directory in project root
            String projectRoot = System.getProperty("user.dir");
            java.io.File exportDir = new java.io.File(projectRoot, "pdfexport");
            if (!exportDir.exists()) {
                exportDir.mkdirs();
            }
            
            // Generate filename based on date range and intern name
            java.util.Date fromDate = dateFrom.getSelectedDate();
            java.util.Date toDate = dateTo.getSelectedDate();
            SimpleDateFormat monthDayFormat = new SimpleDateFormat("MMMd");
            
            String dateRangePart = monthDayFormat.format(fromDate).toUpperCase() + "-" + 
                                   monthDayFormat.format(toDate).toUpperCase();
            
            // Get intern name
            InternItem selectedIntern = (InternItem) cmbIntern.getSelectedItem();
            String internPart = "";
            if (selectedIntern != null && !selectedIntern.getId().isEmpty()) {
                // Single intern selected
                internPart = selectedIntern.getDisplayName().split(",")[0].trim().toUpperCase();
                internPart = internPart.replaceAll("[^A-Z0-9]", ""); // Remove special characters
            } else {
                // All interns
                internPart = "ALLINTERNS";
            }
            
            String fileName = dateRangePart + internPart + ".pdf";
            java.io.File fileToSave = new java.io.File(exportDir, fileName);
            
            try {
                // Create PDF document using fully qualified names to avoid conflicts
                com.itextpdf.text.Document document = new com.itextpdf.text.Document(com.itextpdf.text.PageSize.A4.rotate());
                com.itextpdf.text.pdf.PdfWriter.getInstance(document, new FileOutputStream(fileToSave));
                
                document.open();
                
                // Add title
                com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(
                    com.itextpdf.text.Font.FontFamily.HELVETICA, 18, com.itextpdf.text.Font.BOLD);
                com.itextpdf.text.Paragraph title = new com.itextpdf.text.Paragraph("Attendance Report", titleFont);
                title.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
                title.setSpacingAfter(10);
                document.add(title);
                
                // Add date range
           
                SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy");
                
                com.itextpdf.text.Font infoFont = new com.itextpdf.text.Font(
                    com.itextpdf.text.Font.FontFamily.HELVETICA, 10, com.itextpdf.text.Font.NORMAL);
                com.itextpdf.text.Paragraph dateRange = new com.itextpdf.text.Paragraph(
                    "Period: " + dateFormat.format(fromDate) + " to " + dateFormat.format(toDate), infoFont);
                dateRange.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
                dateRange.setSpacingAfter(5);
                document.add(dateRange);
                
                // Add generation date
                com.itextpdf.text.Paragraph genDate = new com.itextpdf.text.Paragraph(
                    "Generated: " + dateFormat.format(new java.util.Date()), infoFont);
                genDate.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
                genDate.setSpacingAfter(15);
                document.add(genDate);
                
                // Create table
                com.itextpdf.text.pdf.PdfPTable table = new com.itextpdf.text.pdf.PdfPTable(8);
                table.setWidthPercentage(100);
                table.setWidths(new float[]{3f, 1.5f, 1.2f, 1.2f, 1.2f, 1f, 1.2f, 1.5f});
                
                // Add table headers
                com.itextpdf.text.Font headerFont = new com.itextpdf.text.Font(
                    com.itextpdf.text.Font.FontFamily.HELVETICA, 9, com.itextpdf.text.Font.BOLD, com.itextpdf.text.BaseColor.WHITE);
                String[] headers = {"Intern Name", "Date", "Time In", "Time Out", "Work Hours", "Late", "Undertime", "Status"};
                
                for (String header : headers) {
                    com.itextpdf.text.pdf.PdfPCell cell = new com.itextpdf.text.pdf.PdfPCell(
                        new com.itextpdf.text.Phrase(header, headerFont));
                    cell.setBackgroundColor(new com.itextpdf.text.BaseColor(52, 104, 116));
                    cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
                    cell.setPadding(5);
                    cell.setBorderWidth(1);
                    table.addCell(cell);
                }
                
                // Add data rows
                com.itextpdf.text.Font cellFont = new com.itextpdf.text.Font(
                    com.itextpdf.text.Font.FontFamily.HELVETICA, 8, com.itextpdf.text.Font.NORMAL);
                com.itextpdf.text.Font totalFont = new com.itextpdf.text.Font(
                    com.itextpdf.text.Font.FontFamily.HELVETICA, 9, com.itextpdf.text.Font.BOLD);
                
                for (int row = 0; row < attendanceTableModel.getRowCount(); row++) {
                    String internName = attendanceTableModel.getValueAt(row, 0).toString();
                    boolean isTotalRow = internName.equals("TOTAL");
                    com.itextpdf.text.Font rowFont = isTotalRow ? totalFont : cellFont;
                    
                    // Add cells (excluding View and Edit columns)
                    for (int col = 0; col < 7; col++) {
                        Object value = attendanceTableModel.getValueAt(row, col);
                        String cellValue = value != null ? value.toString() : "-";
                        
                        com.itextpdf.text.pdf.PdfPCell cell = new com.itextpdf.text.pdf.PdfPCell(
                            new com.itextpdf.text.Phrase(cellValue, rowFont));
                        cell.setHorizontalAlignment(col == 0 ? com.itextpdf.text.Element.ALIGN_LEFT : 
                                                   com.itextpdf.text.Element.ALIGN_CENTER);
                        cell.setPadding(4);
                        
                        if (isTotalRow) {
                            cell.setBackgroundColor(new com.itextpdf.text.BaseColor(240, 240, 240));
                        }
                        
                        table.addCell(cell);
                    }
                    
                    // Add status column
                    if (!isTotalRow) {
                        String date = attendanceTableModel.getValueAt(row, 1).toString();
                        String status = getStatusFromDatabase(internName, date);
                        com.itextpdf.text.pdf.PdfPCell statusCell = new com.itextpdf.text.pdf.PdfPCell(
                            new com.itextpdf.text.Phrase(status, cellFont));
                        statusCell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
                        statusCell.setPadding(4);
                        table.addCell(statusCell);
                    } else {
                        table.addCell(new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase("", rowFont)));
                    }
                }
                
                document.add(table);
                document.close();
                
                log("PDF exported successfully: " + fileToSave.getAbsolutePath());
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                    "PDF file exported successfully!\nLocation: " + fileToSave.getAbsolutePath(), 
                    "Export Complete", 
                    JOptionPane.INFORMATION_MESSAGE);
                
            } catch (Exception e) {
                e.printStackTrace();
                log("Error exporting PDF: " + e.getMessage());
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                    "Error exporting PDF: " + e.getMessage(), 
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            log("Error creating export directory: " + ex.getMessage());
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "Error creating export directory: " + ex.getMessage(), 
                "Export Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private String getStatusFromDatabase(String internName, String date) {
        try {
            String query = "SELECT ica.status FROM intern_computed_attendance ica " +
                          "JOIN intern_info ii ON ica.intern_id = ii.intern_id " +
                          "WHERE CONCAT(ii.last_name, ', ', ii.first_name) = ? " +
                          "AND ica.attendance_date = ?";
            
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, internName);
            ps.setDate(2, java.sql.Date.valueOf(date));
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getString("status");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "-";
    }
    // NEW END
    
    private void loadWorkScheduleFromDatabase() {
        try {
            String query = "SELECT time_in, time_out FROM system_work_schedule ORDER BY schedule_id DESC LIMIT 1";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            if (rs.next()) {
                Time timeIn = rs.getTime("time_in");
                Time timeOut = rs.getTime("time_out");

                STANDARD_TIME_IN = timeIn != null ? timeIn.toLocalTime() : LocalTime.of(8, 30);
                STANDARD_TIME_OUT = timeOut != null ? timeOut.toLocalTime() : LocalTime.of(17, 30);

                System.out.println("Loaded work schedule from database: " + STANDARD_TIME_IN + " - " + STANDARD_TIME_OUT);
            } else {
                // Use default values
                STANDARD_TIME_IN = LocalTime.of(8, 30);
                STANDARD_TIME_OUT = LocalTime.of(17, 30);
                System.out.println("Using default work schedule: " + STANDARD_TIME_IN + " - " + STANDARD_TIME_OUT);
            }

        } catch (Exception e) {
            e.printStackTrace();
            // Fallback to default values
            STANDARD_TIME_IN = LocalTime.of(8, 30);
            STANDARD_TIME_OUT = LocalTime.of(17, 30);
            System.out.println("Error loading schedule, using defaults: " + STANDARD_TIME_IN + " - " + STANDARD_TIME_OUT);
        }
    }
    
    private void initDatabaseConnection() {
        try {
            Class.forName("org.postgresql.Driver");
            connection = DriverManager.getConnection(
                AppConfig.getDbUrl(),
                AppConfig.getDbUser(),
                AppConfig.getDbPassword()
            );
            System.out.println("Database connected successfully");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this),
                "Database connection failed: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void initializeTable() {
        String[] columns = {
            "Intern Name",
            "Date",
            "Time In",
            "Time Out",
            "Work Hours",
            "Late Mins",
            "Undertime Mins",
            "View",
            "Edit"
        };
        
        attendanceTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableAttendance.setModel(attendanceTableModel);
        
        // Set column widths
        tableAttendance.getColumnModel().getColumn(0).setPreferredWidth(200);
        tableAttendance.getColumnModel().getColumn(1).setPreferredWidth(100);
        tableAttendance.getColumnModel().getColumn(2).setPreferredWidth(80);
        tableAttendance.getColumnModel().getColumn(3).setPreferredWidth(80);
        tableAttendance.getColumnModel().getColumn(4).setPreferredWidth(100);
        tableAttendance.getColumnModel().getColumn(5).setPreferredWidth(80);
        tableAttendance.getColumnModel().getColumn(6).setPreferredWidth(100);
        tableAttendance.getColumnModel().getColumn(7).setPreferredWidth(60);
        tableAttendance.getColumnModel().getColumn(8).setPreferredWidth(60);
        
        // Add mouse listener for action buttons
        tableAttendance.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tableAttendance.rowAtPoint(evt.getPoint());
                int col = tableAttendance.columnAtPoint(evt.getPoint());
                
                if (row >= 0) {
                    // Check if it's not the TOTAL row
                    Object nameValue = tableAttendance.getValueAt(row, 0);
                    if (nameValue != null && !nameValue.toString().equals("TOTAL")) {
                        if (col == 7) { // View column
                            viewAllAttendanceData(row);
                        } else if (col == 8) { // Edit column
                            editAttendanceRecord(row);
                        }
                    }
                }
            }
        });
    }
    
    private String formatWorkHours(double hours) {
        int totalMinutes = (int) Math.round(hours * 60);
        int hrs = totalMinutes / 60;
        int mins = totalMinutes % 60;
        return String.format("%d:%02d", hrs, mins);
    }
    
    private void loadInternsToComboBox() {
        try {
            cmbIntern.removeAllItems();
            cmbIntern.addItem(new InternItem("", "All Interns"));
            
            String query = "SELECT intern_id, biometrics_id, last_name, first_name " +
                          "FROM intern_info WHERE status = 'Active' " +
                          "ORDER BY last_name, first_name";
            
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            int count = 0;
            while (rs.next()) {
                int internId = rs.getInt("intern_id");
                String bioId = rs.getString("biometrics_id");
                String lastName = rs.getString("last_name");
                String firstName = rs.getString("first_name");
                String displayName = lastName + ", " + firstName + " (ID: " + bioId + ")";
                
                cmbIntern.addItem(new InternItem(String.valueOf(internId), displayName));
                count++;
            }
       
             System.out.println("Loaded " + count + " active interns");
            
        } catch (Exception e) {
            e.printStackTrace();
            log("Error loading interns: " + e.getMessage());
        }
    }
    
    private void viewAllAttendanceData(int row) {
        try {
            String internName = tableAttendance.getValueAt(row, 0).toString();
            String date = tableAttendance.getValueAt(row, 1).toString();
            String timeIn = tableAttendance.getValueAt(row, 2).toString();
            String timeOut = tableAttendance.getValueAt(row, 3).toString();
            String workHours = tableAttendance.getValueAt(row, 4).toString();
            String lateMins = tableAttendance.getValueAt(row, 5).toString();
            String undertimeMins = tableAttendance.getValueAt(row, 6).toString();
            
            // Get additional data from database
            String query = "SELECT ii.biometrics_id, ica.status, ica.reason " +
                          "FROM intern_computed_attendance ica " +
                          "JOIN intern_info ii ON ica.intern_id = ii.intern_id " +
                          "WHERE CONCAT(ii.last_name, ', ', ii.first_name) = ? " +
                          "AND ica.attendance_date = ?";
            
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, internName);
            ps.setDate(2, java.sql.Date.valueOf(date));
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                String bioId = rs.getString("biometrics_id");
                String status = rs.getString("status");
                String reason = rs.getString("reason");
                
                // Create dialog
                JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                    "Attendance Details", true);
                dialog.setLayout(new BorderLayout(0, 0));
                dialog.getContentPane().setBackground(Color.WHITE);
                
                // Title Panel
                JPanel titlePanel = new JPanel(new BorderLayout());
                titlePanel.setBackground(Color.WHITE);
                titlePanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
                
                JLabel titleLabel = new JLabel("Attendance Details - " + date);
                titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
                titleLabel.setForeground(new Color(73, 80, 87));
                titlePanel.add(titleLabel, BorderLayout.WEST);
                
                dialog.add(titlePanel, BorderLayout.NORTH);
                
                // Main Content Panel with GridBagLayout for horizontal layout
                JPanel mainPanel = new JPanel(new GridBagLayout());
                mainPanel.setBackground(Color.WHITE);
                mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));
                
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.fill = GridBagConstraints.HORIZONTAL;
                gbc.insets = new Insets(4, 5, 4, 5);
                
                // Left column
                gbc.gridx = 0;
                gbc.gridy = 0;
                gbc.anchor = GridBagConstraints.EAST;
                mainPanel.add(createFieldLabel("Intern Name:"), gbc);
                
                gbc.gridx = 1;
                gbc.anchor = GridBagConstraints.WEST;
                gbc.weightx = 1.0;
                mainPanel.add(createFieldValue(internName), gbc);
                
                gbc.gridx = 2;
                gbc.anchor = GridBagConstraints.EAST;
                gbc.weightx = 0;
                mainPanel.add(createFieldLabel("Biometrics ID:"), gbc);
                
                gbc.gridx = 3;
                gbc.anchor = GridBagConstraints.WEST;
                gbc.weightx = 1.0;
                mainPanel.add(createFieldValue(bioId), gbc);
                
                // Row 2
                gbc.gridx = 0;
                gbc.gridy = 1;
                gbc.anchor = GridBagConstraints.EAST;
                gbc.weightx = 0;
                mainPanel.add(createFieldLabel("Time In:"), gbc);
                
                gbc.gridx = 1;
                gbc.anchor = GridBagConstraints.WEST;
                gbc.weightx = 1.0;
                mainPanel.add(createFieldValue(timeIn), gbc);
                
                gbc.gridx = 2;
                gbc.anchor = GridBagConstraints.EAST;
                gbc.weightx = 0;
                mainPanel.add(createFieldLabel("Time Out:"), gbc);
                
                gbc.gridx = 3;
                gbc.anchor = GridBagConstraints.WEST;
                gbc.weightx = 1.0;
                mainPanel.add(createFieldValue(timeOut), gbc);
                
                // Row 3
                gbc.gridx = 0;
                gbc.gridy = 2;
                gbc.anchor = GridBagConstraints.EAST;
                gbc.weightx = 0;
                mainPanel.add(createFieldLabel("Work Hours:"), gbc);
                
                gbc.gridx = 1;
                gbc.anchor = GridBagConstraints.WEST;
                gbc.weightx = 1.0;
                mainPanel.add(createFieldValue(workHours), gbc);
                
                gbc.gridx = 2;
                gbc.anchor = GridBagConstraints.EAST;
                gbc.weightx = 0;
                mainPanel.add(createFieldLabel("Late Minutes:"), gbc);
                
                gbc.gridx = 3;
                gbc.anchor = GridBagConstraints.WEST;
                gbc.weightx = 1.0;
                mainPanel.add(createFieldValue(lateMins), gbc);
                
                // Row 4
                gbc.gridx = 0;
                gbc.gridy = 3;
                gbc.anchor = GridBagConstraints.EAST;
                gbc.weightx = 0;
                mainPanel.add(createFieldLabel("Undertime Minutes:"), gbc);
                
                gbc.gridx = 1;
                gbc.anchor = GridBagConstraints.WEST;
                gbc.weightx = 1.0;
                mainPanel.add(createFieldValue(undertimeMins), gbc);
                
                gbc.gridx = 2;
                gbc.anchor = GridBagConstraints.EAST;
                gbc.weightx = 0;
                mainPanel.add(createFieldLabel("Status:"), gbc);
                
                gbc.gridx = 3;
                gbc.anchor = GridBagConstraints.WEST;
                gbc.weightx = 1.0;
                mainPanel.add(createStatusBadge(status), gbc);
                
                // Reason field (full width)
                if (reason != null && !reason.trim().isEmpty() && !reason.equals("-")) {
                    gbc.gridx = 0;
                    gbc.gridy = 4;
                    gbc.gridwidth = 1;
                    gbc.anchor = GridBagConstraints.NORTHEAST;
                    gbc.insets = new Insets(10, 5, 4, 5);
                    mainPanel.add(createFieldLabel("Reason:"), gbc);
                    
                    gbc.gridx = 1;
                    gbc.gridwidth = 3;
                    gbc.anchor = GridBagConstraints.WEST;
                    gbc.fill = GridBagConstraints.BOTH;
                    JTextArea reasonArea = new JTextArea(reason, 2, 40);
                    reasonArea.setEditable(false);
                    reasonArea.setLineWrap(true);
                    reasonArea.setWrapStyleWord(true);
                    reasonArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    reasonArea.setBackground(new Color(248, 249, 250));
                    reasonArea.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(206, 212, 218), 1),
                        BorderFactory.createEmptyBorder(6, 8, 6, 8)
                    ));
                    mainPanel.add(reasonArea, gbc);
                }
                
                dialog.add(mainPanel, BorderLayout.CENTER);
                
                // Button Panel
                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                buttonPanel.setBackground(Color.WHITE);
                buttonPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(222, 226, 230)),
                    BorderFactory.createEmptyBorder(12, 20, 12, 20)
                ));
                
                JButton btnClose = new JButton("Close");
                btnClose.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                btnClose.setPreferredSize(new Dimension(80, 32));
                btnClose.setFocusPainted(false);
                btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btnClose.addActionListener(e -> dialog.dispose());
                
                buttonPanel.add(btnClose);
                dialog.add(buttonPanel, BorderLayout.SOUTH);
                
                dialog.pack();
                dialog.setMinimumSize(new Dimension(650, 300));
                dialog.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
                dialog.setVisible(true);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(new Color(108, 117, 125));
        return label;
    }
    
    private JLabel createFieldValue(String value) {
        JLabel label = new JLabel(value != null && !value.isEmpty() ? value : "-");
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(33, 37, 41));
        return label;
    }
    
    private JLabel createStatusBadge(String status) {
        JLabel lblStatus = new JLabel(" " + status + " ");
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblStatus.setOpaque(true);
        lblStatus.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        
        // Color code based on status
        if (status.equals("PRESENT")) {
            lblStatus.setBackground(new Color(212, 237, 218));
            lblStatus.setForeground(new Color(21, 87, 36));
        } else if (status.contains("LATE") || status.contains("UNDERTIME")) {
            lblStatus.setBackground(new Color(255, 243, 205));
            lblStatus.setForeground(new Color(133, 100, 4));
        } else if (status.contains("ABSENT") || status.contains("NO TIME")) {
            lblStatus.setBackground(new Color(248, 215, 218));
            lblStatus.setForeground(new Color(114, 28, 36));
        } else if (status.contains("HALF-DAY")) {
            lblStatus.setBackground(new Color(209, 236, 241));
            lblStatus.setForeground(new Color(12, 84, 96));
        } else {
            lblStatus.setBackground(new Color(233, 236, 239));
            lblStatus.setForeground(new Color(73, 80, 87));
        }
        
        return lblStatus;
    }
    
    private void addDetailRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridx = 0; gbc.gridy = row;
        gbc.weightx = 0;
        JLabel lblField = new JLabel(label);
        lblField.setFont(lblField.getFont().deriveFont(Font.BOLD));
        panel.add(lblField, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(new JLabel(value != null ? value : "-"), gbc);
    }
    
  private void editAttendanceRecord(int row) {
    try {
        // Get current values
        String internName = tableAttendance.getValueAt(row, 0).toString();
        String date = tableAttendance.getValueAt(row, 1).toString();
        String currentTimeIn = tableAttendance.getValueAt(row, 2).toString();
        String currentTimeOut = tableAttendance.getValueAt(row, 3).toString();

        // Get intern_id and current reason from database
        String getDataQuery = "SELECT ii.intern_id, ii.biometrics_id, ica.reason " +
                             "FROM intern_info ii " +
                             "JOIN intern_computed_attendance ica ON ii.intern_id = ica.intern_id " +
                             "WHERE CONCAT(ii.last_name, ', ', ii.first_name) = ? " +
                             "AND ica.attendance_date = ?";
        PreparedStatement ps = connection.prepareStatement(getDataQuery);
        ps.setString(1, internName);
        ps.setDate(2, java.sql.Date.valueOf(date));
        ResultSet rs = ps.executeQuery();

        if (!rs.next()) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Intern not found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int internId = rs.getInt("intern_id");
        String bioId = rs.getString("biometrics_id");
        String currentReason = rs.getString("reason");

        // Create dialog
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Attendance", true);
        dialog.setLayout(new BorderLayout(0, 0));
        dialog.getContentPane().setBackground(Color.WHITE);

        // Title Panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        JLabel titleLabel = new JLabel("Edit Attendance - " + internName);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(new Color(73, 80, 87));
        titlePanel.add(titleLabel, BorderLayout.WEST);

        JLabel dateLabel = new JLabel(date);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dateLabel.setForeground(new Color(108, 117, 125));
        titlePanel.add(dateLabel, BorderLayout.EAST);

        dialog.add(titlePanel, BorderLayout.NORTH);

        // Main Content Panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 5, 6, 5);

        // Row 1: Biometrics ID (read-only)
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(createFieldLabel("Biometrics ID:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        mainPanel.add(createFieldValue(bioId), gbc);

        // Row 2: Time In and Time Out — spinner pickers, no typing
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.weightx = 0;
        mainPanel.add(createFieldLabel("Time In:"), gbc);

        java.util.function.Function<String, java.util.Date> parseTimeIn = (timeStr) -> {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.set(java.util.Calendar.SECOND, 0);
        c.set(java.util.Calendar.MILLISECOND, 0);
        if (timeStr != null && !timeStr.equals("-") && !timeStr.isEmpty()) {
            try {
                String[] parts = timeStr.split(":");
                c.set(java.util.Calendar.HOUR_OF_DAY, Integer.parseInt(parts[0]));
                c.set(java.util.Calendar.MINUTE, Integer.parseInt(parts[1]));
            } catch (Exception ignored) {
                c.set(java.util.Calendar.HOUR_OF_DAY, 8);
                c.set(java.util.Calendar.MINUTE, 30);
            }
        } else {
            c.set(java.util.Calendar.HOUR_OF_DAY, 8);  // default 08:30
            c.set(java.util.Calendar.MINUTE, 30);
        }
        return c.getTime();
    };

    java.util.function.Function<String, java.util.Date> parseTimeOut = (timeStr) -> {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.set(java.util.Calendar.SECOND, 0);
        c.set(java.util.Calendar.MILLISECOND, 0);
        if (timeStr != null && !timeStr.equals("-") && !timeStr.isEmpty()) {
            try {
                String[] parts = timeStr.split(":");
                c.set(java.util.Calendar.HOUR_OF_DAY, Integer.parseInt(parts[0]));
                c.set(java.util.Calendar.MINUTE, Integer.parseInt(parts[1]));
            } catch (Exception ignored) {
                c.set(java.util.Calendar.HOUR_OF_DAY, 17);
                c.set(java.util.Calendar.MINUTE, 30);
            }
        } else {
            c.set(java.util.Calendar.HOUR_OF_DAY, 17); // default 17:30
            c.set(java.util.Calendar.MINUTE, 30);
        }
        return c.getTime();
    };

        // --- Time In spinner ---
        javax.swing.SpinnerDateModel modelTimeIn = new javax.swing.SpinnerDateModel(
        parseTimeIn.apply(currentTimeIn), null, null, java.util.Calendar.MINUTE);

        JSpinner spnTimeIn = new JSpinner(modelTimeIn);
        spnTimeIn.setEditor(new JSpinner.DateEditor(spnTimeIn, "HH:mm"));
        spnTimeIn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        spnTimeIn.setPreferredSize(new Dimension(90, 28));

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        mainPanel.add(spnTimeIn, gbc);

        gbc.gridx = 2;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.weightx = 0;
        mainPanel.add(createFieldLabel("Time Out:"), gbc);

        // --- Time Out spinner ---
        javax.swing.SpinnerDateModel modelTimeOut = new javax.swing.SpinnerDateModel(
        parseTimeOut.apply(currentTimeOut), null, null, java.util.Calendar.MINUTE);
        JSpinner spnTimeOut = new JSpinner(modelTimeOut);
        spnTimeOut.setEditor(new JSpinner.DateEditor(spnTimeOut, "HH:mm"));
        spnTimeOut.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        spnTimeOut.setPreferredSize(new Dimension(90, 28));

        gbc.gridx = 3;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        mainPanel.add(spnTimeOut, gbc);

        // Row 3: Hint label
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.WEST;
        JLabel hintLabel = new JLabel("Use the spinner arrows to set the time.");
        hintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hintLabel.setForeground(new Color(108, 117, 125));
        mainPanel.add(hintLabel, gbc);

        // Row 4: Reason label
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 4;
        gbc.insets = new Insets(12, 5, 6, 5);
        JLabel reasonLabel = new JLabel("Reason for Update:");
        reasonLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        reasonLabel.setForeground(new Color(73, 80, 87));
        mainPanel.add(reasonLabel, gbc);

        // Row 5: Reason dropdown
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 4;
        gbc.insets = new Insets(0, 5, 4, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0;

        String[] reasonOptions = {
            "Biometric device malfunction",
            "Manual biometric correction",
            "Forgot to time in",
            "Forgot to time out",
            "Official business / off-site",
            "Medical appointment",
            "Emergency leave",
            "Early dismissal (approved)",
            "Holiday makeup / schedule adjustment",
            "Others"
        };

        JComboBox<String> cmbReason = new JComboBox<>(reasonOptions);
        cmbReason.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbReason.setPreferredSize(new Dimension(500, 30));
        cmbReason.setSelectedIndex(0); // Default: "Biometric device malfunction"
        mainPanel.add(cmbReason, gbc);

        // Row 6: "Others" text area (hidden by default)
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 4;
        gbc.insets = new Insets(4, 5, 6, 5);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        JTextArea txtOtherReason = new JTextArea(3, 40);
        txtOtherReason.setLineWrap(true);
        txtOtherReason.setWrapStyleWord(true);
        txtOtherReason.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtOtherReason.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(206, 212, 218), 1),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));

        JScrollPane scrollOther = new JScrollPane(txtOtherReason);
        scrollOther.setBorder(BorderFactory.createLineBorder(new Color(206, 212, 218), 1));
        scrollOther.setPreferredSize(new Dimension(500, 70));
        scrollOther.setVisible(false); // Hidden initially
        mainPanel.add(scrollOther, gbc);

        // Pre-fill reason if existing record has one
        if (currentReason != null && !currentReason.trim().isEmpty() && !currentReason.equals("-")) {
            boolean matched = false;
            for (int i = 0; i < reasonOptions.length - 1; i++) {
                if (reasonOptions[i].equalsIgnoreCase(currentReason.trim())) {
                    cmbReason.setSelectedIndex(i);
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                cmbReason.setSelectedItem("Others");
                txtOtherReason.setText(currentReason);
                scrollOther.setVisible(true);
            }
        }

        // Show/hide "Others" text area based on dropdown selection
        cmbReason.addActionListener(e -> {
            boolean isOthers = "Others".equals(cmbReason.getSelectedItem());
            scrollOther.setVisible(isOthers);
            dialog.revalidate();
            dialog.pack();
        });

        dialog.add(mainPanel, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(222, 226, 230)),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        JButton btnCancel = new JButton("Cancel");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnCancel.setPreferredSize(new Dimension(80, 32));
        btnCancel.setFocusPainted(false);
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancel.addActionListener(e -> dialog.dispose());

        JButton btnSave = new JButton("Save");
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSave.setPreferredSize(new Dimension(80, 32));
        btnSave.setFocusPainted(false);
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnSave.addActionListener(e -> {
            // Read time values from spinners
            java.util.Date spinValIn = (java.util.Date) spnTimeIn.getValue();
            java.util.Calendar cIn = java.util.Calendar.getInstance();
            cIn.setTime(spinValIn);
            LocalTime timeIn = LocalTime.of(cIn.get(java.util.Calendar.HOUR_OF_DAY), cIn.get(java.util.Calendar.MINUTE));

            java.util.Date spinValOut = (java.util.Date) spnTimeOut.getValue();
            java.util.Calendar cOut = java.util.Calendar.getInstance();
            cOut.setTime(spinValOut);
            LocalTime timeOut = LocalTime.of(cOut.get(java.util.Calendar.HOUR_OF_DAY), cOut.get(java.util.Calendar.MINUTE));

            // Resolve reason value
            String selectedReason = (String) cmbReason.getSelectedItem();
            String reason;

            if (selectedReason == null) {
                JOptionPane.showMessageDialog(dialog,
                    "Please select a reason for the update.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
                return;
            } else if ("Others".equals(selectedReason)) {
                reason = txtOtherReason.getText().trim();
                if (reason.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog,
                        "Please describe the reason in the text box.",
                        "Validation",
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } else {
                reason = selectedReason;
            }

            // Update database
            if (updateAttendanceRecord(internId, date, timeIn, timeOut, reason)) {
                dialog.dispose();
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this),
                    "Attendance updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                computeAttendance();
            }
        });

        buttonPanel.add(btnCancel);
        buttonPanel.add(btnSave);

        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setMinimumSize(new Dimension(600, 300));
        dialog.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
        dialog.setVisible(true);

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
    private boolean updateAttendanceRecord(int internId, String date, LocalTime timeIn, LocalTime timeOut, String reason) {
    try {
        // Get biometrics_id for this intern
        String getBioIdQuery = "SELECT biometrics_id FROM intern_info WHERE intern_id = ?";
        PreparedStatement getBioIdPs = connection.prepareStatement(getBioIdQuery);
        getBioIdPs.setInt(1, internId);
        ResultSet bioIdRs = getBioIdPs.executeQuery();
        
        if (!bioIdRs.next()) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Intern not found!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        String biometricsId = bioIdRs.getString("biometrics_id");
        
        // First, delete existing attendance logs for this date
        String deleteQuery = "DELETE FROM intern_attendance WHERE intern_id = ? AND log_date = ?";
        PreparedStatement deletePs = connection.prepareStatement(deleteQuery);
        deletePs.setInt(1, internId);
        deletePs.setDate(2, java.sql.Date.valueOf(date));
        deletePs.executeUpdate();
        
        // Insert new time in log if provided
        if (timeIn != null) {
            String insertInQuery = "INSERT INTO intern_attendance (biometrics_id, intern_id, log_date, log_time, log_datetime, inout_mode) " +
                                  "VALUES (?, ?, ?, ?, ?, 0)";
            PreparedStatement psIn = connection.prepareStatement(insertInQuery);
            psIn.setString(1, biometricsId);
            psIn.setInt(2, internId);
            psIn.setDate(3, java.sql.Date.valueOf(date));
            psIn.setTime(4, java.sql.Time.valueOf(timeIn));
            java.time.LocalDateTime dateTimeIn = java.time.LocalDate.parse(date).atTime(timeIn);
            psIn.setTimestamp(5, Timestamp.valueOf(dateTimeIn));
            psIn.executeUpdate();
        }
        
        // Insert new time out log if provided
        // Insert new time out log if provided
if (timeOut != null) {
    String insertOutQuery = "INSERT INTO intern_attendance (biometrics_id, intern_id, log_date, log_time, log_datetime, inout_mode) " +
                           "VALUES (?, ?, ?, ?, ?, 1)";
    PreparedStatement psOut = connection.prepareStatement(insertOutQuery);
    psOut.setString(1, biometricsId);
    psOut.setInt(2, internId);
    psOut.setDate(3, java.sql.Date.valueOf(date));
    psOut.setTime(4, java.sql.Time.valueOf(timeOut));
    psOut.setTimestamp(5, Timestamp.valueOf(java.time.LocalDate.parse(date).atTime(timeOut)));  // FIXED
    psOut.executeUpdate();
}
        
        // Update the reason in computed attendance
        String updateReasonQuery = "UPDATE intern_computed_attendance SET reason = ?, " +
                                  "computed_at = CURRENT_TIMESTAMP, computed_by = ? " +
                                  "WHERE intern_id = ? AND attendance_date = ?";
        PreparedStatement updatePs = connection.prepareStatement(updateReasonQuery);
        updatePs.setString(1, reason);
        updatePs.setInt(2, SessionManager.getUserId());
        updatePs.setInt(3, internId);
        updatePs.setDate(4, java.sql.Date.valueOf(date));
        updatePs.executeUpdate();
        
        log("Updated attendance for intern " + internId + " on " + date);
        log("Reason: " + reason);
        
        return true;
        
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Error updating attendance: " + e.getMessage(), 
            "Error", JOptionPane.ERROR_MESSAGE);
        return false;
    }
}
    
    
    private void computeAttendance() {
        btnCompute.setEnabled(false);
        btnCompute.setText("Computing...");
        txtConsole.setText("");
        attendanceTableModel.setRowCount(0);
        
        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() throws Exception {
                processAttendanceComputation();
                return null;
            }
            
            @Override
            protected void process(java.util.List<String> chunks) {
                for (String message : chunks) {
                    log(message);
                }
            }
            
            @Override
            protected void done() {
                btnCompute.setEnabled(true);
                btnCompute.setText("Compute Attendance");
                log("");
                log("=== Computation Complete ===");
            }
        };
        
        worker.execute();
    }
    
    private void processAttendanceComputation() {
    try {
        java.util.Date fromDate = dateFrom.getSelectedDate();
        java.util.Date toDate = dateTo.getSelectedDate();
        
        if (fromDate == null || toDate == null) {
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                    "Please select date range", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
            });
            return;
        }
        
        InternItem selectedIntern = (InternItem) cmbIntern.getSelectedItem();
        String internIdFilter = selectedIntern != null ? selectedIntern.getId() : "";
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String startDate = sdf.format(fromDate);
        String endDate = sdf.format(toDate);
        
        // Get list of interns to process
        String internQuery = "SELECT intern_id, biometrics_id, last_name, first_name " +
                            "FROM intern_info WHERE status = 'Active'";
        
        if (!internIdFilter.isEmpty()) {
            internQuery += " AND intern_id = " + internIdFilter;
        }
        
        internQuery += " ORDER BY last_name, first_name";
        
        Statement internStmt = connection.createStatement();
        ResultSet internRs = internStmt.executeQuery(internQuery);
        
        int totalInternsProcessed = 0;
        int totalDaysProcessed = 0;
        
        // Track total hours
        double grandTotalWorkHours = 0.0;
        
        while (internRs.next()) {
            int internId = internRs.getInt("intern_id");
            String bioId = internRs.getString("biometrics_id");
            String lastName = internRs.getString("last_name");
            String firstName = internRs.getString("first_name");
            String internName = lastName + ", " + firstName;
            
            // Calculate days between dates
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            long daysBetween = ChronoUnit.DAYS.between(start, end);
            
            int internDaysProcessed = 0;
            
            // Process each day
            for (int day = 0; day <= daysBetween; day++) {
                LocalDate currentDate = start.plusDays(day);
                String dateStr = currentDate.toString();
                
                // Skip weekends (optional - comment out if interns work on weekends)
                java.time.DayOfWeek dayOfWeek = currentDate.getDayOfWeek();
                if (dayOfWeek == java.time.DayOfWeek.SATURDAY || dayOfWeek == java.time.DayOfWeek.SUNDAY) {
                    continue; // Skip weekends
                }
                
                // Get attendance logs for this date
                AttendanceRecord record = getAttendanceForDate(internId, bioId, internName, dateStr);
                
                // Only process if record exists (has attendance data)
                if (record != null) {
                    // Save to database
                    saveComputedAttendance(record);
                    
                    // Accumulate work hours
                    grandTotalWorkHours += record.workHours;
                    
                    // Add to table
                    final AttendanceRecord finalRecord = record;
                    SwingUtilities.invokeLater(() -> {
                        attendanceTableModel.addRow(new Object[]{
                            finalRecord.internName,
                            finalRecord.date,
                            finalRecord.timeIn != null ? finalRecord.timeIn.toString() : "-",
                            finalRecord.timeOut != null ? finalRecord.timeOut.toString() : "-",
                            formatWorkHours(finalRecord.workHours),
                            finalRecord.lateMinutes > 0 ? String.format("%.0f", finalRecord.lateMinutes) : "-",
                            finalRecord.undertimeMinutes > 0 ? String.format("%.0f", finalRecord.undertimeMinutes) : "-",
                            "View",
                            "Edit"
                        });
                    });
                    
                    internDaysProcessed++;
                    totalDaysProcessed++;
                }
            }
            
            totalInternsProcessed++;
        }
        
        // Add total row at the end
        final double finalTotalWork = grandTotalWorkHours;
        
        SwingUtilities.invokeLater(() -> {
            attendanceTableModel.addRow(new Object[]{
                "TOTAL",
                "",
                "",
                "",
                formatWorkHours(finalTotalWork),
                "",
                "",
                "",
                ""
            });
        });
        
        log("");
        log("=== Computation Summary ===");
        log("Interns Processed: " + totalInternsProcessed);
        log("Total Days Processed: " + totalDaysProcessed);
        log("Total Work Hours: " + formatWorkHours(finalTotalWork));
        
    } catch (Exception e) {
        e.printStackTrace();
        log("");
        log("✗ ERROR: " + e.getMessage());
    }
}
    
    private AttendanceRecord getAttendanceForDate(int internId, String bioId, String internName, String date) {
    try {
        // Get all logs for this date, ordered by time
        String query = "SELECT log_datetime, log_time, inout_mode " +
                      "FROM intern_attendance " +
                      "WHERE intern_id = ? AND log_date = ? " +
                      "ORDER BY log_datetime";
        
        PreparedStatement pst = connection.prepareStatement(query);
        pst.setInt(1, internId);
        pst.setDate(2, java.sql.Date.valueOf(date));
        
        ResultSet rs = pst.executeQuery();
        
        LocalTime firstIn = null;
        LocalTime lastOut = null;
        
        while (rs.next()) {
            Time logTime = rs.getTime("log_time");
            int inoutMode = rs.getInt("inout_mode");
            
            LocalTime time = logTime.toLocalTime();
            
            // inout_mode: 0 = Check In, 1 = Check Out
            if (inoutMode == 0) {  // Check In
                if (firstIn == null) {
                    firstIn = time;
                }
            } else if (inoutMode == 1) {  // Check Out
                lastOut = time;
            }
        }
        
        // Create record only if there's at least one log entry
        if (firstIn != null || lastOut != null) {
            AttendanceRecord record = new AttendanceRecord();
            record.internId = internId;
            record.biometricsId = bioId;
            record.internName = internName;
            record.date = date;
            record.timeIn = firstIn;
            record.timeOut = lastOut;
            
            // Check if this is a half-day
            boolean isHalfDay = isHalfDay(firstIn, lastOut);
            
            // Compute late minutes with grace period
            record.lateMinutes = computeLateMinutes(firstIn);
            
            // Compute undertime minutes (no undertime for half-day)
            record.undertimeMinutes = isHalfDay ? 0.0 : computeUndertimeMinutes(lastOut);
            
            // Compute actual work hours
            record.workHours = computeWorkHours(firstIn, lastOut, record.lateMinutes, record.undertimeMinutes, isHalfDay);
            
            // Determine status
            record.status = determineStatus(firstIn, lastOut, record.lateMinutes, record.undertimeMinutes, isHalfDay);
            
            // Get reason from computed attendance if exists
            String reasonQuery = "SELECT reason FROM intern_computed_attendance " +
                               "WHERE intern_id = ? AND attendance_date = ?";
            PreparedStatement reasonPs = connection.prepareStatement(reasonQuery);
            reasonPs.setInt(1, internId);
            reasonPs.setDate(2, java.sql.Date.valueOf(date));
            ResultSet reasonRs = reasonPs.executeQuery();
            
            if (reasonRs.next()) {
                record.reason = reasonRs.getString("reason");
            }
            
            return record;
        }
        
        // Return null if no attendance logs
        return null;
        
    } catch (Exception e) {
        e.printStackTrace();
    }
    
    return null;
}
    
    private boolean isHalfDay(LocalTime timeIn, LocalTime timeOut) {
        if (timeIn == null || timeOut == null) {
            return false;
        }
        
        // Half-day is if time in is around standard time (with grace period) 
        // and time out is around 12:00-12:30
        LocalTime timeInWithGrace = STANDARD_TIME_IN.plusMinutes(GRACE_PERIOD_MINUTES);
        
        // Check if timeout is between 11:30 and 13:00 (reasonable half-day range)
        return timeOut.isAfter(LocalTime.of(11, 30)) && 
               timeOut.isBefore(LocalTime.of(13, 0));
    }
    
    private double computeLateMinutes(LocalTime actualTimeIn) {
        if (actualTimeIn == null) {
            return 0.0;
        }
        
        // Apply grace period: 8:30 AM + 15 minutes = 8:45 AM
        LocalTime timeInWithGrace = STANDARD_TIME_IN.plusMinutes(GRACE_PERIOD_MINUTES);
        
        // Only count as late if after grace period
        if (actualTimeIn.isAfter(timeInWithGrace)) {
            // Calculate minutes late FROM STANDARD TIME IN (8:30), not from grace period end
            long minutesLate = ChronoUnit.MINUTES.between(STANDARD_TIME_IN, actualTimeIn);
            return minutesLate > 0 ? minutesLate : 0.0;
        }
        
        return 0.0;
    }

    private double computeUndertimeMinutes(LocalTime actualTimeOut) {
        if (actualTimeOut == null) {
            return 0.0;
        }
        
        if (actualTimeOut.isBefore(STANDARD_TIME_OUT)) {
            // Calculate minutes of undertime
            long minutesUndertime = ChronoUnit.MINUTES.between(actualTimeOut, STANDARD_TIME_OUT);
            
            if (minutesUndertime > 0) {
                return minutesUndertime;
            }
        }
        
        return 0.0;
    }
    
    private double computeWorkHours(LocalTime timeIn, LocalTime timeOut, double lateMinutes, double undertimeMinutes, boolean isHalfDay) {
        if (timeIn == null && timeOut == null) {
            return 0.0; // Absent
        }
        
        if (isHalfDay) {
            // Half-day: 4 hours minus late time (in hours)
            double workHours = HALFDAY_WORK_HOURS - (lateMinutes / 60.0);
            return Math.max(0, workHours);
        }
        
        // Full day: Start with standard hours
        double workHours = STANDARD_WORK_HOURS;
        
        // Deduct late and undertime (convert minutes to hours)
        workHours = workHours - (lateMinutes / 60.0) - (undertimeMinutes / 60.0);
        
        // Make sure it doesn't go negative
        if (workHours < 0) {
            workHours = 0;
        }
        
        return workHours;
    }
    
    private String determineStatus(LocalTime timeIn, LocalTime timeOut, double lateMinutes, double undertimeMinutes, boolean isHalfDay) {
        if (timeIn == null && timeOut == null) {
            return "ABSENT";
        }
        
        if (timeIn == null) {
            return "NO TIME IN";
        }
        
        if (timeOut == null) {
            return "NO TIME OUT";
        }
        
        if (isHalfDay) {
            return lateMinutes > 0 ? "HALF-DAY (LATE)" : "HALF-DAY";
        }
        
        if (lateMinutes > 0 && undertimeMinutes > 0) {
            return "LATE & UNDERTIME";
        }
        
        if (lateMinutes > 0) {
            return "LATE";
        }
        
        if (undertimeMinutes > 0) {
            return "UNDERTIME";
        }
        
        return "PRESENT";
    }
    
    private void saveComputedAttendance(AttendanceRecord record) {
        try {
            // Check if record already exists
            String checkQuery = "SELECT COUNT(*) FROM intern_computed_attendance " +
                               "WHERE intern_id = ? AND attendance_date = ?";
            
            PreparedStatement checkPs = connection.prepareStatement(checkQuery);
            checkPs.setInt(1, record.internId);
            checkPs.setDate(2, java.sql.Date.valueOf(record.date));
            
            ResultSet checkRs = checkPs.executeQuery();
            checkRs.next();
            
            PreparedStatement pst;
            
            if (checkRs.getInt(1) > 0) {
                // Update existing record - preserve reason if not provided
                String updateQuery = "UPDATE intern_computed_attendance SET " +
                       "time_in = ?, time_out = ?, late_minutes = ?, undertime_minutes = ?, " +
                       "work_hours = ?, status = ?, computed_at = CURRENT_TIMESTAMP, " +
                       "computed_by = ? " +
                       (record.reason != null ? ", reason = ? " : "") +
                       "WHERE intern_id = ? AND attendance_date = ?";
                
                pst = connection.prepareStatement(updateQuery);
                int paramIndex = 1;
                pst.setTime(paramIndex++, record.timeIn != null ? java.sql.Time.valueOf(record.timeIn) : null);
                pst.setTime(paramIndex++, record.timeOut != null ? java.sql.Time.valueOf(record.timeOut) : null);
                pst.setDouble(paramIndex++, record.lateMinutes);
                pst.setDouble(paramIndex++, record.undertimeMinutes);
                pst.setDouble(paramIndex++, record.workHours);
                pst.setString(paramIndex++, record.status);
                pst.setInt(paramIndex++, SessionManager.getUserId());
                if (record.reason != null) {
                    pst.setString(paramIndex++, record.reason);
                }
                pst.setInt(paramIndex++, record.internId);
                pst.setDate(paramIndex++, java.sql.Date.valueOf(record.date));
            } else {
                // Insert new record
                String insertQuery = "INSERT INTO intern_computed_attendance " +
                       "(intern_id, attendance_date, time_in, time_out, late_minutes, " +
                       "undertime_minutes, work_hours, status, computed_by" +
                       (record.reason != null ? ", reason" : "") + ") " +
                       "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?" +
                       (record.reason != null ? ", ?" : "") + ")";
                
                pst = connection.prepareStatement(insertQuery);
                int paramIndex = 1;
                pst.setInt(paramIndex++, record.internId);
                pst.setDate(paramIndex++, java.sql.Date.valueOf(record.date));
                pst.setTime(paramIndex++, record.timeIn != null ? java.sql.Time.valueOf(record.timeIn) : null);
                pst.setTime(paramIndex++, record.timeOut != null ? java.sql.Time.valueOf(record.timeOut) : null);
                pst.setDouble(paramIndex++, record.lateMinutes);
                pst.setDouble(paramIndex++, record.undertimeMinutes);
                pst.setDouble(paramIndex++, record.workHours);
                pst.setString(paramIndex++, record.status);
                pst.setInt(paramIndex++, SessionManager.getUserId());
                if (record.reason != null) {
                    pst.setString(paramIndex++, record.reason);
                }
            }
            
            pst.executeUpdate();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void log(String message) {
        txtConsole.append(message + "\n");
        txtConsole.setCaretPosition(txtConsole.getDocument().getLength());
    }
    
    // Inner classes
    private class InternItem {
        private String id;
        private String displayName;
        
        public InternItem(String id, String displayName) {
            this.id = id;
            this.displayName = displayName;
        }
        
        public String getId() {
            return id;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    private class AttendanceRecord {
        int internId;
        String biometricsId;
        String internName;
        String date;
        LocalTime timeIn;
        LocalTime timeOut;
        double lateMinutes;
        double undertimeMinutes;
        double workHours;
        String status;
        String reason;
    }
 
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        customPanel3 = new swing.jay.CustomPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tableAttendance = new swing.jay.CustomTable();
        customPanel4 = new swing.jay.CustomPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtConsole = new swing.jay.ModernTextArea();
        btnExportPdf = new swing.jay.ModernButton();
        btnExportCsv = new swing.jay.ModernButton();
        btnExportDtr = new swing.jay.ModernButton();
        customPanel5 = new swing.jay.CustomPanel();
        dateTo = new swing.jay.ModernDateChooser();
        dateFrom = new swing.jay.ModernDateChooser();
        modernLabel1 = new swing.jay.ModernLabel();
        modernLabel2 = new swing.jay.ModernLabel();
        modernLabel3 = new swing.jay.ModernLabel();
        cmbIntern = new swing.jay.ModernComboBox();
        btnCompute = new swing.jay.ModernButton();

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(52, 104, 116));
        jLabel1.setText("Compute Attendance");

        tableAttendance.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(tableAttendance);

        javax.swing.GroupLayout customPanel3Layout = new javax.swing.GroupLayout(customPanel3);
        customPanel3.setLayout(customPanel3Layout);
        customPanel3Layout.setHorizontalGroup(
            customPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2)
                .addContainerGap())
        );
        customPanel3Layout.setVerticalGroup(
            customPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 310, Short.MAX_VALUE)
                .addContainerGap())
        );

        txtConsole.setColumns(20);
        txtConsole.setRows(3);
        jScrollPane1.setViewportView(txtConsole);

        btnExportPdf.setBackground(new java.awt.Color(52, 104, 116));
        btnExportPdf.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/download (1).png"))); // NOI18N
        btnExportPdf.setText("Pdf");
        btnExportPdf.setBackgroundColor(new java.awt.Color(52, 104, 116));
        btnExportPdf.setHoverBackgroundColor(new java.awt.Color(72, 134, 148));
        btnExportPdf.setPressedBackgroundColor(new java.awt.Color(32, 58, 67));
        btnExportPdf.addActionListener(this::btnExportPdfActionPerformed);

        btnExportCsv.setBackground(new java.awt.Color(52, 104, 116));
        btnExportCsv.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/download (1).png"))); // NOI18N
        btnExportCsv.setText("Excel");
        btnExportCsv.setBackgroundColor(new java.awt.Color(52, 104, 116));
        btnExportCsv.setHoverBackgroundColor(new java.awt.Color(72, 134, 148));
        btnExportCsv.setPressedBackgroundColor(new java.awt.Color(32, 58, 67));
        btnExportCsv.addActionListener(this::btnExportCsvActionPerformed);

        btnExportDtr.setBackground(new java.awt.Color(52, 104, 116));
        btnExportDtr.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/download (1).png"))); // NOI18N
        btnExportDtr.setText("Dtr");
        btnExportDtr.setBackgroundColor(new java.awt.Color(52, 104, 116));
        btnExportDtr.setHoverBackgroundColor(new java.awt.Color(72, 134, 148));
        btnExportDtr.setPressedBackgroundColor(new java.awt.Color(32, 58, 67));
        btnExportDtr.addActionListener(this::btnExportDtrActionPerformed);

        javax.swing.GroupLayout customPanel4Layout = new javax.swing.GroupLayout(customPanel4);
        customPanel4.setLayout(customPanel4Layout);
        customPanel4Layout.setHorizontalGroup(
            customPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 675, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 47, Short.MAX_VALUE)
                .addComponent(btnExportDtr, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnExportCsv, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnExportPdf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        customPanel4Layout.setVerticalGroup(
            customPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, customPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(customPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(customPanel4Layout.createSequentialGroup()
                        .addGroup(customPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnExportPdf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnExportCsv, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnExportDtr, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(56, 56, 56))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(28, 28, 28))
        );

        modernLabel1.setText("Date From");

        modernLabel2.setText("Date To");

        modernLabel3.setText("Select Intern");

        btnCompute.setBackground(new java.awt.Color(52, 104, 116));
        btnCompute.setText("Compute");
        btnCompute.setBackgroundColor(new java.awt.Color(52, 104, 116));
        btnCompute.setHoverBackgroundColor(new java.awt.Color(72, 134, 148));
        btnCompute.setPressedBackgroundColor(new java.awt.Color(32, 58, 67));
        btnCompute.addActionListener(this::btnComputeActionPerformed);

        javax.swing.GroupLayout customPanel5Layout = new javax.swing.GroupLayout(customPanel5);
        customPanel5.setLayout(customPanel5Layout);
        customPanel5Layout.setHorizontalGroup(
            customPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel5Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(customPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(dateFrom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(modernLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(customPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(dateTo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(modernLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(customPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(customPanel5Layout.createSequentialGroup()
                        .addComponent(modernLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(customPanel5Layout.createSequentialGroup()
                        .addComponent(cmbIntern, javax.swing.GroupLayout.PREFERRED_SIZE, 222, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnCompute, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        customPanel5Layout.setVerticalGroup(
            customPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel5Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(customPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(modernLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(modernLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(modernLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, 0)
                .addGroup(customPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(dateFrom, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(dateTo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnCompute, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbIntern, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(customPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jLabel1)
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(customPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(customPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(customPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(customPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(customPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnComputeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnComputeActionPerformed
        // TODO add your handling code here:
        computeAttendance();
    }//GEN-LAST:event_btnComputeActionPerformed

    private void btnExportCsvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportCsvActionPerformed
        exportToCSV();
    }//GEN-LAST:event_btnExportCsvActionPerformed

    private void btnExportPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportPdfActionPerformed
        exportToPDF();
    }//GEN-LAST:event_btnExportPdfActionPerformed

    private void btnExportDtrActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportDtrActionPerformed
        // TODO add your handling code here:
        exportToDTR();
    }//GEN-LAST:event_btnExportDtrActionPerformed

   // ============================================================
// REPLACE ALL previous DTR methods with these below.
// Button handler stays:
//
//   private void btnExportDtrActionPerformed(java.awt.event.ActionEvent evt) {
//       exportToDTR();
//   }
// ============================================================

// ─── 1. Main export ──────────────────────────────────────────────────────────
private void exportToDTR() {
    InternItem selectedIntern = (InternItem) cmbIntern.getSelectedItem();
    if (selectedIntern == null || selectedIntern.getId().isEmpty()) {
        JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this),
            "Please select a specific intern to generate DTR.\n" +
            "(\"All Interns\" is not supported for DTR export.)",
            "Selection Required", JOptionPane.WARNING_MESSAGE);
        return;
    }

    try {
        java.util.Date fromDate = dateFrom.getSelectedDate();
        java.util.Date toDate   = dateTo.getSelectedDate();
        if (fromDate == null || toDate == null) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this),
                "Please select a date range first.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int    internId   = Integer.parseInt(selectedIntern.getId());
        String internName = selectedIntern.getDisplayName().split("\\(")[0].trim();

        // ── Collect all year-month combos in range ───────────────────────────
        Calendar calFrom = Calendar.getInstance();
        calFrom.setTime(fromDate);
        calFrom.set(Calendar.DAY_OF_MONTH, 1);

        Calendar calTo = Calendar.getInstance();
        calTo.setTime(toDate);
        calTo.set(Calendar.DAY_OF_MONTH, 1);

        java.util.List<int[]> months = new java.util.ArrayList<>();
        Calendar cur = (Calendar) calFrom.clone();
        while (!cur.after(calTo)) {
            months.add(new int[]{ cur.get(Calendar.YEAR), cur.get(Calendar.MONTH) });
            cur.add(Calendar.MONTH, 1);
        }

        if (months.isEmpty()) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this),
                "No months in selected range.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // ── Load all attendance in one query ─────────────────────────────────
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        Calendar calRangeStart = (Calendar) calFrom.clone();
        Calendar calRangeEnd   = (Calendar) calTo.clone();
        calRangeEnd.set(Calendar.DAY_OF_MONTH, calRangeEnd.getActualMaximum(Calendar.DAY_OF_MONTH));

        String startDate = sdf.format(calRangeStart.getTime());
        String endDate   = sdf.format(calRangeEnd.getTime());

        // Map: "yyyy-MM" → Map<day, Object[]{time_in, time_out, undertime_min, work_hours}>
        Map<String, Map<Integer, Object[]>> allData = new LinkedHashMap<>();

        String query =
            "SELECT to_char(attendance_date,'YYYY-MM') AS ym, " +
            "       EXTRACT(DAY FROM attendance_date)::int AS day, " +
            "       time_in, time_out, undertime_minutes, work_hours " +
            "FROM   intern_computed_attendance " +
            "WHERE  intern_id = ? " +
            "AND    attendance_date BETWEEN ? AND ? " +
            "ORDER  BY attendance_date";

        PreparedStatement ps = connection.prepareStatement(query);
        ps.setInt(1, internId);
        ps.setDate(2, java.sql.Date.valueOf(startDate));
        ps.setDate(3, java.sql.Date.valueOf(endDate));
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            String        ym    = rs.getString("ym");
            int           day   = rs.getInt("day");
            java.sql.Time tIn   = rs.getTime("time_in");
            java.sql.Time tOut  = rs.getTime("time_out");
            double        utMin = rs.getDouble("undertime_minutes");
            double        wrkHr = rs.getDouble("work_hours");
            allData.computeIfAbsent(ym, k -> new LinkedHashMap<>())
                   .put(day, new Object[]{ tIn, tOut, utMin, wrkHr });
        }

        // ── Prepare export directory & filename ──────────────────────────────
        String       projectRoot = System.getProperty("user.dir");
        java.io.File exportDir   = new java.io.File(projectRoot, "dtrexport");
        if (!exportDir.exists()) exportDir.mkdirs();

        String lastName = internName.split(",")[0].trim()
                                    .toUpperCase()
                                    .replaceAll("[^A-Z]", "");

        String rangeTag = new SimpleDateFormat("MMMyyyy").format(fromDate).toUpperCase()
                        + "-"
                        + new SimpleDateFormat("MMMyyyy").format(toDate).toUpperCase();
        String       fileName   = rangeTag + "_" + lastName + "_DTR.pdf";
        java.io.File fileToSave = new java.io.File(exportDir, fileName);

        String[] monthNames = {
            "January","February","March","April","May","June",
            "July","August","September","October","November","December"
        };

        // ── Build PDF ────────────────────────────────────────────────────────
        // Layout: TWO DIFFERENT months side by side per page.
        //   months = [Dec, Jan, Feb]
        //   Page 1 → left: Dec   | right: Jan
        //   Page 2 → left: Feb   | right: (blank / empty)
        com.itextpdf.text.Document document =
            new com.itextpdf.text.Document(com.itextpdf.text.PageSize.A4);
        document.setMargins(14, 14, 12, 12);
        com.itextpdf.text.pdf.PdfWriter.getInstance(
            document, new java.io.FileOutputStream(fileToSave));
        document.open();

        // Process months in pairs
        for (int i = 0; i < months.size(); i += 2) {
            if (i > 0) document.newPage();

            com.itextpdf.text.pdf.PdfPTable outer =
                new com.itextpdf.text.pdf.PdfPTable(2);
            outer.setWidthPercentage(100);
            outer.setWidths(new float[]{ 1f, 1f });
            outer.setSpacingBefore(0);
            outer.setSpacingAfter(0);

            // Left column — month i
            int[] ymLeft    = months.get(i);
            String ymKeyL   = String.format("%d-%02d", ymLeft[0], ymLeft[1] + 1);
            Map<Integer, Object[]> dataLeft =
                allData.getOrDefault(ymKeyL, new LinkedHashMap<>());

            com.itextpdf.text.pdf.PdfPTable dtrLeft =
                buildDTRTable(internName, monthNames[ymLeft[1]], ymLeft[0], ymLeft[1],
                              getDaysInMonth(ymLeft[0], ymLeft[1]), dataLeft);

            com.itextpdf.text.pdf.PdfPCell wLeft = new com.itextpdf.text.pdf.PdfPCell();
            wLeft.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
            wLeft.setPadding(0);
            wLeft.setPaddingRight(5);
            wLeft.addElement(dtrLeft);
            outer.addCell(wLeft);

            // Right column — month i+1 (or empty if no more months)
            if (i + 1 < months.size()) {
                int[] ymRight   = months.get(i + 1);
                String ymKeyR   = String.format("%d-%02d", ymRight[0], ymRight[1] + 1);
                Map<Integer, Object[]> dataRight =
                    allData.getOrDefault(ymKeyR, new LinkedHashMap<>());

                com.itextpdf.text.pdf.PdfPTable dtrRight =
                    buildDTRTable(internName, monthNames[ymRight[1]], ymRight[0], ymRight[1],
                                  getDaysInMonth(ymRight[0], ymRight[1]), dataRight);

                com.itextpdf.text.pdf.PdfPCell wRight = new com.itextpdf.text.pdf.PdfPCell();
                wRight.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
                wRight.setPadding(0);
                wRight.setPaddingLeft(5);
                wRight.addElement(dtrRight);
                outer.addCell(wRight);
            } else {
                // Odd number of months — right side is blank
                com.itextpdf.text.pdf.PdfPCell blank = new com.itextpdf.text.pdf.PdfPCell();
                blank.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
                outer.addCell(blank);
            }

            document.add(outer);
        }

        document.close();

        int pages = (int) Math.ceil(months.size() / 2.0);
        log("DTR exported (" + months.size() + " month(s), " + pages + " page(s)): "
            + fileToSave.getAbsolutePath());
        JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this),
            "DTR exported successfully!\n" +
            months.size() + " month(s), " + pages + " page(s)\n" +
            "Location: " + fileToSave.getAbsolutePath(),
            "Export Complete", JOptionPane.INFORMATION_MESSAGE);

    } catch (Exception e) {
        e.printStackTrace();
        log("Error exporting DTR: " + e.getMessage());
        JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this),
            "Error exporting DTR: " + e.getMessage(),
            "Export Error", JOptionPane.ERROR_MESSAGE);
    }
}


// ─── 2. Build one DTR form ───────────────────────────────────────────────────
private com.itextpdf.text.pdf.PdfPTable buildDTRTable(
        String internName, String monthName, int year, int month,
        int daysInMonth, Map<Integer, Object[]> data) throws Exception {

    com.itextpdf.text.Font fFormNo  = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 5.5f);
    com.itextpdf.text.Font fTitle   = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 9f,   com.itextpdf.text.Font.BOLD);
    com.itextpdf.text.Font fNameVal = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 7.5f, com.itextpdf.text.Font.BOLD | com.itextpdf.text.Font.UNDERLINE);
    com.itextpdf.text.Font fNameLbl = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 6.5f, com.itextpdf.text.Font.ITALIC);
    com.itextpdf.text.Font fSmall   = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 6f);
    com.itextpdf.text.Font fHeader  = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 4f,   com.itextpdf.text.Font.BOLD);
    com.itextpdf.text.Font fData    = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 6f);
    com.itextpdf.text.Font fTotal   = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 6f,   com.itextpdf.text.Font.BOLD);
    com.itextpdf.text.Font fCert    = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 5.5f, com.itextpdf.text.Font.ITALIC);
    com.itextpdf.text.Font fSig     = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 7f,   com.itextpdf.text.Font.BOLD);

    // 7 cols: Day | AM-Arr | AM-Dep | PM-Arr | PM-Dep | UT-Hrs | UT-Min
    com.itextpdf.text.pdf.PdfPTable t = new com.itextpdf.text.pdf.PdfPTable(7);
    t.setWidthPercentage(60);
    t.setWidths(new float[]{ 1.5f, 2.5f, 2.5f, 2.5f, 2.5f, 1.5f, 1.5f });
    t.setSpacingBefore(0);
    t.setSpacingAfter(0);

    // Form number
    com.itextpdf.text.pdf.PdfPCell cFormNo = spanCell("Civil Service Form No. 48", fFormNo, 7);
    cFormNo.setPadding(1);
    t.addCell(cFormNo);

    // Title
    com.itextpdf.text.pdf.PdfPCell cTitle = spanCell("DAILY TIME RECORD", fTitle, 7);
    cTitle.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
    cTitle.setPaddingTop(1); cTitle.setPaddingBottom(1);
    t.addCell(cTitle);

    // Underline
    com.itextpdf.text.pdf.PdfPCell cLine = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(""));
    cLine.setColspan(7); cLine.setBorder(com.itextpdf.text.Rectangle.BOTTOM); cLine.setFixedHeight(2f);
    t.addCell(cLine);

    // Name
    com.itextpdf.text.pdf.PdfPCell cName = new com.itextpdf.text.pdf.PdfPCell();
    cName.setColspan(7); cName.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
    cName.setPaddingTop(3); cName.setPaddingBottom(2);
    com.itextpdf.text.Paragraph pName = new com.itextpdf.text.Paragraph();
    pName.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
    pName.add(new com.itextpdf.text.Chunk(internName, fNameVal));
    pName.add(com.itextpdf.text.Chunk.NEWLINE);
    pName.add(new com.itextpdf.text.Chunk("(Name)", fNameLbl));
    cName.addElement(pName);
    t.addCell(cName);

    // Month + schedule
    String schedIn  = STANDARD_TIME_IN  != null ? STANDARD_TIME_IN.toString()  : "8:30";
    String schedOut = STANDARD_TIME_OUT != null ? STANDARD_TIME_OUT.toString() : "17:30";

    com.itextpdf.text.pdf.PdfPCell cMonth = new com.itextpdf.text.pdf.PdfPCell();
    cMonth.setColspan(4); cMonth.setBorder(com.itextpdf.text.Rectangle.NO_BORDER); cMonth.setPaddingBottom(1);
    cMonth.addElement(new com.itextpdf.text.Paragraph("For the month of " + monthName + ", " + year, fSmall));
    t.addCell(cMonth);

    com.itextpdf.text.pdf.PdfPCell cSched = new com.itextpdf.text.pdf.PdfPCell();
    cSched.setColspan(3); cSched.setBorder(com.itextpdf.text.Rectangle.NO_BORDER); cSched.setPaddingBottom(1);
    cSched.addElement(new com.itextpdf.text.Paragraph(
        "Regular Days " + schedIn + " - " + schedOut + "\nSaturdays ______", fSmall));
    t.addCell(cSched);

    // Official hours label
    com.itextpdf.text.pdf.PdfPCell cOffHrs = spanCell("Official hours of arrival and departure", fSmall, 7);
    cOffHrs.setPaddingBottom(3);
    t.addCell(cOffHrs);

    // Column headers — row 1
    t.addCell(makeDTRHCell("Days",         fHeader, 1, 2));
    t.addCell(makeDTRHCell("A. M.",        fHeader, 2, 1));
    t.addCell(makeDTRHCell("P. M.",        fHeader, 2, 1));
    t.addCell(makeDTRHCell("UNDER\nTIME",  fHeader, 2, 1));
    // Row 2
    t.addCell(makeDTRHCell("ARRIVAL",      fHeader, 1, 1));
    t.addCell(makeDTRHCell("DEPAR-\nTURE", fHeader, 1, 1));
    t.addCell(makeDTRHCell("ARRIVAL",      fHeader, 1, 1));
    t.addCell(makeDTRHCell("DEPAR-\nTURE", fHeader, 1, 1));
    t.addCell(makeDTRHCell("Hours",        fHeader, 1, 1));
    t.addCell(makeDTRHCell("Minutes",      fHeader, 1, 1));

    // Day rows
    SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm");
    Calendar dayCal = Calendar.getInstance();
    com.itextpdf.text.BaseColor shadeColor = new com.itextpdf.text.BaseColor(210, 210, 210);

    double totalUndertimeMin = 0.0;
    double totalWorkHours    = 0.0;

    for (int day = 1; day <= 31; day++) {
        boolean validDay  = (day <= daysInMonth);
        boolean isWeekend = false;
        if (validDay) {
            dayCal.set(year, month, day);
            int dow = dayCal.get(Calendar.DAY_OF_WEEK);
            isWeekend = (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY);
        }

        com.itextpdf.text.pdf.PdfPCell cDay = new com.itextpdf.text.pdf.PdfPCell(
            new com.itextpdf.text.Phrase(validDay ? String.valueOf(day) : "", fData));
        cDay.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
        cDay.setVerticalAlignment(com.itextpdf.text.Element.ALIGN_MIDDLE);
        cDay.setPadding(1.5f); cDay.setBorderWidth(0.5f);
        if (!validDay || isWeekend) cDay.setBackgroundColor(shadeColor);
        t.addCell(cDay);

        String amArr = "", amDep = "", pmArr = "", pmDep = "", utH = "", utM = "";

        if (validDay && !isWeekend) {
            Object[] rec = data.get(day);
            if (rec != null) {
                java.sql.Time tIn  = (java.sql.Time) rec[0];
                java.sql.Time tOut = (java.sql.Time) rec[1];
                double utMin       = (Double)         rec[2];
                double wrkHr       = (Double)         rec[3];

                if (tIn  != null) amArr = timeFmt.format(tIn);
                if (tOut != null) pmDep = timeFmt.format(tOut);

                if (utMin > 0) {
                    totalUndertimeMin += utMin;
                    utH = String.valueOf((int)(utMin / 60));
                    utM = String.format("%02d", (int)(utMin % 60));
                }
                totalWorkHours += wrkHr;
            }
        }

        boolean bg = (!validDay || isWeekend);
        t.addCell(makeDTRDCell(amArr, fData, bg));
        t.addCell(makeDTRDCell(amDep, fData, bg));
        t.addCell(makeDTRDCell(pmArr, fData, bg));
        t.addCell(makeDTRDCell(pmDep, fData, bg));
        t.addCell(makeDTRDCell(utH,   fData, false));
        t.addCell(makeDTRDCell(utM,   fData, false));
    }

    // TOTAL row
    int wrkH = (int) totalWorkHours;
    int wrkM = (int) Math.round((totalWorkHours - wrkH) * 60);
    String totalWorkStr = wrkH + ":" + String.format("%02d", wrkM) + " hrs";
    int utTH = (int)(totalUndertimeMin / 60);
    int utTM = (int)(totalUndertimeMin % 60);

    com.itextpdf.text.pdf.PdfPCell cTotalLbl = new com.itextpdf.text.pdf.PdfPCell(
        new com.itextpdf.text.Phrase("TOTAL:  " + totalWorkStr, fTotal));
    cTotalLbl.setColspan(5);
    cTotalLbl.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
    cTotalLbl.setVerticalAlignment(com.itextpdf.text.Element.ALIGN_MIDDLE);
    cTotalLbl.setPadding(2.5f); cTotalLbl.setBorderWidth(1f);
    t.addCell(cTotalLbl);
    t.addCell(makeDTRDCell(String.valueOf(utTH), fTotal, false));
    t.addCell(makeDTRDCell(String.format("%02d", utTM), fTotal, false));

    // Certification
    com.itextpdf.text.pdf.PdfPCell cCert = new com.itextpdf.text.pdf.PdfPCell();
    cCert.setColspan(7); cCert.setBorder(com.itextpdf.text.Rectangle.NO_BORDER); cCert.setPaddingTop(5);
    cCert.addElement(new com.itextpdf.text.Paragraph(
        "I CERTIFY on my honor that the above is a true and correct\n" +
        "report of the hours of work performed, record of which was made\n" +
        "daily at the time of arrival and departure from office.", fCert));
    t.addCell(cCert);

    // Intern signature
    com.itextpdf.text.pdf.PdfPCell cSigI = new com.itextpdf.text.pdf.PdfPCell();
    cSigI.setColspan(7); cSigI.setBorder(com.itextpdf.text.Rectangle.NO_BORDER); cSigI.setPaddingTop(12);
    cSigI.addElement(new com.itextpdf.text.Paragraph("________________________________________________", fSmall));
    t.addCell(cSigI);

    // In-Charge
    com.itextpdf.text.pdf.PdfPCell cIC = new com.itextpdf.text.pdf.PdfPCell();
    cIC.setColspan(7); cIC.setBorder(com.itextpdf.text.Rectangle.NO_BORDER); cIC.setPaddingTop(10);
    com.itextpdf.text.Paragraph pIC = new com.itextpdf.text.Paragraph();
    pIC.setAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
    pIC.add(new com.itextpdf.text.Chunk("__________________________", fSmall));
    pIC.add(com.itextpdf.text.Chunk.NEWLINE);
    pIC.add(new com.itextpdf.text.Chunk("In-Charge", fSig));
    pIC.add(com.itextpdf.text.Chunk.NEWLINE);
//    pIC.add(new com.itextpdf.text.Chunk("(See Instructions on back)", fSmall));
    cIC.addElement(pIC);
    t.addCell(cIC);

    return t;
}


// ─── 3. Helper: days in month (month 0-based) ────────────────────────────────
private int getDaysInMonth(int year, int month) {
    Calendar c = Calendar.getInstance();
    c.set(year, month, 1);
    return c.getActualMaximum(Calendar.DAY_OF_MONTH);
}


// ─── 4. Helper: full-width borderless cell ───────────────────────────────────
private com.itextpdf.text.pdf.PdfPCell spanCell(
        String text, com.itextpdf.text.Font font, int colspan) {
    com.itextpdf.text.pdf.PdfPCell cell =
        new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(text, font));
    cell.setColspan(colspan);
    cell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
    return cell;
}


// ─── 5. Helper: header cell (colspan + rowspan) ──────────────────────────────
private com.itextpdf.text.pdf.PdfPCell makeDTRHCell(
        String text, com.itextpdf.text.Font font, int colspan, int rowspan) {
    com.itextpdf.text.pdf.PdfPCell cell =
        new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(text, font));
    if (colspan > 1) cell.setColspan(colspan);
    if (rowspan > 1) cell.setRowspan(rowspan);
    cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
    cell.setVerticalAlignment(com.itextpdf.text.Element.ALIGN_MIDDLE);
    cell.setPadding(0.8f);
    cell.setBorderWidth(1f);
    return cell;
}


// ─── 6. Helper: data cell ────────────────────────────────────────────────────
private com.itextpdf.text.pdf.PdfPCell makeDTRDCell(
        String text, com.itextpdf.text.Font font, boolean shaded) {
    com.itextpdf.text.pdf.PdfPCell cell =
        new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(text, font));
    cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
    cell.setVerticalAlignment(com.itextpdf.text.Element.ALIGN_MIDDLE);
    cell.setPadding(1f);
    cell.setBorderWidth(0.5f);
    if (shaded) cell.setBackgroundColor(new com.itextpdf.text.BaseColor(210, 210, 210));
    return cell;
}

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private swing.jay.ModernButton btnCompute;
    private swing.jay.ModernButton btnExportCsv;
    private swing.jay.ModernButton btnExportDtr;
    private swing.jay.ModernButton btnExportPdf;
    private swing.jay.ModernComboBox cmbIntern;
    private swing.jay.CustomPanel customPanel3;
    private swing.jay.CustomPanel customPanel4;
    private swing.jay.CustomPanel customPanel5;
    private swing.jay.ModernDateChooser dateFrom;
    private swing.jay.ModernDateChooser dateTo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private swing.jay.ModernLabel modernLabel1;
    private swing.jay.ModernLabel modernLabel2;
    private swing.jay.ModernLabel modernLabel3;
    private swing.jay.CustomTable tableAttendance;
    private swing.jay.ModernTextArea txtConsole;
    // End of variables declaration//GEN-END:variables
}
