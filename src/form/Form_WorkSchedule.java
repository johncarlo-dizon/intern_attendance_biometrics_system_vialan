package form;

import config.AppConfig;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalTime;
import frame.SessionManager;

public class Form_WorkSchedule extends javax.swing.JPanel {
    
 
    
    private Connection connection;

    public Form_WorkSchedule() {
        initComponents();
        setOpaque(false);
        initDatabaseConnection();
        loadWorkSchedule();
         loadBioConfig(); 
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
    
    private void loadWorkSchedule() {
        try {
            String query = "SELECT time_in, time_out FROM system_work_schedule ORDER BY schedule_id DESC LIMIT 1";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            if (rs.next()) {
                Time timeIn = rs.getTime("time_in");
                Time timeOut = rs.getTime("time_out");
                
                if (timeIn != null) {
                    modernTimePicker1.setSelectedTime(timeIn.toLocalTime());
                }
                
                if (timeOut != null) {
                    modernTimePicker2.setSelectedTime(timeOut.toLocalTime());
                }
                
                System.out.println("Work schedule loaded: " + timeIn + " - " + timeOut);
            } else {
                // Set default values if no schedule exists
                modernTimePicker1.setSelectedTime(LocalTime.of(8, 30));
                modernTimePicker2.setSelectedTime(LocalTime.of(17, 30));
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "Error loading work schedule: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateWorkSchedule() {
        try {
            LocalTime timeIn = modernTimePicker1.getSelectedTime();
            LocalTime timeOut = modernTimePicker2.getSelectedTime();
            
            if (timeIn == null || timeOut == null) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                    "Please select both Time In and Time Out", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Validate that time out is after time in
            if (timeOut.isBefore(timeIn) || timeOut.equals(timeIn)) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                    "Time Out must be after Time In", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Update the work schedule
            String updateQuery = "UPDATE system_work_schedule SET time_in = ?, time_out = ?, " +
                               "updated_at = CURRENT_TIMESTAMP, updated_by = ? WHERE schedule_id = " +
                               "(SELECT schedule_id FROM system_work_schedule ORDER BY schedule_id DESC LIMIT 1)";
            
            PreparedStatement pst = connection.prepareStatement(updateQuery);
            pst.setTime(1, Time.valueOf(timeIn));
            pst.setTime(2, Time.valueOf(timeOut));
            pst.setInt(3, SessionManager.getUserId());
            
            int rowsAffected = pst.executeUpdate();
            
            if (rowsAffected == 0) {
                // If no rows updated, insert new record
                String insertQuery = "INSERT INTO system_work_schedule (time_in, time_out, updated_by) VALUES (?, ?, ?)";
                PreparedStatement insertPs = connection.prepareStatement(insertQuery);
                insertPs.setTime(1, Time.valueOf(timeIn));
                insertPs.setTime(2, Time.valueOf(timeOut));
                insertPs.setInt(3, SessionManager.getUserId());
                insertPs.executeUpdate();
            }
            
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "Work schedule updated successfully!\n\nNew Schedule:\nTime In: " + timeIn + "\nTime Out: " + timeOut, 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            
            System.out.println("Work schedule updated: " + timeIn + " - " + timeOut);
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "Error updating work schedule: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        customPanel1 = new swing.jay.CustomPanel();
        jLabel1 = new javax.swing.JLabel();
        modernTimePicker1 = new swing.jay.ModernTimePicker();
        modernTimePicker2 = new swing.jay.ModernTimePicker();
        modernLabel1 = new swing.jay.ModernLabel();
        modernLabel2 = new swing.jay.ModernLabel();
        btnUpdate = new swing.jay.ModernButton();
        customPanel2 = new swing.jay.CustomPanel();
        jLabel3 = new javax.swing.JLabel();
        txtBioIp = new swing.jay.ModernTextField();
        modernLabel3 = new swing.jay.ModernLabel();
        modernLabel4 = new swing.jay.ModernLabel();
        txtBioPort = new swing.jay.ModernTextField();
        btnUpdBio = new swing.jay.ModernButton();

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(52, 104, 116));
        jLabel2.setText("System Settings");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(100, 100, 100));
        jLabel1.setText("Work Schedule");

        modernLabel1.setText("Time In:");

        modernLabel2.setText("Time Out:");

        btnUpdate.setBackground(new java.awt.Color(52, 104, 116));
        btnUpdate.setText("Update");
        btnUpdate.setBackgroundColor(new java.awt.Color(52, 104, 116));
        btnUpdate.setHoverBackgroundColor(new java.awt.Color(72, 134, 148));
        btnUpdate.setPressedBackgroundColor(new java.awt.Color(32, 58, 67));
        btnUpdate.addActionListener(this::btnUpdateActionPerformed);

        javax.swing.GroupLayout customPanel1Layout = new javax.swing.GroupLayout(customPanel1);
        customPanel1.setLayout(customPanel1Layout);
        customPanel1Layout.setHorizontalGroup(
            customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addGroup(customPanel1Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(modernTimePicker1, javax.swing.GroupLayout.DEFAULT_SIZE, 238, Short.MAX_VALUE)
                            .addComponent(modernLabel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(modernTimePicker2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(modernLabel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnUpdate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap(24, Short.MAX_VALUE))
        );
        customPanel1Layout.setVerticalGroup(
            customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(modernLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(modernTimePicker1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(modernLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(modernTimePicker2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(70, Short.MAX_VALUE))
        );

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(100, 100, 100));
        jLabel3.setText("Bio Configuration");

        modernLabel3.setText("Device Ip:");

        modernLabel4.setText("Device Port:");

        btnUpdBio.setBackground(new java.awt.Color(52, 104, 116));
        btnUpdBio.setText("Update");
        btnUpdBio.setBackgroundColor(new java.awt.Color(52, 104, 116));
        btnUpdBio.setHoverBackgroundColor(new java.awt.Color(72, 134, 148));
        btnUpdBio.setPressedBackgroundColor(new java.awt.Color(32, 58, 67));
        btnUpdBio.addActionListener(this::btnUpdBioActionPerformed);

        javax.swing.GroupLayout customPanel2Layout = new javax.swing.GroupLayout(customPanel2);
        customPanel2.setLayout(customPanel2Layout);
        customPanel2Layout.setHorizontalGroup(
            customPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel2Layout.createSequentialGroup()
                .addGroup(customPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(customPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel3))
                    .addGroup(customPanel2Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addGroup(customPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(modernLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtBioIp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(modernLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtBioPort, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnUpdBio, javax.swing.GroupLayout.DEFAULT_SIZE, 267, Short.MAX_VALUE))))
                .addGap(24, 24, 24))
        );
        customPanel2Layout.setVerticalGroup(
            customPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addGap(18, 18, 18)
                .addComponent(modernLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtBioIp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(modernLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtBioPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnUpdBio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(customPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(customPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 110, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(customPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(customPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(173, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
            updateWorkSchedule();
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnUpdBioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdBioActionPerformed
           updateBioConfig();
    }//GEN-LAST:event_btnUpdBioActionPerformed

    private void loadBioConfig() {
        try {
            String query = "SELECT device_ip, device_port FROM system_bio_config ORDER BY config_id DESC LIMIT 1";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            if (rs.next()) {
                txtBioIp.setText(rs.getString("device_ip"));
                txtBioPort.setText(String.valueOf(rs.getInt("device_port")));
            } else {
                txtBioIp.setText("192.168.1.202");
                txtBioPort.setText("4370");
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this),
                "Error loading bio config: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBioConfig() {
        try {
            String ip = txtBioIp.getText().trim();
            String portStr = txtBioPort.getText().trim();

            if (ip.isEmpty() || portStr.isEmpty()) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this),
                    "Please enter both Device IP and Port.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int port;
            try {
                port = Integer.parseInt(portStr);
                if (port < 1 || port > 65535) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this),
                    "Port must be a valid number (1–65535).",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String updateQuery = "UPDATE system_bio_config SET device_ip = ?, device_port = ?, " +
                                 "updated_at = CURRENT_TIMESTAMP, updated_by = ? WHERE config_id = " +
                                 "(SELECT config_id FROM system_bio_config ORDER BY config_id DESC LIMIT 1)";

            PreparedStatement pst = connection.prepareStatement(updateQuery);
            pst.setString(1, ip);
            pst.setInt(2, port);
            pst.setInt(3, SessionManager.getUserId());

            int rows = pst.executeUpdate();

            if (rows == 0) {
                String insertQuery = "INSERT INTO system_bio_config (device_ip, device_port, updated_by) VALUES (?, ?, ?)";
                PreparedStatement insertPs = connection.prepareStatement(insertQuery);
                insertPs.setString(1, ip);
                insertPs.setInt(2, port);
                insertPs.setInt(3, SessionManager.getUserId());
                insertPs.executeUpdate();
            }

            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this),
                "Bio config updated!\n\nIP: " + ip + "\nPort: " + port,
                "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this),
                "Error updating bio config: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private swing.jay.ModernButton btnUpdBio;
    private swing.jay.ModernButton btnUpdate;
    private swing.jay.CustomPanel customPanel1;
    private swing.jay.CustomPanel customPanel2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private swing.jay.ModernLabel modernLabel1;
    private swing.jay.ModernLabel modernLabel2;
    private swing.jay.ModernLabel modernLabel3;
    private swing.jay.ModernLabel modernLabel4;
    private swing.jay.ModernTimePicker modernTimePicker1;
    private swing.jay.ModernTimePicker modernTimePicker2;
    private swing.jay.ModernTextField txtBioIp;
    private swing.jay.ModernTextField txtBioPort;
    // End of variables declaration//GEN-END:variables
}
