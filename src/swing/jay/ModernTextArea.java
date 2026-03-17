package swing.jay;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

/**
 * Modern text area with rounded corners and focus effects
 * @author 63999
 */
public class ModernTextArea extends JTextArea {
    
    private Color backgroundColor = Color.WHITE;
    private Color focusBackgroundColor = Color.WHITE;
    private Color borderColor = new Color(220, 220, 220);
    private Color focusBorderColor = new Color(66, 133, 244);
    private Color placeholderColor = new Color(150, 150, 150);
    private int cornerRadius = 8;
    private boolean isFocused = false;
    private int borderThickness = 1;
    private String placeholder = "";
    
    public ModernTextArea() {
        this("");
    }
    
    public ModernTextArea(String text) {
        super(text);
        init();
    }
    
    public ModernTextArea(int rows, int columns) {
        super(rows, columns);
        init();
    }
    
    public ModernTextArea(String text, int rows, int columns) {
        super(text, rows, columns);
        init();
    }
    
    private void init() {
        setOpaque(false);
        setFont(new Font("Segoe UI", Font.PLAIN, 14));
        setBorder(new EmptyBorder(12, 15, 12, 15));
        setForeground(new Color(50, 50, 50));
        setLineWrap(true);
        setWrapStyleWord(true);
        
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
        
        g2.dispose();
        super.paintComponent(g);
        
        // Draw placeholder text if area is empty and not focused
        if (getText().isEmpty() && !isFocused && !placeholder.isEmpty()) {
            Graphics2D g2p = (Graphics2D) g.create();
            g2p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2p.setColor(placeholderColor);
            g2p.setFont(getFont());
            g2p.drawString(placeholder, 15, 25);
            g2p.dispose();
        }
    }
    
    @Override
    protected void paintBorder(Graphics g) {
        // Don't paint default border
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
}