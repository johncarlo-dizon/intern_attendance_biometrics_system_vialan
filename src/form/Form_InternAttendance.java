package form;

import com.jacob.activeX.ActiveXComponent;
import com.jacob.com.Dispatch;
import com.jacob.com.Variant;
import com.raven.swing.scrollbar.ScrollBarCustom;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Calendar;
import com.toedter.calendar.JDateChooser;
import config.AppConfig;
import javax.swing.DefaultComboBoxModel;
import java.sql.*;
import frame.SessionManager;
import javax.swing.SwingUtilities;

public class Form_InternAttendance extends javax.swing.JPanel {

    private ActiveXComponent zkem;
    java.awt.Window parent = SwingUtilities.getWindowAncestor(this);

    // PostgreSQL Database Configuration
 
    
    private Connection connection;

    // Biometric Device Configuration
    private String deviceIp = "192.168.1.202";
    private int devicePort = 4370;
    private static final int MACHINE_NUMBER = 1;
    
    // REMOVED: private DefaultComboBoxModel<InternItem> internModel = new DefaultComboBoxModel<>();
    // We'll use cmbIntern.getModel() directly
    
    public Form_InternAttendance() {
        initComponents();
        initializeJacob();
        initDatabaseConnection();
        loadInternsFromDatabase();
        txtConsole.setText("");
        jScrollPane1.getViewport().setOpaque(false);
        jScrollPane1.setVerticalScrollBar(new ScrollBarCustom());
        jScrollPane1.setBorder(null);              // remove main border
        jScrollPane1.setViewportBorder(null);      // remove viewport border (optional but recommended)
        loadBioConfigFromDatabase();
    }
    
