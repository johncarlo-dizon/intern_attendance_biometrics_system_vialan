/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package swing.jay;

/**
 *
 * @author 63999
 */
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

public class CustomPanel extends JPanel {
    
    private Color backgroundColor = Color.WHITE;
    private int cornerRadius = 20;
    private boolean shadowEnabled = true;
    private int shadowSpread = 15;
    private int shadowOffsetY = 2;
    
    public CustomPanel() {
        init();
    }
    
    private void init() {
        setOpaque(false);
    }
    
   @Override
protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    int width = getWidth();
    int height = getHeight();

    // Draw background FULL SIZE (no border effect)
    g2.setColor(backgroundColor);
    g2.fill(new RoundRectangle2D.Float(
        0,
        0,
        width,
        height,
        cornerRadius,
        cornerRadius
    ));

    g2.dispose();
}

    
    // Getters and Setters
    public Color getBackgroundColor() {
        return backgroundColor;
    }
    
    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
        repaint();
    }
    
    public int getCornerRadius() {
        return cornerRadius;
    }
    
    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }
    
    public boolean isShadowEnabled() {
        return shadowEnabled;
    }
    
    public void setShadowEnabled(boolean shadowEnabled) {
        this.shadowEnabled = shadowEnabled;
        repaint();
    }
    
    public int getShadowSpread() {
        return shadowSpread;
    }
    
    public void setShadowSpread(int shadowSpread) {
        this.shadowSpread = shadowSpread;
        repaint();
    }
    
    public int getShadowOffsetY() {
        return shadowOffsetY;
    }
    
    public void setShadowOffsetY(int shadowOffsetY) {
        this.shadowOffsetY = shadowOffsetY;
        repaint();
    }
}