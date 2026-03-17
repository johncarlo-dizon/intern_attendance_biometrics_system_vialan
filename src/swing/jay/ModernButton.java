package swing.jay;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

/**
 * Modern custom button with rounded corners and hover effects
 * @author 63999
 */
public class ModernButton extends JButton {
    
    private Color backgroundColor = new Color(66, 133, 244); // Modern blue
    private Color hoverBackgroundColor = new Color(51, 103, 214);
    private Color pressedBackgroundColor = new Color(41, 98, 204);
    private Color textColor = Color.WHITE;
    private int cornerRadius = 8;
    private boolean isHovered = false;
    private boolean isPressed = false;
    
    public ModernButton() {
        this("");
    }
    
    public ModernButton(String text) {
        super(text);
        init();
    }
    
    private void init() {
        setOpaque(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setForeground(textColor);
        setFont(new Font("Segoe UI", Font.PLAIN, 14));
        setBorder(new EmptyBorder(10, 20, 10, 20));
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                isPressed = true;
                repaint();
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int width = getWidth();
        int height = getHeight();
        
        // Determine background color based on state
        Color currentBg = backgroundColor;
        if (!isEnabled()) {
            currentBg = new Color(200, 200, 200);
        } else if (isPressed) {
            currentBg = pressedBackgroundColor;
        } else if (isHovered) {
            currentBg = hoverBackgroundColor;
        }
        
        // Draw background
        g2.setColor(currentBg);
        g2.fill(new RoundRectangle2D.Float(0, 0, width, height, cornerRadius, cornerRadius));
        
        g2.dispose();
        super.paintComponent(g);
    }
    
    // Getters and Setters
    public Color getBackgroundColor() {
        return backgroundColor;
    }
    
    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
        repaint();
    }
    
    public Color getHoverBackgroundColor() {
        return hoverBackgroundColor;
    }
    
    public void setHoverBackgroundColor(Color hoverBackgroundColor) {
        this.hoverBackgroundColor = hoverBackgroundColor;
        repaint();
    }
    
    public Color getPressedBackgroundColor() {
        return pressedBackgroundColor;
    }
    
    public void setPressedBackgroundColor(Color pressedBackgroundColor) {
        this.pressedBackgroundColor = pressedBackgroundColor;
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
    
    public int getCornerRadius() {
        return cornerRadius;
    }
    
    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }
}