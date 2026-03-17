package swing.outer_components;
 

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import org.jdesktop.animation.timing.Animator;
import org.jdesktop.animation.timing.TimingTarget;
import org.jdesktop.animation.timing.TimingTargetAdapter;

public class ModernPillButton extends JButton {
    
    // Design properties
    private String iconPath = "";
    private String buttonText = "HUMAN RESOURCES";
    private Color backgroundColor = Color.WHITE;
    private Color textColor = new Color(40, 40, 40);
    private Color shadowColor = new Color(0, 0, 0, 25);
    private Color hoverColor = new Color(245, 245, 245);
    private Color borderColor = new Color(230, 230, 230);
    
    // Animation properties
    private Animator animator;
    private float animatSize = 0;
    private Point pressedPoint;
    private float alpha = 0;
    private int targetSize = 0;
    
    // Geometry
    private int cornerRadius = 50; // Pill shape
    private int shadowBlur = 15;
    private int shadowOffset = 3;
    
    // Typography
    private Font customFont;
    private float letterSpacing = 0.05f; // 5% letter spacing
    
    // Icon
    private ImageIcon customIcon;
    private int iconSize = 20;
    private Color iconColor = new Color(60, 60, 60);
    
    public ModernPillButton() {
        super();
        init();
    }
    
    public ModernPillButton(String text) {
        super(text);
        this.buttonText = text;
        init();
    }
    
    public ModernPillButton(Icon icon, String text) {
        super(text, icon);
        this.buttonText = text;
        if (icon instanceof ImageIcon) {
            this.customIcon = (ImageIcon) icon;
        }
        init();
    }
    
