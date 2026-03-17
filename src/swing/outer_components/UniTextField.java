package swing.outer_components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

public class UniTextField extends JTextField {
    private String floatingLabel;
    private Color accentColor = new Color(0, 122, 255);
    private Color backgroundColor = Color.WHITE;
    private Color borderColor = new Color(210, 213, 218);
    private Color labelColor = new Color(142, 142, 147);
    private Color textColor = new Color(28, 28, 30);
    private boolean isFocused = false;
    private int borderRadius = 8;
    private float underlinePosition = 0.0f;
    private Timer animationTimer;
    private Icon prefixIcon;
    private Icon suffixIcon;
    private boolean hasError = false;
    private int standardHeight = 52; // Standardized height
    
    public UniTextField() {
        this("", "Field Label");
    }
    
    public UniTextField(String text, String floatingLabel) {
        super(text);
        this.floatingLabel = floatingLabel;
        initComponents();
        setupAnimations();
    }
    
    private void initComponents() {
        setTransferHandler(new TransferHandler("text"));
        setDragEnabled(true);
        
        // Unified styling
        setOpaque(false);
        updateBorder();
        setForeground(textColor);
        setFont(new Font("Segoe UI", Font.PLAIN, 14));
        setSelectionColor(new Color(0, 122, 255, 60));
        setSelectedTextColor(textColor);
        setCaretColor(accentColor);
        
        // Set preferred size for consistency
        setPreferredSize(new Dimension(300, standardHeight));
        
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                isFocused = true;
                animateUnderline(true);
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                isFocused = false;
                animateUnderline(false);
            }
        });
        
        // Update border on text changes for floating label
        getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateAppearance(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateAppearance(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateAppearance(); }
            private void updateAppearance() {
                repaint();
            }
        });
    }
    
    private void updateBorder() {
        int leftPadding = (prefixIcon != null ? 40 : 16);
        int rightPadding = (suffixIcon != null ? 40 : 16);
        setBorder(new EmptyBorder(22, leftPadding, 10, rightPadding));
    }
    
    private void setupAnimations() {
        animationTimer = new Timer(16, e -> {
            if (isFocused && underlinePosition < 1.0f) {
                underlinePosition = Math.min(1.0f, underlinePosition + 0.1f);
                repaint();
            } else if (!isFocused && underlinePosition > 0.0f) {
                underlinePosition = Math.max(0.0f, underlinePosition - 0.1f);
                repaint();
            }
        });
        animationTimer.start();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        int width = getWidth();
        int height = getHeight();
        
        // Draw background
        g2.setColor(backgroundColor);
        g2.fill(new RoundRectangle2D.Float(0, 0, width, height, borderRadius, borderRadius));
        
        // Draw border - error state overrides focus
        Color borderPaintColor = hasError ? new Color(255, 59, 48) : 
                              (isFocused ? accentColor : borderColor);
        float borderAlpha = isFocused || hasError ? 1.0f : 0.8f;
        
        g2.setColor(new Color(borderPaintColor.getRed(), borderPaintColor.getGreen(), 
                              borderPaintColor.getBlue(), (int)(borderAlpha * 255)));
        g2.setStroke(new BasicStroke(hasError ? 1.5f : 1.2f));
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, width - 1, height - 1, borderRadius, borderRadius));
        
        // Draw animated underline if focused
        if (underlinePosition > 0 && isFocused && !hasError) {
            g2.setColor(accentColor);
            g2.setStroke(new BasicStroke(2.0f));
            int underlineWidth = (int)((width - 4) * underlinePosition);
            int underlineX = 2;
            g2.drawLine(underlineX, height - 2, underlineX + underlineWidth, height - 2);
        }
        
        // Draw floating label
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        Color currentLabelColor = hasError ? new Color(255, 59, 48) : 
                                 (isFocused ? accentColor : 
                                  new Color(labelColor.getRed(), labelColor.getGreen(), 
                                           labelColor.getBlue(), 180));
        g2.setColor(currentLabelColor);
        
        // Animate label position based on text content
        float labelY;
        if (getText().isEmpty() && !isFocused) {
            labelY = height / 2 + 4; // Center when empty and not focused
        } else {
            labelY = 18; // Top position when has text or focused
        }
        
        int labelX = (prefixIcon != null ? 40 : 16);
        g2.drawString(floatingLabel, labelX, labelY);
        
        // Draw prefix icon
        if (prefixIcon != null) {
            prefixIcon.paintIcon(this, g2, 12, (height - prefixIcon.getIconHeight()) / 2);
        }
        
        // Draw suffix icon
        if (suffixIcon != null) {
            suffixIcon.paintIcon(this, g2, width - suffixIcon.getIconWidth() - 12, 
                               (height - suffixIcon.getIconHeight()) / 2);
        }
        
        g2.dispose();
        
        // Paint text content
        super.paintComponent(g);
    }
    
    private void animateUnderline(boolean show) {
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.restart();
        }
    }
    
    // Public methods
    public void setPrefixIcon(Icon icon) {
        this.prefixIcon = icon;
        updateBorder();
        repaint();
    }
    
    public void setSuffixIcon(Icon icon) {
        this.suffixIcon = icon;
        updateBorder();
        repaint();
    }
    
    public void setError(boolean error) {
        this.hasError = error;
        repaint();
    }
    
    public boolean hasError() {
        return hasError;
    }
    
    public int getStandardHeight() {
        return standardHeight;
    }
    
    public void setStandardHeight(int height) {
        this.standardHeight = height;
        setPreferredSize(new Dimension(getPreferredSize().width, height));
        revalidate();
        repaint();
    }
    
    // Getters and setters
    public String getFloatingLabel() { return floatingLabel; }
    public void setFloatingLabel(String label) { 
        this.floatingLabel = label; 
        repaint(); 
    }
    
    public Color getAccentColor() { return accentColor; }
    public void setAccentColor(Color color) { 
        this.accentColor = color; 
        repaint(); 
    }
    
    public int getBorderRadius() { return borderRadius; }
    public void setBorderRadius(int radius) { 
        this.borderRadius = radius; 
        repaint(); 
    }
    
    @Override
    public String toString() {
        return "UniTextField[label=" + floatingLabel + ", text=" + getText() + "]";
    }
}