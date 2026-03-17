package swing.outer_components;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

public class ModernButton extends JButton {
    private Color defaultColor = new Color(66, 133, 244);
    private Color hoverColor = new Color(51, 103, 214);
    private Color pressedColor = new Color(42, 86, 196);
    private boolean isCancelButton = false;
    
    public ModernButton() {
        super();
        initButton();
    }
    
    public ModernButton(String text) {
        super(text);
        initButton();
    }
    
    public ModernButton(String text, boolean isCancel) {
        super(text);
        this.isCancelButton = isCancel;
        if (isCancel) {
            defaultColor = new Color(108, 117, 125);
            hoverColor = new Color(90, 98, 104);
            pressedColor = new Color(73, 80, 87);
        }
        initButton();
    }
    
    private void initButton() {
        setFont(new Font("Segoe UI", Font.BOLD, 14));
        setForeground(Color.WHITE);
        setBackground(defaultColor);
        setBorder(new EmptyBorder(12, 30, 12, 30));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setFocusPainted(false);
        
        // Remove default border and set rounded corners
        setBorder(new RoundedBorder(25, defaultColor));
        
        // Add hover effects
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(hoverColor);
                setBorder(new RoundedBorder(25, hoverColor));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(defaultColor);
                setBorder(new RoundedBorder(25, defaultColor));
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                setBackground(pressedColor);
                setBorder(new RoundedBorder(25, pressedColor));
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                setBackground(hoverColor);
                setBorder(new RoundedBorder(25, hoverColor));
            }
        });
    }
    
    // Rounded border class
    private class RoundedBorder implements Border {
        private int radius;
        private Color color;
        
        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }
        
        public Insets getBorderInsets(Component c) {
            return new Insets(this.radius+2, this.radius+2, this.radius+2, this.radius+2);
        }
        
        public boolean isBorderOpaque() {
            return true;
        }
        
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width-1, height-1, radius, radius);
            g2.dispose();
        }
    }
}