    private void init() {
        setText(buttonText);
        setContentAreaFilled(false);
        setForeground(textColor);
        setHorizontalAlignment(JButton.LEFT);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setBorder(new EmptyBorder(15, 25, 15, 25));
        
        // Set font with letter spacing
        try {
            customFont = getFont().deriveFont(Font.BOLD, 11f);
        } catch (Exception e) {
            customFont = new Font("Segoe UI", Font.BOLD, 11);
        }
        setFont(customFont);
        
        // Ripple effect animation
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent me) {
                targetSize = Math.max(getWidth(), getHeight()) * 2;
                animatSize = 0;
                pressedPoint = me.getPoint();
                alpha = 0.3f;
                if (animator != null && animator.isRunning()) {
                    animator.stop();
                }
                if (animator != null) {
                    animator.start();
                }
            }
        });
        
        // Hover effect
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
            }
        });
        
        // Setup animation timer for ripple
        TimingTarget target = new TimingTargetAdapter() {
            @Override
            public void timingEvent(float fraction) {
                if (fraction > 0.5f) {
                    alpha = 0.3f * (1 - fraction);
                }
                animatSize = fraction * targetSize;
                repaint();
            }
        };
        animator = new Animator(500, target);
        animator.setResolution(0);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        int width = getWidth();
        int height = getHeight();
        
        // Draw soft shadow
        drawShadow(g2, width, height);
        
        // Draw pill-shaped background
        drawBackground(g2, width, height);
        
        // Draw ripple effect
        drawRippleEffect(g2);
        
        // Draw icon and text
        drawContent(g2, width, height);
    }
    
    private void drawShadow(Graphics2D g2, int width, int height) {
        // Create blurred shadow effect
        for (int i = 0; i < shadowBlur; i++) {
            float opacity = (shadowColor.getAlpha() / 255f) * (1f - (i / (float) shadowBlur)) * 0.5f;
            g2.setColor(new Color(shadowColor.getRed(), shadowColor.getGreen(), 
                                 shadowColor.getBlue(), (int)(opacity * 255)));
            
            int offset = shadowOffset + i;
            RoundRectangle2D shadow = new RoundRectangle2D.Float(
                offset, offset, 
                width - 2 * offset, 
                height - 2 * offset, 
                cornerRadius, cornerRadius
            );
            g2.fill(shadow);
        }
    }
    
    private void drawBackground(Graphics2D g2, int width, int height) {
        // Determine background color based on state
        Color bgColor = backgroundColor;
        if (getModel().isRollover() || getModel().isPressed()) {
            bgColor = hoverColor;
        }
        
        // Draw pill-shaped background
        g2.setColor(bgColor);
        RoundRectangle2D background = new RoundRectangle2D.Float(
            0, 0, width, height, cornerRadius, cornerRadius
        );
        g2.fill(background);
        
        // Draw subtle border
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(1f));
        g2.draw(background);
    }
    
    private void drawRippleEffect(Graphics2D g2) {
        if (pressedPoint != null && alpha > 0) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(new Color(200, 200, 200, 150));
            Ellipse2D ripple = new Ellipse2D.Float(
                pressedPoint.x - animatSize / 2,
                pressedPoint.y - animatSize / 2,
                animatSize, animatSize
            );
            g2.fill(ripple);
            g2.setComposite(AlphaComposite.SrcOver);
        }
    }
    
   private void drawContent(Graphics2D g2, int width, int height) {
    // 1. Setup Font & Anti-aliasing
    g2.setFont(customFont);
    FontMetrics fm = g2.getFontMetrics();
    
    // 2. Icon Handling
    int currentX = 30; // Left padding
    if (customIcon != null) {
        int iconY = (height - iconSize) / 2;
        // Draw icon with smooth scaling
        g2.drawImage(createLineArtIcon(customIcon.getImage()), currentX, iconY, iconSize, iconSize, null);
        currentX += iconSize + 20; // Space between icon and text
    }

    // 3. Text with Tracking (Letter Spacing)
    String text = getText().toUpperCase(); // Keep it clean with All Caps
    g2.setColor(textColor);
    int textY = (height - fm.getHeight()) / 2 + fm.getAscent();

    for (int i = 0; i < text.length(); i++) {
        String c = String.valueOf(text.charAt(i));
        g2.drawString(c, currentX, textY);
        // Calculate spacing: char width + (spacing factor * font size)
        currentX += fm.stringWidth(c) + (int)(fm.getFont().getSize() * letterSpacing);
    }
}
    
    private Image getIconImage() {
        if (customIcon != null) {
            return customIcon.getImage();
        } else if (iconPath != null && !iconPath.isEmpty()) {
            try {
                ImageIcon icon = new ImageIcon(getClass().getResource(iconPath));
                customIcon = icon;
                return icon.getImage();
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }
    
    private BufferedImage createLineArtIcon(Image original) {
        // Create a monochromatic version of the icon
        BufferedImage buffered = new BufferedImage(
            original.getWidth(null), 
            original.getHeight(null), 
            BufferedImage.TYPE_INT_ARGB
        );
        
        Graphics2D g2d = buffered.createGraphics();
        g2d.drawImage(original, 0, 0, null);
        g2d.dispose();
        
        // Convert to line art (simple monochromatic)
        BufferedImage lineArt = new BufferedImage(
            buffered.getWidth(), 
            buffered.getHeight(), 
            BufferedImage.TYPE_INT_ARGB
        );
        
        for (int y = 0; y < buffered.getHeight(); y++) {
            for (int x = 0; x < buffered.getWidth(); x++) {
                int rgb = buffered.getRGB(x, y);
                int alpha = (rgb >> 24) & 0xFF;
                
                if (alpha > 0) {
                    // Convert to icon color
                    lineArt.setRGB(x, y, iconColor.getRGB());
                }
            }
        }
        
        return lineArt;
    }
    
    @Override
    public Dimension getPreferredSize() {
        Dimension size = super.getPreferredSize();
        // Ensure minimum size for pill shape
        size.height = Math.max(size.height, 45);
        return size;
    }
    
    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }
    
    // Property getters and setters for designer
    
    public String getIconPath() {
        return iconPath;
    }
    
    public void setIconPath(String iconPath) {
        this.iconPath = iconPath;
        this.customIcon = null; // Reset custom icon
        repaint();
    }
    
    public String getButtonText() {
        return buttonText;
    }
    
    public void setButtonText(String buttonText) {
        this.buttonText = buttonText;
        setText(buttonText);
        repaint();
    }
    
    public Color getBackgroundColor() {
        return backgroundColor;
    }
    
    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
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
    
    public Color getShadowColor() {
        return shadowColor;
    }
    
    public void setShadowColor(Color shadowColor) {
        this.shadowColor = shadowColor;
        repaint();
    }
    
    public Color getHoverColor() {
        return hoverColor;
    }
    
    public void setHoverColor(Color hoverColor) {
        this.hoverColor = hoverColor;
        repaint();
    }
    
    public Color getBorderColor() {
        return borderColor;
    }
    
    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }
    
    public int getCornerRadius() {
        return cornerRadius;
    }
    
    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = Math.max(0, cornerRadius);
        repaint();
    }
    
    public int getShadowBlur() {
        return shadowBlur;
    }
    
    public void setShadowBlur(int shadowBlur) {
        this.shadowBlur = Math.max(0, shadowBlur);
        repaint();
    }
    
    public int getShadowOffset() {
        return shadowOffset;
    }
    
    public void setShadowOffset(int shadowOffset) {
        this.shadowOffset = Math.max(0, shadowOffset);
        repaint();
    }
    
    public float getLetterSpacing() {
        return letterSpacing;
    }
    
    public void setLetterSpacing(float letterSpacing) {
        this.letterSpacing = Math.max(0, letterSpacing);
        repaint();
    }
    
    public int getIconSize() {
        return iconSize;
    }
    
    public void setIconSize(int iconSize) {
        this.iconSize = Math.max(8, iconSize);
        repaint();
    }
    
    public Color getIconColor() {
        return iconColor;
    }
    
    public void setIconColor(Color iconColor) {
        this.iconColor = iconColor;
        repaint();
    }
    
    public void setCustomIcon(ImageIcon icon) {
        this.customIcon = icon;
        repaint();
    }
    
    public ImageIcon getCustomIcon() {
        return customIcon;
    }
    
    // Convenience method to create human resources icon programmatically
    public static ImageIcon createHumanResourcesIcon(int size, Color color) {
        BufferedImage icon = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = icon.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw simple person with nodes icon
        g2.setColor(color);
        
        // Head (circle)
        int headSize = size / 3;
        g2.fillOval((size - headSize) / 2, size / 6, headSize, headSize);
        
        // Body (line)
        g2.setStroke(new BasicStroke(2f));
        int bodyY = size / 6 + headSize;
        g2.drawLine(size / 2, bodyY, size / 2, bodyY + headSize);
        
        // Arms
        g2.drawLine(size / 2, bodyY + headSize / 3, size / 4, bodyY + headSize / 2);
        g2.drawLine(size / 2, bodyY + headSize / 3, 3 * size / 4, bodyY + headSize / 2);
        
        // Data nodes (small circles around)
        int nodeSize = size / 6;
        g2.fillOval(size / 4 - nodeSize/2, size / 3, nodeSize, nodeSize);
        g2.fillOval(3 * size / 4 - nodeSize/2, size / 3, nodeSize, nodeSize);
        g2.fillOval(size / 2 - nodeSize/2, 2 * size / 3, nodeSize, nodeSize);
        
        g2.dispose();
        return new ImageIcon(icon);
    }
}