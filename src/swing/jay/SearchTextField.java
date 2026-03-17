package swing.jay;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Modern search text field with rounded corners, search icon, and placeholder
 * @author 63999
 */
public class SearchTextField extends JTextField {
    
    private Color backgroundColor = Color.WHITE;
    private Color focusBackgroundColor = Color.WHITE;
    private Color borderColor = new Color(220, 220, 220);
    private Color focusBorderColor = new Color(66, 133, 244);
    private Color placeholderColor = new Color(150, 150, 150);
    private int cornerRadius = 20;
    private boolean isFocused = false;
    private int borderThickness = 1;
    private String placeholder = "Search...";
    private boolean showSearchIcon = true;
    
    public SearchTextField() {
        this("");
    }
    
    public SearchTextField(String placeholder) {
        super();
        this.placeholder = placeholder;
        init();
    }
    
    private void init() {
        setOpaque(false);
        setFont(new Font("Segoe UI", Font.PLAIN, 14));
        // Extra left padding for search icon
        setBorder(new EmptyBorder(10, showSearchIcon ? 40 : 15, 10, 15));
        setForeground(new Color(50, 50, 50));
        
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                isFocused = true;
                repaint();
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                isFocused = false;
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
        
        // Draw background
        g2.setColor(isFocused ? focusBackgroundColor : backgroundColor);
        g2.fill(new RoundRectangle2D.Float(0, 0, width, height, cornerRadius, cornerRadius));
        
        // Draw border
        g2.setColor(isFocused ? focusBorderColor : borderColor);
        g2.setStroke(new java.awt.BasicStroke(borderThickness));
        g2.draw(new RoundRectangle2D.Float(
            borderThickness / 2f, 
            borderThickness / 2f, 
            width - borderThickness, 
            height - borderThickness, 
            cornerRadius, 
            cornerRadius
        ));
        
        // Draw search icon
        if (showSearchIcon) {
            drawSearchIcon(g2, height);
        }
        
        g2.dispose();
        super.paintComponent(g);
        
        // Draw placeholder text if field is empty and not focused
        if (getText().isEmpty() && !isFocused) {
            Graphics2D g2p = (Graphics2D) g.create();
            g2p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2p.setColor(placeholderColor);
            g2p.setFont(getFont());
            int x = showSearchIcon ? 40 : 15;
            int y = (height + g2p.getFontMetrics().getAscent() - g2p.getFontMetrics().getDescent()) / 2;
            g2p.drawString(placeholder, x, y);
            g2p.dispose();
        }
    }
    
    private void drawSearchIcon(Graphics2D g2, int height) {
        g2.setColor(new Color(120, 120, 120));
        g2.setStroke(new java.awt.BasicStroke(2));
        
        int centerY = height / 2;
        int iconSize = 14;
        int iconX = 15;
        
        // Draw circle (magnifying glass)
        g2.drawOval(iconX, centerY - iconSize / 2, iconSize, iconSize);
        
        // Draw handle
        int handleStartX = iconX + iconSize;
        int handleStartY = centerY + iconSize / 2;
        int handleEndX = handleStartX + 4;
        int handleEndY = handleStartY + 4;
        g2.drawLine(handleStartX, handleStartY, handleEndX, handleEndY);
    }
    
    // Getters and Setters
    public Color getBackgroundColor() {
        return backgroundColor;
    }
    
    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
        repaint();
    }
    
    public Color getFocusBackgroundColor() {
        return focusBackgroundColor;
    }
    
    public void setFocusBackgroundColor(Color focusBackgroundColor) {
        this.focusBackgroundColor = focusBackgroundColor;
        repaint();
    }
    
    public Color getBorderColor() {
        return borderColor;
    }
    
    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }
    
    public Color getFocusBorderColor() {
        return focusBorderColor;
    }
    
    public void setFocusBorderColor(Color focusBorderColor) {
        this.focusBorderColor = focusBorderColor;
        repaint();
    }
    
    public Color getPlaceholderColor() {
        return placeholderColor;
    }
    
    public void setPlaceholderColor(Color placeholderColor) {
        this.placeholderColor = placeholderColor;
        repaint();
    }
    
    public int getCornerRadius() {
        return cornerRadius;
    }
    
    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }
    
    public int getBorderThickness() {
        return borderThickness;
    }
    
    public void setBorderThickness(int borderThickness) {
        this.borderThickness = borderThickness;
        repaint();
    }
    
    public String getPlaceholder() {
        return placeholder;
    }
    
    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }
    
    public boolean isShowSearchIcon() {
        return showSearchIcon;
    }
    
    public void setShowSearchIcon(boolean showSearchIcon) {
        this.showSearchIcon = showSearchIcon;
        setBorder(new EmptyBorder(10, showSearchIcon ? 40 : 15, 10, 15));
        repaint();
    }
}