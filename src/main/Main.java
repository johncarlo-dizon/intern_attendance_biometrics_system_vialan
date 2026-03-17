package main;

import component.Header;
import component.Menu;
import event.EventMenuSelected;
import event.EventShowPopupMenu;
import form.*;
import frame.Login_Page;
import frame.SessionManager;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import net.miginfocom.swing.MigLayout;
import org.jdesktop.animation.timing.Animator;
import org.jdesktop.animation.timing.TimingTarget;
import org.jdesktop.animation.timing.TimingTargetAdapter;
import swing.MenuItem;
import swing.PopupMenu;
import swing.icon.GoogleMaterialDesignIcons;
import swing.icon.IconFontSwing;

public class Main extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Main.class.getName());

    private MigLayout layout;
    private Menu menu;
    private Header header;
    private MainForm mainform;
    private Animator animator;
    
    public Main() {
        initComponents();
        init();
    }

    // SET UP THE LAYER METHOD
    private void init(){
        layout = new MigLayout("fill","0[]0[fill,100%]0","0[fill, top]0");
        bg.setLayout(layout);
        menu = new Menu();
        header = new Header();
        mainform = new MainForm();
        menu.initMoving(Main.this);
  
        // EVENT WHAT SUBMENU IN SIDEBAR IS SELECTED
        menu.addEvent(new EventMenuSelected() {
            @Override
            public void menuSelected(int menuIndex, int subMenuIndex) {
                menu.setSelectedMenu(menuIndex); 
                System.out.println("Menu index: " + menuIndex + " Sub index: " + subMenuIndex);
                
                // Menu 0: Intern Management
                if(menuIndex == 0){
                    if (subMenuIndex == -1) {
                        mainform.showForm(new Form_InternManagement());
                    } else {
                        mainform.showForm(new Form_Error());
                    }
                }
                // Menu 1: Attendance Management
                else if(menuIndex == 1){
                    if (subMenuIndex == -1) {
                        mainform.showForm(new Form_InternAttendance());
                    } else {
                        mainform.showForm(new Form_Error());
                    }
                }
                // Menu 2: Form_ComputeAttendance
                else if(menuIndex == 2){
                    if (subMenuIndex == -1) {
                        mainform.showForm(new Form_ComputeAttendance());
                    } else {
                        mainform.showForm(new Form_Error());
                    }
                }
                // Menu 3: Form_UserManagement
//                else if(menuIndex == 3){
//                    if (subMenuIndex == -1) {
//                        mainform.showForm(new Form_UserManagement()); // Placeholder for reports
//                    } else {
//                        mainform.showForm(new Form_Error());
//                    }
//                }
                // Menu 4: System Settings
                else if(menuIndex == 3){
                    // Submenu 0: Work Schedule
                    if (subMenuIndex == -1 || subMenuIndex == 0) {
                        mainform.showForm(new Form_WorkSchedule()); // Placeholder for role management
                    }
                    // Submenu 1: Backup
                    else if (subMenuIndex == 1) {
                        mainform.showForm(new Form_UserManagement()); // Placeholder for backup
                    }
                    // Submenu 2: Restore
                    else if (subMenuIndex == 2) {
                        mainform.showForm(new Form_Error()); // Placeholder for restore
                    }
                    // Main menu clicked
                    else {
                        mainform.showForm(new Form_Error());
                    }
                }
                else{
                    mainform.showForm(new Form_Error());
                }
            }
        });
        
        // EVENT TO SHOW THE POP UP WHEN IT'S COLLAPSED 
        menu.addEvenShowPopup(new EventShowPopupMenu() {
            @Override
            public void showPopup(Component com) {
                MenuItem item = (MenuItem) com;
                PopupMenu popup = new PopupMenu(Main.this, item.getIndex(), item.getEventSelected(), item.getMenu().getSubMenu());
                int x = Main.this.getX() + 52;
                int y = Main.this.getY() + com.getY() + 86;
                popup.setLocation(x, y);
                popup.setVisible(true);
            }
        });  
                 
        menu.initMenuItem();
        
        bg.add(menu,"w 230!, spany 2");
        bg.add(header, "h 50!, wrap");
        bg.add(mainform, "w 100%, h 100%");
        
        // COLLAPSE AND UNCOLLAPSED SIDEBAR
        TimingTarget target = new TimingTargetAdapter(){
            @Override
            public void timingEvent(float fraction) {
                double width;
                if(menu.isShowMenu()){
                    width = 60 + (170 * (1f - fraction));
                }else{
                  width = 60 + (170 *  fraction);
                }
                layout.setComponentConstraints(menu, "w "+width +"!, spany2");
                menu.revalidate();
            }

            @Override
            public void end() {
                menu.setShowMenu(!menu.isShowMenu());
                menu.setEnableMenu(true);
            }    
        };
        
        animator = new Animator(500, target);
        animator.setResolution(0);
        animator.setDeceleration(0.5f);
        animator.setAcceleration(0.5f);
        header.addMenuEvent(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ae) {
                if(!animator.isRunning()){
                    animator.start();
                }
                menu.setEnableMenu(false);
                if(menu.isShowMenu()){
                    menu.hideallMenu();
                }
            }
        });
        
        // Load and register the Google Material Design icon font
        IconFontSwing.register(GoogleMaterialDesignIcons.getIconFont());
        
        // DEFAULT FORM - Start with Intern Management
        mainform.showForm(new Form_InternManagement());
        menu.setSelectedMenu(0); 
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bg = new javax.swing.JLayeredPane();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);

        bg.setBackground(new java.awt.Color(245, 245, 245));
        bg.setOpaque(true);

        javax.swing.GroupLayout bgLayout = new javax.swing.GroupLayout(bg);
        bg.setLayout(bgLayout);
        bgLayout.setHorizontalGroup(
            bgLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1256, Short.MAX_VALUE)
        );
        bgLayout.setVerticalGroup(
            bgLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 653, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(bg)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(bg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

   
        public static void main(String args[]) {
        // Set System Look and Feel
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            logger.warning("Failed to set Nimbus look and feel");
        }
        
        // SHOW LOGIN PAGE FIRST INSTEAD OF MAIN FRAME
        java.awt.EventQueue.invokeLater(() -> {
            // Check if user is already logged in
            if (SessionManager.getUserId() == 0) {
                // No active session - show login page
                new Login_Page().setVisible(true);
            } else {
                // User already logged in - show main application
                new Main().setVisible(true);
            }
        });
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLayeredPane bg;
    // End of variables declaration//GEN-END:variables
}
