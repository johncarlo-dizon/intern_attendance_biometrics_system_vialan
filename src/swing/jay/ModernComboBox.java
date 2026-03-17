package swing.jay;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.ListCellRenderer;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/**
 * Modern combo box with rounded corners and custom styling
 * @author 63999
 */
public class ModernComboBox<E> extends JComboBox<E> {
    
    private Color backgroundColor = Color.WHITE;
    private Color focusBackgroundColor = Color.WHITE;
    private Color borderColor = new Color(220, 220, 220);
    private Color focusBorderColor = new Color(66, 133, 244);
    private Color arrowColor = new Color(100, 100, 100);
    private int cornerRadius = 8;
    private boolean isFocused = false;
    private int borderThickness = 1;
    
    public ModernComboBox() {
        super();
        init();
    }
    
    public ModernComboBox(E[] items) {
        super(items);
        init();
    }
    
    private void init() {
        setOpaque(false);
        setFont(new Font("Segoe UI", Font.PLAIN, 14));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setForeground(new Color(50, 50, 50));
        
        // Set custom UI
        setUI(new ModernComboBoxUI());
        
        // Set custom renderer
        setRenderer(new ModernComboBoxRenderer());
        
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
    
    // Custom UI for the combo box
    private class ModernComboBoxUI extends BasicComboBoxUI {
        
        @Override
        protected JButton createArrowButton() {
            return new ArrowButton();
        }
        
        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox) {
                @Override
                protected void configurePopup() {
                    super.configurePopup();
                    setBorder(new RoundedBorder());
                    setBackground(Color.WHITE);
                }
                
                @Override
                protected void configureList() {
                    super.configureList();
                    list.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                    list.setBackground(Color.WHITE);
                    list.setSelectionBackground(new Color(66, 133, 244, 30));
                    list.setSelectionForeground(new Color(33, 33, 33));
                }
            };
            return popup;
        }
        
      
        
        @Override
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            // SIMPLIFIED APPROACH: Just draw the text directly
            Object selectedItem = comboBox.getSelectedItem();
            
            if (selectedItem != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                
                // Draw the text directly
                g2.setFont(comboBox.getFont());
                g2.setColor(comboBox.getForeground());
                
                String text = selectedItem.toString();
                int x = bounds.x + 10;
                int y = bounds.y + ((bounds.height - g2.getFontMetrics().getHeight()) / 2) + g2.getFontMetrics().getAscent();
                
                g2.drawString(text, x, y);
                g2.dispose();
            }
        }
    }
    
    // Custom arrow button
    private class ArrowButton extends JButton {
        
        public ArrowButton() {
            setOpaque(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setPreferredSize(new Dimension(30, 30));
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int width = getWidth();
            int height = getHeight();
            
            // Draw arrow
            g2.setColor(arrowColor);
            int[] xPoints = {width / 2 - 4, width / 2 + 4, width / 2};
            int[] yPoints = {height / 2 - 2, height / 2 - 2, height / 2 + 3};
            g2.fillPolygon(xPoints, yPoints, 3);
            
            g2.dispose();
        }
    }
    
    // Custom renderer for items
    private class ModernComboBoxRenderer extends DefaultListCellRenderer {
        
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            label.setBorder(new EmptyBorder(8, 15, 8, 15));
            
            if (isSelected && index >= 0) {
                label.setBackground(new Color(66, 133, 244, 30));
                label.setForeground(new Color(33, 33, 33));
            } else {
                label.setBackground(Color.WHITE);
                label.setForeground(new Color(60, 60, 60));
            }
            
            // Make sure text is set
            if (value != null) {
                label.setText(value.toString());
            }
            
            return label;
        }
    }
    
    // Custom border for popup
    private class RoundedBorder extends javax.swing.border.AbstractBorder {
        
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            g2.setColor(borderColor);
            g2.setStroke(new java.awt.BasicStroke(1));
            g2.draw(new RoundRectangle2D.Float(x, y, width - 1, height - 1, 8, 8));
            
            g2.dispose();
        }
        
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(5, 5, 5, 5);
        }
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

    // 🔥 THIS FIXES YOUR PROBLEM
    super.paintComponent(g);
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
    
    public Color getArrowColor() {
        return arrowColor;
    }
    
    public void setArrowColor(Color arrowColor) {
        this.arrowColor = arrowColor;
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
}