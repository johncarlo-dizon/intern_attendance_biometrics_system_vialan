package swing.outer_components;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.Serializable;

public class CustomMainButton extends JButton implements Serializable {
    private Color bgColor = Color.WHITE;
    private Color hoverBgColor = new Color(245, 248, 252);
    private Color pressedBgColor = new Color(235, 240, 248);
    private Color iconBgColor = new Color(220, 230, 255);
    private Color iconColor = new Color(80, 100, 200);
    private Color textColor = new Color(20, 20, 20);
    private Color borderColor = new Color(200, 210, 230);
    private boolean isHovered = false;
    private boolean isPressed = false;
    private ImageIcon customIcon = null;
    
    public CustomMainButton() {
        this("HUMAN RESOURCES");
    }
    
    public CustomMainButton(String text) {
        super(text);
        initButton();
    }
    
    private void initButton() {
        setFont(new Font("Arial", Font.BOLD, 14));
        setForeground(textColor);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(280, 70));
        setMinimumSize(new Dimension(200, 60));
        setMaximumSize(new Dimension(400, 80));
        
        // Add mouse listeners for hover and pressed effects
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                isPressed = false;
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
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        
        // Define padding
        int leftPadding = 10;
        int topPadding = 5;
        int bottomPadding = 5;

        // Determine current background color based on state
        Color currentBg = bgColor;
        if (isPressed) {
            currentBg = pressedBgColor;
        } else if (isHovered) {
            currentBg = hoverBgColor;
        }

        // Draw shadow if hovered or pressed
        if (isHovered || isPressed) {
            g2.setColor(new Color(0, 0, 0, 15));
            g2.fill(new RoundRectangle2D.Float(
                leftPadding + 2, topPadding + 2, 
                width - leftPadding - 4, height - topPadding - bottomPadding - 4, 
                30, 30
            ));
        }

        // Draw main background with padding
        g2.setColor(currentBg);
        g2.fill(new RoundRectangle2D.Float(
            leftPadding, topPadding, 
            width - leftPadding, height - topPadding - bottomPadding, 
            30, 30
        ));

        // Draw border
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new RoundRectangle2D.Float(
            leftPadding + 0.75f, topPadding + 0.75f, 
            width - leftPadding - 1.5f, height - topPadding - bottomPadding - 1.5f, 
            30, 30
        ));

        // Draw icon circle background
        int iconSize = 40;
        int iconX = leftPadding + 10;
        int iconY = topPadding + (height - topPadding - bottomPadding - iconSize) / 2;
        g2.setColor(iconBgColor);
        g2.fillOval(iconX, iconY, iconSize, iconSize);

        // Draw icon - either custom image or default HR icon
        if (customIcon != null) {
            // Draw custom icon
            Image img = customIcon.getImage();
            int imgSize = 30;
            int imgX = iconX + (iconSize - imgSize) / 2;
            int imgY = iconY + (iconSize - imgSize) / 2;
            g2.drawImage(img, imgX, imgY, imgSize, imgSize, null);
        } else {
            // Draw default HR icon (person with badge)
            g2.setColor(iconColor);
            g2.setStroke(new BasicStroke(2f));
            
            int centerX = iconX + iconSize / 2;
            int centerY = iconY + iconSize / 2 - 3;
            
            // Head
            g2.drawOval(centerX - 5, centerY - 8, 10, 10);
            
            // Body
            g2.drawArc(centerX - 8, centerY + 3, 16, 12, 0, -180);
            
            // Badge/ID card
            g2.setColor(new Color(100, 150, 255));
            int[] xPoints = {centerX, centerX + 4, centerX, centerX - 4};
            int[] yPoints = {centerY + 8, centerY + 11, centerY + 16, centerY + 11};
            g2.fillPolygon(xPoints, yPoints, 4);
        }

        // Draw text
        g2.setColor(textColor);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int textX = iconX + iconSize + 15;
        int textY = topPadding + (height - topPadding - bottomPadding + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(getText(), textX, textY);

        g2.dispose();
    }
    
    @Override
    protected void paintBorder(Graphics g) {
        // Border is painted in paintComponent
    }
    
    // Getters and setters for customization
    public Color getBgColor() {
        return bgColor;
    }
    
    public void setBgColor(Color bgColor) {
        this.bgColor = bgColor;
        repaint();
    }
    
    public Color getIconBgColor() {
        return iconBgColor;
    }
    
    public void setIconBgColor(Color iconBgColor) {
        this.iconBgColor = iconBgColor;
        repaint();
    }
    
    public Color getIconColor() {
        return iconColor;
    }
    
    public void setIconColor(Color iconColor) {
        this.iconColor = iconColor;
        repaint();
    }
    
    public Color getTextColor() {
        return textColor;
    }
    
    public void setTextColor(Color textColor) {
        this.textColor = textColor;
        setForeground(textColor);
    }
    
    public Color getBorderColor() {
        return borderColor;
    }
    
    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }
    
    // Custom icon support
    @Override
    public void setIcon(Icon icon) {
        if (icon instanceof ImageIcon) {
            this.customIcon = (ImageIcon) icon;
        }
        repaint();
    }
    
    @Override
    public Icon getIcon() {
        return customIcon;
    }
    
    public void setCustomIcon(ImageIcon icon) {
        this.customIcon = icon;
        repaint();
    }
    
    public ImageIcon getCustomIcon() {
        return customIcon;
    }
}