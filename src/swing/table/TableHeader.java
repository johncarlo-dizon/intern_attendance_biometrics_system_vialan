// CLASS EXTENDES JLABEL
// Purpose: Custom table header component that extends JLabel
// Adds styling and a bottom divider line for JTable column headers
package swing.table;
 
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;

public class TableHeader extends JLabel{
    
    
    // Constructor: sets header text and visual styling
    public TableHeader(String text){
           super(text);
           setOpaque(true);
           setBackground(Color.WHITE);    // Header background color
           setFont(new Font("sanserrif", 1 , 12)); // Header font style
           setForeground(new Color(102,102,102)); // Header text color
           setBorder(new EmptyBorder(10,5,10,5)); // Padding inside header cell
    }
    
     

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw a light gray line at the bottom of the header
        g2.setColor(new Color(230,230,230));
        g2.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
        
        super.paintComponent(g); 
    }
    
    
    
}
