package frame;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import main.Main;

public class Login_Page extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Login_Page.class.getName());
    
    // PostgreSQL Database Configuration
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/intern_management_db";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "postgres";
    
    private Connection connection;

    public Login_Page() {
        initComponents();
        setLocationRelativeTo(null);
        initDatabaseConnection();
        lblError.setText( "");
        setBackground(new Color(0, 0, 0, 0));
    }
    
    private void initDatabaseConnection() {
        System.out.println("===========================================");
        System.out.println("[DB] Initializing database connection...");
        System.out.println("[DB] URL      : " + DB_URL);
        System.out.println("[DB] User     : " + DB_USER);
        System.out.println("===========================================");
        try {
            Class.forName("org.postgresql.Driver");
            System.out.println("[DB] PostgreSQL driver loaded successfully.");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("[DB] ✔ Connection established successfully.");
            logger.info("Database connection established");
        } catch (ClassNotFoundException e) {
            System.out.println("[DB] ✘ Driver not found: " + e.getMessage());
            logger.severe("Database connection failed: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                "Database connection failed!\n" + e.getMessage(),
                "Connection Error",
                JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            System.out.println("[DB] ✘ SQL connection error: " + e.getMessage());
            System.out.println("[DB]   SQL State : " + e.getSQLState());
            System.out.println("[DB]   Error Code: " + e.getErrorCode());
            logger.severe("Database connection failed: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                "Database connection failed!\n" + e.getMessage(),
                "Connection Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
 
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        customPanel1 = new swing.jay.CustomPanel();
        userPasstxt = new swing.jay.ModernPasswordField();
        userNametxt = new swing.jay.ModernTextField();
        btnLogin = new swing.jay.ModernButton();
        modernLabel1 = new swing.jay.ModernLabel();
        modernLabel2 = new swing.jay.ModernLabel();
        imageLogo1 = new swing.ImageLogo();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        lblError = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);

        userNametxt.addActionListener(this::userNametxtActionPerformed);

        btnLogin.setText("Login");
        btnLogin.setBackgroundColor(new java.awt.Color(78, 80, 82));
        btnLogin.setHoverBackgroundColor(new java.awt.Color(102, 102, 102));
        btnLogin.setPressedBackgroundColor(new java.awt.Color(102, 102, 102));
        btnLogin.addActionListener(this::btnLoginActionPerformed);

        modernLabel1.setText("Username:");

        modernLabel2.setText("Password:");

        imageLogo1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/bmlogo_1.png"))); // NOI18N

        jLabel1.setFont(new java.awt.Font("Ebrima", 0, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(88, 121, 255));
        jLabel1.setText("INTERN ATTENDANCE");

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(88, 121, 255));
        jLabel3.setText("SYSTEM");

        lblError.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblError.setForeground(new java.awt.Color(255, 0, 0));
        lblError.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblError.setText("Incorrect Password");

        jLabel2.setBackground(new java.awt.Color(204, 204, 204));
        jLabel2.setForeground(new java.awt.Color(88, 121, 255));
        jLabel2.setText("System Exit");
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jLabel2MousePressed(evt);
            }
        });

        javax.swing.GroupLayout customPanel1Layout = new javax.swing.GroupLayout(customPanel1);
        customPanel1.setLayout(customPanel1Layout);
        customPanel1Layout.setHorizontalGroup(
            customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel1Layout.createSequentialGroup()
                .addContainerGap(54, Short.MAX_VALUE)
                .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(customPanel1Layout.createSequentialGroup()
                        .addComponent(imageLogo1, javax.swing.GroupLayout.PREFERRED_SIZE, 276, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(52, 52, 52)
                        .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(modernLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(modernLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(28, 28, 28)
                        .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(userPasstxt, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(userNametxt, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnLogin, javax.swing.GroupLayout.DEFAULT_SIZE, 211, Short.MAX_VALUE)
                            .addComponent(lblError, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(82, 82, 82))
                    .addGroup(customPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel2)
                        .addContainerGap())))
        );
        customPanel1Layout.setVerticalGroup(
            customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(customPanel1Layout.createSequentialGroup()
                .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(customPanel1Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(jLabel3))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(imageLogo1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(customPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel2)
                        .addGap(79, 79, 79)
                        .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(userNametxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(modernLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(customPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(userPasstxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(modernLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(8, 8, 8)
                        .addComponent(lblError)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLogin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 118, Short.MAX_VALUE)))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(customPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(customPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void userNametxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_userNametxtActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_userNametxtActionPerformed

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
       System.out.println("-------------------------------------------");
        System.out.println("[LOGIN] Login button clicked.");

        String username = userNametxt.getText().trim();
        String password = new String(userPasstxt.getPassword());

        System.out.println("[LOGIN] Username entered : \"" + username + "\"");
        System.out.println("[LOGIN] Password length  : " + password.length() + " character(s)");

        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("[LOGIN] ✘ Validation failed — username or password is empty.");
            lblError.setText("Please enter username and password");
            return;
        }

        System.out.println("[LOGIN] Input validation passed. Proceeding to authentication...");
        authenticateUser(username, password);
    }//GEN-LAST:event_btnLoginActionPerformed

    private void jLabel2MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MousePressed
      int choice = JOptionPane.showConfirmDialog(
        this,
        "Are you sure you want to exit the application?",
        "Confirm Exit",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.QUESTION_MESSAGE
    );
    
    if (choice == JOptionPane.YES_OPTION) {
        // Close database connection
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        // Exit
        System.exit(0);
    }
    }//GEN-LAST:event_jLabel2MousePressed
                                       
    
     private void authenticateUser(String username, String password) {
        System.out.println("-------------------------------------------");
        System.out.println("[AUTH] Starting authentication for user: \"" + username + "\"");

        // Check connection health
        try {
            if (connection == null || connection.isClosed()) {
                System.out.println("[AUTH] ✘ No active DB connection. Attempting to reconnect...");
                initDatabaseConnection();
            } else {
                System.out.println("[AUTH] DB connection is active.");
            }
        } catch (SQLException e) {
            System.out.println("[AUTH] ✘ Error checking connection state: " + e.getMessage());
        }

        String query = "SELECT u.user_id, u.username, u.email, r.role_name, u.is_active " +
                       "FROM users u " +
                       "JOIN roles r ON u.role_id = r.role_id " +
                       "WHERE u.username = ? AND u.password = ?";

        System.out.println("[AUTH] Executing query: " + query);
        System.out.println("[AUTH] Parameters → username: \"" + username + "\", password: [HIDDEN]");

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, username);
            pst.setString(2, password);
            
            ResultSet rs = pst.executeQuery();
            System.out.println("[AUTH] Query executed successfully.");

            if (rs.next()) {
                System.out.println("[AUTH] ✔ User record found in database.");

                boolean isActive = rs.getBoolean("is_active");
                int userId       = rs.getInt("user_id");
                String email     = rs.getString("email");
                String roleName  = rs.getString("role_name");

                System.out.println("[AUTH] User ID   : " + userId);
                System.out.println("[AUTH] Email     : " + email);
                System.out.println("[AUTH] Role      : " + roleName);
                System.out.println("[AUTH] Is Active : " + isActive);

                if (!isActive) {
                    System.out.println("[AUTH] ✘ Account is inactive. Login denied.");
                    JOptionPane.showMessageDialog(this, 
                        "Your account has been deactivated. Please contact the administrator.", 
                        "Account Inactive", 
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }

                System.out.println("[AUTH] ✔ Account is active. Logging activity...");
                logActivity(userId, "LOGIN", "Authentication", "User logged in successfully");

                System.out.println("[AUTH] Storing session data...");
                SessionManager.setUserId(userId);
                SessionManager.setUsername(username);
                SessionManager.setUserRole(roleName);
                SessionManager.setUserEmail(email);
                System.out.println("[AUTH] Session → userId=" + userId + ", username=" + username + ", role=" + roleName);

                System.out.println("[AUTH] ✔ Login successful! Opening main application...");
                this.dispose();
                Main mainFrame = new Main();
                mainFrame.setVisible(true);

            } else {
                System.out.println("[AUTH] ✘ No matching user found — invalid username or password.");
                lblError.setText("Invalid username or password");
                userPasstxt.setText("");
                userNametxt.setText("");
            }
            
        } catch (SQLException e) {
            System.out.println("[AUTH] ✘ SQL exception during authentication.");
            System.out.println("[AUTH]   Message   : " + e.getMessage());
            System.out.println("[AUTH]   SQL State : " + e.getSQLState());
            System.out.println("[AUTH]   Error Code: " + e.getErrorCode());
            logger.severe("Authentication error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Authentication error: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }

        System.out.println("-------------------------------------------");
    }
    
    private void logActivity(int userId, String action, String module, String description) {
        System.out.println("[LOG] Recording activity → userId=" + userId + ", action=" + action + ", module=" + module);
        String query = "INSERT INTO activity_logs (user_id, action, module, description) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, userId);
            pst.setString(2, action);
            pst.setString(3, module);
            pst.setString(4, description);
            pst.executeUpdate();
            System.out.println("[LOG] ✔ Activity logged successfully.");
        } catch (SQLException e) {
            System.out.println("[LOG] ✘ Failed to log activity: " + e.getMessage());
            logger.warning("Failed to log activity: " + e.getMessage());
        }
    }

    public static void main(String args[]) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            logger.warning("Failed to set look and feel: " + e.getMessage());
        }
        
        java.awt.EventQueue.invokeLater(() -> new Login_Page().setVisible(true));
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private swing.jay.ModernButton btnLogin;
    private swing.jay.CustomPanel customPanel1;
    private swing.ImageLogo imageLogo1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel lblError;
    private swing.jay.ModernLabel modernLabel1;
    private swing.jay.ModernLabel modernLabel2;
    private swing.jay.ModernTextField userNametxt;
    private swing.jay.ModernPasswordField userPasstxt;
    // End of variables declaration//GEN-END:variables
}

