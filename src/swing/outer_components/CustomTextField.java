package swing.outer_components;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class CustomTextField extends JTextField {
    private String placeholder;
    private Color placeholderColor = Color.GRAY;
    private Color normalColor;
    private boolean showingPlaceholder;
    
    public CustomTextField() {
        this("");
    }
    
    public CustomTextField(String placeholder) {
        super();
        this.placeholder = placeholder;
        this.normalColor = getForeground();
        initComponents();
        checkPlaceholder();
    }
    
    private void initComponents() {
        // Enable drag-and-drop support
        setTransferHandler(new TransferHandler("text"));
        setDragEnabled(true);
        
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (showingPlaceholder) {
                    setText("");
                    setForeground(normalColor);
                    showingPlaceholder = false;
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                checkPlaceholder();
            }
        });
    }
    
    private void checkPlaceholder() {
        if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty()) {
            showingPlaceholder = true;
            setText(placeholder);
            setForeground(placeholderColor);
        } else if (getText().equals(placeholder)) {
            showingPlaceholder = true;
            setForeground(placeholderColor);
        } else {
            showingPlaceholder = false;
            setForeground(normalColor);
        }
    }
    
    @Override
    public void setText(String t) {
        super.setText(t);
        checkPlaceholder();
    }
    
    @Override
    public String getText() {
        if (showingPlaceholder) {
            return "";
        }
        return super.getText();
    }
    
    public String getPlaceholder() {
        return placeholder;
    }
    
    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        checkPlaceholder();
    }
    
    public Color getPlaceholderColor() {
        return placeholderColor;
    }
    
    public void setPlaceholderColor(Color placeholderColor) {
        this.placeholderColor = placeholderColor;
        if (showingPlaceholder) {
            setForeground(placeholderColor);
        }
    }
    
    // Serialization support
    @Override
    public String toString() {
        return "CustomTextField[placeholder=" + placeholder + ", text=" + (showingPlaceholder ? "" : super.getText()) + "]";
    }
}