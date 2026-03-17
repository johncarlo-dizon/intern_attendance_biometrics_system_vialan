// JPANEL 
package swing;

import event.EventMenu;
import event.EventMenuSelected;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import model.ModelMenu;
import net.miginfocom.swing.MigLayout;

 
public class MenuItem extends javax.swing.JPanel {

    private float alpha;
    private ModelMenu menu;

    public ModelMenu getMenu() {
        return menu;
    }
    private boolean open;
    private EventMenuSelected eventSelected;
    private int index;
    
    private boolean selected = false;  // ADD THIS
    private MenuButton mainButton;      // ADD THIS
    
    // ... existing getters ...
    
    // ADD THESE METHODS
    public boolean isSelected() {
        return selected;
    }
    
    public void setSelected(boolean selected) {
        this.selected = selected;
        if (mainButton != null) {
            mainButton.setFont(mainButton.getFont().deriveFont(selected ? java.awt.Font.BOLD : java.awt.Font.PLAIN));
        }
        repaint();
    } 
    
 
    public void setAlpha(float alpha) {
        this.alpha = alpha;
    }

   

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public EventMenuSelected getEventSelected() {
        return eventSelected;
    }

    public void setEventSelected(EventMenuSelected eventSelected) {
        this.eventSelected = eventSelected;
    }

    public int getIndex() {
        return index;
    }

   

    
    
   public MenuItem(ModelMenu menu, EventMenu event, EventMenuSelected eventSelected, int index) {
    initComponents();
    this.menu = menu;
    this.eventSelected = eventSelected;
    this.index = index;
    setOpaque(false);
    setLayout(new MigLayout("wrap, fillx, insets 0", "[fill]", "[fill, 40!] 0 [fill, 35!]"));
    
    mainButton = new MenuButton(menu.getIcon(),"      " + menu.getMenuName());  // CHANGE THIS LINE - store it
    
    
    // OPEN AND CLOSE MAIN MENU
    mainButton.addActionListener(new ActionListener() {  // CHANGE firstitem to mainButton
        @Override
        public void actionPerformed(ActionEvent ae) {
                
        // OPEN CLOSE SUB MENU
            if(menu.getSubMenu().length > 0){
                System.out.println("GET SUB MENU");
                if(event.menuPressed(MenuItem.this, !open)){
                    open = !open;
                }
            }
            eventSelected.menuSelected(index, -1);
        }
    });
    
    add(mainButton);  // CHANGE firstitem to mainButton
    
    int subMenuIndex = -1;
    for(String st: menu.getSubMenu()){
         MenuButton item = new MenuButton(st);
         item.setIndex(++subMenuIndex);
         item.addActionListener(new ActionListener() {
             @Override
             public void actionPerformed(ActionEvent ae) {
                 eventSelected.menuSelected(index, item.getIndex());
             }
         });
         add(item);
    }
}

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

  
   @Override
protected void paintComponent(Graphics g) {
    int w = getWidth();
    int h = getPreferredSize().height;
    Graphics2D g2 =  (Graphics2D) g;
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(new Color(50, 47, 108)); // MAIN and SUB MENU COLOR WHEN SELECTED
    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
    g2.fillRect(0, 2, w, 38);
    g2.setComposite(AlphaComposite.SrcOver);
    g2.fillRect(0, 40, w, h - 40);
    
    // ADD THIS: Left accent bar for selected item
    if (selected) {
        g2.setColor(new Color(0, 255, 255)); // white accent color
        g2.fillRect(0, 2, 4, 38); // 4px wide vertical bar
    }
    
     // LINE DRAW BESIDE THE SUBMENU
    g2.setColor(new Color(100,100,100));
    g2.drawLine(30, 40, 30, h - 17);
    
    // ARROW DRAW
    for (int i = 0; i < menu.getSubMenu().length; i++){
        int y =  ((i+1) * 35 + 40) - 17;
        g2.drawLine(30, y, 38, y);
    }
    if (menu.getSubMenu().length > 0) {
        createArrowButton(g2);
    }
    super.paintComponent(g);
}
    
    private void createArrowButton(Graphics2D g2){
    int size = 4;
    int y = 19;
    int x = 205;
    
    g2.setColor(new Color(230,230,230));  // ARROW COLOR  
    float ay = alpha * size;
    float ay1 = (1f - alpha) * size;
    g2.drawLine(x, (int) (y + ay), x + 4, (int) (y + ay1));
    g2.drawLine(x + 4, (int) (y + ay1), x + 8, (int) (y + ay));
    }

    
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
