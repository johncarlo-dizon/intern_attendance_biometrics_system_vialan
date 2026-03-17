package swing.jay;

import java.awt.Color;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/**
 * Modern label with predefined styles
 * @author 63999
 */
public class ModernLabel extends JLabel {
    
    // Predefined label styles
    public enum LabelStyle {
        TITLE,      // Large, bold
        HEADING,    // Medium, semi-bold
        BODY,       // Regular text
        CAPTION,    // Small text
        ERROR,      // Error message style
        SUCCESS,    // Success message style
        MUTED       // Subtle, low-emphasis text
    }
    
    private LabelStyle style = LabelStyle.BODY;
    
    public ModernLabel() {
        this("", LabelStyle.BODY);
    }
    
    public ModernLabel(String text) {
        this(text, LabelStyle.BODY);
    }
    
    public ModernLabel(String text, LabelStyle style) {
        super(text);
        this.style = style;
        init();
    }
    
    private void init() {
        applyStyle(style);
    }
    
    private void applyStyle(LabelStyle style) {
        switch (style) {
            case TITLE:
                setFont(new Font("Segoe UI", Font.BOLD, 24));
                setForeground(new Color(33, 33, 33));
                break;
                
            case HEADING:
                setFont(new Font("Segoe UI", Font.BOLD, 18));
                setForeground(new Color(50, 50, 50));
                break;
                
            case BODY:
                setFont(new Font("Segoe UI", Font.PLAIN, 14));
                setForeground(new Color(60, 60, 60));
                break;
                
            case CAPTION:
                setFont(new Font("Segoe UI", Font.PLAIN, 12));
                setForeground(new Color(100, 100, 100));
                break;
                
            case ERROR:
                setFont(new Font("Segoe UI", Font.PLAIN, 13));
                setForeground(new Color(220, 53, 69));
                break;
                
            case SUCCESS:
                setFont(new Font("Segoe UI", Font.PLAIN, 13));
                setForeground(new Color(40, 167, 69));
                break;
                
            case MUTED:
                setFont(new Font("Segoe UI", Font.PLAIN, 13));
                setForeground(new Color(150, 150, 150));
                break;
                
            default:
                setFont(new Font("Segoe UI", Font.PLAIN, 14));
                setForeground(new Color(60, 60, 60));
                break;
        }
    }
    
    // Getter and Setter for style
    public LabelStyle getLabelStyle() {
        return style;
    }
    
    public void setLabelStyle(LabelStyle style) {
        this.style = style;
        applyStyle(style);
    }
    
    // Convenience methods for quick styling
    public ModernLabel asTitle() {
        setLabelStyle(LabelStyle.TITLE);
        return this;
    }
    
    public ModernLabel asHeading() {
        setLabelStyle(LabelStyle.HEADING);
        return this;
    }
    
    public ModernLabel asBody() {
        setLabelStyle(LabelStyle.BODY);
        return this;
    }
    
    public ModernLabel asCaption() {
        setLabelStyle(LabelStyle.CAPTION);
        return this;
    }
    
    public ModernLabel asError() {
        setLabelStyle(LabelStyle.ERROR);
        return this;
    }
    
    public ModernLabel asSuccess() {
        setLabelStyle(LabelStyle.SUCCESS);
        return this;
    }
    
    public ModernLabel asMuted() {
        setLabelStyle(LabelStyle.MUTED);
        return this;
    }
    
    public ModernLabel center() {
        setHorizontalAlignment(SwingConstants.CENTER);
        return this;
    }
    
    public ModernLabel left() {
        setHorizontalAlignment(SwingConstants.LEFT);
        return this;
    }
    
    public ModernLabel right() {
        setHorizontalAlignment(SwingConstants.RIGHT);
        return this;
    }
}