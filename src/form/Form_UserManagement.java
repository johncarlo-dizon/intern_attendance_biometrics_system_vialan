//FORM MANAGEMENT FOR USERS - ADD NEW, and UPDATE ONLY ADMIN CAN ACCESS THIS
package form;

import config.AppConfig;
import frame.SessionManager;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Form_UserManagement extends javax.swing.JPanel {
    
  
    
    private Connection connection;
    private DefaultTableModel tableModel;

    public Form_UserManagement() {
        initComponents();
        initDatabaseConnection();
        initTable();
        loadUsers();
        loadRoles();
        checkPermissions();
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
    
    private void initTable() {
        String[] columns = {"ID", "Username", "Email", "Role", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblUsers.setModel(tableModel);
        
        tblUsers.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblUsers.getColumnModel().getColumn(1).setPreferredWidth(150);
        tblUsers.getColumnModel().getColumn(2).setPreferredWidth(200);
        tblUsers.getColumnModel().getColumn(3).setPreferredWidth(150);
        tblUsers.getColumnModel().getColumn(4).setPreferredWidth(100);
    }
    
    private void checkPermissions() {
        String userRole = SessionManager.getUserRole();
        
        if (!userRole.equals("Administrator")) {
            btnAdd.setEnabled(false);
            btnEdit.setEnabled(false);
            btnDelete.setEnabled(false);
            btnToggleStatus.setEnabled(false);
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "You don't have permission to manage users.\nOnly Administrators can access this module.", 
                "Access Denied", 
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void loadRoles() {
        String query = "SELECT role_name FROM roles ORDER BY role_name";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            cmbRole.removeAllItems();
            
            while (rs.next()) {
                cmbRole.addItem(rs.getString("role_name"));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadUsers() {
        tableModel.setRowCount(0);
        
        String query = "SELECT u.user_id, u.username, u.email, r.role_name, u.is_active " +
                       "FROM users u " +
                       "JOIN roles r ON u.role_id = r.role_id " +
                       "ORDER BY u.user_id";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("role_name"),
                    rs.getBoolean("is_active") ? "Active" : "Inactive"
                };
                tableModel.addRow(row);
            }
            
            lblTotalUsers.setText("Total Users: " + tableModel.getRowCount());
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "Error loading users: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        customPanel1 = new swing.jay.CustomPanel();
        txtUsername = new swing.jay.ModernTextField();
        txtEmail = new swing.jay.ModernTextField();
        txtPassword = new swing.jay.ModernPasswordField();
        cmbRole = new swing.jay.ModernComboBox();
        btnDelete = new swing.jay.ModernButton();
        btnClear = new swing.jay.ModernButton();
        btnEdit = new swing.jay.ModernButton();
        btnToggleStatus = new swing.jay.ModernButton();
        modernLabel1 = new swing.jay.ModernLabel();
        modernLabel2 = new swing.jay.ModernLabel();
        modernLabel3 = new swing.jay.ModernLabel();
        modernLabel4 = new swing.jay.ModernLabel();
        btnAdd = new swing.jay.ModernButton();
        jLabel1 = new javax.swing.JLabel();
        customPanel2 = new swing.jay.CustomPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblUsers = new swing.jay.CustomTable();
        lblTotalUsers = new javax.swing.JLabel();

        setOpaque(false);

        btnDelete.setBackground(new java.awt.Color(52, 104, 116));
        btnDelete.setText("Delete");
        btnDelete.setBackgroundColor(new java.awt.Color(52, 104, 116));
        btnDelete.setHoverBackgroundColor(new java.awt.Color(72, 134, 148));
        btnDelete.setPressedBackgroundColor(new java.awt.Color(32, 58, 67));
        btnDelete.addActionListener(this::btnDeleteActionPerformed);

        btnClear.setText("Clear");
        btnClear.setBackgroundColor(new java.awt.Color(23, 162, 184));
        btnClear.setPressedBackgroundColor(new java.awt.Color(16, 108, 122));
        btnClear.addActionListener(this::btnClearActionPerformed);

        btnEdit.setBackground(new java.awt.Color(52, 104, 116));
        btnEdit.setText("Update");
        btnEdit.setBackgroundColor(new java.awt.Color(52, 104, 116));
        btnEdit.setHoverBackgroundColor(new java.awt.Color(72, 134, 148));
        btnEdit.setPressedBackgroundColor(new java.awt.Color(32, 58, 67));
        btnEdit.addActionListener(this::btnEditActionPerformed);

        btnToggleStatus.setBackground(new java.awt.Color(52, 104, 116));
        btnToggleStatus.setText("Toggle Status");
        btnToggleStatus.setBackgroundColor(new java.awt.Color(52, 104, 116));
        btnToggleStatus.setHoverBackgroundColor(new java.awt.Color(72, 134, 148));
        btnToggleStatus.setPressedBackgroundColor(new java.awt.Color(32, 58, 67));
        btnToggleStatus.addActionListener(this::btnToggleStatusActionPerformed);

        modernLabel1.setText("Username      ");

        modernLabel2.setText("Password      ");

        modernLabel3.setText("Role");

        modernLabel4.setText("Email             ");

        btnAdd.setBackground(new java.awt.Color(52, 104, 116));
        btnAdd.setText("Add");
        btnAdd.setBackgroundColor(new java.awt.Color(52, 104, 116));
        btnAdd.setHoverBackgroundColor(new java.awt.Color(72, 134, 148));
        btnAdd.setPressedBackgroundColor(new java.awt.Color(32, 58, 67));
        btnAdd.addActionListener(this::btnAddActionPerformed);

        javax.swing.GroupLayout customPanel1Layout = new javax.swing.GroupLayout(customPanel1);
        customPanel1.setLayout(customPanel1Layout);
        customPanel1Layout.setHorizontalGroup(
            customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel1Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(modernLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtUsername, javax.swing.GroupLayout.DEFAULT_SIZE, 216, Short.MAX_VALUE)
                    .addComponent(modernLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPassword, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12)
                .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(modernLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(customPanel1Layout.createSequentialGroup()
                        .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbRole, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(modernLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 123, Short.MAX_VALUE)
                        .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnEdit, javax.swing.GroupLayout.DEFAULT_SIZE, 107, Short.MAX_VALUE)
                            .addComponent(btnAdd, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(customPanel1Layout.createSequentialGroup()
                                .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btnToggleStatus, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(10, 10, 10))
        );
        customPanel1Layout.setVerticalGroup(
            customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel1Layout.createSequentialGroup()
                .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(modernLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(modernLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtEmail, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(customPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnToggleStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(customPanel1Layout.createSequentialGroup()
                        .addGap(4, 4, 4)
                        .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(modernLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(modernLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(2, 2, 2)
                        .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbRole, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(6, 6, 6))
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(52, 104, 116));
        jLabel1.setText("User Management");

        jScrollPane1.setOpaque(false);

        tblUsers.setModel(new javax.swing.table.DefaultTableModel(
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
        tblUsers.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblUsersMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblUsers);

        javax.swing.GroupLayout customPanel2Layout = new javax.swing.GroupLayout(customPanel2);
        customPanel2.setLayout(customPanel2Layout);
        customPanel2Layout.setHorizontalGroup(
            customPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 909, Short.MAX_VALUE)
                .addContainerGap())
        );
        customPanel2Layout.setVerticalGroup(
            customPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, customPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 334, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        lblTotalUsers.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTotalUsers.setForeground(new java.awt.Color(52, 104, 116));
        lblTotalUsers.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        lblTotalUsers.setText("Total : Users");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(customPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(643, 643, 643)
                        .addComponent(lblTotalUsers, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(customPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 0, 0))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(lblTotalUsers))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(customPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(customPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        // TODO add your handling code here:
         int selectedRow = tblUsers.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "Please select a user to update", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (validateForm()) {
            updateUser();
        }   
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        // TODO add your handling code here:
        int selectedRow = tblUsers.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "Please select a user to delete", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String username = (String) tableModel.getValueAt(selectedRow, 1);
        
        // Prevent deleting yourself
        if (userId == SessionManager.getUserId()) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "You cannot delete your own account!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(SwingUtilities.getWindowAncestor(this), 
            "Are you sure you want to delete user: " + username + "?", 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            deleteUser(userId);
        }
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnToggleStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnToggleStatusActionPerformed
        // TODO add your handling code here:
         int selectedRow = tblUsers.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "Please select a user to toggle status", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String currentStatus = (String) tableModel.getValueAt(selectedRow, 4);
        
        // Prevent deactivating yourself
        if (userId == SessionManager.getUserId()) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "You cannot deactivate your own account!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        toggleUserStatus(userId, currentStatus.equals("Active"));
    }//GEN-LAST:event_btnToggleStatusActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        // TODO add your handling code here:
         clearForm();
    }//GEN-LAST:event_btnClearActionPerformed

    private void tblUsersMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblUsersMouseClicked
        // TODO add your handling code here:
        int selectedRow = tblUsers.getSelectedRow();
        
        if (selectedRow != -1) {
            txtUsername.setText((String) tableModel.getValueAt(selectedRow, 1));
            txtEmail.setText((String) tableModel.getValueAt(selectedRow, 2));
            cmbRole.setSelectedItem((String) tableModel.getValueAt(selectedRow, 3));
            txtPassword.setText(""); // Don't display password
        }
    }//GEN-LAST:event_tblUsersMouseClicked

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        // TODO add your handling code here:
          if (validateForm()) {
            addUser();
        }
    }//GEN-LAST:event_btnAddActionPerformed
 private boolean validateForm() {
        if (txtUsername.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Username is required", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        if (txtPassword.getPassword().length == 0 && tblUsers.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Password is required", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    private void addUser() {
        String query = "INSERT INTO users (username, password, email, role_id) " +
                       "VALUES (?, ?, ?, (SELECT role_id FROM roles WHERE role_name = ?))";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, txtUsername.getText().trim());
            pst.setString(2, new String(txtPassword.getPassword()));
            pst.setString(3, txtEmail.getText().trim());
            pst.setString(4, (String) cmbRole.getSelectedItem());
            
            pst.executeUpdate();
            
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "User added successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
            
            loadUsers();
            clearForm();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateUser() {
        int selectedRow = tblUsers.getSelectedRow();
        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        
        String query;
        if (txtPassword.getPassword().length > 0) {
            query = "UPDATE users SET username = ?, password = ?, email = ?, " +
                   "role_id = (SELECT role_id FROM roles WHERE role_name = ?) WHERE user_id = ?";
        } else {
            query = "UPDATE users SET username = ?, email = ?, " +
                   "role_id = (SELECT role_id FROM roles WHERE role_name = ?) WHERE user_id = ?";
        }
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, txtUsername.getText().trim());
            
            if (txtPassword.getPassword().length > 0) {
                pst.setString(2, new String(txtPassword.getPassword()));
                pst.setString(3, txtEmail.getText().trim());
                pst.setString(4, (String) cmbRole.getSelectedItem());
                pst.setInt(5, userId);
            } else {
                pst.setString(2, txtEmail.getText().trim());
                pst.setString(3, (String) cmbRole.getSelectedItem());
                pst.setInt(4, userId);
            }
            
            pst.executeUpdate();
            
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "User updated successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
            
            loadUsers();
            clearForm();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteUser(int userId) {
        String query = "DELETE FROM users WHERE user_id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, userId);
            pst.executeUpdate();
            
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "User deleted successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
            
            loadUsers();
            clearForm();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void toggleUserStatus(int userId, boolean currentlyActive) {
        String query = "UPDATE users SET is_active = ? WHERE user_id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setBoolean(1, !currentlyActive);
            pst.setInt(2, userId);
            pst.executeUpdate();
            
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "User status updated to: " + (!currentlyActive ? "Active" : "Inactive"), 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            
            loadUsers();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearForm() {
        txtUsername.setText("");
        txtPassword.setText("");
        txtEmail.setText("");
        if (cmbRole.getItemCount() > 0) {
            cmbRole.setSelectedIndex(0);
        }
        tblUsers.clearSelection();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private swing.jay.ModernButton btnAdd;
    private swing.jay.ModernButton btnClear;
    private swing.jay.ModernButton btnDelete;
    private swing.jay.ModernButton btnEdit;
    private swing.jay.ModernButton btnToggleStatus;
    private swing.jay.ModernComboBox cmbRole;
    private swing.jay.CustomPanel customPanel1;
    private swing.jay.CustomPanel customPanel2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblTotalUsers;
    private swing.jay.ModernLabel modernLabel1;
    private swing.jay.ModernLabel modernLabel2;
    private swing.jay.ModernLabel modernLabel3;
    private swing.jay.ModernLabel modernLabel4;
    private swing.jay.CustomTable tblUsers;
    private swing.jay.ModernTextField txtEmail;
    private swing.jay.ModernPasswordField txtPassword;
    private swing.jay.ModernTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
