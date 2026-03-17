package component;

import com.raven.swing.scrollbar.ScrollBarCustom;
import event.EventMenu;
import event.EventMenuSelected;
import event.EventShowPopupMenu;
import java.awt.Color;
import java.awt.Component;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import model.ModelMenu;
import net.miginfocom.swing.MigLayout;
import swing.MenuAnimation;
import swing.MenuItem;
import frame.Login_Page;
import frame.SessionManager;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public class Menu extends javax.swing.JPanel {

    public void addEvent(EventMenuSelected event) {
        this.event = event;
    }

    public void setEnableMenu(boolean enableMenu) {
        this.enableMenu = enableMenu;
    }

    public void setShowMenu(boolean showMenu) {
        this.showMenu = showMenu;
    }

    public boolean isShowMenu() {
        return showMenu;
    }
    
    public void addEvenShowPopup(EventShowPopupMenu evenShowPopup) {
        this.evenShowPopup = evenShowPopup;
    }

    private final MigLayout layout;
    private EventMenuSelected event;
    private EventShowPopupMenu evenShowPopup;
    private boolean enableMenu = true;
    private boolean showMenu = true;
    private MenuItem currentSelectedItem = null; 
    public Menu() {
        initComponents();
        setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setVerticalScrollBar(new ScrollBarCustom());
        sp.setBorder(null);              // remove main border
        sp.setViewportBorder(null);      // remove viewport border (optional but recommended)

        layout = new MigLayout("wrap, fillx, insets 0", "fill", "[]0[]");
        panel.setLayout(layout);
    }
    
    // ADD THIS METHOD anywhere in the Menu class (before initComponents is fine)
    public void setSelectedMenu(int index) {
        // Deselect previous
        if (currentSelectedItem != null) {
            currentSelectedItem.setSelected(false);
        }

        // Select new
        if (index >= 0 && index < panel.getComponentCount()) {
            currentSelectedItem = (MenuItem) panel.getComponent(index);
            currentSelectedItem.setSelected(true);
        }
    }
    
    public void initMenuItem(){
        addMenu(new ModelMenu(new ImageIcon(getClass().getResource("/icon/6.png")), "Intern Management"));
        addMenu(new ModelMenu(new ImageIcon(getClass().getResource("/icon/8.png")), "Attendance Management"));
        addMenu(new ModelMenu(new ImageIcon(getClass().getResource("/icon/3.png")), "Compute Attendance")); 
//        addMenu(new ModelMenu(new ImageIcon(getClass().getResource("/icon/5.png")), "User Management")); 
      //  addMenu(new ModelMenu(new ImageIcon(getClass().getResource("/icon/12.png")), "Reports"));
        addMenu(new ModelMenu(new ImageIcon(getClass().getResource("/icon/7.png")), "System Settings", "Work Schedule", "User Management"));
    }
    
    private void addMenu(ModelMenu menu){
        panel.add(new MenuItem(menu, getEventMenu(), event, panel.getComponentCount()),"h 40!");
    }
    
    // OPEN CLOSE SUB MENU
    private EventMenu getEventMenu(){
        return new EventMenu() {
            @Override
            public boolean menuPressed(Component com, boolean open) {
                if(enableMenu){
                    if (showMenu) {
                        // OPEN AND CLOSE MAIN MENU
                        if (open) {
                            new MenuAnimation(layout, com).openMenu();
                        }else{
                            new MenuAnimation(layout, com).closeMenu();
                        }
                        return true;
                    }else{
                        // SIDEBAR POP UP DIALOG
                        evenShowPopup.showPopup(com);
                    }
                }
                return false;
            }
        };
    }
    
    // WILL HIDE MENU WHEN COLLAPSE
    public void hideallMenu(){
        for (Component com : panel.getComponents()){
            MenuItem item = (MenuItem) com;
            if (item.isOpen()) {
                new MenuAnimation(layout, com, 500).closeMenu();
                item.setOpen(false);
            }
        }
    }
    
    // MOVE THE PANEL USING LOGO
    private int x;
    private int y;
    public void initMoving(JFrame fram){
        panelMoving.addMouseListener(new MouseAdapter() {         
            @Override
            public void mousePressed(MouseEvent e) {
                x = e.getX();
                y = e.getY();
            }  
        });
        
        panelMoving.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                fram.setLocation(e.getXOnScreen() - x, e.getYOnScreen() - y);
            }
        });
    }

 
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        sp = new javax.swing.JScrollPane();
        panel = new javax.swing.JPanel();
        panelMoving = new component.Profile();
        jPanel1 = new javax.swing.JPanel();
        logoutButton1 = new swing.LogoutButton();

        sp.setBorder(null);
        sp.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setOpaque(false);

        panel.setOpaque(false);

        javax.swing.GroupLayout panelLayout = new javax.swing.GroupLayout(panel);
        panel.setLayout(panelLayout);
        panelLayout.setHorizontalGroup(
            panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 230, Short.MAX_VALUE)
        );
        panelLayout.setVerticalGroup(
            panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 561, Short.MAX_VALUE)
        );

        sp.setViewportView(panel);

        jPanel1.setOpaque(false);

        logoutButton1.setText("    Logout");
        logoutButton1.addActionListener(this::logoutButton1ActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(logoutButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(logoutButton1, javax.swing.GroupLayout.DEFAULT_SIZE, 44, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(sp)
            .addComponent(panelMoving, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(panelMoving, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(sp, javax.swing.GroupLayout.PREFERRED_SIZE, 499, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void logoutButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_logoutButton1ActionPerformed
        // TODO add your handling code here:
         int confirm = JOptionPane.showConfirmDialog(
            SwingUtilities.getWindowAncestor(this), 
            "Are you sure you want to logout?", 
            "Confirm Logout", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Clear session
            SessionManager.clearSession();
            
            // Close main window
            javax.swing.SwingUtilities.getWindowAncestor(this).dispose();
            
            // Show login page
            Login_Page loginPage = new Login_Page();
            loginPage.setVisible(true);
        }
    }//GEN-LAST:event_logoutButton1ActionPerformed

    
    
    //SIDEBAR UI DESIGN
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        GradientPaint gra = new GradientPaint(
            0, 0, new Color(15, 32, 39),
            getWidth(), 0, new Color(32, 58, 67)
        );
        g2.setPaint(gra);
        g2.fillRect(0, 0, getWidth(), getHeight());
        super.paintComponent(g);
    }

    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel jPanel1;
    private swing.LogoutButton logoutButton1;
    private javax.swing.JPanel panel;
    private component.Profile panelMoving;
    private javax.swing.JScrollPane sp;
    // End of variables declaration//GEN-END:variables
}
