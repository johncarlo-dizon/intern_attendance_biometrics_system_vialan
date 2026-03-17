 //FORM MANAGEMENT FOR Intern - List of current Interns also where to update and add,  
package form;

import config.AppConfig;
import frame.SessionManager;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;

public class Form_InternManagement extends javax.swing.JPanel {
    
    // PostgreSQL Database Configuration
   
    
    private Connection connection;
    private DefaultTableModel tableModel;
    private boolean isEditMode = false;
    private int currentInternId = -1;

    public Form_InternManagement() {
        initComponents();
        initDatabaseConnection();
        initTable();
        loadInterns();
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
        String[] columns = {"ID", "Biometrics ID", "Last Name", "First Name", 
                           "Role", "Supervisor", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblInterns.setModel(tableModel);
        
        // Set column widths
        tblInterns.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblInterns.getColumnModel().getColumn(1).setPreferredWidth(100);
        tblInterns.getColumnModel().getColumn(2).setPreferredWidth(120);
        tblInterns.getColumnModel().getColumn(3).setPreferredWidth(120);
        tblInterns.getColumnModel().getColumn(4).setPreferredWidth(150);
        tblInterns.getColumnModel().getColumn(5).setPreferredWidth(120);
        tblInterns.getColumnModel().getColumn(6).setPreferredWidth(80);
    }
    
    private void checkPermissions() {
        String userRole = SessionManager.getUserRole();
        
        // Check permissions from database
        String query = "SELECT can_create, can_edit, can_delete FROM role_permissions rp " +
                       "JOIN roles r ON rp.role_id = r.role_id " +
                       "WHERE r.role_name = ? AND rp.module_name = 'Intern Management'";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, userRole);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                boolean canCreate = rs.getBoolean("can_create");
                boolean canEdit = rs.getBoolean("can_edit");
                boolean canDelete = rs.getBoolean("can_delete");
                
                btnAdd.setEnabled(canCreate);
                btnEdit.setEnabled(canEdit);
                btnDelete.setEnabled(canDelete);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadInterns() {
        tableModel.setRowCount(0);
        
        String query = "SELECT intern_id, biometrics_id, last_name, first_name, " +
                       "role, supervisor, status " +
                       "FROM intern_info ORDER BY intern_id DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("intern_id"),
                    rs.getString("biometrics_id"),
                    rs.getString("last_name"),
                    rs.getString("first_name"),
                    rs.getString("role"),
                    rs.getString("supervisor"),
                    rs.getString("status")
                };
                tableModel.addRow(row);
            }
            
            lblTotalInterns.setText("Total Interns: " + tableModel.getRowCount());
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "Error loading interns: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }


    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        customPanel1 = new swing.jay.CustomPanel();
        btnAdd = new swing.jay.ModernButton();
        btnEdit = new swing.jay.ModernButton();
        btnDelete = new swing.jay.ModernButton();
        btnRefresh = new swing.jay.ModernButton();
        txtSearch = new swing.jay.SearchTextField();
        jLabel1 = new javax.swing.JLabel();
        customPanel2 = new swing.jay.CustomPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblInterns = new swing.jay.CustomTable();
        lblTotalInterns = new javax.swing.JLabel();

        setOpaque(false);

        btnAdd.setBackground(new java.awt.Color(52, 104, 116));
        btnAdd.setText("New Intern");
        btnAdd.setBackgroundColor(new java.awt.Color(52, 104, 116));
        btnAdd.setHoverBackgroundColor(new java.awt.Color(72, 134, 148));
        btnAdd.setPressedBackgroundColor(new java.awt.Color(32, 58, 67));
        btnAdd.addActionListener(this::btnAddActionPerformed);

        btnEdit.setBackground(new java.awt.Color(52, 104, 116));
        btnEdit.setText("Edit ");
        btnEdit.setBackgroundColor(new java.awt.Color(52, 104, 116));
        btnEdit.setHoverBackgroundColor(new java.awt.Color(72, 134, 148));
        btnEdit.setPressedBackgroundColor(new java.awt.Color(32, 58, 67));
        btnEdit.addActionListener(this::btnEditActionPerformed);

        btnDelete.setBackground(new java.awt.Color(52, 104, 116));
        btnDelete.setText("Delete ");
        btnDelete.setBackgroundColor(new java.awt.Color(52, 104, 116));
        btnDelete.setHoverBackgroundColor(new java.awt.Color(72, 134, 148));
        btnDelete.setPressedBackgroundColor(new java.awt.Color(32, 58, 67));
        btnDelete.addActionListener(this::btnDeleteActionPerformed);

