package swing;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.ImageIcon;
import javax.swing.border.EmptyBorder;
import org.jdesktop.animation.timing.Animator;
import org.jdesktop.animation.timing.TimingTarget;
import org.jdesktop.animation.timing.TimingTargetAdapter;

public class LogoutButton extends JButton {
    
    // Properties for designer customization
    private String iconPath = "/icon/3.png";
    private String menuText = "Menu Item";
    private boolean isMainMenuItem = true;
    private boolean hasSubMenu = false;
    
    // Animation properties
    private Animator animator;
    private int targetSize;
    private float animatSize;
    private Point pressedPoint;
    private float alpha;
    private Color effectColor = new Color(255, 255, 255, 150);
    
    // Colors for customization
    private Color textColor = new Color(255, 255, 255);
    private Color backgroundColor = new Color(50, 47, 108);
    private Color rippleColor = new Color(255, 255, 255, 150);
    
    public LogoutButton() {
        super();
        init();
    }
    
    public LogoutButton(String text) {
        super(text);
        this.menuText = text;
        init();
    }
    
    public LogoutButton(Icon icon, String text) {
        super(text, icon);
        this.menuText = text;
        init();
    }
    
    private void init() {
        setText(menuText);
        setContentAreaFilled(false);
        setForeground(textColor);
        setHorizontalAlignment(JButton.LEFT);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setBorder(null);
        
        // Set appropriate border based on menu type
        if (isMainMenuItem) {
            setBorder(new EmptyBorder(1, 20, 1, 1));
            if (hasSubMenu) {
                setBorder(new EmptyBorder(1, 20, 1, 30)); // Extra space for arrow
            }
        } else {
            setBorder(new EmptyBorder(1, 50, 1, 1));
        }
        
        // Set icon if path is provided
        if (iconPath != null && !iconPath.isEmpty()) {
            try {
                ImageIcon icon = new ImageIcon(getClass().getResource(iconPath));
                setIcon(icon);
            } catch (Exception e) {
                // Icon not found, continue without icon
            }
        }
        
        // Add ripple effect animation
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent me) {
                targetSize = Math.max(getWidth(), getHeight()) * 2;
                animatSize = 0;
                pressedPoint = me.getPoint();
                alpha = 0.5f;
                if (animator != null && animator.isRunning()) {
                    animator.stop();
                }
                if (animator != null) {
                    animator.start();
                }
            }
        });
        
        // Setup animation timer
        TimingTarget target = new TimingTargetAdapter() {
            @Override
            public void timingEvent(float fraction) {
                if (fraction > 0.5f) {
                    alpha = 1 - fraction;
                }
                animatSize = fraction * targetSize;
                repaint();
            }
        };
        animator = new Animator(400, target);
        animator.setResolution(0);
    }
    
    @Override
    protected void paintComponent(Graphics grphcs) {
        Graphics2D g2 = (Graphics2D) grphcs;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Paint background if selected/hovered (simulating menu selection)
        if (getModel().isRollover() || getModel().isPressed() || getModel().isSelected()) {
            g2.setColor(backgroundColor);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        
        // Paint ripple effect
        if (pressedPoint != null) {
            g2.setColor(effectColor);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.fillOval((int) (pressedPoint.x - animatSize / 2), 
                       (int) (pressedPoint.y - animatSize / 2), 
                       (int) animatSize, (int) animatSize);
        }
        
        g2.setComposite(AlphaComposite.SrcOver);
        super.paintComponent(grphcs);
        
        // Draw arrow if has submenu
        if (hasSubMenu && isMainMenuItem) {
            drawArrow(g2);
        }
    }
    
    private void drawArrow(Graphics2D g2) {
        int size = 4;
        int y = getHeight() / 2;
        int x = getWidth() - 15; // Position from right
        
        g2.setColor(new Color(230, 230, 230)); // ARROW COLOR
        g2.drawLine(x, y - size, x + size, y);
        g2.drawLine(x + size, y, x, y + size);
    }
    
    // Getter and Setter methods for designer properties
    
    public String getIconPath() {
        return iconPath;
    }
    
    public void setIconPath(String iconPath) {
        this.iconPath = iconPath;
        if (iconPath != null && !iconPath.isEmpty()) {
            try {
                ImageIcon icon = new ImageIcon(getClass().getResource(iconPath));
                setIcon(icon);
            } catch (Exception e) {
                // Icon not found
            }
        }
        repaint();
    }
    
    public String getMenuText() {
        return menuText;
    }
    
    public void setMenuText(String menuText) {
        this.menuText = menuText;
        setText(menuText);
        repaint();
    }
    
    public boolean isIsMainMenuItem() {
        return isMainMenuItem;
    }
    
    public void setIsMainMenuItem(boolean isMainMenuItem) {
        this.isMainMenuItem = isMainMenuItem;
        if (isMainMenuItem) {
            setHorizontalAlignment(JButton.LEFT);
            if (hasSubMenu) {
                setBorder(new EmptyBorder(1, 20, 1, 30));
            } else {
                setBorder(new EmptyBorder(1, 20, 1, 1));
            }
        } else {
            setHorizontalAlignment(JButton.LEFT);
            setBorder(new EmptyBorder(1, 50, 1, 1));
        }
        repaint();
    }
    
    public boolean isHasSubMenu() {
        return hasSubMenu;
    }
    
    public void setHasSubMenu(boolean hasSubMenu) {
        this.hasSubMenu = hasSubMenu;
        this.setIsMainMenuItem(this.isMainMenuItem); // Update border
        repaint();
    }
    
    public Color getTextColor() {
        return textColor;
    }
    
    public void setTextColor(Color textColor) {
        this.textColor = textColor;
        setForeground(textColor);
        repaint();
    }
    
    public Color getBackgroundColor() {
        return backgroundColor;
    }
    
    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
        repaint();
    }
    
    public Color getRippleColor() {
        return rippleColor;
    }
    
    public void setRippleColor(Color rippleColor) {
        this.rippleColor = rippleColor;
        this.effectColor = rippleColor;
        repaint();
    }
}