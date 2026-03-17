package swing.buttons;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import org.jdesktop.animation.timing.Animator;
import org.jdesktop.animation.timing.TimingTarget;
import org.jdesktop.animation.timing.TimingTargetAdapter;

public class MainButton extends JButton {
    
    private Animator animator;
    private int targetSize;
    private float animatSize;
    private Point pressedPoint;
    private float alpha;
    private Color rippleColor = new Color(255, 255, 255, 100);
    private Color backgroundColor;
    private Color hoverColor;
    private Color textColor = Color.WHITE;
    private int borderRadius = 15; // Not too rounded
    
    // Shadow properties
    private boolean shadowEnabled = true;
    private int shadowSize = 6;
    private Color shadowColor = new Color(0, 0, 0, 50);
    
    public MainButton() {
        this("Button");
    }
    
    public MainButton(String text) {
        super(text);
        init();
    }
    
    private void init() {
        setBackgroundColor(new Color(41, 128, 185)); // Default blue color
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorder(new EmptyBorder(20, 40, 20, 40)); // Big padding for large button
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Set big font
        setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        // Mouse listeners for hover effect
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent me) {
                startRippleEffect(me.getPoint());
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(hoverColor);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(backgroundColor);
            }
        });
        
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
        
        animator = new Animator(500, target);
        animator.setResolution(0);
    }
    
    private void startRippleEffect(Point point) {
        targetSize = Math.max(getWidth(), getHeight()) * 2;
        animatSize = 0;
        pressedPoint = point;
        alpha = 0.7f;
        
        if (animator.isRunning()) {
            animator.stop();
        }
        animator.start();
    }
    
    @Override
    public Dimension getPreferredSize() {
        Dimension dim = super.getPreferredSize();
        // Make the button bigger
        dim.width = Math.max(dim.width, 200);
        dim.height = Math.max(dim.height, 60);
        return dim;
    }
    
    @Override
    protected void paintComponent(Graphics grphcs) {
        int width = getWidth();
        int height = getHeight();
        
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw shadow if enabled
        if (shadowEnabled) {
            g2.setColor(shadowColor);
            g2.fillRoundRect(shadowSize, shadowSize, 
                           width - shadowSize * 2, 
                           height - shadowSize * 2, 
                           borderRadius, borderRadius);
        }
        
        // Draw background
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, width - shadowSize, height - shadowSize, 
                        borderRadius, borderRadius);
        
        // Draw ripple effect
        if (pressedPoint != null) {
            g2.setColor(rippleColor);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_ATOP, alpha));
            g2.fillOval((int) (pressedPoint.x - animatSize / 2), 
                       (int) (pressedPoint.y - animatSize / 2), 
                       (int) animatSize, (int) animatSize);
        }
        
        g2.dispose();
        grphcs.drawImage(img, 0, 0, null);
        
        // Draw text
        super.paintComponent(grphcs);
    }
    
    // Getters and Setters
    public Color getRippleColor() {
        return rippleColor;
    }
    
    public void setRippleColor(Color rippleColor) {
        this.rippleColor = rippleColor;
    }
    
    public Color getBackgroundColor() {
        return backgroundColor;
    }
    
    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
        this.hoverColor = backgroundColor.darker();
        setBackground(backgroundColor);
    }
    
    public Color getTextColor() {
        return textColor;
    }
    
    public void setTextColor(Color textColor) {
        this.textColor = textColor;
        setForeground(textColor);
    }
    
    public int getBorderRadius() {
        return borderRadius;
    }
    
    public void setBorderRadius(int borderRadius) {
        this.borderRadius = Math.max(0, borderRadius);
        repaint();
    }
    
    public boolean isShadowEnabled() {
        return shadowEnabled;
    }
    
    public void setShadowEnabled(boolean shadowEnabled) {
        this.shadowEnabled = shadowEnabled;
        repaint();
    }
    
    public int getShadowSize() {
        return shadowSize;
    }
    
    public void setShadowSize(int shadowSize) {
        this.shadowSize = Math.max(0, shadowSize);
        repaint();
    }
    
    public Color getShadowColor() {
        return shadowColor;
    }
    
    public void setShadowColor(Color shadowColor) {
        this.shadowColor = shadowColor;
        repaint();
    }
}