    private void loadBioConfigFromDatabase() {
        try {
            String query = "SELECT device_ip, device_port FROM system_bio_config ORDER BY config_id DESC LIMIT 1";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            if (rs.next()) {
                deviceIp = rs.getString("device_ip");
                devicePort = rs.getInt("device_port");
            }
        } catch (Exception e) {
            e.printStackTrace(); // fallback to defaults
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
    
    private void initializeJacob() {
        try {
            String projectPath = System.getProperty("user.dir");
            String jacobDllPath = projectPath + File.separator + "native" + File.separator + "jacob-1.21-x86.dll";
            System.setProperty("jacob.dll.path", jacobDllPath);
            
            System.out.println("=== JACOB Initialization ===");
            System.out.println("JACOB DLL path: " + jacobDllPath);
            
            File jacobFile = new File(jacobDllPath);
            if (jacobFile.exists()) {
                System.out.println("✓ JACOB DLL found");
            } else {
                System.err.println("✗ JACOB DLL NOT FOUND!");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, 
                "Failed to initialize JACOB library!\n" + e.getMessage(), 
                "Initialization Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadInternsFromDatabase() {
        try {
            String sqlQuery = "SELECT biometrics_id, last_name, first_name FROM intern_info " +
                        "WHERE biometrics_id IS NOT NULL AND biometrics_id != '' " +
                        "AND status = 'Active' " +
                        "ORDER BY last_name, first_name";
            
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sqlQuery);
            
            // Create completely new model
            DefaultComboBoxModel<InternItem> newModel = new DefaultComboBoxModel<>();
            
            // Always add "All Interns" first
            InternItem allInternsItem = new InternItem("", "All Interns");
            newModel.addElement(allInternsItem);
            
            // Add interns from database
            while (rs.next()) {
                String bioId = rs.getString("biometrics_id");
                String lastName = rs.getString("last_name");
                String firstName = rs.getString("first_name");
                String displayName = lastName + ", " + firstName + " (ID: " + bioId + ")";
                
                newModel.addElement(new InternItem(bioId, displayName));
            }
            
            // Set the model
            cmbIntern.setModel(newModel);
            
            // Select "All Interns" - use index 0 to be safe
            cmbIntern.setSelectedIndex(0);
            
            System.out.println("Loaded " + (newModel.getSize() - 1) + " interns from database");
            System.out.println("ComboBox model size: " + cmbIntern.getItemCount());
            System.out.println("Selected item: " + cmbIntern.getSelectedItem());
            System.out.println("Selected index: " + cmbIntern.getSelectedIndex());
            
        } catch (Exception e) {
            e.printStackTrace();
            
            // Fallback - create new model with just "All Interns"
            DefaultComboBoxModel<InternItem> fallbackModel = new DefaultComboBoxModel<>();
            InternItem defaultItem = new InternItem("", "All Interns");
            fallbackModel.addElement(defaultItem);
            
            cmbIntern.setModel(fallbackModel);
            cmbIntern.setSelectedIndex(0);
        }
    }
    
    // Helper class for combo box
    private class InternItem {
        private String biometricsId;
        private String displayName;
        
        public InternItem(String biometricsId, String displayName) {
            this.biometricsId = biometricsId;
            this.displayName = displayName;
        }
        
        public String getBiometricsId() {
            return biometricsId;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }

 
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        customPanel1 = new swing.jay.CustomPanel();
        btnUploadToDatabase = new swing.jay.ModernButton();
        customPanel2 = new swing.jay.CustomPanel();
        dateTo = new swing.jay.ModernDateChooser();
        dateFrom = new swing.jay.ModernDateChooser();
        modernLabel1 = new swing.jay.ModernLabel();
        modernLabel2 = new swing.jay.ModernLabel();
        modernLabel3 = new swing.jay.ModernLabel();
        cmbIntern = new swing.jay.ModernComboBox();
        btnDownload = new swing.jay.ModernButton();
        customPanel3 = new swing.jay.CustomPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtConsole = new swing.jay.ModernTextArea();
        lblNotif = new javax.swing.JLabel();

        setOpaque(false);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(52, 104, 116));
        jLabel1.setText("Intern Attendance");

        btnUploadToDatabase.setText("Upload");
        btnUploadToDatabase.setBackgroundColor(new java.awt.Color(23, 162, 184));
        btnUploadToDatabase.setPressedBackgroundColor(new java.awt.Color(16, 108, 122));
        btnUploadToDatabase.addActionListener(this::btnUploadToDatabaseActionPerformed);

        javax.swing.GroupLayout customPanel1Layout = new javax.swing.GroupLayout(customPanel1);
        customPanel1.setLayout(customPanel1Layout);
        customPanel1Layout.setHorizontalGroup(
            customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, customPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnUploadToDatabase, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        customPanel1Layout.setVerticalGroup(
            customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnUploadToDatabase, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        modernLabel1.setText("Date From");

        modernLabel2.setText("Date To");

        modernLabel3.setText("Select Intern");

        btnDownload.setBackground(new java.awt.Color(52, 104, 116));
        btnDownload.setText("Download");
        btnDownload.setBackgroundColor(new java.awt.Color(52, 104, 116));
        btnDownload.setHoverBackgroundColor(new java.awt.Color(72, 134, 148));
        btnDownload.setPressedBackgroundColor(new java.awt.Color(32, 58, 67));
        btnDownload.addActionListener(this::btnDownloadActionPerformed);

        javax.swing.GroupLayout customPanel2Layout = new javax.swing.GroupLayout(customPanel2);
        customPanel2.setLayout(customPanel2Layout);
        customPanel2Layout.setHorizontalGroup(
            customPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel2Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(customPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(dateFrom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(modernLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(customPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(dateTo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(modernLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(customPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(customPanel2Layout.createSequentialGroup()
                        .addComponent(modernLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(customPanel2Layout.createSequentialGroup()
                        .addComponent(cmbIntern, javax.swing.GroupLayout.DEFAULT_SIZE, 222, Short.MAX_VALUE)
                        .addGap(84, 84, 84)
                        .addComponent(btnDownload, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        customPanel2Layout.setVerticalGroup(
            customPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel2Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(customPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(modernLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(modernLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(modernLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, 0)
                .addGroup(customPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(dateFrom, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(dateTo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(customPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(cmbIntern, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnDownload, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(6, 6, 6))
        );

        txtConsole.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 10, 10, 10));
        txtConsole.setColumns(20);
        txtConsole.setRows(5);
        txtConsole.setText(" ");
        jScrollPane1.setViewportView(txtConsole);

        lblNotif.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblNotif.setForeground(new java.awt.Color(0, 51, 204));
        lblNotif.setText(" ");

        javax.swing.GroupLayout customPanel3Layout = new javax.swing.GroupLayout(customPanel3);
        customPanel3.setLayout(customPanel3Layout);
        customPanel3Layout.setHorizontalGroup(
            customPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(customPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addComponent(lblNotif, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        customPanel3Layout.setVerticalGroup(
            customPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 294, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblNotif)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(customPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(customPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(customPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jLabel1)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(customPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(customPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(customPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnUploadToDatabaseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUploadToDatabaseActionPerformed
         javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
        fileChooser.setCurrentDirectory(new File("attendance"));
        fileChooser.setDialogTitle("Select Attendance File");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".txt");
            }
            
            @Override
            public String getDescription() {
                return "Text Files (*.txt)";
            }
        });
        
        int result = fileChooser.showOpenDialog(parent);
        
        if (result == javax.swing.JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            uploadAttendanceToDatabase(selectedFile);
        }
    }//GEN-LAST:event_btnUploadToDatabaseActionPerformed

    private void btnDownloadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDownloadActionPerformed
      btnDownload.setEnabled(false);
        btnDownload.setText("Downloading...");
        txtConsole.setText("");

        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                downloadAttendanceLogs();
                return null;
            }

            @Override
            protected void done() {
                btnDownload.setEnabled(true);
                btnDownload.setText("Download from Device");
            }
        };
        worker.execute();
    }//GEN-LAST:event_btnDownloadActionPerformed
 
     
    private void log(String message) {
        txtConsole.append(message + "\n");
        txtConsole.setCaretPosition(txtConsole.getDocument().getLength());
        System.out.println(message);
    }

    private void downloadAttendanceLogs() {
        try {
            log("Initializing zkemkeeper...");
            zkem = new ActiveXComponent("zkemkeeper.ZKEM");
            log("Zkemkeeper initialized");
            log("");

            log("Connecting to device: " + deviceIp  + ":" + devicePort );
            
            if (!connectToDevice()) {
                log("CONNECTION FAILED!");
                JOptionPane.showMessageDialog(parent, 
                    "Failed to connect to biometric device!", 
                    "Connection Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            log("Connected successfully!");
            log("");

            if (readAttendanceLogs()) {
                log("");
                log("=== Download Completed Successfully ===");
                lblNotif.setText("Attendance logs downloaded successfully!");
                
            } else {
                log("=== No records found ===");
            }

            disconnectDevice();

        } catch (Exception e) {
            log("✗ ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean connectToDevice() {
        try {
            Variant result = Dispatch.call(zkem, "Connect_Net", deviceIp , devicePort );
            return result.getBoolean();
        } catch (Exception e) {
            return false;
        }
    }

    private boolean readAttendanceLogs() {
        try {
            Date dateFromFilter = dateFrom.getSelectedDate();
            Date dateToFilter = dateTo.getSelectedDate();
            
            // FIXED: Get selected item from cmbIntern directly, not from internModel
            InternItem selectedIntern = (InternItem) cmbIntern.getSelectedItem();
            String biometricsIdFilter = selectedIntern != null ? selectedIntern.getBiometricsId() : "";
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            
            Calendar calFrom = null;
            Calendar calTo = null;
            
            if (dateFromFilter != null) {
                calFrom = Calendar.getInstance();
                calFrom.setTime(dateFromFilter);
                calFrom.set(Calendar.HOUR_OF_DAY, 0);
                calFrom.set(Calendar.MINUTE, 0);
                calFrom.set(Calendar.SECOND, 0);
                log("Filter: Date From = " + dateFormat.format(calFrom.getTime()));
            }
            
            if (dateToFilter != null) {
                calTo = Calendar.getInstance();
                calTo.setTime(dateToFilter);
                calTo.set(Calendar.HOUR_OF_DAY, 23);
                calTo.set(Calendar.MINUTE, 59);
                calTo.set(Calendar.SECOND, 59);
                log("Filter: Date To = " + dateFormat.format(dateToFilter));
            }
            
            if (!biometricsIdFilter.isEmpty()) {
                log("Filter: Intern = " + selectedIntern.toString());
            } else {
                log("Filter: All Interns");
            }
            log("");
            
            log("Reading attendance logs...");
            Dispatch.call(zkem, "EnableDevice", MACHINE_NUMBER, false);

            Variant result = Dispatch.call(zkem, "ReadGeneralLogData", MACHINE_NUMBER);
            
            if (!result.getBoolean()) {
                log("✗ Failed to read attendance data");
                Dispatch.call(zkem, "EnableDevice", MACHINE_NUMBER, true);
                return false;
            }

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String internFilenamePart;
            
            if (!biometricsIdFilter.isEmpty()) {
                String internName = selectedIntern.getDisplayName();
                int idIndex = internName.indexOf(" (ID:");
                if (idIndex > 0) {
                    internName = internName.substring(0, idIndex);
                }
                internName = internName.replace(", ", "_").replace(" ", "_");
                internFilenamePart = "_" + internName;
            } else {
                internFilenamePart = "_AllInterns";
            }
            
            String fileName = "InternAttendance" + internFilenamePart + "_" + timestamp + ".txt";
            
            File attendanceDir = new File("attendance");
            if (!attendanceDir.exists()) {
                attendanceDir.mkdirs();
            }
            
            File file = new File(attendanceDir, fileName);
            PrintWriter writer = new PrintWriter(new FileWriter(file));

            int recordCount = 0;
            int filteredCount = 0;
            int invalidCount = 0;
            
            // Get list of valid intern biometric IDs from database
            java.util.HashSet<String> validInternBioIds = new java.util.HashSet<>();
            String query = "SELECT biometrics_id FROM intern_info WHERE status = 'Active'";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                validInternBioIds.add(rs.getString("biometrics_id"));
            }
            
            log("Found " + validInternBioIds.size() + " active interns in database");
            log("");
            
            while (true) {
                try {
                    Variant vEnroll = new Variant("", true);
                    Variant vVerify = new Variant(0, true);
                    Variant vInOut = new Variant(0, true);
                    Variant vYear = new Variant(0, true);
                    Variant vMonth = new Variant(0, true);
                    Variant vDay = new Variant(0, true);
                    Variant vHour = new Variant(0, true);
                    Variant vMinute = new Variant(0, true);
                    Variant vSecond = new Variant(0, true);
                    Variant vWork = new Variant(0, true);
                    
                    Variant getLogResult = Dispatch.call(zkem, "SSR_GetGeneralLogData",
                        MACHINE_NUMBER, vEnroll, vVerify, vInOut, vYear, vMonth, vDay,
                        vHour, vMinute, vSecond, vWork);
                    
                    if (!getLogResult.getBoolean()) {
                        break;
                    }
                    
                    recordCount++;
                    
                    String deviceBiometricsId = vEnroll.toJavaObject().toString().trim();
                    int vm = ((Integer)vVerify.toJavaObject()).intValue();
                    int iom = ((Integer)vInOut.toJavaObject()).intValue();
                    int y = ((Integer)vYear.toJavaObject()).intValue();
                    int m = ((Integer)vMonth.toJavaObject()).intValue();
                    int d = ((Integer)vDay.toJavaObject()).intValue();
                    int h = ((Integer)vHour.toJavaObject()).intValue();
                    int min = ((Integer)vMinute.toJavaObject()).intValue();
                    int s = ((Integer)vSecond.toJavaObject()).intValue();

                    // Validate data
                    if (y < 2020 || y > 2035 || m < 1 || m > 12 || d < 1 || d > 31 || 
                        h < 0 || h > 23 || min < 0 || min > 59 || s < 0 || s > 59 ||
                        deviceBiometricsId.isEmpty()) {
                        invalidCount++;
                        continue;
                    }

                    // CRITICAL: Only include records for interns (not employees)
                    if (!validInternBioIds.contains(deviceBiometricsId)) {
                        continue; // Skip this record - it's an employee, not an intern
                    }

                    // Apply employee filter
                    if (!biometricsIdFilter.isEmpty() && !deviceBiometricsId.equals(biometricsIdFilter)) {
                        continue;
                    }
                    
                    // Apply date filter
                    if (calFrom != null || calTo != null) {
                        Calendar recordCal = Calendar.getInstance();
                        recordCal.set(Calendar.YEAR, y);
                        recordCal.set(Calendar.MONTH, m - 1);
                        recordCal.set(Calendar.DAY_OF_MONTH, d);
                        recordCal.set(Calendar.HOUR_OF_DAY, h);
                        recordCal.set(Calendar.MINUTE, min);
                        recordCal.set(Calendar.SECOND, s);
                        
                        if (calFrom != null && recordCal.before(calFrom)) {
                            continue;
                        }
                        
                        if (calTo != null && recordCal.after(calTo)) {
                            continue;
                        }
                    }
                    
                    String datetime = String.format("%04d-%02d-%02d %02d:%02d:%02d", y, m, d, h, min, s);
                    String line = String.format("%s\t%s\t%d\t%d", deviceBiometricsId, datetime, vm, iom);
                    
                    writer.println(line);
                    filteredCount++;
                    
                    if (filteredCount % 100 == 0) {
                        log("Processed: " + filteredCount + " intern records");
                    }
                    
                } catch (Exception e) {
                    break;
                }
            }

            writer.close();

            Dispatch.call(zkem, "EnableDevice", MACHINE_NUMBER, true);
            
            log("");
            log("=== Download Summary ===");
            log("Total Device Records: " + recordCount);
            log("Invalid Records: " + invalidCount);
            log("Intern Records Downloaded: " + filteredCount);
            log("File: " + fileName);
            log("Location: " + file.getAbsolutePath());

            return filteredCount > 0;

        } catch (Exception e) {
            log("✗ Error: " + e.getMessage());
            e.printStackTrace();
            
            try {
                Dispatch.call(zkem, "EnableDevice", MACHINE_NUMBER, true);
            } catch (Exception ex) {
            }
            
            return false;
        }
    }

    private void disconnectDevice() {
        if (zkem != null) {
            try {
                Dispatch.call(zkem, "Disconnect");
            } catch (Exception e) {
            }
        }
    }
    
    private void uploadAttendanceToDatabase(File file) {
        int successCount = 0;
        int skipCount = 0;
        
        try {
            java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(file));
            String line;
            
            String insertQuery = "INSERT INTO intern_attendance (biometrics_id, intern_id, log_date, " +
                                "log_time, log_datetime, verify_mode, inout_mode, uploaded_by) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            
            PreparedStatement pst = connection.prepareStatement(insertQuery);
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\t");
                
                if (parts.length >= 4) {
                    String bioId = parts[0].trim();
                    String datetime = parts[1].trim();
                    int verifyMode = Integer.parseInt(parts[2].trim());
                    int inoutMode = Integer.parseInt(parts[3].trim());
                    
                    // Get intern_id from biometrics_id
                    String getInternId = "SELECT intern_id FROM intern_info WHERE biometrics_id = ?";
                    PreparedStatement ps = connection.prepareStatement(getInternId);
                    ps.setString(1, bioId);
                    ResultSet rs = ps.executeQuery();
                    
                    if (rs.next()) {
                        int internId = rs.getInt("intern_id");
                        
                        // Parse datetime
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        java.util.Date parsedDate = sdf.parse(datetime);
                        
                        java.sql.Date sqlDate = new java.sql.Date(parsedDate.getTime());
                        java.sql.Time sqlTime = new java.sql.Time(parsedDate.getTime());
                        java.sql.Timestamp sqlTimestamp = new java.sql.Timestamp(parsedDate.getTime());
                        
                        // Check if record already exists
                        String checkQuery = "SELECT COUNT(*) FROM intern_attendance WHERE biometrics_id = ? AND log_datetime = ?";
                        PreparedStatement checkPs = connection.prepareStatement(checkQuery);
                        checkPs.setString(1, bioId);
                        checkPs.setTimestamp(2, sqlTimestamp);
                        ResultSet checkRs = checkPs.executeQuery();
                        checkRs.next();
                        
                        if (checkRs.getInt(1) == 0) {
                            pst.setString(1, bioId);
                            pst.setInt(2, internId);
                            pst.setDate(3, sqlDate);
                            pst.setTime(4, sqlTime);
                            pst.setTimestamp(5, sqlTimestamp);
                            pst.setInt(6, verifyMode);
                            pst.setInt(7, inoutMode);
                            pst.setInt(8, SessionManager.getUserId());
                            
                            pst.executeUpdate();
                            successCount++;
                        } else {
                            skipCount++;
                        }
                    }
                }
            }
            
            reader.close();
            
            
            lblNotif.setText( 
                "Records Uploaded: " + successCount  );
            log("Upload complete: " + successCount + " records uploaded, " + skipCount + " skipped");
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent , 
                "Error uploading file: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private swing.jay.ModernButton btnDownload;
    private swing.jay.ModernButton btnUploadToDatabase;
    private swing.jay.ModernComboBox cmbIntern;
    private swing.jay.CustomPanel customPanel1;
    private swing.jay.CustomPanel customPanel2;
    private swing.jay.CustomPanel customPanel3;
    private swing.jay.ModernDateChooser dateFrom;
    private swing.jay.ModernDateChooser dateTo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblNotif;
    private swing.jay.ModernLabel modernLabel1;
    private swing.jay.ModernLabel modernLabel2;
    private swing.jay.ModernLabel modernLabel3;
    private swing.jay.ModernTextArea txtConsole;
    // End of variables declaration//GEN-END:variables
}