        btnRefresh.setText("Refresh");
        btnRefresh.setBackgroundColor(new java.awt.Color(23, 162, 184));
        btnRefresh.setPressedBackgroundColor(new java.awt.Color(16, 108, 122));
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);

        txtSearch.setText(" ");
        txtSearch.addActionListener(this::txtSearchActionPerformed);
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSearchKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout customPanel1Layout = new javax.swing.GroupLayout(customPanel1);
        customPanel1.setLayout(customPanel1Layout);
        customPanel1Layout.setHorizontalGroup(
            customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(txtSearch, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(6, 6, 6))
        );
        customPanel1Layout.setVerticalGroup(
            customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel1Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6))
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(52, 104, 116));
        jLabel1.setText("Intern Management");

        tblInterns.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(tblInterns);

        javax.swing.GroupLayout customPanel2Layout = new javax.swing.GroupLayout(customPanel2);
        customPanel2.setLayout(customPanel2Layout);
        customPanel2Layout.setHorizontalGroup(
            customPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 876, Short.MAX_VALUE)
                .addContainerGap())
        );
        customPanel2Layout.setVerticalGroup(
            customPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 410, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        lblTotalInterns.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTotalInterns.setForeground(new java.awt.Color(52, 104, 116));
        lblTotalInterns.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        lblTotalInterns.setText("Total : Interns");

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
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblTotalInterns, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(customPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 0, 0))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(lblTotalInterns))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(customPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(customPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(12, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        InternDialog dialog = new InternDialog((Frame) SwingUtilities.getWindowAncestor(this), connection, false, -1);
        dialog.setVisible(true);
        
        if (dialog.isSaved()) {
            loadInterns();
        }
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        int selectedRow = tblInterns.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "Please select an intern to edit", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int internId = (int) tableModel.getValueAt(selectedRow, 0);
        
        // Open Edit Intern Dialog
        InternDialog dialog = new InternDialog((Frame) SwingUtilities.getWindowAncestor(this), connection, true, internId);
        dialog.setVisible(true);
        
        if (dialog.isSaved()) {
            loadInterns();
        }
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        int selectedRow = tblInterns.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "Please select an intern to delete", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int internId = (int) tableModel.getValueAt(selectedRow, 0);
        String internName = tableModel.getValueAt(selectedRow, 3) + " " + tableModel.getValueAt(selectedRow, 2);
        
        int confirm = JOptionPane.showConfirmDialog(SwingUtilities.getWindowAncestor(this), 
            "Are you sure you want to delete intern:\n" + internName + "?", 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            deleteIntern(internId);
        }
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        loadInterns();
        txtSearch.setText("");
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearchActionPerformed

    private void txtSearchKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSearchKeyReleased
        // TODO add your handling code here:
           searchInterns(txtSearch.getText());
    }//GEN-LAST:event_txtSearchKeyReleased

private void deleteIntern(int internId) {
        String query = "DELETE FROM intern_info WHERE intern_id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, internId);
            pst.executeUpdate();
            
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "Intern deleted successfully", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            
            loadInterns();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "Error deleting intern: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void searchInterns(String keyword) {
        tableModel.setRowCount(0);
        
        String query = "SELECT intern_id, biometrics_id, last_name, first_name, " +
                       "role, supervisor, status " +
                       "FROM intern_info " +
                       "WHERE LOWER(first_name) LIKE ? OR LOWER(last_name) LIKE ? " +
                       "OR LOWER(biometrics_id) LIKE ? OR LOWER(role) LIKE ? " +
                       "ORDER BY intern_id DESC";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            String searchPattern = "%" + keyword.toLowerCase() + "%";
            pst.setString(1, searchPattern);
            pst.setString(2, searchPattern);
            pst.setString(3, searchPattern);
            pst.setString(4, searchPattern);
            
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("intern_id"),
                    rs.getString("biometrics_id"),
                    rs.getString("last_name"),
                    rs.getString("first_name"),
                    rs.getString("role"),
                    rs.getString("supervisor"),
                    rs.getString("status")
                };
                tableModel.addRow(row);
            }
            
            lblTotalInterns.setText("Total Interns: " + tableModel.getRowCount());
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), 
                "Error searching interns: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private swing.jay.ModernButton btnAdd;
    private swing.jay.ModernButton btnDelete;
    private swing.jay.ModernButton btnEdit;
    private swing.jay.ModernButton btnRefresh;
    private swing.jay.CustomPanel customPanel1;
    private swing.jay.CustomPanel customPanel2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblTotalInterns;
    private swing.jay.CustomTable tblInterns;
    private swing.jay.SearchTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
